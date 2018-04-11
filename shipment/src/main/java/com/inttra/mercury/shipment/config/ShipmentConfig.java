package com.inttra.mercury.shipment.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;

public class ShipmentConfig extends ApplicationConfiguration {

    private DynamoDbConfig dynamoDbConfig;

    public DynamoDbConfig getDynamoDbConfig() {
        return dynamoDbConfig;
    }

}
