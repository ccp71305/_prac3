package com.inttra.mercury.connectors.db.dynamodb.Transact;

import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.ItemCollection;
import com.amazonaws.services.dynamodbv2.document.QueryOutcome;
import com.amazonaws.services.dynamodbv2.document.spec.DeleteItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.amazonaws.services.dynamodbv2.document.spec.UpdateItemSpec;
import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;

import java.lang.reflect.Array;
import java.text.ParseException;
import java.util.Iterator;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Transact with Dynamo DB using the AWS Dynamo DB Document API
 * <p>
 */
public class TransactWithDocument<T> implements ITransact<T> {

    private DynamoDB dynamoDB;
    Map<String, IDynamoDBItemBuilder> dynamoDBItemBuilderMap;

    private final Logger logger;

    /**
     * Constructor for building the transact object
     * Needs AmazonDynamoDB object to create Interfaces to interact with Dynamo DB
     *
     * @param amazonDynamoDBClient - Implementation of IAmazonDynamoDBClient that provides client API to Dynamo DB
     * @param dynamoDBItemBuilderMap - Map of IDynamoDBItemBuilder implementations
     * @param logger - Logger handle auto injected by Guice
     */
    @Inject
    public TransactWithDocument(IAmazonDynamoDBClient amazonDynamoDBClient,
                                Map<String, IDynamoDBItemBuilder> dynamoDBItemBuilderMap,
                                Logger logger) {
        this.dynamoDB = new DynamoDB(amazonDynamoDBClient.getAmazonDynamoDB());
        this.dynamoDBItemBuilderMap = dynamoDBItemBuilderMap; //TODO: Implement extracting itemBuilder based on T.class
        this.logger = logger;
    }

    /**
     * Insert an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: insert always inserts the record, Overwrites (CLOBBER) existing record with same Primary Key
     * <p>
     * Example: "It's CLOBBER Time!"
     *      @DynamoDBTable(tableName="NetworkParticipant") - Table Name
     *      public class NetworkParticipant { - Object
     *
     * @param t - POJO that contains the model
     *
     */
    @Override
    public void insert(T t) {
        IDynamoDBItemBuilder<T> itemBuilder = dynamoDBItemBuilderMap.get(t.getClass().getName());
        final Item item = itemBuilder.buildItem(t);
        dynamoDB.getTable(itemBuilder.getTableName()).putItem(item);
    }

    /**
     * Update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update method does full update of the record with matching primary key
     * Equivalent of Update with set of all elements
     * <p>
     *
     * @param t - POJO that contains the model
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update(T t) {
        IDynamoDBItemBuilder<T> itemBuilder = dynamoDBItemBuilderMap.get(t.getClass().getName());
        final UpdateItemSpec updateItemSpec = itemBuilder.buildUpdateItemSpec(t);
        dynamoDB.getTable(itemBuilder.getTableName()).updateItem(updateItemSpec);
    }

    /**
     * Update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update_SkipNulls method does incremental update of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are updated as a whole)
     * <p>
     *
     * @param t - POJO that contains the model
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update_SkipNulls(T t) {
        IDynamoDBItemBuilder<T> itemBuilder = dynamoDBItemBuilderMap.get(t.getClass().getName());
        final UpdateItemSpec updateItemSpec = itemBuilder.buildUpdateItemSpecIgnoreNulls(t);
        dynamoDB.getTable(itemBuilder.getTableName()).updateItem(updateItemSpec);
    }

    /**
     * Update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update_Append_SkipNulls method does incremental update of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are appended to)
     * <p>
     *
     * @param t - Object / POJO that contains the model
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update_Append_SkipNulls(T t) {
        IDynamoDBItemBuilder<T> itemBuilder = dynamoDBItemBuilderMap.get(t.getClass().getName());
        //TODO: need to add Append behaviour to Lists
        final UpdateItemSpec updateItemSpec = itemBuilder.buildUpdateItemSpecIgnoreNulls(t);
        dynamoDB.getTable(itemBuilder.getTableName()).updateItem(updateItemSpec);
    }

    /**
     * Retrieve Item/ Object from Dynamo DB (Strict Consistent Read) based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in the @DynamoDBHashKey element
     *
     * @param t - Object / POJO that contains the model
     */
    @Override
    public T select(T t) throws ParseException {
        IDynamoDBItemBuilder<T> itemBuilder = dynamoDBItemBuilderMap.get(t.getClass().getName());
        final GetItemSpec spec = itemBuilder.buildGetItemSpec(t);
        return (T) itemBuilder.buildObject(dynamoDB.getTable(itemBuilder.getTableName()).getItem(spec));
    }

    /**
     * Retrieve Item/ Object from a Database Table based on condition
     * TODO: Need to implement complex filters (other than equals)
     *
     * @param t               - Object / POJO that contains the model
     * @param queryCondition  - Map of Key and Value for querying (Hash or Range Keys)
     * @param filterCondition - Map of Key and Value for filter (Any other field)
     * @return Array of POJO containing the model constructed from result set
     */
    @Override
    public T[] select(T t, Map<String, String> queryCondition, Map<String, String> filterCondition, String indexName) throws ParseException {
        IDynamoDBItemBuilder<T> itemBuilder = dynamoDBItemBuilderMap.get(t.getClass().getName());
        final QuerySpec querySpec = itemBuilder.buildQuerySpec(t, queryCondition, filterCondition);
        ItemCollection<QueryOutcome> items = dynamoDB.getTable(itemBuilder.getTableName()).getIndex(indexName).query(querySpec);

        //TODO: Cleanup Crappy loop construct below...
        //TODO: Need to implement complex filters (other than equals)

        Iterator<Item> iterator = items.iterator();

        final T[] a = (T[]) Array.newInstance(t.getClass(), 10);
        int i = 0;

        while (iterator.hasNext()) {
            a[i++] = (T) itemBuilder.buildObject(iterator.next());
        }
        return a;
    }

    /**
     * Delete Item/ Object from Dynamo DB based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in teh @DynamoDBHashKey element
     *
     * @param t - POJO that contains the model
     */
    @Override
    public void delete(T t) {
        IDynamoDBItemBuilder<T> itemBuilder = dynamoDBItemBuilderMap.get(t.getClass().getName());
        final DeleteItemSpec deleteItemSpec = itemBuilder.buildDeleteItemSpec(t);
        dynamoDB.getTable(itemBuilder.getTableName()).deleteItem(deleteItemSpec);
    }

    /**
     * Returns true iff the associated database is reachable. Used for Health Checks.
     *
     * @return true iff the associated database is reachable.
     */
    @Override
    public boolean isReachable() {
        // TODO: Implement true health check for Dynamo DB
        return true;
    }
}
