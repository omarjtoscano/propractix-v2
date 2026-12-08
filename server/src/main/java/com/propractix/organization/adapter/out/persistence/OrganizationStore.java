package com.propractix.organization.adapter.out.persistence;

import com.propractix.organization.application.port.out.CompanyOnboardingRepository;
import com.propractix.organization.application.port.out.CompanyRepository;
import com.propractix.organization.application.port.out.TaxIdentityProtectionPort.*;
import com.propractix.organization.domain.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

/** Internal repository capabilities only. No submit wiring until the outbox boundary exists. */
final class OrganizationStore implements CompanyRepository, CompanyOnboardingRepository, CompanyOnboardingRepository.Lifecycle {
    private final EntityManager em;
    private final JdbcTemplate db;
    private final OrganizationKeys keys;
    private final FiscalIndex fiscal;
    private final OrganizationTransaction tx;

    OrganizationStore(EntityManager em, JdbcTemplate db, OrganizationKeys keys, FiscalIndex fiscal, OrganizationTransaction tx) {
        this.em = em;
        this.db = db;
        this.keys = keys;
        this.fiscal = fiscal;
        this.tx = tx;
    }

    @Override public void insert(PendingSubmission submission) {
        tx.run(() -> {
            var profile = submission.onboarding().profile();
            if (submission.onboarding().tenantId().isPresent()) throw new OrganizationTransaction.Conflict();
            validatePreparation(profile, submission.protectedTaxIdentity());
            var row = SubmissionRow.capture(keys, submission);
            persist(row, profile, submission.protectedTaxIdentity().batch());
            return null;
        });
    }

    private void validatePreparation(CompanyProfile profile, ProtectedTaxIdentity tax) {
        fiscal.fence(tax.batch());
        keys.verify(tax, profile.registeredCountry(), profile.taxIdentifier());
    }

    private void persist(AdmittedProfileRow row, CompanyProfile profile, FingerprintBatch batch) {
        em.persist(row);
        em.flush();
        for (var fp : batch.fingerprints()) {
            fiscal.insert(row.owner(), row.id(), profile.registeredCountry(), profile.taxIdentifier().type(), fp);
        }
    }

    @Override public void insert(ScopedCompany company) {
        tx.run(() -> {
            validatePreparation(company.company().profile(), company.protectedTaxIdentity());
            insertCompany(company);
            return null;
        });
    }

    private void insertCompany(ScopedCompany scope) {
        var company = scope.company();
        var profile = company.profile();
        var batch = scope.protectedTaxIdentity().batch();
        if (!company.id().equals(scope.tenantId())) throw new OrganizationTransaction.Conflict();
        if (fiscal.matches(profile.registeredCountry(), profile.taxIdentifier().type(), batch)) {
            throw new OrganizationTransaction.FiscalReviewRequired();
        }
        var row = new CompanyRow();
        row.tenantId = scope.tenantId().value();
        row.capture(keys, profile, company.initialLocale());
        row.status = company.status().name();
        row.createdAt = databaseTime();
        persist(row, profile, batch);
    }

    private StoredTaxIdentity historical(AdmittedProfileRow row) {
        return new StoredTaxIdentity(new RowBoundTaxCiphertext(row.owner().table, row.id(),
                OrganizationKeys.encode(row.taxIdentifierEncrypted)), fiscal.historical(row.owner(), row.id()));
    }

    @Override public Optional<LoadedCompany> find(TenantId tenant) {
        return tx.read(() -> Optional.ofNullable(em.find(CompanyRow.class, tenant.value(), LockModeType.PESSIMISTIC_READ))
                .map(row -> new LoadedCompany(tenant, Company.selfDeclared(tenant, row.profile(keys), new LocaleCode(row.initialLocale)),
                        historical(row), row.rowVersion)));
    }

    @Override public Optional<LoadedSubmission> findForProcess(OnboardingId id) {
        return tx.read(() -> em.createQuery("""
                from SubmissionRow where onboardingId=:id and piiPurgedAt is null
                """, SubmissionRow.class).setParameter("id", id.value()).setLockMode(LockModeType.PESSIMISTIC_READ)
                .getResultList().stream().findFirst().map(row -> row.loaded(keys, historical(row))));
    }

