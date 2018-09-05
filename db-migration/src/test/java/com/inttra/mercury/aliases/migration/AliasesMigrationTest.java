package com.inttra.mercury.aliases.migration;

import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.testing.MigrationsTestBase;

import java.util.LinkedHashSet;
import java.util.Set;

public class AliasesMigrationTest extends MigrationsTestBase {

    private static Set<String> SERVICES = new LinkedHashSet<>();

    static {
        SERVICES.add(ServiceName.NETWORK_PARTICIPANT);
        SERVICES.add(ServiceName.GEOGRAPHY);
        SERVICES.add(ServiceName.ALIASES);
    }

    public AliasesMigrationTest() {
        super(SERVICES);
    }
}