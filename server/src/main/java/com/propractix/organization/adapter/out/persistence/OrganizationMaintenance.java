package com.propractix.organization.adapter.out.persistence;

import com.propractix.organization.application.port.out.OnboardingDependencyUnavailable;
import com.propractix.organization.application.port.out.TaxIdentityProtectionPort.*;
import com.propractix.organization.domain.model.CountryCode;
import com.propractix.organization.domain.model.TaxIdentifier;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

final class OrganizationMaintenance {
    private final JdbcTemplate db;
    private final OrganizationKeys keys;
    private final FiscalIndex fiscal;
    private final OrganizationTransaction tx;

    OrganizationMaintenance(JdbcTemplate db, OrganizationKeys keys, FiscalIndex fiscal, OrganizationTransaction tx) {
        this.db = db;
        this.keys = keys;
        this.fiscal = fiscal;
        this.tx = tx;
    }

    void changeActiveSet(TaxKeySetSnapshot expected, List<String> next) {
        tx.run(() -> {
            var current = fiscal.snapshot(FiscalIndex.Lock.EXCLUSIVE);
            if (!expected.equals(current)) throw new OrganizationTransaction.Conflict();
            var updated = new TaxKeySetSnapshot(Math.incrementExact(current.epoch()), next);
            keys.requireAvailable(updated);
            if (!next.containsAll(current.orderedActiveVersions())) {
                // A removal requires a separate overlap phase followed by full authenticated coverage.
                if (!current.orderedActiveVersions().containsAll(next)) throw new OrganizationTransaction.Conflict();
                for (var owner : FiscalIndex.Owner.values()) verifyCoverage(owner, current);
            }
            db.update("UPDATE organization_tax_key_set SET epoch=?,active_versions=?::text[],updated_at=CURRENT_TIMESTAMP WHERE singleton_id=1",
                    updated.epoch(), next.toArray(String[]::new));
            return null;
        });
    }

    /** Caller carries the last committed UUID; restarting at the first page is safe. */
    List<UUID> backfill(FiscalIndex.Owner owner, UUID after, int limit) {
        return tx.run(() -> {
            var snapshot = fiscal.snapshot(FiscalIndex.Lock.SHARED);
            var ids = page(owner, after, limit);
            for (UUID id : ids) checkFingerprints(owner, id, snapshot, true);
            return ids;
        });
    }

    private void verifyCoverage(FiscalIndex.Owner owner, TaxKeySetSnapshot current) {
        UUID after = null;
        List<UUID> ids;
        do {
            ids = page(owner, after, 128);
            for (UUID id : ids) checkFingerprints(owner, id, current, false);
            if (!ids.isEmpty()) after = ids.getLast();
        } while (ids.size() == 128);
    }

    private List<UUID> page(FiscalIndex.Owner owner, UUID after, int limit) {
        if (limit <= 0 || limit > 1000) throw new IllegalArgumentException("Invalid batch size");
        String live = owner == FiscalIndex.Owner.ONBOARDING ? " AND pii_purged_at IS NULL" : "";
        String sql = "SELECT " + owner.id + " FROM " + owner.table + " WHERE true" + live;
        if (after != null) sql += " AND " + owner.id + ">?";
        sql += " ORDER BY " + owner.id + " LIMIT ?";
        return after == null ? db.queryForList(sql, UUID.class, limit) : db.queryForList(sql, UUID.class, after, limit);
    }

    private void checkFingerprints(FiscalIndex.Owner owner, UUID id, TaxKeySetSnapshot snapshot, boolean repairMissing) {
        String live = owner == FiscalIndex.Owner.ONBOARDING ? " AND pii_purged_at IS NULL" : "";
        var rows = db.queryForList("SELECT registered_country,tax_identifier_type,tax_identifier_encrypted,row_version FROM "
                + owner.table + " WHERE " + owner.id + "=?" + live + " FOR UPDATE", id);
        if (rows.isEmpty()) return; // Concurrent purge won the row lock.
        var row = rows.getFirst();
        var country = new CountryCode((String) row.get("registered_country"));
        String type = (String) row.get("tax_identifier_type");
        var aad = keys.rowContext(owner.table, id, "tax_identifier_encrypted", country.value(), type);
        var tax = new TaxIdentifier(type, keys.open((byte[]) row.get("tax_identifier_encrypted"), aad, null));
        var stored = fiscal.historical(owner, id);
        boolean changed = false;
        for (var fp : keys.calculate(snapshot, country, tax).fingerprints()) {
            var existing = stored.stream().filter(f -> f.keyVersion().equals(fp.keyVersion())).findFirst();
            if (existing.isEmpty() && repairMissing) {
                try {
                    fiscal.insert(owner, id, country, type, fp);
                } catch (OrganizationTransaction.FiscalReviewRequired corruptIndex) {
                    throw new OnboardingDependencyUnavailable();
                }
                changed = true;
            } else if (existing.filter(fp::equals).isEmpty()) {
                throw new OnboardingDependencyUnavailable();
            }
        }
        if (changed) {
            int updated = db.update("UPDATE " + owner.table + " SET row_version=row_version+1 WHERE " + owner.id
                    + "=? AND row_version=?", id, row.get("row_version"));
            if (updated != 1) throw new OrganizationTransaction.Conflict();
        }
    }

