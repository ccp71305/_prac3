package com.inttra.mercury.cam.clientconfig;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;

import javax.inject.Inject;


public class ClientConfigurationDao extends AbstractDynamoDBRepository<ClientConfiguration, Integer> {
    @Inject
    public ClientConfigurationDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(ClientConfiguration.class));
    }
}
