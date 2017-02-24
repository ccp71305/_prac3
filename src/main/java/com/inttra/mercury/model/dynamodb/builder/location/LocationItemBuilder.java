package com.inttra.mercury.model.dynamodb.builder.location;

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
import com.inttra.mercury.model.location.Location;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * LocationItemBuilder
 *      Build Items/ Objects of type Location for Marshall/ Unmarshall using the Amazon Dynamo DB Document API
 * Created by rnd001 on 2/16/2017.
 */
public class LocationItemBuilder extends AbstractDynamoDBItemBuilder<Location> implements IDynamoDBItemBuilder<Location> {

    private String tableName = "Location";
    private SimpleDateFormat simpleDateFormat = new SimpleDateFormat("E MMM dd HH:mm:ss Z yyyy", Locale.ENGLISH);

    /**
     * {@inheritdoc}
     */
    @Override
    public Item buildItem(Location location) {
        Item item = new Item().withPrimaryKey("id", location.getId());
        populateItemWithDouble(item, "latitude", location.getLatitude());
        populateItemWithDouble(item, "longitude", location.getLongitude());
        populateItemWithString(item, "standardName", location.getStandardName());
        populateItemWithString(item, "status", location.getStatus());
        populateItemWithString(item, "statusBy", location.getStatusBy());
        populateItemWithDate(item, "statusDateUtc", location.getStatusDateUtc());
        populateItemWithString(item, "createdBy", location.getCreatedBy());
        populateItemWithDate(item, "createdDateUtc", location.getCreatedDateUtc());
        populateItemWithDate(item, "lastModifiedDateUtc", location.getLastModifiedDateUtc());
        populateItemWithString(item, "lastModifiedBy", location.getLastModifiedBy());
        populateItemWithString(item, "version", location.getVersion() != null ? location.getVersion().toString() : null);

        return item;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public Location buildObject(Item item) throws ParseException {
        Location location = new Location();
        if (item != null) {
            location.setId(item.getString("id"))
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
        return location;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public GetItemSpec buildGetItemSpec(Location location) {
        GetItemSpec getItemSpec = null;
        if (!Strings.isNullOrEmpty(location.getId())) {
            getItemSpec = new GetItemSpec().withPrimaryKey("id", location.getId()).withConsistentRead(true);
        }
        return getItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public QuerySpec buildQuerySpec(Location location, Map<String, String> queryCondition, Map<String, String> filterCondition) {
        return getQuerySpec(queryCondition);
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpec(Location location) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", location.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithDoubleAttribute(attributeUpdates, "latitude", location.getLatitude());
        populateUpdateItemSpecWithDoubleAttribute(attributeUpdates, "longitude", location.getLatitude());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "standardName", location.getStandardName());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "status", location.getStatus());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "statusBy", location.getStatusBy());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "statusDateUtc", location.getStatusDateUtc().toString());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "createdBy", location.getCreatedBy());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "createdDateUtc", location.getCreatedDateUtc().toString());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "lastModifiedBy", location.getLastModifiedBy());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "lastModifiedDateUtc", location.getLastModifiedDateUtc().toString());
        populateUpdateItemSpecWithLongAttribute(attributeUpdates, "version", location.getVersion());

        updateItemSpec.withAttributeUpdate(attributeUpdates);
        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpecIgnoreNulls(Location location) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", location.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithDoubleAttributeIgnoreNulls(attributeUpdates, "latitude", location.getLatitude());
        populateUpdateItemSpecWithDoubleAttributeIgnoreNulls(attributeUpdates, "longitude", location.getLatitude());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "standardName", location.getStandardName());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "status", location.getStatus());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "statusBy", location.getStatusBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "statusDateUtc", location.getStatusDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "createdBy", location.getCreatedBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "createdDateUtc", location.getCreatedDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "lastModifiedBy", location.getLastModifiedBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "lastModifiedDateUtc", location.getLastModifiedDateUtc());
        populateUpdateItemSpecWithLongAttributeIgnoreNulls(attributeUpdates, "version", location.getVersion());

        updateItemSpec.withAttributeUpdate(attributeUpdates);
        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public DeleteItemSpec buildDeleteItemSpec(Location location) {
        DeleteItemSpec deleteItemSpec = new DeleteItemSpec().withPrimaryKey("id", location.getId());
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
