package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.google.common.base.Strings;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
public class ContainerEventDao extends DynamoDBCrudRepository<ContainerEvent, DynamoHashKey<String>> {
	public static final long DAYS_BEFORE_EXPIRING = 400;
	public static final long MIN_TIMEOUT_MILLI = 200;
	private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SS";
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);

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
		ProvisionedThroughputExceededException lastException = null;
		for (int i = 0; i < 3; i++) {
			try {
				return query(id, "id = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
			} catch (ProvisionedThroughputExceededException provisionedThroughputExceededException) {
				lastException = provisionedThroughputExceededException;
				try {
					long timeout = ThreadLocalRandom.current().nextLong(MIN_TIMEOUT_MILLI * i, MIN_TIMEOUT_MILLI * (i+1)) + MIN_TIMEOUT_MILLI;
					Thread.sleep(timeout);
				} catch (InterruptedException interruptedException) {
					log.warn("Interrupted. Returning empty list");
					return Collections.emptyList();
				}
			}
		}
		throw lastException;
	}

	@Override
	public  ContainerEvent save(ContainerEvent containerEvent) {
		if (Strings.isNullOrEmpty(containerEvent.getHashKey())) {
			containerEvent.setHashKey(deriveHashKey(containerEvent));
		} else if (!containerEvent.getHashKey().startsWith(ContainerEvent.PRIMARY_KEY_PREFIX)) {
			containerEvent.setHashKey(ContainerEvent.PRIMARY_KEY_PREFIX + containerEvent.getHashKey());
		}
		if (containerEvent.getCreatedDate() == null) {
			containerEvent.setCreatedDate(OffsetDateTime.now(Clock.systemUTC()));
			containerEvent.setExpiresOn(generateExpiryDate());
		}
		containerEvent.setLastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
		return super.save(containerEvent);
	}

	@Override
	public  ContainerEvent update(ContainerEvent containerEvent) {
		if (containerEvent.getCreatedDate() == null && containerEvent.getHashKey().startsWith(ContainerEvent.PRIMARY_KEY_PREFIX)) {
			containerEvent.setCreatedDate(containerEvent.getLastModifiedDateUtc());
			containerEvent.setExpiresOn(generateExpiryDate());
		}
		containerEvent.setLastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
		return super.update(containerEvent);
	}

	private java.util.Date generateExpiryDate() {
		return java.util.Date.from(Instant.now().plus(DAYS_BEFORE_EXPIRING, ChronoUnit.DAYS));
	}

	public ContainerEvent getSingleById(String id) {
		if (Strings.isNullOrEmpty(id)) {
			return null;
		}
		List<ContainerEvent> containerEvents = this.findById(id);
		return (containerEvents == null
				|| containerEvents.isEmpty()
				|| containerEvents.get(0) == null
				|| containerEvents.get(0).getContainerEventSubmission() == null)
				? null
				: containerEvents.get(0);
	}

	public MetaData removeUnwantedAttributes(MetaData sourceMetaData, Clock clock) {
		Map<String, String> projections = new HashMap<>();
		projections.put(MetaData.Projection.XLOG_ID, sourceMetaData.getProjections().getOrDefault(MetaData.Projection.XLOG_ID, ""));
		projections.put(MetaData.Projection.INFTPFILEPICKUPTIME,
				sourceMetaData.getProjections().getOrDefault(MetaData.Projection.INFTPFILEPICKUPTIME,
						ZonedDateTime.now(clock).format(FORMATTER)));
		return new MetaData.Builder(
				sourceMetaData.getWorkflowId(),
				sourceMetaData.getParentWorkflowId(),
				sourceMetaData.getRootWorkflowId(),
				null,
				null,
				null,
				null)
				.setExitStatus(null)
				.setProjections(projections)
				.setMessageId(null)
				.build();
	}

	private String deriveHashKey(ContainerEvent containerEvent) {
		String primaryKey = containerEvent.getHashKey();
		if (Strings.isNullOrEmpty(primaryKey)) {
			if (containerEvent.getEnrichedProperties() != null &&
					containerEvent.getEnrichedProperties().getStatusEventCode() != null &&
					ProcessingConstants.GPS_EVENT_CODE.equalsIgnoreCase(containerEvent.getEnrichedProperties().getStatusEventCode().getEventCode())) {
				String bkNumber = containerEvent.getContainerEventSubmission().getReferences()
						.stream()
						.filter(ref -> ReferenceType.CarrierBookingReference == ref.getReferenceType())
						.findFirst()
						.map(Reference::getReferenceValue)
						.orElse("NoBookingNumber");
				String containerNumber = containerEvent.getContainerEventSubmission().getEquipmentDetails().getEquipmentReference();
				String scacCode = (containerEvent.getEnrichedProperties().getCarrierNetworkParticipant() != null)
						? containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode()
						: containerEvent.getContainerEventSubmission().getCarrierScac().toUpperCase();

				primaryKey = ContainerEvent.PRIMARY_KEY_PREFIX + scacCode + "-" + bkNumber + "-" + containerNumber;
			} else {
				primaryKey = ContainerEvent.PRIMARY_KEY_PREFIX + UUID.randomUUID().toString().toLowerCase();
			}
		}
		return primaryKey;
	}
}
