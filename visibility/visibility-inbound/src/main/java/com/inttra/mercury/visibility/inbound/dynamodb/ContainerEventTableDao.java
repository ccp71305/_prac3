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
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerTrackingEventDao;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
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

@Slf4j
public class ContainerEventTableDao {
    private final DynamoDBMapper dynamoDBMapper;
    private final Table table;
    private ContainerTrackingEventDao containerTrackingEventDao;
    private ContainerEventDao containerEventDao;

    @Inject
    public ContainerEventTableDao(AmazonDynamoDB dynamoDbClient,
                                  DynamoDB dynamoDB,
                                  VisibilityInboundApplicationConfig visibilityInboundApplicationConfig) {

        DynamoDbConfig dynamoDbConfig = visibilityInboundApplicationConfig.getDynamoDbConfig();
        String prefix = dynamoDbConfig.getEnvironment() + "_";
        String tableName = prefix + "container_events";
        this.table = dynamoDB.getTable(tableName);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix(prefix))
                .withTableNameResolver((Class<?> clazz, DynamoDBMapperConfig config) -> tableName)
                .build();

        this.dynamoDBMapper = new DynamoDBMapper(dynamoDbClient, dynamoDBMapperConfig);
    }

    public List<Object> findByEquipmentId(String equipmentId) {
        return queryIndex(ContainerEvent.EQUIPMENT_IDENTIFIER_INDEX, equipmentId, "equipmentIdentifier");
    }

    List<Object> query(String globalSecondaryIndexName, String keyValue, String fieldName) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(keyValue));
        String queryExpression = fieldName + " = :hashKeyValue";
        DynamoDBQueryExpression<HashMap> dynamoDBQueryExpression = new DynamoDBQueryExpression<HashMap>()
                .withConsistentRead(false)
                .withKeyConditionExpression(queryExpression)
                .withExpressionAttributeValues(expressionAttributeValues)
                .withIndexName(globalSecondaryIndexName);
        PaginatedQueryList<HashMap> results = this.dynamoDBMapper.query(HashMap.class, dynamoDBQueryExpression);
        results.loadAllResults();
        return new ArrayList<>(results);
    }

    List<Object> queryIndex(String indexName, String keyValue, String keyName) {
        Index index = table.getIndex(indexName);
        QuerySpec spec = new QuerySpec()
                .withKeyConditionExpression(keyName + " = :keyValue")
                .withValueMap(new ValueMap()
                        .withString(":keyValue", keyValue))
                .withConsistentRead(false);

        ItemCollection<QueryOutcome> items = index.query(spec);
        Iterator<Item> iter = items.iterator();
        List<Object> results = new ArrayList<>();
        while (iter.hasNext()) {
            String id = (String)iter.next().get("id");
            results.addAll(queryTable(id));
        }
        return results;
    }

    List<Object> queryTable(String id) {
        QuerySpec spec = new QuerySpec()
                .withKeyConditionExpression("id = :id")
                .withValueMap(new ValueMap().withString(":id", id))
                .withConsistentRead(false);

        ItemCollection<QueryOutcome> items = table.query(spec);
        Iterator<Item> iter = items.iterator();
        List<Object> results = new ArrayList<>();
        while (iter.hasNext()) {
            String json = iter.next().toJSON();
            if (json != null) {
                if (json.contains("\"containerEventSubmission\"")) {
                    results.add(Json.fromJsonString(json, ContainerEvent.class));
                } else {
                    results.add(Json.fromJsonString(json, ContainerTrackingEvent.class));
                }
            }
            System.out.println(iter.next().toJSONPretty());
        }
        return results;
    }
}
