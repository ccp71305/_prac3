package com.inttra.mercury.visibility.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.visibility.model.ContainerTrackingEvent;

import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

public class ContainerTrackingEventDao extends DynamoDBCrudRepository<ContainerTrackingEvent, DynamoHashKey<String>> {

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

	public List<ContainerTrackingEvent> findByInttraReference(String inttraReference) {
		List<ContainerTrackingEvent> containerTrackingEvents = query(ContainerTrackingEvent.BK_REFERENCE_NUMBER_EQUIPMENT_IDENTIFIER_INDEX, inttraReference, null,"bkInttraReferenceNumber = :hashKeyValue");
		List<DynamoHashKey<String>> hashKeys = containerTrackingEvents.stream().collect(Collectors.toList());
		return findAll(hashKeys);
	}

}
