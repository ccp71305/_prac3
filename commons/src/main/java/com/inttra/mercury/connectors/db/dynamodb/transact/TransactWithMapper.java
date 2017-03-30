package com.inttra.mercury.connectors.db.dynamodb.transact;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;

import java.util.List;
import java.util.Map;

/**
 * Transact with Dynamo DB using the AWS Dynamo DB DynamoDBMapper API
 * <p>
 */
public class TransactWithMapper<T> implements ITransact<T> {

    private DynamoDBMapper dynamoDBMapper;

    /**
     * Constructor for building the transact object
     * Needs AmazonDynamoDB object to create Interfaces to interact with Dynamo DB
     *
     * @param amazonDynamoDBClient
     */
    @Inject
    public TransactWithMapper(IAmazonDynamoDBClient amazonDynamoDBClient) {
        this.dynamoDBMapper = new DynamoDBMapper(amazonDynamoDBClient.getAmazonDynamoDB());
    }

    /**
     * Insert an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: insert always inserts the record, Overwrites (CLOBBER) existing record with same Primary Key
     * <p>
     *
     * @param t - POJO that contains the model
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void insert(T t) {
        dynamoDBMapper.save(t, DynamoDBMapperConfig.SaveBehavior.CLOBBER.config());
    }

    /**
     * Update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: upsert method does full upsert of the record with matching primary key
     * Equivalent of Update with set of all elements
     * <p>
     *
     * @param t - POJO that contains the model
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update(T t) {
        dynamoDBMapper.save(t, DynamoDBMapperConfig.SaveBehavior.UPDATE.config());
    }

    /**
     * Update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update_SkipNulls method does incremental upsert of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are updated as a whole)
     * <p>
     *
     * @param t - POJO that contains the model
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update_SkipNulls(T t) {
        dynamoDBMapper.save(t, DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES.config());
    }

    /**
     * Update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update_Append_SkipNulls method does incremental upsert of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are appended to)
     * <p>
     *
     * @param t - POJO that contains the model
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update_Append_SkipNulls(T t) {
        dynamoDBMapper.save(t, DynamoDBMapperConfig.SaveBehavior.APPEND_SET.config());
    }

    /**
     * Retrieve Item/ Object from Dynamo DB (Strict Consistent Read) based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in the @DynamoDBHashKey element
     *
     * @param t - POJO that contains the model
     * @return POJO containing the model built from result
     */
    @Override
    public T select(T t) {
        return dynamoDBMapper.load(t, DynamoDBMapperConfig.ConsistentReads.CONSISTENT.config());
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
    public List<T> select(T t, Map<String, String> queryCondition, Map<String, String> filterCondition, String indexName) {
        //TODO: Implement the method
        return null;
    }

    /**
     * Method to delete Item/ Object from Dynamo DB based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in teh @DynamoDBHashKey element
     *
     * @param t - POJO that contains the model
     */
    @Override
    public void delete(T t) {
        dynamoDBMapper.delete(t);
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
