package com.propractix.organization.adapter.out.persistence;

import com.propractix.organization.application.port.out.CompanyIdentityLookup;
import com.propractix.organization.application.port.out.OnboardingDependencyUnavailable;
import com.propractix.organization.application.port.out.TaxIdentityProtectionPort;
import com.propractix.organization.domain.model.CountryCode;
import com.propractix.organization.domain.model.TaxIdentifier;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

final class FiscalIndex implements TaxIdentityProtectionPort, CompanyIdentityLookup {
    enum Owner {
        COMPANY("organization_company", "tenant_id", "company_id"),
        ONBOARDING("organization_company_onboarding", "onboarding_id", "onboarding_id");
        final String table;
        final String id;
        final String fingerprintId;
        Owner(String table, String id, String fingerprintId) {
            this.table = table;
            this.id = id;
            this.fingerprintId = fingerprintId;
        }
        String index() { return table + "_tax_fingerprint"; }
    }

    private final JdbcTemplate db;
    private final OrganizationKeys keys;
    private final OrganizationTransaction tx;
    FiscalIndex(JdbcTemplate db, OrganizationKeys keys, OrganizationTransaction tx) {
        this.db = db;
        this.keys = keys;
        this.tx = tx;
    }

    enum Lock { NONE(""), SHARED(" FOR SHARE"), EXCLUSIVE(" FOR UPDATE");
        final String sql;
        Lock(String sql) { this.sql = sql; }
    }

    TaxKeySetSnapshot snapshot(Lock lock) {
        List<TaxKeySetSnapshot> sets;
        try {
            sets = db.query("SELECT epoch, active_versions FROM organization_tax_key_set WHERE singleton_id=1" + lock.sql,
                (r, n) -> new TaxKeySetSnapshot(r.getLong(1), List.of((String[]) r.getArray(2).getArray())));
        } catch (IllegalArgumentException | NullPointerException malformed) {
            throw new OnboardingDependencyUnavailable();
        }
        if (sets.size() != 1) throw new OnboardingDependencyUnavailable();
        var result = sets.getFirst();
        keys.requireAvailable(result);
        return result;
    }

    @Override public ProtectedTaxIdentity protect(CountryCode country, TaxIdentifier tax) {
        return keys.prepare(tx.read(() -> snapshot(Lock.NONE)), country, tax);
    }

    void fence(FingerprintBatch batch) {
        if (!snapshot(Lock.SHARED).equals(batch.calculatedUnder())) throw new OnboardingDependencyUnavailable();
    }

    @Override public boolean exists(CountryCode country, String type, FingerprintBatch batch) {
        return tx.read(() -> {
            fence(batch);
            return matches(country, type, batch);
        });
    }

    boolean matches(CountryCode country, String type, FingerprintBatch batch) {
        return batch.fingerprints().stream().anyMatch(fp -> Boolean.TRUE.equals(db.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM organization_company_tax_fingerprint
                    WHERE registered_country=? AND tax_identifier_type=? AND key_version=? AND fingerprint=?)
                """, Boolean.class, country.value(), type, fp.keyVersion(), bytes(fp))));
    }

    List<Fingerprint> historical(Owner owner, UUID id) {
        return db.query("SELECT key_version, fingerprint FROM " + owner.index() + " WHERE " + owner.fingerprintId
                + "=? ORDER BY key_version", (r, n) -> new Fingerprint(r.getString(1), HexFormat.of().formatHex(r.getBytes(2))), id);
    }

    void insert(Owner owner, UUID id, CountryCode country, String type, Fingerprint fp) {
        String conflict = owner == Owner.COMPANY ? " ON CONFLICT ON CONSTRAINT uq_company_tax_identity DO NOTHING" : "";
        int count = db.update("INSERT INTO " + owner.index() + " (" + owner.fingerprintId
                + ",registered_country,tax_identifier_type,key_version,fingerprint,created_at) VALUES (?,?,?,?,?,CURRENT_TIMESTAMP)"
                + conflict, id, country.value(), type, fp.keyVersion(), bytes(fp));
        if (count != 1) throw new OrganizationTransaction.FiscalReviewRequired();
    }

    private static byte[] bytes(Fingerprint fingerprint) { return HexFormat.of().parseHex(fingerprint.value()); }
}
