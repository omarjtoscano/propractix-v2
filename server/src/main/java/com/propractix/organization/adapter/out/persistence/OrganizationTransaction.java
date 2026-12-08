package com.propractix.organization.adapter.out.persistence;

import com.propractix.organization.application.port.out.OnboardingDependencyUnavailable;
import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionException;
import jakarta.persistence.PersistenceException;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.UnexpectedRollbackException;

/** A lost commit/rollback acknowledgement must never trigger automatic replay. */
final class OrganizationTransaction {
    private final PlatformTransactionManager manager;
    OrganizationTransaction(PlatformTransactionManager manager) {
        this.manager = manager;
    }

    /** A lost acknowledgement on a query cannot have committed an onboarding write. */
    <T> T read(Supplier<T> query) {
        try {
            return run(query);
        } catch (OutcomeUncertain lostAcknowledgement) {
            throw new OnboardingDependencyUnavailable();
        }
    }

    <T> T run(Supplier<T> operation) {
        final org.springframework.transaction.TransactionStatus transaction;
        try {
            transaction = manager.getTransaction(TransactionDefinition.withDefaults());
        } catch (TransactionException ex) {
            throw new OnboardingDependencyUnavailable();
        }
        T result;
        try {
            result = operation.get();
        } catch (RuntimeException | Error failure) {
            try {
                manager.rollback(transaction);
            } catch (RuntimeException rollbackFailure) {
                throw new OutcomeUncertain();
            }
            if (failure instanceof DataAccessException || failure instanceof PersistenceException) {
                throw new OnboardingDependencyUnavailable();
            }
            throw failure;
        }
        try {
            manager.commit(transaction);
        } catch (UnexpectedRollbackException confirmed) {
            throw new OnboardingDependencyUnavailable();
        } catch (RuntimeException lostAcknowledgement) {
            throw new OutcomeUncertain();
        }
        return result;
    }

    static final class OutcomeUncertain extends RuntimeException {
        OutcomeUncertain() { super("organization_transaction_outcome_unknown"); }
    }

    static final class Conflict extends RuntimeException {
        Conflict() { super("organization_snapshot_conflict"); }
    }

    static final class FiscalReviewRequired extends RuntimeException {
        FiscalReviewRequired() { super("organization_fiscal_review_required"); }
    }
}
