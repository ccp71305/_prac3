package com.inttra.mercury.model.dynamodb.builder.subdivision;

import com.amazonaws.services.dynamodbv2.document.AttributeUpdate;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.spec.DeleteItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.amazonaws.services.dynamodbv2.document.spec.UpdateItemSpec;
import com.amazonaws.services.dynamodbv2.model.ReturnValue;
import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.dynamodb.builder.AbstractDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.model.subdivision.Subdivision;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * SubdivisionItemBuilder
 * Build Items/ Objects of type Subdivision for Marshall/ Unmarshall using the Amazon Dynamo DB Document API
 * Created by rnd001 on 2/16/2017.
 */
public class SubdivisionItemBuilder extends AbstractDynamoDBItemBuilder<Subdivision> implements IDynamoDBItemBuilder<Subdivision> {

    private String tableName = "Subdivision";
    private SimpleDateFormat simpleDateFormat = new SimpleDateFormat("E MMM dd HH:mm:ss Z yyyy", Locale.ENGLISH);

    /**
     * {@inheritdoc}
     */
    @Override
    public Item buildItem(Subdivision subdivision) {
        Item item = new Item().withPrimaryKey("id", subdivision.getId());
        populateItemWithDouble(item, "latitude", subdivision.getLatitude());
        populateItemWithDouble(item, "longitude", subdivision.getLongitude());
        populateItemWithString(item, "standardName", subdivision.getStandardName());
        populateItemWithString(item, "status", subdivision.getStatus());
        populateItemWithString(item, "statusBy", subdivision.getStatusBy());
        populateItemWithDate(item, "statusDateUtc", subdivision.getStatusDateUtc());
        populateItemWithString(item, "createdBy", subdivision.getCreatedBy());
        populateItemWithDate(item, "createdDateUtc", subdivision.getCreatedDateUtc());
        populateItemWithDate(item, "lastModifiedDateUtc", subdivision.getLastModifiedDateUtc());
        populateItemWithString(item, "lastModifiedBy", subdivision.getLastModifiedBy());
        populateItemWithString(item, "version", subdivision.getVersion() != null ? subdivision.getVersion().toString() : null);

        return item;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public Subdivision buildObject(Item item) throws ParseException {
        Subdivision subdivision = new Subdivision();
        if (item != null) {
            subdivision.setId(item.getString("id"))
                    .setLatitude(!Strings.isNullOrEmpty(item.getString("latitude")) ? new Double(item.getString("latitude")) : null)
                    .setLongitude(!Strings.isNullOrEmpty(item.getString("longitude")) ? new Double(item.getString("longitude")) : null)
                    .setStandardName(item.getString("standardName"))
                    .setStatus(item.getString("status"))
                    .setStatusBy(item.getString("statusBy"))
                    .setStatusDateUtc(item.getString("statusDateUtc") != null ? simpleDateFormat.parse(item.getString("statusDateUtc")) : null)
                    .setCreatedBy(item.getString("createdBy"))
                    .setCreatedDateUtc(item.getString("createdDateUtc") != null ? simpleDateFormat.parse(item.getString("createdDateUtc")) : null)
                    .setLastModifiedBy(item.getString("lastModifiedBy"))
                    .setLastModifiedDateUtc(item.getString("lastModifiedDateUtc") != null ? simpleDateFormat.parse(item.getString("lastModifiedDateUtc")) : null)
                    .setVersion(!Strings.isNullOrEmpty(item.getString("version")) ? new Long(item.getString("version")) : null);
        }
        return subdivision;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public GetItemSpec buildGetItemSpec(Subdivision subdivision) {
        GetItemSpec getItemSpec = null;
        if (!Strings.isNullOrEmpty(subdivision.getId())) {
            getItemSpec = new GetItemSpec().withPrimaryKey("id", subdivision.getId()).withConsistentRead(true);
        }
        return getItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public QuerySpec buildQuerySpec(Subdivision subdivision, Map<String, String> queryCondition, Map<String, String> filterCondition) {
        return getQuerySpec(queryCondition);
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpec(Subdivision subdivision) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", subdivision.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithDoubleAttribute(attributeUpdates, "latitude", subdivision.getLatitude());
        populateUpdateItemSpecWithDoubleAttribute(attributeUpdates, "longitude", subdivision.getLatitude());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "standardName", subdivision.getStandardName());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "status", subdivision.getStatus());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "statusBy", subdivision.getStatusBy());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "statusDateUtc", subdivision.getStatusDateUtc().toString());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "createdBy", subdivision.getCreatedBy());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "createdDateUtc", subdivision.getCreatedDateUtc().toString());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "lastModifiedBy", subdivision.getLastModifiedBy());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "lastModifiedDateUtc", subdivision.getLastModifiedDateUtc().toString());
        populateUpdateItemSpecWithLongAttribute(attributeUpdates, "version", subdivision.getVersion());

        updateItemSpec.withAttributeUpdate(attributeUpdates);
        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpecIgnoreNulls(Subdivision subdivision) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", subdivision.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithDoubleAttributeIgnoreNulls(attributeUpdates, "latitude", subdivision.getLatitude());
        populateUpdateItemSpecWithDoubleAttributeIgnoreNulls(attributeUpdates, "longitude", subdivision.getLatitude());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "standardName", subdivision.getStandardName());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "status", subdivision.getStatus());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "statusBy", subdivision.getStatusBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "statusDateUtc", subdivision.getStatusDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "createdBy", subdivision.getCreatedBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "createdDateUtc", subdivision.getCreatedDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "lastModifiedBy", subdivision.getLastModifiedBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "lastModifiedDateUtc", subdivision.getLastModifiedDateUtc());
        populateUpdateItemSpecWithLongAttributeIgnoreNulls(attributeUpdates, "version", subdivision.getVersion());

        updateItemSpec.withAttributeUpdate(attributeUpdates);
        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public DeleteItemSpec buildDeleteItemSpec(Subdivision subdivision) {
        DeleteItemSpec deleteItemSpec = new DeleteItemSpec().withPrimaryKey("id", subdivision.getId());
        return deleteItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public String getTableName() {
        return tableName;
    }
}
