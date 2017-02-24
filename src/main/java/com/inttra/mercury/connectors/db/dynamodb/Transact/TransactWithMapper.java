package com.inttra.mercury.connectors.db.dynamodb.Transact;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;

import java.util.Map;

/**
 * TransactWithMapper
 * Class for transacting with Dynamo DB using the AWS Dynamo DB DynamoDBMapper API
 * <p>
 * Created by rnd001 on 2/10/2017.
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
     * Method to insert an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: insert always inserts the record, Overwrites (CLOBBER) existing record with same Primary Key
     * <p>
     * Example:
     *
     * @param t - Object / POJO that contains the model
     * @return
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void insert(T t) {
        dynamoDBMapper.save(t, DynamoDBMapperConfig.SaveBehavior.CLOBBER.config());
    }

    /**
     * Method to update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update method does full update of the record with matching primary key
     * Equivalent of Update with set of all elements
     * <p>
     * Example:
     *
     * @param t - Object / POJO that contains the model
     * @return
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update(T t) {
        dynamoDBMapper.save(t, DynamoDBMapperConfig.SaveBehavior.UPDATE.config());
    }

    /**
     * Method to update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update_SkipNulls method does incremental update of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are updated as a whole)
     * <p>
     * Example:
     *
     * @param t - Object / POJO that contains the model
     * @return
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update_SkipNulls(T t) {
        dynamoDBMapper.save(t, DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES.config());
    }

    /**
     * Method to update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update_Append_SkipNulls method does incremental update of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are appended to)
     * <p>
     * Example:
     *
     * @param t - Object / POJO that contains the model
     * @return
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update_Append_SkipNulls(T t) {
        dynamoDBMapper.save(t, DynamoDBMapperConfig.SaveBehavior.APPEND_SET.config());
    }

    /**
     * Method to retrieve Item/ Object from Dynamo DB (Strict Consistent Read) based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in the @DynamoDBHashKey element
     *
     * @param t - Object / POJO that contains the model
     * @return
     */
    @Override
    public T select(T t) {
        return dynamoDBMapper.load(t, DynamoDBMapperConfig.ConsistentReads.CONSISTENT.config());
    }

    /**
     * Method to retrieve Item/ Object from a Database Table based on condition
     *
     * @param t               - Object / POJO that contains the model
     * @param queryCondition
     * @param filterCondition @return Object Array
     */
    @Override
    public T[] select(T t, Map<String, String> queryCondition, Map<String, String> filterCondition, String indexName) {
        return null;
    }

    /**
     * Method to delete Item/ Object from Dynamo DB based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in teh @DynamoDBHashKey element
     *
     * @param t - Object / POJO that contains the model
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
        return true;
    }
}
