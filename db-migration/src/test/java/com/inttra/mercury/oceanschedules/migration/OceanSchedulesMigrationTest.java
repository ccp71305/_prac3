package com.inttra.mercury.oceanschedules.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;

public class OceanSchedulesMigrationTest extends MigrationsTestBase {

    public OceanSchedulesMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.OS
        ));
    }
}
