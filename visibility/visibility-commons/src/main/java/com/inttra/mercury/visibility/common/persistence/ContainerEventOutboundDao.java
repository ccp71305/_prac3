package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class ContainerEventOutboundDao extends DynamoDBCrudRepository<ContainerEventOutbound, DynamoHashAndSortKey<String, String>> {
    public static final long TIME_DELAY_IN_MILLISECONDS = 100;
    public static final long DAYS_BEFORE_EXPIRING = 3*365;
    public static final int RESULT_SIZE_LIMIT = 5000;

    @Inject
    public ContainerEventOutboundDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(ContainerEventOutbound.class)
                        .build()
        );
    }

    /**
     * Get outbound transactions where hash key = integrationProfileId) and
     * sort key between creationTimestamp and current time less 250 ms
     * NOTE: sort_key is a composite of "unix timestamp"_"inbound container event hash key"
     * To ignore _"inbound container event hash key" from the query, append "_g" to the creationTimestamp
     * This will functionally ignore the trailing hash key
     * Functionally equivalient to:
     * sortKey >= creationTimestampAsLong_g and sortKey <= (now-250)asLong_g
     * @param integrationProfileFormatId Integration Profile Format Id
     * @param creationTimestamp Earliest create time stamp
     * @return List of rows to be sent as outbound transactions
     */
    public List<ContainerEventOutbound> getUnprocessedTransactions(Integer integrationProfileFormatId, Date creationTimestamp) {
        String ipfId = String.valueOf(integrationProfileFormatId);
        String sortKeyLowerLimit = creationTimestamp.getTime() + "_g";
        String sortKeyUpperLimit = Instant.now().minusMillis(TIME_DELAY_IN_MILLISECONDS).toEpochMilli() + "_g";

        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(ipfId));
        expressionAttributeValues.put(":srtKeyLower", new AttributeValue().withS(sortKeyLowerLimit));
        expressionAttributeValues.put(":srtKeyUpper", new AttributeValue().withS(sortKeyUpperLimit));

        // Lower Limit is timestamp of last outbound transaction
        // Upper limit is current timestamp less TIME_DELAY_IN_MILLISECONDS
        // The delay will prevent potentially skipping rows
        // Matcher can update two inbound transactions at the same millisecond
        // Outbound processor can read at that same millisecond, there could be a potential that the read does not get all data.
        String queryExpression = "integrationProfileFormatId = :hashKeyValue AND sequenceNumber BETWEEN :srtKeyLower AND :srtKeyUpper";
        log.debug("sequenceNumber between {} and {}", sortKeyLowerLimit, sortKeyUpperLimit);
        List<ContainerEventOutbound> results = null;
        try {
            results = queryWithSizeLimit(null,
                    expressionAttributeValues,
                    queryExpression,
                    null,
                    DYNAMO_READ_BEHAVIOUR.CONSISTENT,
                    RESULT_SIZE_LIMIT);

            // Found condition where transactions are skipped
            // Assume there are three transactions with the same timestamp in the sort_key
            // If the first transactions causes the RESULT_SIZE_LIMIT to be reached the other
            // two transactions are not returned.
            // On the next request for transactions, the process thinks this timestamp was processed,
            // and will skip the remaining two transactions.
            // This can be corrected by removing the last transaction with the same timestamp
            if (results.size() >= RESULT_SIZE_LIMIT) {
                ContainerEventOutbound containerEventOutbound = results.remove(results.size()-1);
                String timestamp = containerEventOutbound.getSortKey().split("_")[0];
                for (int i = results.size()-1; i>=0; i--) {
                    if (results.get(i).getSortKey().startsWith(timestamp)) {
                        results.remove(i);
                    } else {
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to retrieve ContainerEventOutbound rows ", e);
        }
        return Objects.requireNonNullElse(results, Collections.emptyList());
    }

    public ContainerEventOutbound createContainerEventOutbound(String integrationProfileFormatId,
                                                               Subscription subscription,
                                                               String inboundContainerEventId,
                                                               GISOutboundDetails gisOutboundDetails) {
        Instant now = Instant.now();
        return ContainerEventOutbound.builder()
                .integrationProfileFormatId(integrationProfileFormatId)
                .inboundContainerEventId(inboundContainerEventId)
                .subscription(subscription)
                .gisOutboundDetails(gisOutboundDetails)
                .sequenceNumber(Date.from(now).getTime() + "_" + inboundContainerEventId)
                .expiresOn(Date.from(now.plus(DAYS_BEFORE_EXPIRING, ChronoUnit.DAYS)))
                .build();
    }

    public  ContainerEventOutbound save(String integrationProfileFormatId,
                                        Subscription subscription,
                                        String inboundContainerEventId,
                                        GISOutboundDetails gisOutboundDetails) {
        ContainerEventOutbound containerEventOutbound = createContainerEventOutbound(
                integrationProfileFormatId,
                subscription,
                inboundContainerEventId,
                gisOutboundDetails
        );
        return save(containerEventOutbound);
    }
}

