package com.inttra.mercury.geography.migration;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class GeographyMigrationTest extends MigrationsTestBase {

    public GeographyMigrationTest() {
        super(ImmutableSet.of(
                ServiceName.GEOGRAPHY
        ));
    }
}
