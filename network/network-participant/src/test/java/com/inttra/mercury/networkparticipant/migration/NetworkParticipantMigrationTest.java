package com.inttra.mercury.networkparticipant.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
    public class NetworkParticipantMigrationTest extends MigrationsTestBase {

    public NetworkParticipantMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.ALIASES,
                ServiceName.NETWORK_PARTICIPANT
        ));
    }
}
