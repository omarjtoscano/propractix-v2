package com.propractix.organization.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

class CompanySchemaUpgradeTest {
    @Test void p3_02_upgradePopulatedH02AndValidateAfterDatabaseRestart() {
        try (var postgres = new PostgreSQLContainer("postgres:16-alpine")) {
            postgres.start();
            var source = new DriverManagerDataSource(postgres.getJdbcUrl(),postgres.getUsername(),postgres.getPassword());
            var db = new JdbcTemplate(source);
            var baseline = Flyway.configure().dataSource(source).target("2").load();
            baseline.migrate();
            var history = "SELECT version,checksum FROM flyway_schema_history WHERE version IN ('1','2') ORDER BY version";
            var checksums = db.queryForList(history);
            var publication = UUID.randomUUID();
            db.update("""
                    INSERT INTO academicinstitution_catalog_import (catalog_import_id,schema_version,source_url,retrieved_at,
                    source_attribution,artifact_hash,status,total_row_count,published_row_count,omitted_row_count,created_at,published_at)
                    VALUES (?,'synthetic-v1','https://fixture.invalid',now(),'LOCAL_TEST',repeat('a',64),'PUBLISHED',1,1,0,now(),now())
                    """,publication);
            var institution = UUID.randomUUID();
            db.update("""
                    INSERT INTO academicinstitution_institution (institution_id,source_system,source_record_id,official_name,
                    search_name_normalized,country_code,published_catalog_import_id,created_at,updated_at)
                    VALUES (?,'SYNTHETIC','1','Ficticia','ficticia','ES',?,now(),now())
                    """,institution,publication);
            db.update("""
                    INSERT INTO platform_rate_limit_bucket VALUES ('searchAcademicInstitutions',1,'global','test',
                        repeat('a',43),now(),1,now()+interval '1 minute')
                    """);
            var flyway = Flyway.configure().dataSource(source).load();
            assertThat(flyway.migrate().migrationsExecuted).isEqualTo(2);
            postgres.getDockerClient().restartContainerCmd(postgres.getContainerId()).exec();
            // Docker can allocate a different host port when restarting the same container.
            var bindings = postgres.getDockerClient().inspectContainerCmd(postgres.getContainerId()).exec()
                    .getNetworkSettings().getPorts().getBindings();
            var port = bindings.get(com.github.dockerjava.api.model.ExposedPort.tcp(5432))[0].getHostPortSpec();
            source.setUrl("jdbc:postgresql://" + postgres.getHost() + ":" + port + "/" + postgres.getDatabaseName());
            org.awaitility.Awaitility.await().atMost(Duration.ofSeconds(30)).ignoreExceptions().until(() ->
                    db.queryForObject("SELECT 1",Integer.class) == 1);
            flyway.validate();
            assertThat(flyway.migrate().migrationsExecuted).isZero();
            assertThat(db.queryForList(history)).isEqualTo(checksums);
            assertThat(db.queryForObject("""
                    SELECT official_name FROM academicinstitution_institution i JOIN academicinstitution_catalog_import c
                    ON c.catalog_import_id=i.published_catalog_import_id WHERE i.institution_id=? AND c.status='PUBLISHED'
                    """,String.class,institution)).isEqualTo("Ficticia");
            assertThat(db.queryForObject("SELECT request_count FROM platform_rate_limit_bucket",Integer.class)).isOne();
        }
    }
}
