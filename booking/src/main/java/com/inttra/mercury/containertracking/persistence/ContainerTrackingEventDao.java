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
	
	public List<ContainerTrackingEvent> findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) {
		return query(ContainerTrackingEvent.calcHashKey(carrierId, carrierReferenceNumber), "hashKey = :hashKeyValue");
	}
	
	public List<ContainerTrackingEvent> findByInttraReferenceNumber(String inttraReferenceNumber) {
		return query(ContainerTrackingEvent.INTTRA_REFERENCE_NUMBER_AND_EQUIPMENT_ID_INDEX, 
				inttraReferenceNumber, 
				null, 
				"inttraReferenceNumber = :hashKeyValue")
				.stream()
				.map(x -> query(x.getHashKey(), x.getSortKey(), "hashKey = :hashKeyValue and sortKey = :sortKeyValue"))
				.flatMap(List::stream)
				.collect(Collectors.toList());
	}
	
	public List<ContainerTrackingEvent> findByInttraReferenceNumberAndEquipmentId(String inttraReferenceNumber, String equipmentId) {
		return query(ContainerTrackingEvent.INTTRA_REFERENCE_NUMBER_AND_EQUIPMENT_ID_INDEX, 
				inttraReferenceNumber, 
				equipmentId, 
				"inttraReferenceNumber = :hashKeyValue and equipmentId = :sortKeyValue")
				.stream()
				.map(x -> query(x.getHashKey(), x.getSortKey(), "hashKey = :hashKeyValue and sortKey = :sortKeyValue"))
				.flatMap(List::stream)
				.collect(Collectors.toList());
	}

}
