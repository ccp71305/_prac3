package com.inttra.mercury.shipment.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.shipment.model.DynamoDBShipment;

/**
 *
 *
 */
public class ShipmentDao extends DynamoDBCrudRepository<DynamoDBShipment, DynamoHashKey<String>> {

    @Inject
    public ShipmentDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(DynamoDBShipment.class)
                        .build()
        );
    }

}
