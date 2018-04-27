package com.inttra.mercury.referencedata.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;

public class ReferenceDataMigrationTest extends MigrationsTestBase {

    public ReferenceDataMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.REFERENCE_DATA
        ));
    }
}
