package com.inttra.mercury.db.migration;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
public class MigrationOptions {
    private final String env;
    private final String local;
    private final Set<String> projectNames;
}
