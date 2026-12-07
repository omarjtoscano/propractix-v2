package com.propractix.compliance.adapter.out.persistence;

import com.propractix.compliance.application.port.in.ResolveApplicablePrivacyNotice;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.text.Normalizer;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.json.JsonMapper;

/** Local-only read capability. One statement supplies one MVCC snapshot of all candidate versions and texts. */
public final class LocalPrivacyNotices implements ResolveApplicablePrivacyNotice {
    private final JdbcTemplate db;
    private static final JsonMapper JSON = JsonMapper.builder().build();

    public LocalPrivacyNotices(JdbcTemplate db) { this.db = db; }

    @Override public Optional<Notice> resolve(Query query) {
        try {
            var rows = db.queryForList("""
                    SELECT n.*, t.locale, t.body_utf8 FROM compliance_privacy_notice n
                    LEFT JOIN compliance_privacy_notice_text t USING (notice_id,notice_version)
                    WHERE purpose=? AND jurisdiction=? AND scope='LOCAL_TEST' AND status='TEST_ONLY'
                      AND valid_from<=? AND valid_until>?
                    """, query.purpose().name(), query.jurisdiction().value(), Timestamp.from(query.at()), Timestamp.from(query.at()));
            if (rows.size() != 2) return Optional.empty();
            var row = rows.getFirst();
            var texts = new TreeMap<String,String>();
            for (var entry : rows) {
                if (!row.get("notice_id").equals(entry.get("notice_id")) || !row.get("notice_version").equals(entry.get("notice_version"))
                        || entry.get("body_utf8") == null) return Optional.empty();
                String body = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap((byte[]) entry.get("body_utf8"))).toString();
                if (body.contains("\r") || !body.endsWith("\n") || body.endsWith("\n\n")
                        || !Normalizer.isNormalized(body, Normalizer.Form.NFC)) return Optional.empty();
                texts.put((String) entry.get("locale"), body);
            }
            if (!texts.keySet().equals(Set.of("en", "es"))) return Optional.empty();
            var canonical = new TreeMap<>(Map.of("contentFormat", row.get("content_format"), "jurisdiction", row.get("jurisdiction"),
                    "noticeId", row.get("notice_id"), "purpose", row.get("purpose"), "scope", row.get("scope"),
                    "texts", texts, "version", row.get("notice_version")));
            String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(JSON.writeValueAsBytes(canonical)));
            if (!hash.equals(row.get("content_sha256"))) return Optional.empty();
            return Optional.of(new Notice(new Reference((String) row.get("notice_id"), (String) row.get("notice_version")),
                    new ContentHash(hash), query.purpose(), query.jurisdiction(), Status.TEST_ONLY, Scope.LOCAL_TEST,
                    ((Timestamp) row.get("valid_from")).toInstant(), ((Timestamp) row.get("valid_until")).toInstant()));
        } catch (CharacterCodingException | DataAccessException unavailable) {
            return Optional.empty();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
