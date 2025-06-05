package com.inttra.mercury.oceanschedules.portpair.generator.config;

import lombok.Data;

@Data
public class DynamoConfig {

    private String dynamoTable;
    private String region;
}
