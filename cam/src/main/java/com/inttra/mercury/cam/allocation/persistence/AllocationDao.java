package com.inttra.mercury.cam.allocation.persistence;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClient;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.PrimaryKey;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.UpdateItemSpec;
import com.amazonaws.services.dynamodbv2.document.utils.ValueMap;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.forecast.exception.AllocationIndexValueMissingException;
import com.inttra.mercury.cam.forecast.model.Forecast;

import javax.inject.Inject;
import javax.ws.rs.NotSupportedException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AllocationDao extends AbstractDynamoDBRepository<Allocation, String> {

    final private DynamoDB dynamoDB;
    final private DynamoDBMapper dynamoDBMapper;
    final private String tableName;

    @Inject
    public AllocationDao(final DynamoDBMapper dynamoDBMapper,
                         final DynamoDB dynamoDB,
                         final DynamoDbConfig dynamoDbConfig) {
        super(dynamoDBMapper.<Allocation, String, String>newTableMapper(Allocation.class));
        this.dynamoDB = dynamoDB;
        this.dynamoDBMapper = dynamoDBMapper;
        this.tableName = dynamoDbConfig.getTableName(Allocation.class);
    }

    @Override
    @Deprecated
    public Optional<Allocation> findOne(final String hashKey) {
        throw new NotSupportedException();
    }

    public Optional<Allocation> findOne(final String forecastId, final String distinguishedName) {
        Allocation allocation = dynamoDBMapper.load(Allocation.class, forecastId, distinguishedName);
        return Optional.ofNullable(allocation);
    }

    @Override
    public List<Allocation> query(final DynamoDBQueryExpression<Allocation> queryExpression) {
        // override query() to make GSI to return ALL attribute
        final PaginatedQueryList<Allocation> queryResult = tableMapper.query(queryExpression);
        queryResult.loadAllResults();
        return new ArrayList<>(queryResult);
    }

    @Override
    public Allocation save(final Allocation allocation) {
        // to make sure index fields are populated
        if (allocation.getGlobalParticipantId() == 0 || allocation.getYearAndWeek() == 0) {
            throw new AllocationIndexValueMissingException();
        }
        return super.save(allocation);
    }

    public void delete(final Allocation allocation) {
        this.tableMapper.delete(allocation);
    }

    /**
     * Use lower level API to update the quantity field without worry about race condition
     */
    public void updateQuantity(final String forecastId,
                               final String distinguishedName,
                               final int quantity,
                               final Audit audit) {
        final Table table = dynamoDB.getTable(tableName);
        final UpdateItemSpec updateItemSpec = new UpdateItemSpec()
                .withPrimaryKey(new PrimaryKey("uniqueId", forecastId, "distinguishedName", distinguishedName))
                .withUpdateExpression("set quantity = :quantity, audit = :audit")
                .withConditionExpression("attribute_exists(uniqueId)")
                .withValueMap(new ValueMap()
                        .withInt(":quantity", quantity)
                        .with(":audit", audit.toMap()));
        table.updateItem(updateItemSpec);
    }

    /**
     * Use lower level API to update the Booking fields without worry about race condition
     */
    public void updateBookingFields(final String forecastId,
                                    final String distinguishedName,
                                    final double bookedTeu,
                                    final String fFReferenceNumber,
                                    final String inttraReferenceNumber,
                                    final Audit audit) {
        final Table table = dynamoDB.getTable(tableName);
        final UpdateItemSpec updateItemSpec = new UpdateItemSpec()
                .withPrimaryKey(new PrimaryKey("uniqueId", forecastId, "distinguishedName", distinguishedName))
                .withUpdateExpression("set bookedTeu = :bookedTeu, fFReferenceNumber = :fFReferenceNumber, inttraReferenceNumber = :inttraReferenceNumber, audit = :audit")
                .withConditionExpression("attribute_exists(uniqueId)")
                .withValueMap(new ValueMap()
                        .withNumber(":bookedTeu", bookedTeu)
                        .withString(":fFReferenceNumber", fFReferenceNumber)
                        .withString(":inttraReferenceNumber", inttraReferenceNumber)
                        .with(":audit", audit.toMap()));
        table.updateItem(updateItemSpec);
    }

    public List<Allocation> findAllocations(final int globalParticipantId,
                                            final YearAndWeek from,
                                            final YearAndWeek to) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":participantId", new AttributeValue().withN(Integer.toString(globalParticipantId)));
        eav.put(":from", new AttributeValue().withN(from.toString()));
        eav.put(":to", new AttributeValue().withN(to.toString()));
        eav.put(":entityType", new AttributeValue().withS(TypedEntity.ALLOCATION_ENTITY_TYPE));

        final DynamoDBQueryExpression<Allocation> queryExpression = new DynamoDBQueryExpression<Allocation>()
                .withIndexName("globalParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :participantId and yearAndWeek between :from and :to")
                .withFilterExpression("begins_with(distinguishedName, :entityType)")
                .withExpressionAttributeValues(eav);

        return this.query(queryExpression);
    }

    public List<Allocation> findAllocationsByForecastId(final String forecastId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":uniqueId", new AttributeValue().withS(forecastId));
        eav.put(":distinguishedName", new AttributeValue().withS(TypedEntity.ALLOCATION_ENTITY_TYPE));

        final DynamoDBQueryExpression<Allocation> queryExpression = new DynamoDBQueryExpression<Allocation>()
                .withConsistentRead(false)
                .withKeyConditionExpression("uniqueId = :uniqueId and begins_with(distinguishedName, :distinguishedName)")
                .withExpressionAttributeValues(eav);

        return this.query(queryExpression);
    }

    public List<Allocation> findAllocationsBySupplyId(final String supplyId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":supplyId", new AttributeValue().withS(supplyId));

        final DynamoDBQueryExpression<Allocation> queryExpression = new DynamoDBQueryExpression<Allocation>()
                .withIndexName("supplyId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("supplyId = :supplyId")
                .withExpressionAttributeValues(eav);

        return this.query(queryExpression);
    }

}
