package com.inttra.mercury.auth.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class AuthMigrationTest extends MigrationsTestBase {

    public AuthMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.AUTH, ServiceName.ALIASES, ServiceName.NETWORK_PARTICIPANT
        ));
    }
}