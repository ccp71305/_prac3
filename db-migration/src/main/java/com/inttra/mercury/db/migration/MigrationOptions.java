package com.inttra.mercury.db.migration;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class MigrationOptions {
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;
    private final boolean useAwsCredentials;
    private final String env;
    private final List<String> projectNames;
}
