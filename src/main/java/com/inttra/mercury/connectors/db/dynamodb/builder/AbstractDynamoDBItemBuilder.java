package com.inttra.mercury.connectors.db.dynamodb.builder;

import com.amazonaws.services.dynamodbv2.document.AttributeUpdate;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.amazonaws.services.dynamodbv2.document.utils.ValueMap;
import com.google.common.base.Strings;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * {@inheritdoc}
 *
 */
public abstract class AbstractDynamoDBItemBuilder<T> implements IDynamoDBItemBuilder<T> {

    final static String datePattern = "E MMM dd HH:mm:ss Z yyyy";

    /*
     * Add String Attribute to Item
     */
    protected Item populateItemWithString(Item item, String attribute, String value) {
        return (Strings.isNullOrEmpty(value)) ? item : item.withString(attribute, value);
    }

    /*
     * Add Double Attribute to Item
     */
    protected Item populateItemWithDouble(Item item, String attribute, Double value) {
        return (value == null) ? item : item.withDouble(attribute, value);
    }

    /*
     * Add Date attribute to Item
     */
    protected Item populateItemWithDate(Item item, String attribute, Date date) {
        return (date == null) ? item : item.withString(attribute, date.toString());
    }

    /*
     * Add String Attribute to AttributeUpdate (Delete if Null or Empty, Put if value exists)
     */
    protected List<AttributeUpdate> populateUpdateItemSpecWithAttribute(List<AttributeUpdate> attributeUpdates, String attribute, String value) {
        if (Strings.isNullOrEmpty(value)) {
            attributeUpdates.add(new AttributeUpdate(attribute).delete());
        } else {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        }
        return attributeUpdates;
    }

    /*
     * Add Date Attribute to AttributeUpdate (Delete if Null or Empty, Put if value exists)
     */
    protected List<AttributeUpdate> populateUpdateItemSpecWithDoubleAttribute(List<AttributeUpdate> attributeUpdates, String attribute, Double value) {
        final AttributeUpdate update;

        if (value == null) {
            update = new AttributeUpdate(attribute).delete();
        } else {
            update = new AttributeUpdate(attribute).put(value.toString());
        }

        attributeUpdates.add(update);

        return attributeUpdates;
    }

    /*
     * Add Long Attribute to AttributeUpdate (Delete if Null or Empty, Put if value exists)
     */
    protected List<AttributeUpdate> populateUpdateItemSpecWithLongAttribute(List<AttributeUpdate> attributeUpdates, String attribute, Long value) {
        final AttributeUpdate update;

        if (value == null) {
            update = new AttributeUpdate(attribute).delete();
        } else {
            update = new AttributeUpdate(attribute).put(value.toString());
        }

        attributeUpdates.add(update);

        return attributeUpdates;
    }

    /*
     * Add Date Attribute to AttributeUpdate (Delete if Null or Empty, Put if value exists)
     */
    protected List<AttributeUpdate> populateUpdateItemSpecWithDateAttribute(List<AttributeUpdate> attributeUpdates, String attribute, Date value) {
        final AttributeUpdate update;

        if (value == null) {
            update = new AttributeUpdate(attribute).delete();
        } else {
            update = new AttributeUpdate(attribute).put(value.toString());
        }

        attributeUpdates.add(update);

        return attributeUpdates;
    }

    /*
     * Add String Attribute to AttributeUpdate (Ignore if Null or Empty, Put if value exists)
     */
    protected List<AttributeUpdate> populateUpdateItemSpecWithAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, String value) {
        if (!Strings.isNullOrEmpty(value)) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        }
        return attributeUpdates;
    }

    /*
     * Add Double Attribute to AttributeUpdate (Ignore if Null or Empty, Put if value exists)
     */
    protected List<AttributeUpdate> populateUpdateItemSpecWithDoubleAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, Double value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value.toString()));
        }
        return attributeUpdates;
    }

    /*
     * Add Long Attribute to AttributeUpdate (Ignore if Null or Empty, Put if value exists)
     */
    protected List<AttributeUpdate> populateUpdateItemSpecWithLongAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, Long value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value.toString()));
        }
        return attributeUpdates;
    }

    /*
     * Add Date Attribute to AttributeUpdate (Ignore if Null or Empty, Put if value exists)
     */
    protected List<AttributeUpdate> populateUpdateItemSpecWithDateAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, Date value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value.toString()));
        }
        return attributeUpdates;
    }

    /*
     * Construct GetItemSpec from Attribute
     * TODO: Implement this method based on need
     */
    protected GetItemSpec populateGetItemSpecWithString(GetItemSpec itemSpec, String attribute, String value) {
        return itemSpec;
    }

    /*
     * Build Query Spec from Query Condition Map (Map of Attributes)
     */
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

    protected String formatDatetoString(Date d) {

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(datePattern, Locale.ENGLISH);
        return simpleDateFormat.format(d);
    }

    protected Date formatStringToDate(String d) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(datePattern, Locale.ENGLISH);
        try {
            return simpleDateFormat.parse(d);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
            //TODO: Handle exceptions
        }
    }


}
