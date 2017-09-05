package com.inttra.mercury.db.migration;

import lombok.Data;

@Data
public class ConnectionSettings {
    private final String url;
    private final String user;
    private final String password;
    private final boolean useAwsParamStore;
}