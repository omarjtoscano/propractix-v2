package com.propractix.organization.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;
import static com.propractix.organization.adapter.out.persistence.FiscalIndex.Owner.COMPANY;
import static com.propractix.organization.adapter.out.persistence.FiscalIndex.Owner.ONBOARDING;
import static com.propractix.organization.domain.model.SyntheticCompany.*;

import com.propractix.compliance.adapter.out.persistence.LocalPrivacyNotices;
import com.propractix.compliance.adapter.out.persistence.SyntheticNotice;
import com.propractix.compliance.application.port.in.ResolveApplicablePrivacyNotice.*;
import com.propractix.organization.application.port.out.CompanyOnboardingRepository.*;
import com.propractix.organization.application.port.out.CompanyRepository.ScopedCompany;
import com.propractix.organization.application.port.out.OnboardingDependencyUnavailable;
import com.propractix.organization.application.port.out.TaxIdentityProtectionPort.*;
import com.propractix.organization.domain.model.*;
import com.propractix.organization.domain.service.CompanyRegistrationPolicy;
import jakarta.persistence.EntityManagerFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.*;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
class CompanyPersistenceTest {
    @Container static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");
    static final List<String> V1 = List.of("tax-v1");
    static final List<String> BOTH = List.of("tax-v1","tax-v2");
    static final List<String> V2 = List.of("tax-v2");
    static final TaxKeySetSnapshot FIRST = new TaxKeySetSnapshot(1, V1);
    static DataSource source;
    static JdbcTemplate db;
    static EntityManagerFactory emf;
    static JpaTransactionManager manager;
    @TempDir Path secrets;
    final Map<String,SecretKey> enc = new HashMap<>();
    final Map<String,SecretKey> search = new HashMap<>();
    OrganizationTransaction tx;
    OrganizationKeys keys;
    FiscalIndex fiscal;
    OrganizationStore store;
    OrganizationMaintenance maintenance;
    Instant now;
    Notice notice;

    @BeforeAll static void emptyDatabase() {
        source = dataSource(POSTGRES.getJdbcUrl());
        var flyway = Flyway.configure().dataSource(source).load();
        assertThat(flyway.migrate().migrationsExecuted).isEqualTo(4);
        flyway.validate();
        db = new JdbcTemplate(source);
        assertThat(db.queryForObject("SELECT current_setting('server_version_num')::int/10000", Integer.class)).isEqualTo(16);
        assertThat(db.queryForObject("SELECT count(*) FROM compliance_privacy_notice", Integer.class)).isZero();
        var factory = new LocalContainerEntityManagerFactoryBean();
        factory.setDataSource(source);
        factory.setPackagesToScan("com.propractix.organization.adapter.out.persistence");
        factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        factory.setJpaPropertyMap(Map.of("hibernate.hbm2ddl.auto","validate","hibernate.physical_naming_strategy",
                "org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl"));
        factory.afterPropertiesSet();
        emf = factory.getObject();
        manager = new JpaTransactionManager(emf);
    }

    static DataSource dataSource(String url) {
        return new DriverManagerDataSource(url, POSTGRES.getUsername(), POSTGRES.getPassword());
    }

    @AfterAll static void close() { if (emf != null) emf.close(); }

    @BeforeEach void freshRun() throws Exception {
        now = db.queryForObject("SELECT CURRENT_TIMESTAMP", Timestamp.class).toInstant();
        notice = SyntheticNotice.install(db, new TransactionTemplate(manager), now);
        enc.put("enc-v1", key("organization-pii-enc-v1","AES"));
        enc.put("enc-v2", key("organization-pii-enc-v2","AES"));
        search.put("tax-v1", key("organization-tax-search-v1","HmacSHA256"));
        search.put("tax-v2", key("organization-tax-search-v2","HmacSHA256"));
        configure("enc-v1", enc, search);
        db.update("INSERT INTO organization_tax_key_set VALUES (1,1,ARRAY['tax-v1'],CURRENT_TIMESTAMP)");
    }

    private SecretKey key(String file, String algorithm) throws Exception {
        var path = Files.createFile(secrets.resolve(file), PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        Files.write(path, bytes);
        Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("r--------"));
        return new SecretKeySpec(Files.readAllBytes(path), algorithm);
    }

    void configure(String writeVersion, Map<String,SecretKey> encryption, Map<String,SecretKey> hmac) {
        configure(new OrganizationKeys("local-test",writeVersion,encryption,hmac));
    }

    void configure(OrganizationKeys keyring) {
        tx = new OrganizationTransaction(manager);
        keys = keyring;
        fiscal = new FiscalIndex(db,keys,tx);
        store = new OrganizationStore(SharedEntityManagerCreator.createSharedEntityManager(emf), db, keys, fiscal, tx);
        maintenance = new OrganizationMaintenance(db,keys,fiscal,tx);
    }

    @AfterEach void teardown() throws Exception {
        eraseDataset();
    }

    private void eraseDataset() throws Exception {
        try {
            db.execute("""
                    TRUNCATE organization_company_onboarding_tax_fingerprint,organization_company_tax_fingerprint,
                    organization_company_onboarding,organization_company,organization_tax_key_set,
                    compliance_privacy_notice_text,compliance_privacy_notice
                    """);
        } finally {
            try (var files = Files.list(secrets)) {
                for (Path file : files.toList()) Files.delete(file);
            }
        }
        assertThat(secrets).isEmptyDirectory();
        assertThat(count(COMPANY.table) + count(ONBOARDING.table) + count(COMPANY.index()) + count(ONBOARDING.index())).isZero();
    }

    int count(String table) { return db.queryForObject("SELECT count(*) FROM " + table, Integer.class); }

    PendingSubmission prepare() { return prepare(UUID.randomUUID().toString(), registration(), now, Optional.empty()); }

