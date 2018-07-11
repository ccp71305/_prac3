package com.inttra.mercury.containertracking.persistence;

import java.util.List;
import java.util.stream.Collectors;

import javax.inject.Inject;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.containertracking.model.ContainerTrackingEvent;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;

public class ContainerTrackingEventDao extends DynamoDBCrudRepository<ContainerTrackingEvent, DynamoHashAndSortKey<String, String>> {

	@Inject
	public ContainerTrackingEventDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                    .builder()
                    .domainType(ContainerTrackingEvent.class)
                    .build()
            );
	}
	
	public List<ContainerTrackingEvent> findByCarrierScacAndCarrierReferenceNumber(String carrierScac, String carrierReferenceNumber) {
		return query(ContainerTrackingEvent.calcHashKey(carrierScac, carrierReferenceNumber), "hashKey = :hashKeyValue");
	}

}
