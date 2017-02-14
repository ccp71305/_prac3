package com.inttra.mercury.connectors.db.dynamodb;

import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.model.DynamoItemBuilderFactory;
import com.inttra.mercury.model.IDynamoItemBuilder;

import java.text.ParseException;
import java.util.Map;

/**
 * Created by rnd001 on 2/10/2017.
 */
public class TransactWithDocument<T> implements ITransact<T> {

    private DynamoDB dynamoDB;
    private DynamoItemBuilderFactory dynamoItemBuilderFactory;

    /**
     * Constructor for building the transact object
     * Needs AmazonDynamoDB object to create Interfaces to interact with Dynamo DB
     * @param amazonDynamoDBClient
     */
    @Inject
    public TransactWithDocument(IAmazonDynamoDBClient amazonDynamoDBClient, DynamoItemBuilderFactory dynamoItemBuilderFactory) {
        this.dynamoDB = new DynamoDB(amazonDynamoDBClient.getAmazonDynamoDB());
        this.dynamoItemBuilderFactory = dynamoItemBuilderFactory;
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
        System.out.println("Came Here>>>");
        IDynamoItemBuilder itemBuilder = dynamoItemBuilderFactory.getDynamoItemBuilder(t);
        dynamoDB.getTable(itemBuilder.getTableName()).putItem(itemBuilder.buildItem(t));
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
        //TODO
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
        //TODO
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
        //TODO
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
    public Object select(T t) throws ParseException {
        System.out.println("Came Here>>>");
        IDynamoItemBuilder itemBuilder = dynamoItemBuilderFactory.getDynamoItemBuilder(t);

        Item item = dynamoDB.getTable(itemBuilder.getTableName()).getItem(itemBuilder.buildGetItemSpec(t));
        return itemBuilder.buildObject(item);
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
    public T[] select(T t, Map selectCriteria) {
        //TODO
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
        //TODO
    }
}