    PendingSubmission prepare(String value, CompanyRegistrationPolicy registration, Instant at, Optional<LocaleCode> preference) {
        var profile = new CompanyProfile(new CompanyName("Ficticia local E3"), Optional.of(new CompanyName("Prueba E3")),
                ES, new TaxIdentifier("SYNTHETIC", value), preference, new CompanyTimeZone("Europe/Madrid"));
        var model = CompanyOnboarding.submit(new OnboardingId(UUID.randomUUID()), profile,
                new EmailAddress("Test.Case+QA@company.test"), admission(), registration, at, VALIDITY);
        model.awaitIdentity(at);
        model.recordRoutingResult(EmailDomainRoutingResult.INDETERMINATE, at);
        return new PendingSubmission(UUID.randomUUID(), model, "Administrador Ficticio E3", fiscal.protect(ES,profile.taxIdentifier()),
                new PrivacyEvidence(notice,at),Continuation.AWAIT_IDENTITY);
    }

    ScopedCompany company(CompanyOnboarding model) {
        return companyFor(new TenantId(UUID.randomUUID()),model);
    }

    ScopedCompany companyFor(TenantId tenant, CompanyOnboarding model) {
        return new ScopedCompany(tenant, Company.selfDeclared(tenant, model.profile(), model.initialLocale()),
                fiscal.protect(model.profile().registeredCountry(),model.profile().taxIdentifier()));
    }

    @Test void p3_04_and_13a_preserveAdmissionAndReprotectForDestination() {
        var input = prepare();
        var id = input.onboarding().id();
        store.insert(input);
        var loaded = store.findForProcess(id).orElseThrow();
        assertThat(loaded.rowVersion()).isZero();
        assertThat(loaded.onboarding().version()).isEqualTo(2);
        assertThat(loaded.administratorName()).isEqualTo(input.administratorName());
        assertThat(loaded.onboarding().profile()).isEqualTo(input.onboarding().profile());
        assertThat(loaded.onboarding().administratorEmail()).isEqualTo(input.onboarding().administratorEmail());
        assertThat(loaded.onboarding().admissionPolicy()).isEqualTo(input.onboarding().admissionPolicy());
        assertThat(loaded.onboarding().submittedAt()).isEqualTo(now);
        assertThat(loaded.onboarding().expiresAt()).isEqualTo(now.plus(VALIDITY));
        var newCatalog = new CompanyRegistrationPolicy(Set.of(ES), Set.of(ENGLISH), Map.of(ES,ENGLISH),ENGLISH);
        var newer = prepare(UUID.randomUUID().toString(),newCatalog,now,Optional.empty());
        store.insert(newer);
        assertThat(store.findForProcess(newer.onboarding().id()).orElseThrow().onboarding().initialLocale()).isEqualTo(ENGLISH);
        maintenance.changeActiveSet(FIRST,BOTH);
        var destination = company(loaded.onboarding());
        assertThat(destination.protectedTaxIdentity().batch().calculatedUnder()).isEqualTo(new TaxKeySetSnapshot(2,BOTH));
        assertThat(loaded.storedTaxIdentity().historicalFingerprints()).extracting(Fingerprint::keyVersion).containsExactly("tax-v1");
        var badTax = new ProtectedTaxIdentity("enc-v1", new TransientTaxCiphertext(loaded.storedTaxIdentity().ciphertext().encoded()),
                destination.protectedTaxIdentity().batch());
        assertThatThrownBy(() -> store.createFrom(id,0,new ScopedCompany(destination.tenantId(), destination.company(),badTax)))
                .isInstanceOf(OnboardingDependencyUnavailable.class);
        maintenance.reencrypt(ONBOARDING,id.value(),0);
        assertThatThrownBy(() -> store.createFrom(id,loaded.rowVersion(),destination)).isInstanceOf(OrganizationTransaction.Conflict.class);
        assertThat(count(COMPANY.table)).isZero();
        var refreshed = store.findForProcess(id).orElseThrow();
        store.createFrom(id,refreshed.rowVersion(),companyFor(destination.tenantId(),refreshed.onboarding()));
        var created = store.find(destination.tenantId()).orElseThrow();
        var origin = store.findForTenant(destination.tenantId(),id).orElseThrow();
        assertThat(created.company().profile()).isEqualTo(input.onboarding().profile());
        assertThat(created.company().initialLocale()).isEqualTo(SPANISH);
        assertThat(origin.storedTaxIdentity()).isEqualTo(refreshed.storedTaxIdentity());
        assertThat(created.storedTaxIdentity().ciphertext().encoded()).isNotEqualTo(origin.storedTaxIdentity().ciphertext().encoded());
        assertThat(created.storedTaxIdentity().historicalFingerprints()).containsExactlyElementsOf(destination.protectedTaxIdentity().batch().fingerprints());
        db.update("UPDATE compliance_privacy_notice SET status='SUSPENDED'");
        assertThat(store.findForTenant(destination.tenantId(),id).orElseThrow().privacyEvidence()).isEqualTo(input.privacyEvidence());
    }

