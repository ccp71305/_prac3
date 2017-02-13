package com.inttra.mercury.connectors.db.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;

import java.util.Map;

/**
 * Created by rnd001 on 2/10/2017.
 */
public class TransactWithDocument implements ITransact {

    private DynamoDBMapper dynamoDBMapper;

    /**
     * Constructor for building the transact object
     * Needs AmazonDynamoDB object to create Interfaces to interact with Dynamo DB
     * @param amazonDynamoDBClient
     */
    @Inject
    public TransactWithDocument(AmazonDynamoDBClient amazonDynamoDBClient) {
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
    public <T> void insert(T t) {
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
    public <T> void update(T t) {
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
    public <T> void update_SkipNulls(T t) {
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
    public <T> void update_Append_SkipNulls(T t) {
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
    public <T> Object select(T t) {
        return dynamoDBMapper.load(t, DynamoDBMapperConfig.ConsistentReads.CONSISTENT.config());
    }

    /**
     * Method to retrieve Item/ Object from Dynamo DB based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in the @DynamoDBHashKey element
     *
     * @param t - Object / POJO that contains the model
     * @param selectCriteria
     * @return Object Array
     */
    @Override
    public <T> Object[] select(T t, Map selectCriteria) {
        return new Object[0];
    }

    /**
     * Method to delete Item/ Object from Dynamo DB based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in teh @DynamoDBHashKey element
     *
     * @param t - Object / POJO that contains the model
     */
    @Override
    public <T> void delete(T t) {
        dynamoDBMapper.delete(t);
    }
}
