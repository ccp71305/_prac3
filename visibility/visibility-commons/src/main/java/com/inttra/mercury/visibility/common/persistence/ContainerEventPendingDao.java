package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventPending;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
public class ContainerEventPendingDao extends DynamoDBCrudRepository<ContainerEventPending, DynamoHashAndSortKey<String, String>> {
    public static final long MIN_TIMEOUT_MILLI = 200;
    public static final long DAYS_BEFORE_EXPIRING = 40;

    @Inject
    public ContainerEventPendingDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(ContainerEventPending.class)
                        .build()
        );
    }

    /**
     * Get all pending transactions for a given date
     *
     * @param createDate Date when pending transaction was inserted
     * @param prefix     Beginning of sort key
     * @return List of pending transactions created on a given date
     */
    public List<ContainerEventPending> getPendingTransactionsByDate(LocalDate createDate, String prefix) {
        String date = createDate.toString();
        ProvisionedThroughputExceededException lastException = null;
        for (int i = 0; i < 3; i++) {
            try {
                return query(null, date, prefix, "createDate = :hashKeyValue and begins_with(inboundContainerEventId, :sortKeyValue) ", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
            } catch (ProvisionedThroughputExceededException provisionedThroughputExceededException) {
                lastException = provisionedThroughputExceededException;
                try {
                    long timeout = ThreadLocalRandom.current().nextLong(MIN_TIMEOUT_MILLI * i, MIN_TIMEOUT_MILLI * (i + 1)) + MIN_TIMEOUT_MILLI;
                    Thread.sleep(timeout);
                } catch (InterruptedException interruptedException) {
                    log.warn("Interrupted. Returning empty list");
                    return Collections.emptyList();
                }
            }
        }
        throw lastException;
    }

    public ContainerEventPending save(String inboundContainerEventId) {
        ContainerEventPending containerEventPending = ContainerEventPending.builder()
                .createDate(LocalDate.now(Clock.systemUTC()))
                .inboundContainerEventId(inboundContainerEventId)
                .expiresOn(Date.from(Instant.now(Clock.systemUTC()).plus(DAYS_BEFORE_EXPIRING, ChronoUnit.DAYS)))
                .build();
        return save(containerEventPending);
    }
}

