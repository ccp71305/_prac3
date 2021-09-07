package com.inttra.mercury.visibility.inbound.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Index;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.ItemCollection;
import com.amazonaws.services.dynamodbv2.document.QueryOutcome;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.amazonaws.services.dynamodbv2.document.utils.ValueMap;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerTrackingEventDao;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.service.ContainerEventTableQueryResults;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

/**
 * Two different models exist in the same table:
 *  - ContainerEvent : Used by Container Event Processing (i.e. T&T) in AWS
 *  - ContainerTrackingEvent : Used by Container Event Processing (i.e. T&T) in Oracle
 * Both models use the same indices. Search results will contain IDs from both models.
 * The ContainerEvent model will start with prefix "ce:"
 * This class will collect search results per model
 */
@Slf4j
public class ContainerEventTableDao {
    public static final String CONTAINER_EVENT_MODEL = ContainerEvent.class.getName();
    public static final String CONTAINER_TRACKING_EVENT_MODEL = ContainerTrackingEvent.class.getName();
    private final Table table;
    private ContainerTrackingEventDao containerTrackingEventDao;
    private ContainerEventDao containerEventDao;

    @Inject
    public ContainerEventTableDao(DynamoDB dynamoDB,
                                  VisibilityInboundApplicationConfig visibilityInboundApplicationConfig,
                                  ContainerTrackingEventDao containerTrackingEventDao,
                                  ContainerEventDao containerEventDao) {

        DynamoDbConfig dynamoDbConfig = visibilityInboundApplicationConfig.getDynamoDbConfig();
        String tableName = dynamoDbConfig.getEnvironment() + "_" + ContainerEvent.CONTAINER_EVENTS_TABLE_NAME;
        this.table = dynamoDB.getTable(tableName);
        this.containerTrackingEventDao = containerTrackingEventDao;
        this.containerEventDao = containerEventDao;
    }

    /**
     * Search CONTAINER_EVENT Dynamodb table for inttraReference (booking ot SI)
     * @param inttraReference - Booking or SI INTTRA Reference number
     * @return Models found in CONTAINER_EVENT table with matching Booking and/or SI Inttra Reference Number.
     *         Can contain ContainerEvent and/or ContainerTrackingEvent models
     */
    public ContainerEventTableQueryResults findByInttraReference(String inttraReference) {
        ContainerEventTableQueryResults results = this.findByBkInttraReference(inttraReference);
        ContainerEventTableQueryResults siResults = this.findBySiInttraReference(inttraReference);
        results.getContainerEventList().addAll(siResults.getContainerEventList());
        results.getContainerTrackingEventList().addAll(siResults.getContainerTrackingEventList());
        return results;
    }

    /**
     * Search CONTAINER_EVENT Dynamodb table for Booking Inttra Reference Number
     * @param bkInttraReference - Booking INTTRA Reference number
     * @return Models found in CONTAINER_EVENT table with matching Booking Inttra Reference Number.
     *         Can contain ContainerEvent and/or ContainerTrackingEvent models
     */
    public ContainerEventTableQueryResults findByBkInttraReference(String bkInttraReference) {
        return queryIndex(ContainerEvent.BK_REFERENCE_NUMBER_EQUIPMENT_IDENTIFIER_INDEX, bkInttraReference, "bkInttraReferenceNumber");
    }

    /**
     * Search CONTAINER_EVENT Dynamodb table for SI Inttra Reference Number
     * @param siInttraReference - SI INTTRA Reference number
     * @return Models found in CONTAINER_EVENT table with matching SI Inttra Reference Number.
     *         Can contain ContainerEvent and/or ContainerTrackingEvent models
     */
    public ContainerEventTableQueryResults findBySiInttraReference(String siInttraReference) {
        return queryIndex(ContainerEvent.SI_REFERENCE_NUMBER_INDEX, siInttraReference, "siInttraReferenceNumber");
    }

    /**
     * Search CONTAINER_EVENT Dynamodb table for Equipment (container) number
     * @param equipmentId - Container number
     * @return Models found in CONTAINER_EVENT table with matching container number
     *         Can contain ContainerEvent and/or ContainerTrackingEvent models
     */
    public ContainerEventTableQueryResults findByEquipmentId(String equipmentId) {
        return queryIndex(ContainerEvent.EQUIPMENT_IDENTIFIER_INDEX, equipmentId, "equipmentIdentifier");
    }

    /**
     * Search CONTAINER_EVENT Dynamodb table for Carrier Booking Number
     * @param bookingNumber - Carrier booking number
     * @return Models found in CONTAINER_EVENT table with matching carrier booking number
     *         Can contain ContainerEvent and/or ContainerTrackingEvent models
     */
    public ContainerEventTableQueryResults findByBookingNumber(String bookingNumber) {
        return queryIndex(ContainerEvent.BOOKING_NUMBER_INDEX, bookingNumber, "bookingNumber");
    }

    /**
     * Search CONTAINER_EVENT Dynamodb table for Bill of Lading Number
     * @param blNumber - Bill of Lading Number
     * @return Models found in CONTAINER_EVENT table with matching bill of lading number
     *         Can contain ContainerEvent and/or ContainerTrackingEvent models
     */
    public ContainerEventTableQueryResults findByBillOfLadingNumber(String blNumber) {
        return queryIndex(ContainerEvent.BL_NUMBER_INDEX, blNumber, "billOfLading");
    }

    ContainerEventTableQueryResults queryIndex(String indexName, String fieldName, String fieldValue) {
        Index index = table.getIndex(indexName);
        QuerySpec spec = new QuerySpec()
                .withKeyConditionExpression(fieldName + " = :fieldValue")
                .withValueMap(new ValueMap()
                        .withString(":fieldValue", fieldValue))
                .withConsistentRead(false);

        ItemCollection<QueryOutcome> items = index.query(spec);
        Iterator<Item> iter = items.iterator();
        List<DynamoHashKey<String>> cteHashKeys = new ArrayList<>();
        List<DynamoHashKey<String>> ceHashKeys = new ArrayList<>();
        while (iter.hasNext()) {
            Item tableItem = iter.next();
            String id = (String)tableItem.get("id");
            DynamoHashKey<String> hashKey = new DynamoHashKey<>() {
                @Override
                public String getHashKey() {
                    return id;
                }

                @Override
                public void setHashKey(String hashKey) {
                }
            };
            if (id.startsWith(ContainerEvent.PRIMARY_KEY_PREFIX)) {
                ceHashKeys.add(hashKey);
            } else {
                cteHashKeys.add(hashKey);
            }
        }
        ContainerEventTableQueryResults results = new ContainerEventTableQueryResults();
        results.getContainerTrackingEventList().addAll(containerTrackingEventDao.findAll(cteHashKeys));
        results.getContainerEventList().addAll(containerEventDao.findAll(ceHashKeys));
        return results;
    }
}
