package com.inttra.mercury.model;

import com.amazonaws.services.dynamodbv2.document.AttributeUpdate;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.spec.DeleteItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.amazonaws.services.dynamodbv2.document.spec.UpdateItemSpec;
import com.amazonaws.services.dynamodbv2.document.utils.ValueMap;
import com.google.common.base.Strings;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by rnd001 on 2/16/2017.
 */
public class AbstractDynamoItemBuilder<T> implements IDynamoItemBuilder<T> {
    @Override
    public Item buildItem(T t) {
        return null;
    }

    @Override
    public T buildObject(Item item) throws ParseException {
        return null;
    }

    @Override
    public GetItemSpec buildGetItemSpec(T t) {
        return null;
    }

    @Override
    public QuerySpec buildQuerySpec(T t, Map<String, String> queryCondition, Map<String, String> filterCondition) {
        return null;
    }

    @Override
    public UpdateItemSpec buildUpdateItemSpec(T t) {
        return null;
    }

    @Override
    public UpdateItemSpec buildUpdateItemSpecIgnoreNulls(T t) {
        return null;
    }

    @Override
    public DeleteItemSpec buildDeleteItemSpec(T t) {
        return null;
    }

    @Override
    public String getTableName() {
        return null;
    }

    protected Item populateItemWithString(Item item, String attribute, String value) {
        if (!Strings.isNullOrEmpty(value)) {
            item.withString(attribute, value);
        }
        return item;
    }

    protected Item populateItemWithDouble(Item item, String attribute, Double value) {
        if (value != null) {
            item.withDouble(attribute, value);
        }
        return item;
    }

    protected Item populateItemWithDate(Item item, String attribute, Date date) {
        if (date != null) {
            item.withString(attribute, date.toString());
        }
        return item;
    }

    protected List<AttributeUpdate> populateUpdateItemSpecWithAttribute(List<AttributeUpdate> attributeUpdates, String attribute, String value) {
        if (!Strings.isNullOrEmpty(value)) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        } else {
            attributeUpdates.add(new AttributeUpdate(attribute).delete());
        }
        return attributeUpdates;
    }

    protected List<AttributeUpdate> populateUpdateItemSpecWithDoubleAttribute(List<AttributeUpdate> attributeUpdates, String attribute, Double value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        } else {
            attributeUpdates.add(new AttributeUpdate(attribute).delete());
        }
        return attributeUpdates;
    }

    protected List<AttributeUpdate> populateUpdateItemSpecWithLongAttribute(List<AttributeUpdate> attributeUpdates, String attribute, Long value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        } else {
            attributeUpdates.add(new AttributeUpdate(attribute).delete());
        }
        return attributeUpdates;
    }

    protected List<AttributeUpdate> populateUpdateItemSpecWithAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, String value) {
        if (!Strings.isNullOrEmpty(value)) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        }
        return attributeUpdates;
    }

    protected List<AttributeUpdate> populateUpdateItemSpecWithDoubleAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, Double value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        } else {
            attributeUpdates.add(new AttributeUpdate(attribute).delete());
        }
        return attributeUpdates;
    }

    protected List<AttributeUpdate> populateUpdateItemSpecWithLongAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, Long value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        } else {
            attributeUpdates.add(new AttributeUpdate(attribute).delete());
        }
        return attributeUpdates;
    }

    protected List<AttributeUpdate> populateUpdateItemSpecWithDateAttribute(List<AttributeUpdate> attributeUpdates, String attribute, Date value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value.toString()));
        } else {
            attributeUpdates.add(new AttributeUpdate(attribute).delete());
        }
        return attributeUpdates;
    }

    protected List<AttributeUpdate> populateUpdateItemSpecWithDateAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, Date value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value.toString()));
        }
        return attributeUpdates;
    }


    protected GetItemSpec populateGetItemSpecWithString(GetItemSpec itemSpec, String attribute, String value) {
        if (!Strings.isNullOrEmpty(value)) {
        }
        return itemSpec;
    }

    protected QuerySpec getQuerySpec(Map<String, String> queryCondition) {
        QuerySpec querySpec = new QuerySpec();
        StringBuffer keyCondition = new StringBuffer();
        ValueMap valueMap = new ValueMap();

        StringBuffer value = new StringBuffer();
        int i = 0;

        for (Map.Entry<String, String> entry : queryCondition.entrySet()) {
            keyCondition.append(entry.getKey() + " = :" + ++i + entry.getKey());
            valueMap.withString(":" + i + entry.getKey(), entry.getValue());
        }
        querySpec.withKeyConditionExpression(keyCondition.toString()).withValueMap(valueMap);
        return querySpec;
    }


}
