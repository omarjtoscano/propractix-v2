package com.propractix.organization.adapter.out.persistence;

import com.propractix.compliance.application.port.in.ResolveApplicablePrivacyNotice.*;
import com.propractix.organization.application.port.out.CompanyOnboardingRepository.*;
import com.propractix.organization.application.port.out.TaxIdentityProtectionPort.StoredTaxIdentity;
import com.propractix.organization.domain.model.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "organization_company_onboarding")
class SubmissionRow extends AdmittedProfileRow {
    @Id UUID onboardingId;
    UUID operationId;
    UUID tenantId;
    byte[] administratorNameEncrypted;
    byte[] administratorEmailEncrypted;
    String admissionPolicyId;
    String admissionPolicyVersion;
    String continuation;
    String initialRole;
    String routingResult;
    Instant submittedAt;
    Instant expiresAt;
    Instant lastChangedAt;
    long aggregateVersion;
    Instant piiPurgedAt;
    String privacyNoticeId;
    String privacyNoticeVersion;
    @JdbcTypeCode(SqlTypes.CHAR) @Column(length = 64) String privacyContentSha256;
    String privacyPurpose;
    String privacyJurisdiction;
    String privacyStatus;
    String privacyScope;
    Instant privacyValidFrom;
    Instant privacyValidUntil;
    Instant privacyRecordedAt;

    @Override FiscalIndex.Owner owner() { return FiscalIndex.Owner.ONBOARDING; }
    @Override UUID id() { return onboardingId; }

    static SubmissionRow capture(OrganizationKeys keys, PendingSubmission submission) {
        var row = new SubmissionRow();
        var onboarding = submission.onboarding();
        row.onboardingId = onboarding.id().value();
        row.operationId = submission.operationId();
        row.capture(keys, onboarding.profile(), onboarding.initialLocale());
        row.administratorNameEncrypted = row.encrypt(keys, "administrator_name_encrypted", submission.administratorName());
        row.administratorEmailEncrypted = row.encrypt(keys, "administrator_email_encrypted", onboarding.administratorEmail().value());
        row.admissionPolicyId = onboarding.admissionPolicy().id();
        row.admissionPolicyVersion = onboarding.admissionPolicy().version();
        row.continuation = submission.continuation().name();
        row.initialRole = onboarding.initialRole().name();
        row.copyState(onboarding);
        row.submittedAt = exact(onboarding.submittedAt());
        row.expiresAt = exact(onboarding.expiresAt());
        var evidence = submission.privacyEvidence();
        var notice = evidence.resolvedNotice();
        if (notice.scope() != Scope.LOCAL_TEST || notice.status() != Status.TEST_ONLY
                || !onboarding.submittedAt().equals(evidence.recordedAt())) {
            throw new IllegalArgumentException("Invalid local notice evidence");
        }
        row.privacyNoticeId = notice.reference().noticeId();
        row.privacyNoticeVersion = notice.reference().version();
        row.privacyContentSha256 = notice.contentHash().sha256();
        row.privacyPurpose = notice.purpose().name();
        row.privacyJurisdiction = notice.jurisdiction().value();
        row.privacyStatus = notice.status().name();
        row.privacyScope = notice.scope().name();
        row.privacyValidFrom = exact(notice.validFrom());
        row.privacyValidUntil = exact(notice.validUntil());
        row.privacyRecordedAt = exact(evidence.recordedAt());
        return row;
    }

    void copyState(CompanyOnboarding onboarding) {
        tenantId = onboarding.tenantId().map(TenantId::value).orElse(null);
        status = onboarding.status().name();
        routingResult = onboarding.routingResult().map(Enum::name).orElse(null);
        lastChangedAt = exact(onboarding.lastChangedAt());
        aggregateVersion = onboarding.version();
    }

    LoadedSubmission loaded(OrganizationKeys keys, StoredTaxIdentity stored) {
        var onboarding = CompanyOnboarding.restore(new OnboardingId(onboardingId), profile(keys),
                new EmailAddress(decrypt(keys, "administrator_email_encrypted", administratorEmailEncrypted)),
                new PolicyReference(admissionPolicyId, admissionPolicyVersion), new LocaleCode(initialLocale),
                submittedAt, expiresAt, lastChangedAt, CompanyOnboarding.Status.valueOf(status), aggregateVersion,
                Optional.ofNullable(tenantId).map(TenantId::new), Optional.ofNullable(routingResult).map(EmailDomainRoutingResult::valueOf));
        var notice = new Notice(new Reference(privacyNoticeId, privacyNoticeVersion), new ContentHash(privacyContentSha256),
                Purpose.valueOf(privacyPurpose), new Jurisdiction(privacyJurisdiction), Status.valueOf(privacyStatus),
                Scope.valueOf(privacyScope), privacyValidFrom, privacyValidUntil);
        return new LoadedSubmission(operationId, onboarding, decrypt(keys, "administrator_name_encrypted", administratorNameEncrypted),
                stored, new PrivacyEvidence(notice, privacyRecordedAt), Continuation.valueOf(continuation), rowVersion);
    }

    static Instant exact(Instant instant) {
        if (instant.getNano() % 1000 != 0) throw new IllegalArgumentException("Timestamp exceeds PostgreSQL precision");
        return instant;
    }
}