    @Test void p3_04_rejectsImpossibleSnapshotsDuringRepositoryRead() {
        var input = prepare();
        var id = input.onboarding().id();
        store.insert(input);
        assertThat(store.findForProcess(id).orElseThrow().onboarding().status())
                .isEqualTo(CompanyOnboarding.Status.IDENTITY_PENDING);

        db.update("UPDATE organization_company_onboarding SET aggregate_version=0 WHERE onboarding_id=?", id.value());
        assertThatThrownBy(() -> store.findForProcess(id)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid onboarding snapshot");
        db.update("""
                UPDATE organization_company_onboarding SET status='FAILED', aggregate_version=3,
                    last_changed_at=expires_at + interval '1 second' WHERE onboarding_id=?
                """, id.value());
        assertThatThrownBy(() -> store.findForProcess(id)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid onboarding snapshot");
    }

    @Test void p3_04_reloadsExplicitPreferenceAndAbsentTradeName() {
        var profile = new CompanyProfile(new CompanyName("Ficticia local"), Optional.empty(), ES,
                new TaxIdentifier("SYNTHETIC", UUID.randomUUID().toString()), Optional.of(ENGLISH),
                new CompanyTimeZone("Europe/Madrid"));
        var model = CompanyOnboarding.submit(new OnboardingId(UUID.randomUUID()), profile,
                new EmailAddress("Test.Case+QA@company.test"), admission(), registration(), now, VALIDITY);
        model.awaitIdentity(now);
        store.insert(new PendingSubmission(UUID.randomUUID(), model, "Ficticio", fiscal.protect(ES, profile.taxIdentifier()),
                new PrivacyEvidence(notice, now), Continuation.AWAIT_IDENTITY));
        var loaded = store.findForProcess(model.id()).orElseThrow().onboarding();
        assertThat(loaded.profile()).isEqualTo(profile);
        assertThat(loaded.initialLocale()).isEqualTo(ENGLISH);
        var destination = company(loaded);
        store.createFrom(model.id(), 0, destination);
        assertThat(store.find(destination.tenantId()).orElseThrow().company().profile()).isEqualTo(profile);
    }

    @Test void p3_05_and_06_scopeBeforePaginationAndCompareAndSet() throws Exception {
        var a = prepare();
        var b = prepare();
        var id = a.onboarding().id();
        var ca = company(a.onboarding());
        var cb = company(b.onboarding());
        store.insert(a);
        store.insert(b);
        assertThat(store.findForTenant(ca.tenantId(),id)).isEmpty();
        assertThat(store.findForTenant(cb.tenantId(),id)).isEmpty();
        store.createFrom(id,0,ca);
        store.createFrom(b.onboarding().id(),0,cb);
        assertThat(store.findForTenant(cb.tenantId(),id)).isEmpty();
        assertThat(store.listForTenant(ca.tenantId(),0,1)).containsExactly(id);
        assertThat(store.listForTenant(cb.tenantId(),0,1)).containsExactly(b.onboarding().id());
        assertThatThrownBy(() -> store.recordRouting(cb.tenantId(),id,1,EmailDomainRoutingResult.MAIL_CAPABLE))
                .isInstanceOf(OrganizationTransaction.Conflict.class);
        Runnable cas = () -> store.recordRouting(ca.tenantId(),id,1,EmailDomainRoutingResult.MAIL_CAPABLE);
        assertThat(race(cas,cas)).containsExactlyInAnyOrder("ok","conflict");
        assertThat(store.findForTenant(ca.tenantId(),id).orElseThrow().rowVersion()).isEqualTo(2);
    }

    private List<String> race(Runnable... actions) throws Exception {
        var barrier = new CyclicBarrier(actions.length);
        try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> work = new ArrayList<>();
            for (var action : actions) work.add(threads.submit(() -> tx.run(() -> {
                // Both database transactions are open before either operation starts.
                db.queryForObject("SELECT txid_current()",Long.class);
                await(barrier);
                action.run();
                return "ok";
            })));
            List<String> results = new ArrayList<>();
            for (var future : work) {
                try { results.add(future.get(15,TimeUnit.SECONDS)); }
                catch (ExecutionException ex) {
                    if (ex.getCause() instanceof OrganizationTransaction.FiscalReviewRequired) results.add("review");
                    else if (ex.getCause() instanceof OrganizationTransaction.Conflict) results.add("conflict");
                    else throw ex;
                }
            }
            return results;
        }
    }

    static void await(CyclicBarrier barrier) {
        try { barrier.await(10,TimeUnit.SECONDS); }
        catch (Exception ex) { throw new AssertionError(ex); }
    }

    @Test void p3_09_10_11_12_duplicateRacesAndVerifiedRetirement() throws Exception {
        var old = prepare().onboarding();
        var left = company(old);
        var right = company(old);
        assertThat(race(() -> store.insert(left),() -> store.insert(right))).containsExactlyInAnyOrder("ok","review");
        maintenance.changeActiveSet(FIRST,BOTH);
        var batch = company(old).protectedTaxIdentity().batch();
        assertThat(fiscal.exists(ES,"SYNTHETIC",batch)).isTrue();
        var overlap = new TaxKeySetSnapshot(2,BOTH);
        assertThatThrownBy(() -> maintenance.changeActiveSet(overlap,V2)).isInstanceOf(OnboardingDependencyUnavailable.class);
        var next = prepare().onboarding();
        var one = company(next);
        var two = company(next);
        var duplicate = company(old);
        assertThat(race(() -> maintenance.backfill(COMPANY,null,128), () -> store.insert(duplicate),
                () -> store.insert(one), () -> store.insert(two))).containsExactlyInAnyOrder("ok","review","ok","review");
        maintenance.backfill(COMPANY,null,1);
        maintenance.backfill(COMPANY,null,128);
        assertThat(count(COMPANY.index())).isEqualTo(4);
        maintenance.changeActiveSet(overlap,V2);
        assertThat(maintenance.removeRetiredIndex(COMPANY, "tax-v1", 1)).isOne();
        assertThat(maintenance.removeRetiredIndex(COMPANY, "tax-v1", 1)).isOne();
        assertThat(maintenance.removeRetiredIndex(COMPANY, "tax-v1", 1)).isZero();
        assertThat(count(COMPANY.index())).isEqualTo(2);
        assertThat(fiscal.exists(ES,"SYNTHETIC",company(old).protectedTaxIdentity().batch())).isTrue();
        var last = prepare().onboarding();
        var a = company(last);
        var b = company(last);
        assertThat(race(() -> store.insert(a), () -> store.insert(b))).containsExactlyInAnyOrder("ok","review");
        assertThat(count(COMPANY.table)).isEqualTo(3);
        assertThatThrownBy(() -> maintenance.changeActiveSet(new TaxKeySetSnapshot(3,V2),V1))
                .isInstanceOf(OrganizationTransaction.Conflict.class);
    }

    @Test void p3_11a_fencePreservesOriginalCalculationAcrossRotation() throws Exception {
        var existing = prepare();
        store.insert(existing);
        var barrier = new CyclicBarrier(2);
        try (var thread = Executors.newSingleThreadExecutor()) {
            var writer = thread.submit(() -> {
                var old = prepare();
                var ready = company(existing.onboarding());
                var batch = old.protectedTaxIdentity().batch();
                await(barrier);
                await(barrier);
                assertThatThrownBy(() -> fiscal.exists(ES,"SYNTHETIC",batch)).isInstanceOf(OnboardingDependencyUnavailable.class);
                assertThatThrownBy(() -> store.insert(old)).isInstanceOf(OnboardingDependencyUnavailable.class);
                assertThatThrownBy(() -> store.insert(ready)).isInstanceOf(OnboardingDependencyUnavailable.class);
                assertThatThrownBy(() -> store.createFrom(existing.onboarding().id(),0,ready)).isInstanceOf(OnboardingDependencyUnavailable.class);
                assertThat(batch.calculatedUnder()).isEqualTo(FIRST);
                assertThat(count(ONBOARDING.table)).isOne();
                assertThat(count(ONBOARDING.index())).isOne();
                assertThat(count(COMPANY.table) + count(COMPANY.index())).isZero();
                assertThat(store.findForProcess(existing.onboarding().id()).orElseThrow().onboarding().tenantId()).isEmpty();
                store.createFrom(existing.onboarding().id(),0,company(existing.onboarding()));
            });
            await(barrier);
            maintenance.changeActiveSet(FIRST,BOTH);
            await(barrier);
            writer.get(15,TimeUnit.SECONDS);
        }
        assertThat(count(COMPANY.index())).isEqualTo(2);
        var old = prepare();
        maintenance.changeActiveSet(new TaxKeySetSnapshot(2,BOTH),BOTH);
        assertThatThrownBy(() -> store.insert(old)).isInstanceOf(OnboardingDependencyUnavailable.class);
        assertThatThrownBy(() -> new FingerprintBatch(new TaxKeySetSnapshot(3,BOTH),
                List.of(old.protectedTaxIdentity().batch().fingerprints().getFirst()))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void p3_11a_rotationWaitsForWriterThatAlreadyFenced() throws Exception {
        var writerReady = new CyclicBarrier(2);
        var unlock = new CyclicBarrier(2);
        try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
            var writer = threads.submit(() -> tx.run(() -> {
                store.insert(prepare());
                await(writerReady);
                await(unlock);
                return true;
            }));
            await(writerReady);
            var rotation = threads.submit(() -> maintenance.changeActiveSet(FIRST,BOTH));
            try {
                org.awaitility.Awaitility.await().atMost(Duration.ofSeconds(5)).until(() -> db.queryForObject("""
                        SELECT EXISTS(SELECT 1 FROM pg_stat_activity WHERE cardinality(pg_blocking_pids(pid))>0
                            AND query LIKE '%organization_tax_key_set%FOR UPDATE%')
                        """,Boolean.class));
            } finally { await(unlock); }
            writer.get(10,TimeUnit.SECONDS);
            rotation.get(10,TimeUnit.SECONDS);
        }
        assertThat(count(ONBOARDING.index())).isOne();
    }

    @Test void p3_03_multipleWritesRollbackAndDivergentBackfillStopsRetirement() {
        maintenance.changeActiveSet(FIRST,BOTH);
        var pending = prepare();
        String failSecond = """
                CREATE FUNCTION e3_inject_failure() RETURNS trigger LANGUAGE plpgsql AS $$
                BEGIN IF NEW.key_version='tax-v2' THEN RAISE EXCEPTION 'injected'; END IF; RETURN NEW; END $$;
                """;
        db.execute(failSecond);
        try {
            for (var owner : List.of(ONBOARDING,COMPANY)) {
                db.execute("CREATE TRIGGER inject BEFORE INSERT ON " + owner.index() + " FOR EACH ROW EXECUTE FUNCTION e3_inject_failure()");
                try {
                    assertThatThrownBy(() -> {
                        if (owner == ONBOARDING) store.insert(pending);
                        else store.insert(company(pending.onboarding()));
                    }).isInstanceOf(OnboardingDependencyUnavailable.class);
                    assertThat(count(owner.table) + count(owner.index())).isZero();
                } finally { db.execute("DROP TRIGGER inject ON " + owner.index()); }
            }
        } finally { db.execute("DROP FUNCTION e3_inject_failure()"); }
        store.insert(company(pending.onboarding()));
        db.update("UPDATE organization_company_tax_fingerprint SET fingerprint=decode(repeat('00',32),'hex') WHERE key_version='tax-v2'");
        assertThatThrownBy(() -> maintenance.backfill(COMPANY,null,1)).isInstanceOf(OnboardingDependencyUnavailable.class);
        assertThatThrownBy(() -> maintenance.changeActiveSet(new TaxKeySetSnapshot(2,BOTH),V2)).isInstanceOf(OnboardingDependencyUnavailable.class);
    }

    @Test void p3_11_conflictingBackfillDoesNotTransferFiscalOwnership() {
        var old = company(prepare().onboarding());
        store.insert(old);
        maintenance.changeActiveSet(FIRST, BOTH);
        var other = company(prepare().onboarding());
        store.insert(other);
        // Model a corrupt v2 index that already attributes the old fiscal identity to another tenant.
        var expected = fiscal.protect(ES, old.company().profile().taxIdentifier()).batch().fingerprints().getLast();
        db.update("UPDATE organization_company_tax_fingerprint SET fingerprint=? WHERE company_id=? AND key_version=?",
                HexFormat.of().parseHex(expected.value()), other.tenantId().value(), expected.keyVersion());
        assertThatThrownBy(() -> maintenance.backfill(COMPANY, null, 128)).isInstanceOf(OnboardingDependencyUnavailable.class);
        assertThatThrownBy(() -> maintenance.changeActiveSet(new TaxKeySetSnapshot(2, BOTH), V2))
                .isInstanceOf(OnboardingDependencyUnavailable.class);
        assertThat(store.find(old.tenantId()).orElseThrow().storedTaxIdentity().historicalFingerprints())
                .extracting(Fingerprint::keyVersion).containsExactly("tax-v1");
        assertThat(count(COMPANY.table)).isEqualTo(2);
    }

    @Test void p3_07_08_authenticatedFieldsAndIndependentRotation() {
        var input = prepare();
        store.insert(input);
        UUID id = input.onboarding().id().value();
        var profile = input.onboarding().profile();
        byte[] aad = keys.rowContext(ONBOARDING.table,id,"tax_identifier_encrypted","ES","SYNTHETIC");
        byte[] blob = db.queryForObject("SELECT tax_identifier_encrypted FROM organization_company_onboarding WHERE onboarding_id=?",byte[].class,id);
        String value = profile.taxIdentifier().normalizedValue();
        var raw = db.queryForMap("SELECT * FROM organization_company_onboarding WHERE onboarding_id=?",id);
        for (String marker : List.of(value, input.administratorName(), input.onboarding().administratorEmail().value(),
                profile.legalName().value(), profile.tradeName().orElseThrow().value())) {
            for (var field : raw.values()) {
                if (field instanceof String text) assertThat(text.contains(marker)).isFalse();
                if (field instanceof byte[] bytes) {
                    assertThat(new String(bytes, java.nio.charset.StandardCharsets.ISO_8859_1).contains(marker)).isFalse();
                }
            }
        }
        assertThat(keys.open(blob,aad,"enc-v1")).isEqualTo(value);
        assertThat(keys.seal(value,aad)).isNotEqualTo(blob);
        for (byte[] wrong : List.of(keys.rowContext(COMPANY.table,id,"tax_identifier_encrypted","ES","SYNTHETIC"),
                keys.rowContext(ONBOARDING.table,UUID.randomUUID(),"tax_identifier_encrypted","ES","SYNTHETIC"),
                keys.rowContext(ONBOARDING.table,id,"legal_name_encrypted","ES","SYNTHETIC"),
                new OrganizationKeys("another-test","enc-v1",enc,search).rowContext(ONBOARDING.table,id,"tax_identifier_encrypted","ES","SYNTHETIC"))) {
            assertThatThrownBy(() -> keys.open(blob,wrong,null)).isInstanceOf(OnboardingDependencyUnavailable.class);
        }
        for (int offset : List.of(0,2,4,10,blob.length-1)) {
            byte[] corrupt = blob.clone();
            corrupt[offset] ^= 1;
            assertThatThrownBy(() -> keys.open(corrupt,aad,null)).isInstanceOf(OnboardingDependencyUnavailable.class);
        }
        var wrongVersion = new ProtectedTaxIdentity("enc-v2",input.protectedTaxIdentity().ciphertext(),input.protectedTaxIdentity().batch());
        assertThatThrownBy(() -> keys.verify(wrongVersion,ES,profile.taxIdentifier())).isInstanceOf(OnboardingDependencyUnavailable.class);
        var stored = store.findForProcess(input.onboarding().id()).orElseThrow();
        var company = company(input.onboarding());
        store.insert(company);
        configure("enc-v2", Map.of("enc-v2",enc.get("enc-v2")),search);
        assertThatThrownBy(() -> store.findForProcess(input.onboarding().id())).isInstanceOf(OnboardingDependencyUnavailable.class);
        configure("enc-v2",enc,search);
        maintenance.reencrypt(ONBOARDING,id,0);
        maintenance.reencrypt(COMPANY, company.tenantId().value(), 0);
        assertThatThrownBy(() -> maintenance.reencrypt(ONBOARDING,id,0)).isInstanceOf(OrganizationTransaction.Conflict.class);
        configure(maintenance.retireEncryptionKey("enc-v1"));
        var loaded = store.findForProcess(input.onboarding().id()).orElseThrow();
        assertThat(loaded.onboarding().profile()).isEqualTo(profile);
        assertThat(loaded.storedTaxIdentity().historicalFingerprints()).isEqualTo(stored.storedTaxIdentity().historicalFingerprints());
        assertThat(loaded.onboarding().version()).isEqualTo(2);
        assertThat(loaded.rowVersion()).isOne();
        var reencrypted = store.find(company.tenantId()).orElseThrow();
        assertThat(reencrypted.company().profile()).isEqualTo(profile);
        assertThat(reencrypted.storedTaxIdentity().historicalFingerprints())
                .isEqualTo(company.protectedTaxIdentity().batch().fingerprints());
        configure("enc-v2",enc,Map.of());
        assertThatThrownBy(() -> store.insert(input)).isInstanceOf(OnboardingDependencyUnavailable.class);
        assertThatThrownBy(() -> new OrganizationKeys("local-test","missing",enc,search)).isInstanceOf(OnboardingDependencyUnavailable.class);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(FiscalIndex.Owner.class)
    void p3_08_retirementChecksEveryEnvelopeAfterAnInterruptedRotation(FiscalIndex.Owner oldOwner) {
        var submission = prepare();
        var company = company(submission.onboarding());
        store.insert(submission);
        store.insert(company);
        UUID id = oldOwner == COMPANY ? company.tenantId().value() : submission.onboarding().id().value();
        String field = oldOwner == COMPANY ? "trade_name_encrypted" : "administrator_email_encrypted";
        String predicate = " WHERE " + oldOwner.id + "=?";
        byte[] oldEnvelope = db.queryForObject("SELECT " + field + " FROM " + oldOwner.table + predicate, byte[].class, id);
        configure("enc-v2", enc, search);
        maintenance.reencrypt(COMPANY, company.tenantId().value(), 0);
        // Resume with a fresh process keyring after a committed batch and an interruption.
        configure("enc-v2", enc, search);
        assertThatThrownBy(() -> maintenance.retireEncryptionKey("enc-v1")).isInstanceOf(OnboardingDependencyUnavailable.class);
        maintenance.reencrypt(ONBOARDING, submission.onboarding().id().value(), 0);
        // Model the last dependent field, even when the tax identifier already uses v2.
        db.update("UPDATE " + oldOwner.table + " SET " + field + "=?, row_version=row_version+1" + predicate, oldEnvelope, id);
        assertThatThrownBy(() -> maintenance.retireEncryptionKey("enc-v1")).isInstanceOf(OnboardingDependencyUnavailable.class);
        assertThat(store.findForProcess(submission.onboarding().id())).isPresent();
        assertThat(store.find(company.tenantId())).isPresent();
        maintenance.reencrypt(oldOwner, id, 2);
        configure(maintenance.retireEncryptionKey("enc-v1"));
        assertThat(store.findForProcess(submission.onboarding().id()).orElseThrow().administratorName())
                .isEqualTo(submission.administratorName());
        assertThat(store.find(company.tenantId()).orElseThrow().company().profile()).isEqualTo(company.company().profile());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings={"missing","partial","expired","future","suspended","superseded","purpose",
            "jurisdiction","scope","ambiguous","body","locale","metadata","client"})
    void p3_13_invalidNoticeStopsSubmitBeforePersonalWrites(String scenario) {
        var resolver = new LocalPrivacyNotices(db);
        switch (scenario) {
            case "missing" -> {
                db.update("DELETE FROM compliance_privacy_notice_text");
                db.update("DELETE FROM compliance_privacy_notice");
            }
            case "partial" -> db.update("DELETE FROM compliance_privacy_notice_text WHERE locale='en'");
            case "expired" -> db.update("UPDATE compliance_privacy_notice SET valid_until=?",Timestamp.from(now));
            case "future" -> db.update("UPDATE compliance_privacy_notice SET valid_from=?",Timestamp.from(now.plusSeconds(1)));
            case "suspended", "superseded" -> db.update("UPDATE compliance_privacy_notice SET status=?",scenario.toUpperCase(Locale.ROOT));
            case "purpose" -> db.update("UPDATE compliance_privacy_notice SET purpose='STUDENT_ONBOARDING'");
            case "jurisdiction" -> db.update("UPDATE compliance_privacy_notice SET jurisdiction='OTHER'");
            case "scope" -> db.update("UPDATE compliance_privacy_notice SET scope='OPERATIONAL',status='APPROVED'");
            case "ambiguous" -> db.update("""
                    INSERT INTO compliance_privacy_notice SELECT notice_id,'another',purpose,jurisdiction,scope,status,
                    content_sha256,content_format,valid_from,valid_until,0 FROM compliance_privacy_notice
                    """);
            case "body" -> db.update("UPDATE compliance_privacy_notice_text SET body_utf8=set_byte(body_utf8,0,65) WHERE locale='en'");
            case "locale" -> db.update("UPDATE compliance_privacy_notice_text SET locale='fr' WHERE locale='en'");
            case "metadata" -> db.update("UPDATE compliance_privacy_notice SET jurisdiction='SHIFTED'");
            case "client" -> { /* The catalog is sound but the submitted reference is foreign. */ }
            default -> throw new AssertionError(scenario);
        }
        var jurisdiction = scenario.equals("metadata") ? new Jurisdiction("SHIFTED") : SyntheticNotice.JURISDICTION;
        var policy = new com.propractix.organization.application.port.out.CompanyOnboardingPolicyPort.Snapshot(
                admission(), registration(), jurisdiction, VALIDITY, Duration.ofMinutes(1));
        var submit = new com.propractix.organization.application.service.SubmitCompanyOnboardingService(resolver,
                (c,t) -> Optional.of(policy), fiscal, fiscal, domain -> { throw new AssertionError(); },store,
                event -> { throw new AssertionError(); },event -> { throw new AssertionError(); },
                writes -> { throw new AssertionError(); },() -> now,
                org.mockito.Mockito.mock(com.propractix.organization.application.port.out.OnboardingIds.class),Scope.LOCAL_TEST);
        var ref = scenario.equals("client") ? new Reference("foreign","1") : notice.reference();
        var result = submit.submit(new com.propractix.organization.application.command.SubmitCompanyOnboardingCommand(
                prepare().onboarding().profile(),"Ficticio",new EmailAddress("Test@company.test"),ref,UUID.randomUUID()));
        assertThat(result).isInstanceOf(com.propractix.organization.application.port.in.SubmitCompanyOnboarding.Rejected.class);
        assertThat(count(ONBOARDING.table) + count(ONBOARDING.index()) + count(COMPANY.table)).isZero();
    }

    /** Move the synthetic snapshot on the server timeline, preserving its original seven-day interval. */
    void deadline(OnboardingId id, Instant expires) {
        var submitted = expires.minus(VALIDITY);
        db.update("""
                UPDATE organization_company_onboarding SET submitted_at=?,expires_at=?,last_changed_at=?,
                privacy_valid_from=?,privacy_recorded_at=?,privacy_valid_until=? WHERE onboarding_id=?
                """,Timestamp.from(submitted),Timestamp.from(expires),Timestamp.from(submitted),
                Timestamp.from(submitted.minusSeconds(1)),Timestamp.from(submitted),Timestamp.from(expires),id.value());
    }

    @Test void p3_14_expiryAtExactServerBoundaryAndTerminalPurge() {
        var a = prepare();
        var b = prepare();
        var id = a.onboarding().id();
        store.insert(a);
        store.insert(b);
        var destination = company(a.onboarding());
        tx.run(() -> {
            Instant edge = db.queryForObject("SELECT CURRENT_TIMESTAMP",Timestamp.class).toInstant();
            deadline(id,edge.plusNanos(1000));
            assertThat(maintenance.expire(10)).isZero();
            deadline(id,edge);
            assertThat(maintenance.expire(10)).isOne();
            assertThat(maintenance.expire(10)).isZero();
            return null;
        });
        assertThatThrownBy(() -> store.createFrom(id,0,destination)).isInstanceOf(OrganizationTransaction.Conflict.class);
        assertThat(count(COMPANY.table)).isZero();
        assertThat(store.findForProcess(id).orElseThrow().onboarding().status()).isEqualTo(CompanyOnboarding.Status.EXPIRED);
    }

    @Test void p3_14_expiryWhileTransactionIsOpenPreventsAssociation() {
        var submission = prepare();
        var id = submission.onboarding().id();
        store.insert(submission);
        var destination = company(submission.onboarding());
        assertThatThrownBy(() -> tx.run(() -> {
            // The transaction started before the deadline, but PostgreSQL wall time has reached it.
            Instant expires = db.queryForObject("SELECT clock_timestamp()", Timestamp.class).toInstant();
            deadline(id, expires);
            store.createFrom(id, 0, destination);
            return null;
        })).isInstanceOf(OrganizationTransaction.Conflict.class);
        assertThat(store.findForProcess(id).orElseThrow().onboarding().tenantId()).isEmpty();
        assertThat(count(COMPANY.table) + count(COMPANY.index())).isZero();
    }

    @Test void p3_14_purgeExpiredFailedAndReadySnapshots() {
        var expired = prepare();
        var failed = prepare();
        var ready = prepare();
        var other = prepare();
        for (var input : List.of(expired,failed,ready,other)) store.insert(input);
        deadline(expired.onboarding().id(),now.minusSeconds(1));
        assertThat(maintenance.expire(10)).isOne();
        assertThat(maintenance.expire(10)).isZero();
        db.update("UPDATE organization_company_onboarding SET status='FAILED' WHERE onboarding_id=?",failed.onboarding().id().value());
        var destination = company(ready.onboarding());
        store.createFrom(ready.onboarding().id(),0,destination);
        db.update("UPDATE organization_company_onboarding SET status='READY',aggregate_version=aggregate_version+1 WHERE onboarding_id=?",ready.onboarding().id().value());
        assertThat(store.findForTenant(destination.tenantId(),ready.onboarding().id()).orElseThrow().onboarding().status())
                .isEqualTo(CompanyOnboarding.Status.READY);
        // READY is eligible immediately, including before its 24-hour deletion deadline.
        assertThat(maintenance.purge(10)).isEqualTo(3);
        assertThat(maintenance.purge(10)).isZero();
        assertThat(count(ONBOARDING.index())).isOne();
        for (var input : List.of(expired,failed,ready)) assertThat(store.findForProcess(input.onboarding().id())).isEmpty();
        assertThat(store.findForProcess(other.onboarding().id())).isPresent();
        assertThat(store.find(destination.tenantId())).isPresent();
        assertThat(db.queryForObject("""
                SELECT count(*) FROM organization_company_onboarding WHERE pii_purged_at IS NOT NULL AND
                num_nonnulls(legal_name_encrypted,trade_name_encrypted,tax_identifier_encrypted,
                    administrator_name_encrypted,administrator_email_encrypted)=0
                """,Integer.class)).isEqualTo(3);
    }

    @Test void p3_06_purgeRacingWithReencryptionCannotRestoreFields() throws Exception {
        var input = prepare();
        store.insert(input);
        var id = input.onboarding().id();
        db.update("UPDATE organization_company_onboarding SET status='FAILED' WHERE onboarding_id=?",id.value());
        var purged = new java.util.concurrent.atomic.AtomicInteger();
        var result = race(() -> purged.set(maintenance.purge(1)), () -> maintenance.reencrypt(ONBOARDING,id.value(),0));
        assertThat(result).contains("ok");
        if (purged.get() == 0) {
            // SKIP LOCKED left the row for the next batch; re-encryption won this race.
            assertThat(store.findForProcess(id).orElseThrow().rowVersion()).isOne();
            assertThat(maintenance.purge(1)).isOne();
        }
        assertThatThrownBy(() -> maintenance.reencrypt(ONBOARDING,id.value(),0))
                .isInstanceOf(OrganizationTransaction.Conflict.class);
        assertThat(store.findForProcess(id)).isEmpty();
        assertThat(count(ONBOARDING.index())).isZero();
    }

    @Test void p3_15_restorePurgesBeforeAccessAndPreservesOriginalDeadline() throws Exception {
        var input = prepare();
        store.insert(input);
        var id = input.onboarding().id();
        Instant originalDeadline = now.minusSeconds(1);
        deadline(id, originalDeadline);
        store.insert(prepare());
        try {
            restoreCopy();
            var restoreSource = dataSource(POSTGRES.getJdbcUrl().replace("/" + POSTGRES.getDatabaseName(),"/e3_restore"));
            var restored = new JdbcTemplate(restoreSource);
            var boundary = new OrganizationTransaction(new org.springframework.jdbc.datasource.DataSourceTransactionManager(restoreSource));
            var cleanup = new OrganizationMaintenance(restored,keys,new FiscalIndex(restored,keys,boundary),boundary);
            assertThat(restored.queryForObject("SELECT expires_at FROM organization_company_onboarding WHERE onboarding_id=?",
                    Timestamp.class, id.value()).toInstant())
                    .isEqualTo(originalDeadline);
            assertThat(cleanup.expire(10)).isOne();
            assertThat(cleanup.purge(10)).isOne();
            assertThat(restored.queryForObject("SELECT count(*) FROM organization_company_onboarding_tax_fingerprint WHERE onboarding_id=?",
                    Integer.class, id.value())).isZero();
            assertThat(restored.queryForObject("SELECT count(*) FROM organization_company_onboarding WHERE pii_purged_at IS NULL",
                    Integer.class)).isOne();
        } finally {
            destroyCopy();
        }
        assertThat(restoreExists()).isFalse();
        pg("test", "!", "-e", ARCHIVE);
    }

    private static final String ARCHIVE = "/tmp/e3-restore.dump";

    private void restoreCopy() throws Exception {
        pg("pg_dump", "-U", POSTGRES.getUsername(), "-Fc", "-f", ARCHIVE, POSTGRES.getDatabaseName());
        pg("createdb", "-U", POSTGRES.getUsername(), "e3_restore");
        pg("pg_restore", "-U", POSTGRES.getUsername(), "-d", "e3_restore", ARCHIVE);
    }

    private void destroyCopy() throws Exception {
        try {
            pg("dropdb", "-U", POSTGRES.getUsername(), "--if-exists", "e3_restore");
        } finally {
            pg("rm", "-f", ARCHIVE);
        }
    }

    private boolean restoreExists() {
        return db.queryForObject("SELECT EXISTS(SELECT FROM pg_database WHERE datname='e3_restore')", Boolean.class);
    }

    /** Test-run lifecycle. Restore always inherits the original run's start time. */
    private final class LocalDataset implements AutoCloseable {
        private final Instant deadline;

        LocalDataset(Instant startedAt) {
            deadline = startedAt.plus(Duration.ofDays(7));
        }

        void enforceRetention(Instant at) throws Exception {
            if (!at.isBefore(deadline)) close();
        }

        @Override public void close() throws Exception {
            try {
                destroyCopy();
            } finally {
                eraseDataset();
            }
        }
    }

    @Test void p3_15_datasetDeadlineRemovesLiveSubmissionAndCopiesBeforeTeardown() throws Exception {
        Instant startedAt = now;
        Instant hardDeadline = startedAt.plus(Duration.ofDays(7));
        try (var dataset = new LocalDataset(startedAt)) {
            var younger = prepare(UUID.randomUUID().toString(), registration(), startedAt.plusSeconds(60), Optional.empty());
            store.insert(younger);
            assertThat(younger.onboarding().expiresAt()).isAfter(hardDeadline);
            restoreCopy();
            dataset.enforceRetention(hardDeadline.minusNanos(1000));
            assertThat(store.findForProcess(younger.onboarding().id())).isPresent();
            assertThat(restoreExists()).isTrue();
            pg("test", "-s", ARCHIVE);
            assertThat(secrets).isNotEmptyDirectory();

            dataset.enforceRetention(hardDeadline);
            assertThat(store.findForProcess(younger.onboarding().id())).isEmpty();
            assertThat(count(ONBOARDING.index())).isZero();
            assertThat(count("compliance_privacy_notice") + count("compliance_privacy_notice_text")
                    + count("organization_tax_key_set")).isZero();
            assertThat(restoreExists()).isFalse();
            pg("test", "!", "-e", ARCHIVE);
            assertThat(secrets).isEmptyDirectory();
        }
    }

    static void pg(String... command) throws Exception {
        assertThat(POSTGRES.execInContainer(command).getExitCode()).as(command[0]).isZero();
    }

    private DataSource losingCommitAcknowledgement(int atCommit, java.util.concurrent.atomic.AtomicInteger commits) {
        return new org.springframework.jdbc.datasource.DelegatingDataSource(source) {
            @Override public java.sql.Connection getConnection() throws java.sql.SQLException {
                var connection = super.getConnection();
                return (java.sql.Connection) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),
                        new Class<?>[]{java.sql.Connection.class}, (proxy,method,args) -> {
                            if (method.getName().equals("commit") && commits.incrementAndGet() == atCommit) {
                                connection.commit();
                                connection.close();
                                throw new java.sql.SQLTransientConnectionException("commit acknowledgement lost");
                            }
                            try { return method.invoke(connection,args); }
                            catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause(); }
                        });
            }
        };
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(ints = {1, 2})
    void p3_16_lostAcknowledgementDuringPreparationReturnsUnavailable(int atCommit) {
        var commits = new java.util.concurrent.atomic.AtomicInteger();
        var lost = losingCommitAcknowledgement(atCommit, commits);
        var boundary = new OrganizationTransaction(new org.springframework.jdbc.datasource.DataSourceTransactionManager(lost));
        var index = new FiscalIndex(new JdbcTemplate(lost), keys, boundary);
        var policy = new com.propractix.organization.application.port.out.CompanyOnboardingPolicyPort.Snapshot(
                admission(), registration(), SyntheticNotice.JURISDICTION, VALIDITY, Duration.ofMinutes(1));
        var submit = new com.propractix.organization.application.service.SubmitCompanyOnboardingService(
                new LocalPrivacyNotices(db), (country, time) -> Optional.of(policy), index, index,
                domain -> { throw new AssertionError("Unexpected routing"); }, store,
                event -> { throw new AssertionError(); }, entry -> { throw new AssertionError(); },
                writes -> { throw new AssertionError("Unexpected write boundary"); }, () -> now,
                org.mockito.Mockito.mock(com.propractix.organization.application.port.out.OnboardingIds.class), Scope.LOCAL_TEST);
        var result = submit.submit(new com.propractix.organization.application.command.SubmitCompanyOnboardingCommand(
                profile(), "Ficticio", new EmailAddress("Test@company.test"), notice.reference(), UUID.randomUUID()));
        assertThat(result).isInstanceOf(com.propractix.organization.application.port.in.SubmitCompanyOnboarding.TemporarilyUnavailable.class);
        assertThat(commits.get()).isEqualTo(atCommit);
        assertThat(count(ONBOARDING.table) + count(ONBOARDING.index()) + count(COMPANY.table) + count(COMPANY.index())).isZero();
    }

    @Test void p3_16_lostCommitAcknowledgementDoesNotReplay() {
        var attempts = new java.util.concurrent.atomic.AtomicInteger();
        var commits = new java.util.concurrent.atomic.AtomicInteger();
        var lost = losingCommitAcknowledgement(1, commits);
        var jdbc = new JdbcTemplate(lost);
        var boundary = new OrganizationTransaction(new org.springframework.jdbc.datasource.DataSourceTransactionManager(lost));
        assertThatThrownBy(() -> boundary.run(() -> {
            attempts.incrementAndGet();
            return jdbc.update("UPDATE organization_tax_key_set SET epoch=epoch+1");
        })).isInstanceOf(OrganizationTransaction.OutcomeUncertain.class);
        assertThat(attempts.get()).isOne();
        assertThat(commits.get()).isOne();
        assertThat(db.queryForObject("SELECT epoch FROM organization_tax_key_set",Long.class)).isEqualTo(2);
    }
}
