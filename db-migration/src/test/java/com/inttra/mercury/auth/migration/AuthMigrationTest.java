package com.inttra.mercury.auth.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;

public class AuthMigrationTest extends MigrationsTestBase {

    public AuthMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.AUTH, ServiceName.NETWORK_PARTICIPANT
        ));
    }
}