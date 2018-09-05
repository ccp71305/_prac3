package com.inttra.mercury.testing;

import com.inttra.mercury.base.EmbeddedMySqlLauncher;
import com.inttra.mercury.db.migration.ConnectionSettings;
import com.inttra.mercury.db.migration.DbMigrationRunner;
import com.inttra.mercury.db.migration.MigrationOptions;
import org.junit.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatCode;

public class MigrationsTestBase {
    private static final String TEST = "test";
    private static final String DEFAULT = "default";
    private static final String INT = "int";
    private static final String QA = "qa";
    private static final String STRESS = "stress";
    private static final String PROD = "prod";

    private final Set<String> services;

    public MigrationsTestBase(Set<String> services) {
        this.services = services;
    }

    @Test
    public void shouldRunTestMigrationsSuccessfully() {
        assertMigrationSuccessful(TEST, services);
    }

    @Test
    public void shouldRunDefaultMigrationsSuccessfully() {
        assertMigrationSuccessful(DEFAULT, services);
    }

    @Test
    public void shouldRunIntMigrationsSuccessfully() {
        assertMigrationSuccessful(INT, services);
    }

    @Test
    public void shouldRunQaMigrationsSuccessfully() {
        assertMigrationSuccessful(QA, services);
    }

    @Test
    public void shouldRunStressMigrationsSuccessfully() {
        assertMigrationSuccessful(STRESS, services);
    }

    @Test
    public void shouldRunProdMigrationsSuccessfully() {
        assertMigrationSuccessful(PROD, services);
    }

    private void assertMigrationSuccessful(String env, Set<String> services) {
        try (EmbeddedMySqlLauncher mySqlLauncher = new EmbeddedMySqlLauncher()) {
            mySqlLauncher.start();

            DbMigrationRunner migrationRunner = new DbMigrationRunner();
            ConnectionSettings settings = new ConnectionSettings(mySqlLauncher.getJdbcUrl(), mySqlLauncher.getLogin(), mySqlLauncher.getPassword(), false);
            MigrationOptions migrationOptions = new MigrationOptions(env, null, services);

            assertThatCode(() -> migrationRunner.migrate(settings, migrationOptions))
                    .doesNotThrowAnyException();
        }
    }
}
