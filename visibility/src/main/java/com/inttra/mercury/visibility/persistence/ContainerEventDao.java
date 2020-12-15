package com.inttra.mercury.visibility.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;

import javax.inject.Inject;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

public class ContainerEventDao extends DynamoDBCrudRepository<ContainerEvent, DynamoHashKey<String>> {
	public static final long DAYS_BEFORE_EXPIRING = 3*365;

	@Inject
	public ContainerEventDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
			dynamoDBMapperConfig,
			DynamoRepositoryConfig
				.builder()
				.domainType(ContainerEvent.class)
				.build()
		);
	}

	// find using hashkey
	public List<ContainerEvent> findById(String id) {
		return query(id, "id = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
	}

	@Override
	public  ContainerEvent save(ContainerEvent containerEvent) {
		containerEvent.setHashKey(UUID.randomUUID().toString());
		containerEvent.setExpiresOn(java.util.Date.from(LocalDateTime.now().plusDays(DAYS_BEFORE_EXPIRING).toInstant(ZoneOffset.UTC)));
		return super.save(containerEvent);
	}
}
