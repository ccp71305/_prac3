package com.inttra.mercury.model.dynamodb.builder.country;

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
import com.inttra.mercury.model.country.Country;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Build Items/ Objects of type Country for Marshall/ Unmarshall using the Amazon Dynamo DB Document API
 * <p>
 */
public class CountryItemBuilder extends AbstractDynamoDBItemBuilder<Country> implements IDynamoDBItemBuilder<Country> {

    private static final String tableName = "Country";

    /**
     * {@inheritdoc}
     */
    @Override
    public Item buildItem(Country country) {
        //TODO: Look at generify through reflection
        Item item = new Item().withPrimaryKey("id", country.getId());
        populateItemWithDouble(item, "latitude", country.getLatitude());
        populateItemWithDouble(item, "longitude", country.getLongitude());
        populateItemWithString(item, "standardName", country.getStandardName());
        populateItemWithString(item, "status", country.getStatus());
        populateItemWithString(item, "statusBy", country.getStatusBy());
        populateItemWithDate(item, "statusDateUtc", country.getStatusDateUtc());
        populateItemWithString(item, "createdBy", country.getCreatedBy());
        populateItemWithDate(item, "createdDateUtc", country.getCreatedDateUtc());
        populateItemWithDate(item, "lastModifiedDateUtc", country.getLastModifiedDateUtc());
        populateItemWithString(item, "lastModifiedBy", country.getLastModifiedBy());
        populateItemWithString(item, "version", country.getVersion() != null ? country.getVersion().toString() : null);

        return item;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public Country buildObject(Item item) throws ParseException {
        Country country = new Country();
        if (item != null) {
            country.setId(item.getString("id"))
                    .setLatitude(!Strings.isNullOrEmpty(item.getString("latitude")) ? new Double(item.getString("latitude")) : null)
                    .setLongitude(!Strings.isNullOrEmpty(item.getString("longitude")) ? new Double(item.getString("longitude")) : null)
                    .setStandardName(item.getString("standardName"))
                    .setStatus(item.getString("status"))
                    .setStatusBy(item.getString("statusBy"))
                    .setStatusDateUtc(item.getString("statusDateUtc") != null ? formatStringToDate(item.getString("statusDateUtc")) : null)
                    .setCreatedBy(item.getString("createdBy"))
                    .setCreatedDateUtc(item.getString("createdDateUtc") != null ? formatStringToDate(item.getString("createdDateUtc")) : null)
                    .setLastModifiedBy(item.getString("lastModifiedBy"))
                    .setLastModifiedDateUtc(item.getString("lastModifiedDateUtc") != null ? formatStringToDate(item.getString("lastModifiedDateUtc")) : null)
                    .setVersion(!Strings.isNullOrEmpty(item.getString("version")) ? new Long(item.getString("version")) : null);
        }
        return country;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public GetItemSpec buildGetItemSpec(Country country) {
        GetItemSpec getItemSpec = null;
        if (!Strings.isNullOrEmpty(country.getId())) {
            getItemSpec = new GetItemSpec().withPrimaryKey("id", country.getId()).withConsistentRead(true);
        }
        return getItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public QuerySpec buildQuerySpec(Country country, Map<String, String> queryCondition, Map<String, String> filterCondition) {
        // TODO: Handle filterCondition
        return getQuerySpec(queryCondition);
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpec(Country country) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", country.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithDoubleAttribute(attributeUpdates, "latitude", country.getLatitude());
        populateUpdateItemSpecWithDoubleAttribute(attributeUpdates, "longitude", country.getLatitude());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "standardName", country.getStandardName());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "status", country.getStatus());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "statusBy", country.getStatusBy());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "statusDateUtc", country.getStatusDateUtc().toString());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "createdBy", country.getCreatedBy());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "createdDateUtc", country.getCreatedDateUtc().toString());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "lastModifiedBy", country.getLastModifiedBy());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "lastModifiedDateUtc", country.getLastModifiedDateUtc().toString());
        populateUpdateItemSpecWithLongAttribute(attributeUpdates, "version", country.getVersion());

        updateItemSpec.withAttributeUpdate(attributeUpdates);
        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpecIgnoreNulls(Country country) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", country.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithDoubleAttributeIgnoreNulls(attributeUpdates, "latitude", country.getLatitude());
        populateUpdateItemSpecWithDoubleAttributeIgnoreNulls(attributeUpdates, "longitude", country.getLatitude());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "standardName", country.getStandardName());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "status", country.getStatus());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "statusBy", country.getStatusBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "statusDateUtc", country.getStatusDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "createdBy", country.getCreatedBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "createdDateUtc", country.getCreatedDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "lastModifiedBy", country.getLastModifiedBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "lastModifiedDateUtc", country.getLastModifiedDateUtc());
        populateUpdateItemSpecWithLongAttributeIgnoreNulls(attributeUpdates, "version", country.getVersion());

        updateItemSpec.withAttributeUpdate(attributeUpdates);
        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public DeleteItemSpec buildDeleteItemSpec(Country country) {
        DeleteItemSpec deleteItemSpec = new DeleteItemSpec().withPrimaryKey("id", country.getId());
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
