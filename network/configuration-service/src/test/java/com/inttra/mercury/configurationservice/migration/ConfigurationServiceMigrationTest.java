package com.inttra.mercury.configurationservice.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class ConfigurationServiceMigrationTest extends MigrationsTestBase {

    public ConfigurationServiceMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.CONFIG_SERVICE
        ));
    }
}