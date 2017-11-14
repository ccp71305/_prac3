package com.inttra.mercury.aliases.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class AliasesMigrationTest extends MigrationsTestBase {

    public AliasesMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.NETWORK_PARTICIPANT,
                ServiceName.GEOGRAPHY,
                ServiceName.ALIASES
        ));
    }
}