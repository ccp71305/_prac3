package com.inttra.mercury.connectors.db.dynamodb.builder;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.spec.DeleteItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.amazonaws.services.dynamodbv2.document.spec.UpdateItemSpec;

import java.text.ParseException;
import java.util.Map;

/**
 * IDynamoDBItemBuilder
 * Interface for building Items/ Objects for Marshall/ Unmarshall using the Amazon Dynamo DB Document API
 * <p>
 * Created by rnd001 on 2/13/2017.
 */
public interface IDynamoDBItemBuilder<T> {
    String tableName = "";

    /**
     * buildItem - Method to Build com.amazonaws.services.dynamodbv2.document.Item from POJO
     * Note: Implementation need to take care of element mapping, custom transformations & additional fields
     *
     * @param t Object to be Marshalled in to Item object
     * @return com.amazonaws.services.dynamodbv2.document.Item
     */
    public Item buildItem(T t);

    /**
     * buildObject - Method to build POJO from from com.amazonaws.services.dynamodbv2.document.Item
     * Note: Implementation need to take care of element mapping, custom transformations & additional fields
     *
     * @param item - com.amazonaws.services.dynamodbv2.document.Item
     * @return POJO
     * @throws ParseException
     */
    public T buildObject(Item item) throws ParseException;

    /**
     * buildGetItemSpec - Method to build the GetItemSpec for Get by id from a POJO
     *
     * @param t POJO
     * @return GetItemSpec
     */
    public GetItemSpec buildGetItemSpec(T t);

    /**
     * buildQuerySpec - Method for building QuerySpec object for querying Amazon Dynamo DB using Document API
     *
     * @param t
     * @param queryCondition  - Map of Attributes and Values for Hash & Range keys
     * @param filterCondition - Map of Attributes and Values for filtering
     * @return
     */
    public QuerySpec buildQuerySpec(T t, Map<String, String> queryCondition, Map<String, String> filterCondition);

    /**
     * buildQuerySpec - Method for building UpdateItemSpec object for querying Amazon Dynamo DB using Document API
     * Note: This method implementation should update NULLS in teh POJO to the document
     *
     * @param t
     * @return
     */
    public UpdateItemSpec buildUpdateItemSpec(T t);

    /**
     * buildUpdateItemSpecIgnoreNulls - Method for building UpdateItemSpec object for querying Amazon Dynamo DB using Document API
     * Note: This method implementation should not update NULLS in the POJO to the document
     *
     * @param t
     * @return
     */
    UpdateItemSpec buildUpdateItemSpecIgnoreNulls(T t);

    /**
     * buildQuerySpec - Method for building DeleteItemSpec object for querying Amazon Dynamo DB using Document API
     *
     * @param t
     * @return
     */
    public DeleteItemSpec buildDeleteItemSpec(T t);

    /**
     * Dynamo DB Table Name on which the ItemBuilder operates on
     *
     * @return
     */
    public String getTableName();
}
