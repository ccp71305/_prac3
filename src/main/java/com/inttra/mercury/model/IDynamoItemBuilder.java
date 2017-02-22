package com.inttra.mercury.model;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.spec.DeleteItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.amazonaws.services.dynamodbv2.document.spec.UpdateItemSpec;

import java.text.ParseException;
import java.util.Map;

/**
 * Created by rnd001 on 2/13/2017.
 */
public interface IDynamoItemBuilder<T> {
    String tableName = "";

    public Item buildItem(T t);
    public T buildObject(Item item) throws ParseException;
    public GetItemSpec buildGetItemSpec(T t);
    public QuerySpec buildQuerySpec(T t, Map<String, String> queryCondition, Map<String, String> filterCondition);
    public UpdateItemSpec buildUpdateItemSpec(T t);
    UpdateItemSpec buildUpdateItemSpecIgnoreNulls(T t);
    public DeleteItemSpec buildDeleteItemSpec(T t);

    public String getTableName();
}
