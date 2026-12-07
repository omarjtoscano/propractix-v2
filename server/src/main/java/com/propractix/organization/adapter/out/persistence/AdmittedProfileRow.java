package com.propractix.organization.adapter.out.persistence;

import com.propractix.organization.domain.model.*;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import java.util.Optional;
import java.util.UUID;

@MappedSuperclass
abstract class AdmittedProfileRow {
    byte[] legalNameEncrypted;
    byte[] tradeNameEncrypted;
    byte[] taxIdentifierEncrypted;
    String registeredCountry;
    String taxIdentifierType;
    String preferredLocale;
    String initialLocale;
    String timeZone;
    String status;
    @Version @Column(name = "row_version") long rowVersion;

    abstract FiscalIndex.Owner owner();
    abstract UUID id();

    void capture(OrganizationKeys keys, CompanyProfile profile, LocaleCode locale) {
        registeredCountry = profile.registeredCountry().value();
        taxIdentifierType = profile.taxIdentifier().type();
        preferredLocale = profile.preferredLocale().map(LocaleCode::value).orElse(null);
        initialLocale = locale.value();
        timeZone = profile.timeZone().value();
        legalNameEncrypted = encrypt(keys, "legal_name_encrypted", profile.legalName().value());
        tradeNameEncrypted = profile.tradeName().map(n -> encrypt(keys, "trade_name_encrypted", n.value())).orElse(null);
        taxIdentifierEncrypted = encrypt(keys, "tax_identifier_encrypted", profile.taxIdentifier().normalizedValue());
    }

    CompanyProfile profile(OrganizationKeys keys) {
        return new CompanyProfile(new CompanyName(decrypt(keys, "legal_name_encrypted", legalNameEncrypted)),
                Optional.ofNullable(tradeNameEncrypted).map(b -> new CompanyName(decrypt(keys, "trade_name_encrypted", b))),
                new CountryCode(registeredCountry), new TaxIdentifier(taxIdentifierType,
                decrypt(keys, "tax_identifier_encrypted", taxIdentifierEncrypted)),
                Optional.ofNullable(preferredLocale).map(LocaleCode::new), new CompanyTimeZone(timeZone));
    }

    byte[] encrypt(OrganizationKeys keys, String field, String value) {
        return keys.seal(value, context(keys, field));
    }

    String decrypt(OrganizationKeys keys, String field, byte[] bytes) {
        return keys.open(bytes, context(keys, field), null);
    }

    private byte[] context(OrganizationKeys keys, String field) {
        return keys.rowContext(owner().table, id(), field, registeredCountry, taxIdentifierType);
    }
}