    @Override public Optional<LoadedSubmission> findForTenant(TenantId tenant, OnboardingId id) {
        return tx.read(() -> tenantRow(tenant, id, LockModeType.PESSIMISTIC_READ).map(row -> row.loaded(keys, historical(row))));
    }

    private Optional<SubmissionRow> tenantRow(TenantId tenant, OnboardingId id, LockModeType lock) {
        return em.createQuery("""
                from SubmissionRow where tenantId=:tenant and onboardingId=:id and piiPurgedAt is null
                """, SubmissionRow.class).setParameter("tenant", tenant.value()).setParameter("id", id.value())
                .setLockMode(lock).getResultList().stream().findFirst();
    }

    @Override public List<OnboardingId> listForTenant(TenantId tenant, int offset, int limit) {
        return tx.read(() -> em.createQuery("""
                select onboardingId from SubmissionRow where tenantId=:tenant and piiPurgedAt is null order by onboardingId
                """, UUID.class).setParameter("tenant", tenant.value()).setFirstResult(offset).setMaxResults(limit)
                .getResultList().stream().map(OnboardingId::new).toList());
    }

    @Override public void recordRouting(TenantId tenant, OnboardingId id, long expected, EmailDomainRoutingResult result) {
        tx.run(() -> {
            var row = tenantRow(tenant, id, LockModeType.PESSIMISTIC_WRITE).orElseThrow(OrganizationTransaction.Conflict::new);
            if (row.rowVersion != expected) throw new OrganizationTransaction.Conflict();
            var onboarding = row.loaded(keys, historical(row)).onboarding();
            onboarding.recordRoutingResult(result, databaseTime());
            // Scope and version remain in the final SQL predicate as well as the locking read.
            int changed = db.update("""
                    UPDATE organization_company_onboarding SET routing_result=?, last_changed_at=?, aggregate_version=?,
                        row_version=row_version+1 WHERE tenant_id=? AND onboarding_id=? AND row_version=?
                        AND pii_purged_at IS NULL AND expires_at>CURRENT_TIMESTAMP AND expires_at>clock_timestamp()
                    """, result.name(), java.sql.Timestamp.from(onboarding.lastChangedAt()), onboarding.version(),
                    tenant.value(), id.value(), expected);
            if (changed != 1) throw new OrganizationTransaction.Conflict();
            return null;
        });
    }

    @Override public void createFrom(OnboardingId id, long expectedVersion, ScopedCompany preparation) {
        tx.run(() -> {
            validatePreparation(preparation.company().profile(), preparation.protectedTaxIdentity());
            var row = lockForCompanyCreation(id, expectedVersion);
            var onboarding = row.loaded(keys, historical(row)).onboarding();
            Instant associationTime = databaseTime();
            if (!associationTime.isBefore(row.expiresAt)) throw new OrganizationTransaction.Conflict();
            onboarding.awaitEmailVerification(preparation.company(), associationTime);
            insertCompany(preparation);
            // Fiscal uniqueness can block. Recheck the deadline after acquiring those locks.
            if (!databaseTime().isBefore(row.expiresAt)) throw new OrganizationTransaction.Conflict();
            row.copyState(onboarding);
            em.flush();
            return null;
        });
    }

    private SubmissionRow lockForCompanyCreation(OnboardingId id, long expected) {
        return em.createQuery("""
                from SubmissionRow where onboardingId=:id and rowVersion=:expected and tenantId is null
                  and piiPurgedAt is null and status='IDENTITY_PENDING' and continuation='AWAIT_IDENTITY'
                  and expiresAt > current_timestamp
                """, SubmissionRow.class).setParameter("id", id.value()).setParameter("expected", expected)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultList().stream().findFirst()
                .orElseThrow(OrganizationTransaction.Conflict::new);
    }

    private Instant databaseTime() {
        return db.queryForObject("SELECT clock_timestamp()", java.sql.Timestamp.class).toInstant();
    }
}