    int removeRetiredIndex(FiscalIndex.Owner owner, String version, int limit) {
        if (limit <= 0 || limit > 1000) throw new IllegalArgumentException("Invalid batch size");
        return tx.run(() -> {
            var current = fiscal.snapshot(FiscalIndex.Lock.SHARED);
            if (current.orderedActiveVersions().contains(version)) throw new OrganizationTransaction.Conflict();
            var ids = db.queryForList("SELECT p." + owner.id + " FROM " + owner.table + " p JOIN "
                    + owner.index() + " f ON f." + owner.fingerprintId + "=p." + owner.id
                    + " WHERE f.key_version=? ORDER BY p." + owner.id + " LIMIT ? FOR UPDATE OF p",
                    UUID.class, version, limit);
            int removed = 0;
            for (UUID id : ids) {
                checkFingerprints(owner, id, current, false);
                int changed = db.update("DELETE FROM " + owner.index() + " WHERE " + owner.fingerprintId
                        + "=? AND key_version=?", id, version);
                if (changed > 0) {
                    db.update("UPDATE " + owner.table + " SET row_version=row_version+1 WHERE " + owner.id + "=?", id);
                    removed += changed;
                }
            }
            return removed;
        });
    }

    private static List<String> encryptedFields(FiscalIndex.Owner owner) {
        var fields = new ArrayList<>(List.of("legal_name_encrypted", "trade_name_encrypted", "tax_identifier_encrypted"));
        if (owner == FiscalIndex.Owner.ONBOARDING) {
            fields.addAll(List.of("administrator_name_encrypted", "administrator_email_encrypted"));
        }
        return fields;
    }

    /** Local rotation ceremony: old writers are drained before switching the process keyring. */
    OrganizationKeys retireEncryptionKey(String version) {
        var remaining = keys.withoutDecryptionKey(version);
        return tx.read(() -> {
            db.execute("LOCK TABLE organization_company, organization_company_onboarding IN SHARE MODE");
            for (var owner : FiscalIndex.Owner.values()) {
                var fields = encryptedFields(owner);
                String sql = "SELECT " + owner.id + ", registered_country, tax_identifier_type, "
                        + String.join(", ", fields) + " FROM " + owner.table;
                db.query(connection -> {
                    var statement = connection.prepareStatement(sql);
                    statement.setFetchSize(128);
                    return statement;
                }, (org.springframework.jdbc.core.RowCallbackHandler) row -> {
                    UUID id = row.getObject(owner.id, UUID.class);
                    for (String field : fields) {
                        byte[] envelope = row.getBytes(field);
                        if (envelope != null) {
                            var aad = remaining.rowContext(owner.table, id, field,
                                    row.getString("registered_country"), row.getString("tax_identifier_type"));
                            remaining.open(envelope, aad, null);
                        }
                    }
                });
            }
            return remaining;
        });
    }

    void reencrypt(FiscalIndex.Owner owner, UUID id, long expectedVersion) {
        tx.run(() -> {
            String live = owner == FiscalIndex.Owner.ONBOARDING ? " AND pii_purged_at IS NULL" : "";
            var rows = db.queryForList("SELECT * FROM " + owner.table + " WHERE " + owner.id + "=? AND row_version=?"
                    + live + " FOR UPDATE", id, expectedVersion);
            if (rows.isEmpty()) throw new OrganizationTransaction.Conflict();
            var row = rows.getFirst();
            var assignments = new ArrayList<String>();
            var args = new ArrayList<>();
            for (String field : encryptedFields(owner)) {
                byte[] old = (byte[]) row.get(field);
                if (old == null) continue;
                byte[] aad = keys.rowContext(owner.table, id, field, (String) row.get("registered_country"), (String) row.get("tax_identifier_type"));
                args.add(keys.seal(keys.open(old, aad, null), aad));
                assignments.add(field + "=?");
            }
            args.add(id);
            args.add(expectedVersion);
            int changed = db.update("UPDATE " + owner.table + " SET " + String.join(",", assignments)
                    + ",row_version=row_version+1 WHERE " + owner.id + "=? AND row_version=?", args.toArray());
            if (changed != 1) throw new OrganizationTransaction.Conflict();
            return null;
        });
    }

    int expire(int limit) {
        return tx.run(() -> db.update("""
                WITH due AS (
                    SELECT onboarding_id,row_version FROM organization_company_onboarding
                     WHERE status IN ('SUBMITTED','IDENTITY_PENDING','EMAIL_PENDING') AND expires_at <= CURRENT_TIMESTAMP
                     ORDER BY expires_at,onboarding_id LIMIT ? FOR UPDATE SKIP LOCKED)
                UPDATE organization_company_onboarding o SET status='EXPIRED', last_changed_at=CURRENT_TIMESTAMP,
                    aggregate_version=o.aggregate_version+1, row_version=o.row_version+1
                 FROM due WHERE o.onboarding_id=due.onboarding_id AND o.row_version=due.row_version
                """, limit));
    }

    int purge(int limit) {
        return tx.run(() -> {
            var ids = db.queryForList("""
                    WITH due AS (
                        SELECT onboarding_id,row_version FROM organization_company_onboarding
                        WHERE pii_purged_at IS NULL AND status IN ('FAILED','EXPIRED','READY')
                        ORDER BY last_changed_at,onboarding_id LIMIT ? FOR UPDATE SKIP LOCKED)
                    UPDATE organization_company_onboarding o SET legal_name_encrypted=NULL,trade_name_encrypted=NULL,
                        tax_identifier_encrypted=NULL,administrator_name_encrypted=NULL,administrator_email_encrypted=NULL,
                        pii_purged_at=CURRENT_TIMESTAMP,row_version=o.row_version+1
                    FROM due WHERE o.onboarding_id=due.onboarding_id AND o.row_version=due.row_version RETURNING o.onboarding_id
                    """, UUID.class, limit);
            for (UUID id : ids) db.update("DELETE FROM organization_company_onboarding_tax_fingerprint WHERE onboarding_id=?", id);
            return ids.size();
        });
    }
}
