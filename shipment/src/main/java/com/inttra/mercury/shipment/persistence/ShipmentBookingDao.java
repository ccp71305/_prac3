package com.inttra.mercury.shipment.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.shipment.model.DynamoDBShipmentBooking;
import static com.inttra.mercury.shipment.model.DynamoDBShipmentBooking.INTTRA_COMPANY_ID_BL_INDEX_NAME;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 *
 */
public class ShipmentBookingDao extends DynamoDBCrudRepository<DynamoDBShipmentBooking, DynamoHashKey<String>> {

    @Inject
    public ShipmentBookingDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(DynamoDBShipmentBooking.class)
                        .build()
        );
    }

    public List<DynamoDBShipmentBooking> getByInttraCompanyIdBillOfLading(String inttraCompanyId, String billOfLadingNumber) {
        final DynamoDBShipmentBooking booking = new DynamoDBShipmentBooking();
        booking.setInttraCompanyId(inttraCompanyId);
        booking.setBillOfLading(billOfLadingNumber);
        List<DynamoDBShipmentBooking> gsiQueryResult = query(INTTRA_COMPANY_ID_BL_INDEX_NAME, booking.getInttraCompanyIdBillOfLadingKey(), null,
                "#myName = :hashKeyValue");
        if (gsiQueryResult == null || gsiQueryResult.isEmpty()) {
            return Collections.emptyList();
        }
        return findAll(gsiQueryResult.stream().collect(Collectors.toList()));
    }

    @Override
    protected List<DynamoDBShipmentBooking> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        if (hashKey != null) {
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(hashKey));
        }

        if (sortKey != null) {
            expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withS(sortKey));
        }

        final DynamoDBQueryExpression<DynamoDBShipmentBooking> dynamoDBQueryExpression = new DynamoDBQueryExpression<DynamoDBShipmentBooking>()
                .withConsistentRead(false)
                .addExpressionAttributeNamesEntry("#myName", "inttraCompanyIdBillOfLading")
                .withKeyConditionExpression(queryExpression)
                .withExpressionAttributeValues(expressionAttributeValues);

        if (globalSecondaryIndexName != null) {
            dynamoDBQueryExpression.withIndexName(globalSecondaryIndexName);
        }

        PaginatedQueryList<DynamoDBShipmentBooking> results = this.dynamoDBMapper.query(domainType, dynamoDBQueryExpression);
        results.loadAllResults();
        return new ArrayList<>(results);
    }

}
