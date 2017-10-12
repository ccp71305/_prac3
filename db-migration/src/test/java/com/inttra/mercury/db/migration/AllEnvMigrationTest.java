package com.inttra.mercury.db.migration;

import com.inttra.mercury.base.EmbeddedMySqlLauncher;
import com.inttra.mercury.base.IntegrationTest;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatCode;

@Category(IntegrationTest.class)
public class AllEnvMigrationTest {
    private final Set<String> services = new HashSet<>(ServiceName.ALL_SERVICES);

    @Test
    public void shouldRunTestMigrationsSuccessfully() {
        assertMigrationSuccessful("test");
    }

    @Test
    public void shouldRunDefaultMigrationsSuccessfully() {
        assertMigrationSuccessful("default");
    }

    @Test
    public void shouldRunIntMigrationsSuccessfully() {
        assertMigrationSuccessful("int");
    }

    @Test
    public void shouldRunQaMigrationsSuccessfully() {
        assertMigrationSuccessful("qa");
    }

    @Test
    public void shouldRunStressMigrationsSuccessfully() {
        assertMigrationSuccessful("stress");
    }

    @Test
    public void shouldRunProdMigrationsSuccessfully() {
        assertMigrationSuccessful("prod");
    }

    private void assertMigrationSuccessful(String env) {
        try (EmbeddedMySqlLauncher mySqlLauncher = new EmbeddedMySqlLauncher()) {
            mySqlLauncher.start();

            DbMigrationRunner migrationRunner = new DbMigrationRunner();
            ConnectionSettings settings = new ConnectionSettings(mySqlLauncher.getJdbcUrl(), mySqlLauncher.getLogin(), mySqlLauncher.getPassword(), false);
            MigrationOptions migrationOptions = new MigrationOptions(env, services);

            assertThatCode(() -> migrationRunner.migrate(settings, migrationOptions))
                    .doesNotThrowAnyException();
        }
    }
}
