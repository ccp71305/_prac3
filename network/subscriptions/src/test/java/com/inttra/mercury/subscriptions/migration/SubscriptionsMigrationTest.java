package com.inttra.mercury.subscriptions.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class SubscriptionsMigrationTest extends MigrationsTestBase {

    public SubscriptionsMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.SUBSCRIPTIONS
        ));
    }
}
