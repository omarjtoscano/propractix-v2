package com.propractix.organization.application.port.out;

import com.propractix.organization.domain.model.CountryCode;
import com.propractix.organization.domain.model.TaxIdentifier;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Preparation belongs to a single committed configuration snapshot. */
public interface TaxIdentityProtectionPort {
    ProtectedTaxIdentity protect(CountryCode country, TaxIdentifier taxIdentifier);

    record TaxKeySetSnapshot(long epoch, List<String> orderedActiveVersions) {
        public TaxKeySetSnapshot {
            orderedActiveVersions = List.copyOf(orderedActiveVersions);
            if (epoch <= 0 || orderedActiveVersions.isEmpty()
                    || !orderedActiveVersions.equals(orderedActiveVersions.stream().distinct().sorted().toList())
                    || orderedActiveVersions.stream().anyMatch(v -> !v.matches("[a-z][a-z0-9-]{0,63}"))) {
                throw new IllegalArgumentException("Invalid fiscal key set");
            }
        }
    }

    record Fingerprint(String keyVersion, String value) {
        public Fingerprint {
            Objects.requireNonNull(keyVersion);
            if (!value.matches("[0-9a-f]{64}")) throw new IllegalArgumentException("Invalid fingerprint");
        }
        @Override public String toString() { return "Fingerprint[redacted]"; }
    }

    record FingerprintBatch(TaxKeySetSnapshot calculatedUnder, List<Fingerprint> fingerprints) {
        public FingerprintBatch {
            fingerprints = List.copyOf(fingerprints);
            if (!calculatedUnder.orderedActiveVersions().equals(fingerprints.stream().map(Fingerprint::keyVersion).toList())) {
                throw new IllegalArgumentException("Incomplete fiscal preparation");
            }
        }
    }

    record TransientTaxCiphertext(String encoded) {
        public TransientTaxCiphertext { Objects.requireNonNull(encoded); }
        @Override public String toString() { return "TransientTaxCiphertext[redacted]"; }
    }

    record ProtectedTaxIdentity(String encryptionKeyVersion, TransientTaxCiphertext ciphertext, FingerprintBatch batch) {
        public ProtectedTaxIdentity {
            Objects.requireNonNull(encryptionKeyVersion);
            Objects.requireNonNull(ciphertext);
            Objects.requireNonNull(batch);
        }
        @Override public String toString() { return "ProtectedTaxIdentity[redacted]"; }
    }

    record RowBoundTaxCiphertext(String table, UUID rowId, String encoded) {
        public RowBoundTaxCiphertext {
            Objects.requireNonNull(table);
            Objects.requireNonNull(rowId);
            Objects.requireNonNull(encoded);
        }
        @Override public String toString() { return "RowBoundTaxCiphertext[redacted]"; }
    }

    record StoredTaxIdentity(RowBoundTaxCiphertext ciphertext, List<Fingerprint> historicalFingerprints) {
        public StoredTaxIdentity {
            Objects.requireNonNull(ciphertext);
            historicalFingerprints = List.copyOf(historicalFingerprints);
        }
    }
}
