package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;

import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.List;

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

	public List<ContainerTrackingEvent> findByBkInttraReference(String id) {
		List<ContainerTrackingEvent> containerTrackingEvents = query(ContainerTrackingEvent.BK_REFERENCE_NUMBER_EQUIPMENT_IDENTIFIER_INDEX, id, null,"bkInttraReferenceNumber = :hashKeyValue");
		List<DynamoHashKey<String>> hashKeys = new ArrayList<>(containerTrackingEvents);
		return findAll(hashKeys);
	}

	public List<ContainerTrackingEvent> findBySiInttraReference(String id) {
		List<ContainerTrackingEvent> containerTrackingEvents = query(ContainerTrackingEvent.SI_REFERENCE_NUMBER_INDEX, id, null,"siInttraReferenceNumber = :hashKeyValue");
		List<DynamoHashKey<String>> hashKeys = new ArrayList<>(containerTrackingEvents);
		return findAll(hashKeys);
	}

	public List<ContainerTrackingEvent> findByEquipmentId(String id) {
		List<ContainerTrackingEvent> containerTrackingEvents = query(ContainerTrackingEvent.EQUIPMENT_IDENTIFIER_INDEX, id, null,"equipmentIdentifier = :hashKeyValue");
		List<DynamoHashKey<String>> hashKeys = new ArrayList<>(containerTrackingEvents);
		return findAll(hashKeys);
	}

	public List<ContainerTrackingEvent> findByBookingNumber(String id) {
		List<ContainerTrackingEvent> containerTrackingEvents = query(ContainerTrackingEvent.BOOKING_NUMBER_INDEX, id, null,"bookingNumber = :hashKeyValue");
		List<DynamoHashKey<String>> hashKeys = new ArrayList<>(containerTrackingEvents);
		return findAll(hashKeys);
	}

		public List<ContainerTrackingEvent> findByBillOfLading(String id) {
		List<ContainerTrackingEvent> containerTrackingEvents = query(ContainerTrackingEvent.BL_NUMBER_INDEX, id, null,"blNumber = :hashKeyValue");
		List<DynamoHashKey<String>> hashKeys = new ArrayList<>(containerTrackingEvents);
		return findAll(hashKeys);
	}
}
