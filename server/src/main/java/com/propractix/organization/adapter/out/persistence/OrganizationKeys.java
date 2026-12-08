package com.propractix.organization.adapter.out.persistence;

import com.propractix.organization.application.port.out.OnboardingDependencyUnavailable;
import com.propractix.organization.application.port.out.TaxIdentityProtectionPort.*;
import com.propractix.organization.domain.model.CountryCode;
import com.propractix.organization.domain.model.TaxIdentifier;
import java.io.ByteArrayOutputStream;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Per-process immutable handles. Only key IDs are stored in the database. */
final class OrganizationKeys {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final byte FORMAT = 1;
    private static final byte AES_GCM = 1;
    private final String environment;
    private final String writeVersion;
    private final Map<String, SecretKey> encryption;
    private final Map<String, SecretKey> search;

    OrganizationKeys(String environment, String writeVersion, Map<String, SecretKey> encryption, Map<String, SecretKey> search) {
        this.environment = Objects.requireNonNull(environment);
        this.writeVersion = writeVersion;
        this.encryption = Map.copyOf(encryption);
        this.search = Map.copyOf(search);
        var material = new HashSet<ByteBuffer>();
        for (var ring : java.util.List.of(this.encryption, this.search)) {
            for (var entry : ring.entrySet()) {
                byte[] key = entry.getValue().getEncoded();
                if (!entry.getKey().matches("[a-z][a-z0-9-]{0,63}") || key.length != 32 || !material.add(ByteBuffer.wrap(key))) {
                    throw new IllegalArgumentException("Invalid or reused organization key");
                }
            }
        }
        key(this.encryption, writeVersion);
    }

    private static SecretKey key(Map<String, SecretKey> ring, String id) {
        SecretKey key = ring.get(id);
        if (key == null) throw new OnboardingDependencyUnavailable();
        return key;
    }

    OrganizationKeys withoutDecryptionKey(String retiredVersion) {
        if (writeVersion.equals(retiredVersion) || !encryption.containsKey(retiredVersion)) {
            throw new IllegalArgumentException("Expected a configured read-only encryption key");
        }
        var remaining = new HashMap<>(encryption);
        remaining.remove(retiredVersion);
        return new OrganizationKeys(environment, writeVersion, remaining, search);
    }

    void requireAvailable(TaxKeySetSnapshot snapshot) {
        snapshot.orderedActiveVersions().forEach(version -> key(search, version));
    }

    FingerprintBatch calculate(TaxKeySetSnapshot snapshot, CountryCode country, TaxIdentifier tax) {
        byte[] prefix = utf8("propractix/organization/tax-search/v1");
        byte[] fields = fields(country.value(), tax.type(), tax.normalizedValue());
        return new FingerprintBatch(snapshot, snapshot.orderedActiveVersions().stream().map(version -> {
            try {
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(key(search, version));
                mac.update(prefix);
                return new Fingerprint(version, HexFormat.of().formatHex(mac.doFinal(fields)));
            } catch (GeneralSecurityException ex) {
                throw new OnboardingDependencyUnavailable();
            }
        }).toList());
    }

    ProtectedTaxIdentity prepare(TaxKeySetSnapshot snapshot, CountryCode country, TaxIdentifier tax) {
        byte[] bytes = seal(tax.normalizedValue(), transientContext(country, tax));
        return new ProtectedTaxIdentity(writeVersion, new TransientTaxCiphertext(encode(bytes)), calculate(snapshot, country, tax));
    }

    void verify(ProtectedTaxIdentity prepared, CountryCode country, TaxIdentifier tax) {
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(prepared.ciphertext().encoded());
        } catch (IllegalArgumentException ex) {
            throw new OnboardingDependencyUnavailable();
        }
        if (!encode(bytes).equals(prepared.ciphertext().encoded())
                || !open(bytes, transientContext(country, tax), prepared.encryptionKeyVersion()).equals(tax.normalizedValue())
                || !calculate(prepared.batch().calculatedUnder(), country, tax).equals(prepared.batch())) {
            throw new OnboardingDependencyUnavailable();
        }
    }

    static String encode(byte[] bytes) { return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }

    byte[] rowContext(String table, java.util.UUID id, String field, String country, String type) {
        return fields("propractix", environment, "organization", table, id.toString(), field, "1", country, type);
    }

    private byte[] transientContext(CountryCode country, TaxIdentifier tax) {
        return fields("propractix", environment, "organization", "transient-tax", "1", country.value(), tax.type());
    }

    byte[] seal(String value, byte[] aad) {
        byte[] nonce = new byte[12];
        RANDOM.nextBytes(nonce);
        byte[] id = utf8(writeVersion);
        byte[] header = ByteBuffer.allocate(3 + id.length).put(FORMAT).put(AES_GCM).put((byte) id.length).put(id).array();
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key(encryption, writeVersion), new GCMParameterSpec(128, nonce));
            cipher.updateAAD(header);
            cipher.updateAAD(aad);
            byte[] encrypted = cipher.doFinal(utf8(value));
            return ByteBuffer.allocate(header.length + 12 + encrypted.length).put(header).put(nonce).put(encrypted).array();
        } catch (GeneralSecurityException ex) {
            throw new OnboardingDependencyUnavailable();
        }
    }

    String open(byte[] envelope, byte[] aad, String expectedVersion) {
        try {
            var input = ByteBuffer.wrap(envelope);
            if (input.get() != FORMAT || input.get() != AES_GCM) throw new OnboardingDependencyUnavailable();
            byte[] id = new byte[Byte.toUnsignedInt(input.get())];
            input.get(id);
            String version = new String(id, StandardCharsets.US_ASCII);
            if (expectedVersion != null && !expectedVersion.equals(version)) throw new OnboardingDependencyUnavailable();
            byte[] header = Arrays.copyOf(envelope, input.position());
            byte[] nonce = new byte[12];
            input.get(nonce);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key(encryption, version), new GCMParameterSpec(128, nonce));
            cipher.updateAAD(header);
            cipher.updateAAD(aad);
            return new String(cipher.doFinal(envelope, input.position(), input.remaining()), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | BufferUnderflowException ex) {
            throw new OnboardingDependencyUnavailable();
        }
    }

    private static byte[] utf8(String value) {
        try {
            var encoded = StandardCharsets.UTF_8.newEncoder().encode(java.nio.CharBuffer.wrap(value));
            byte[] result = new byte[encoded.remaining()];
            encoded.get(result);
            return result;
        } catch (java.nio.charset.CharacterCodingException invalidText) {
            throw new OnboardingDependencyUnavailable();
        }
    }

    private static byte[] fields(String... values) {
        var result = new ByteArrayOutputStream();
        for (String value : values) {
            byte[] bytes = utf8(value);
            result.writeBytes(ByteBuffer.allocate(Integer.BYTES).putInt(bytes.length).array());
            result.writeBytes(bytes);
        }
        return result.toByteArray();
    }
}
