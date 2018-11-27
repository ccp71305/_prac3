package com.inttra.atlantida.dynamodb;

import lombok.Data;

@Data
public class SimpleDynamoDbConfig implements DynamoDbConfig {

    private String tablesPrefix;
}
