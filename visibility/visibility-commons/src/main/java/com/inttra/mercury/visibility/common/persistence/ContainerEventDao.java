package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.base.Strings;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;

import javax.inject.Inject;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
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
		if (Strings.isNullOrEmpty(containerEvent.getHashKey())) {
			containerEvent.setHashKey(UUID.randomUUID().toString());
		}
		containerEvent.setExpiresOn(java.util.Date.from(LocalDateTime.now().plusDays(DAYS_BEFORE_EXPIRING).toInstant(ZoneOffset.UTC)));
		containerEvent.setLastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
		return super.save(containerEvent);
	}

	@Override
	public  ContainerEvent update(ContainerEvent containerEvent) {
		containerEvent.setExpiresOn(java.util.Date.from(LocalDateTime.now().plusDays(DAYS_BEFORE_EXPIRING).toInstant(ZoneOffset.UTC)));
		containerEvent.setLastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
		return super.update(containerEvent);
	}
}
