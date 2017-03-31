package com.inttra.mercury.connectors.db.dynamodb.builder;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.spec.DeleteItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.amazonaws.services.dynamodbv2.document.spec.UpdateItemSpec;

import java.text.ParseException;
import java.util.Map;

/**
 * Interface for building Items/ Objects for Marshall/ Unmarshall using the Amazon Dynamo DB Document API
 *      @param<T> -> The POJO representing the Model for Marshall/ Unmarshall
 * <p>
 */
public interface IDynamoDBItemBuilder<T> {
    String tableName = "";

    /**
     * Build com.amazonaws.services.dynamodbv2.document.Item from POJO
     * Note: Implementation need to take care of element mapping, custom transformations & additional fields
     *
     * @param t Object to be Marshalled in to Item
     * @return com.amazonaws.services.dynamodbv2.document.Item built from Attributes in POJO
     */
    public Item buildItem(T t);

    /**
     * Build POJO from from com.amazonaws.services.dynamodbv2.document.Item
     *
     * @param item - com.amazonaws.services.dynamodbv2.document.Item containing the Model retrieved from DB
     * @return POJO built from Item
     * @throws ParseException
     */
    public T buildObject(Item item) throws ParseException;

    /**
     * Build the GetItemSpec for Get by id from a POJO
     *
     * @param t POJO representing the Model
     * @return GetItemSpec for querying an Item
     */
    public GetItemSpec buildGetItemSpec(T t);

    /**
     * Build QuerySpec object for querying Amazon Dynamo DB using Document API
     *
     * @param t - Object representing the model being queried
     * @param queryCondition  - Map of Attributes and Values for Hash & Range keys
     * @param filterCondition - Map of Attributes and Values for filtering
     * @return QuerySpec for querying an Item
     */
    public QuerySpec buildQuerySpec(T t, Map<String, String> queryCondition, Map<String, String> filterCondition);

    /**
     * Build UpdateItemSpec object for querying Amazon Dynamo DB using Document API
     * Note: This method implementation should upsert NULLS in teh POJO to the document
     *
     * @param t POJO representing the Model
     * @return UpdateItemSpec for updating an Item
     */
    public UpdateItemSpec buildUpdateItemSpec(T t);

    /**
     * Build UpdateItemSpec object for querying Amazon Dynamo DB using Document API
     * Note: This method implementation should not upsert NULLS in the POJO to the document
     *
     * @param t POJO representing the Model
     * @return UpdateItemSpec for updating an Item
     */
    UpdateItemSpec buildUpdateItemSpecIgnoreNulls(T t);

    /**
     * Build DeleteItemSpec object for querying Amazon Dynamo DB using Document API
     *
     * @param t POJO representing the Model
     * @return UpdateItemSpec for updating an Item
     */
    public DeleteItemSpec buildDeleteItemSpec(T t);

    /**
     * Dynamo DB Table Name on which the ItemBuilder operates on
     *
     * @return Table Name
     */
    public String getTableName();
}
