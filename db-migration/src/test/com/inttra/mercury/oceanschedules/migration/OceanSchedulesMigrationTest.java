package com.inttra.mercury.oceanschedules.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class OceanSchedulesMigrationTest extends MigrationsTestBase {

    public OceanSchedulesMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.OS
        ));
    }
}
