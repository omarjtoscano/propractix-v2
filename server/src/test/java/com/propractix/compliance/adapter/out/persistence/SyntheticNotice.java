package com.propractix.compliance.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.propractix.compliance.application.port.in.ResolveApplicablePrivacyNotice.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

/** The loader reads only the approved test resource. Each installation has finite validity. */
public final class SyntheticNotice {
    public static final String HASH = "968411cdab71a3de77b0195ab00e64612a59f7a7e053cc3fa98a1014c9c81824";
    public static final Jurisdiction JURISDICTION = new Jurisdiction("SYNTHETIC-ONBOARDING-JURISDICTION");
    private SyntheticNotice() {}

    public static Notice install(JdbcTemplate db, TransactionTemplate tx, Instant at) throws Exception {
        byte[] bytes;
        try (var source = SyntheticNotice.class.getResourceAsStream("/compliance/local-synthetic-company-onboarding.json")) {
            bytes = source.readAllBytes();
        }
        assertThat(bytes).hasSize(3008);
        assertThat(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))).isEqualTo(HASH);
        var notice = JsonMapper.builder().build().readTree(bytes);
        var from = Timestamp.from(at.minusSeconds(1));
        var until = Timestamp.from(at.plus(Duration.ofDays(7)));
        tx.executeWithoutResult(status -> {
            db.execute("LOCK TABLE compliance_privacy_notice IN EXCLUSIVE MODE");
            int overlaps = db.queryForObject("""
                    SELECT count(*) FROM compliance_privacy_notice WHERE purpose='COMPANY_ONBOARDING'
                    AND jurisdiction=? AND scope='LOCAL_TEST' AND status='TEST_ONLY' AND valid_from<? AND valid_until>?
                    """, Integer.class, JURISDICTION.value(), until, from);
            if (overlaps != 0) throw new IllegalStateException("Overlapping local notice");
            String id = notice.get("noticeId").asString();
            String version = notice.get("version").asString();
            db.update("""
                    INSERT INTO compliance_privacy_notice
                    (notice_id,notice_version,purpose,jurisdiction,scope,status,content_sha256,content_format,valid_from,valid_until)
                    VALUES (?,?,'COMPANY_ONBOARDING',?,'LOCAL_TEST','TEST_ONLY',?,?,?,?)
                    """, id, version, JURISDICTION.value(), HASH, notice.get("contentFormat").asString(), from, until);
            for (String locale : new String[]{"en", "es"}) {
                db.update("INSERT INTO compliance_privacy_notice_text VALUES (?,?,?,?)", id, version, locale,
                        notice.get("texts").get(locale).asString().getBytes(StandardCharsets.UTF_8));
            }
        });
        return new LocalPrivacyNotices(db).resolve(new Query(Purpose.COMPANY_ONBOARDING, JURISDICTION, at)).orElseThrow();
    }
}
