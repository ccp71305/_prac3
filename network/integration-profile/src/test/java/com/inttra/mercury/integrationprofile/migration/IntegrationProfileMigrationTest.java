package com.inttra.mercury.integrationprofile.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class IntegrationProfileMigrationTest extends MigrationsTestBase {

    public IntegrationProfileMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.INTEGRATION_PROFILE
        ));
    }
}
