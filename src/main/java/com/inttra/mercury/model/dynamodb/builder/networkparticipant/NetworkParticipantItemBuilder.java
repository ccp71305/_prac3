package com.inttra.mercury.model.dynamodb.builder.networkparticipant;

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
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * NetworkParticipantItemBuilder
 * Build Items/ Objects of type NetworkParticipant for Marshall/ Unmarshall using the Amazon Dynamo DB Document API
 * Created by rnd001 on 2/13/2017.
 */
public class NetworkParticipantItemBuilder extends AbstractDynamoDBItemBuilder<NetworkParticipant> implements IDynamoDBItemBuilder<NetworkParticipant> {

    private String tableName = "NetworkParticipant";

    /**
     * {@inheritdoc}
     */
    @Override
    public String getTableName() {
        return tableName;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public Item buildItem(NetworkParticipant networkParticipant) {
        Item item = new Item().withPrimaryKey("id", networkParticipant.getId());

        populateItemWithString(item, "type", networkParticipant.getType());
        populateItemWithString(item, "globalId", networkParticipant.getGlobalId());
        populateItemWithString(item, "name", networkParticipant.getName());
        populateItemWithString(item, "name1", networkParticipant.getName1());
        populateItemWithString(item, "name2", networkParticipant.getName2());
        populateItemWithString(item, "status", networkParticipant.getStatus());
        populateItemWithDate(item, "statusDateUtc", networkParticipant.getStatusDateUtc());
        populateItemWithDate(item, "createdDateUtc", networkParticipant.getCreatedDateUtc());
        populateItemWithString(item, "createdBy", networkParticipant.getCreatedBy());
        populateItemWithDate(item, "lastModifiedDateUtc", networkParticipant.getLastModifiedDateUtc());
        populateItemWithString(item, "lastModifiedBy", networkParticipant.getLastModifiedBy());

        populateItemWithString(item, "address.type", networkParticipant.getAddress().getType());
        populateItemWithString(item, "address.street1", networkParticipant.getAddress().getStreet1());
        populateItemWithString(item, "address.street2", networkParticipant.getAddress().getStreet2());
        populateItemWithString(item, "address.street3", networkParticipant.getAddress().getStreet3());
        populateItemWithString(item, "address.street4", networkParticipant.getAddress().getStreet4());
        populateItemWithString(item, "address.city", networkParticipant.getAddress().getCity());
        populateItemWithString(item, "address.subdivision", networkParticipant.getAddress().getSubdivision());
        populateItemWithString(item, "address.country", networkParticipant.getAddress().getCountry());
        populateItemWithString(item, "address.latitude", networkParticipant.getAddress().getLatitude());
        populateItemWithString(item, "address.longitude", networkParticipant.getAddress().getLongitude());
        populateItemWithString(item, "address.geoLocationId", networkParticipant.getAddress().getGeoLocationId());
        populateItemWithString(item, "address.url", networkParticipant.getAddress().getUrl());
        populateItemWithString(item, "address.createdBy", networkParticipant.getAddress().getCreatedBy());
        populateItemWithString(item, "address.lastModifiedBy", networkParticipant.getAddress().getLastModifiedBy());
        populateItemWithDate(item, "address.createdDateUtc", networkParticipant.getAddress().getCreatedDateUtc());
        populateItemWithDate(item, "address.lastModifiedDateUtc", networkParticipant.getAddress().getLastModifiedDateUtc());

        populateItemWithString(item, "version", networkParticipant.getVersion() != null ? networkParticipant.getVersion().toString() : null);
        return item;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public NetworkParticipant buildObject(Item item) throws ParseException {
        NetworkParticipant networkParticipant = null;
        if (item != null) {

            Address address = new Address();
            address.setType(item.getString("address.type"));
            address.setStreet1(item.getString("address.street1"));
            address.setStreet2(item.getString("address.street2"));
            address.setStreet3(item.getString("address.street3"));
            address.setStreet4(item.getString("address.street4"));
            address.setCity(item.getString("address.city"));
            address.setSubdivision(item.getString("address.subdivision"));
            address.setCountry(item.getString("address.country"));
            address.setLatitude(item.getString("address.latitude"));
            address.setLongitude(item.getString("address.longitude"));
            address.setGeoLocationId(item.getString("address.geoLocationId"));
            address.setUrl(item.getString("address.url"));
            address.setCreatedBy(item.getString("address.createdBy"));
            address.setLastModifiedBy(item.getString("address.lastModifiedBy"));
            address.setCreatedDateUtc(item.getString("createdDateUtc") != null ? formatStringToDate(item.getString("createdDateUtc")) : null);
            address.setLastModifiedDateUtc(item.getString("lastModifiedDateUtc") != null ? formatStringToDate(item.getString("lastModifiedDateUtc")) : null);


            networkParticipant = new NetworkParticipant()
                    .setId(item.getString("id"))
                    .setType(item.getString("type"))
                    .setGlobalId(item.getString("globalId"))
                    .setName(item.getString("name"))
                    .setName1(item.getString("name1"))
                    .setName2(item.getString("name2"))
                    .setStatus(item.getString("status"))
                    .setCreatedBy(item.getString("createdBy"))
                    .setLastModifiedBy(item.getString("lastModifiedBy"))
                    .setStatusDateUtc(item.getString("statusDateUtc") != null ? formatStringToDate(item.getString("statusDateUtc")) : null)
                    .setCreatedDateUtc(item.getString("createdDateUtc") != null ? formatStringToDate(item.getString("createdDateUtc")) : null)
                    .setLastModifiedDateUtc(item.getString("lastModifiedDateUtc") != null ? formatStringToDate(item.getString("lastModifiedDateUtc")) : null)
                    .setVersion(!Strings.isNullOrEmpty(item.getString("version")) ? new Long(item.getString("version")) : null)
                    .setAddress(address);
        }
        return networkParticipant;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public GetItemSpec buildGetItemSpec(NetworkParticipant networkParticipant) {
        GetItemSpec getItemSpec = new GetItemSpec().withPrimaryKey("id", networkParticipant.getId()).withConsistentRead(true);
        return getItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public QuerySpec buildQuerySpec(NetworkParticipant networkParticipant, Map<String, String> queryCondition, Map<String, String> filterCondition) {
        return null;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpec(NetworkParticipant networkParticipant) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", networkParticipant.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithAttribute(attributeUpdates, "type", networkParticipant.getType());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "globalId", networkParticipant.getGlobalId());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "name", networkParticipant.getName());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "name1", networkParticipant.getName1());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "name2", networkParticipant.getName2());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "status", networkParticipant.getStatus());
        populateUpdateItemSpecWithDateAttribute(attributeUpdates, "statusDateUtc", networkParticipant.getStatusDateUtc());
        populateUpdateItemSpecWithDateAttribute(attributeUpdates, "createdDateUtc", networkParticipant.getCreatedDateUtc());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "createdBy", networkParticipant.getCreatedBy());
        populateUpdateItemSpecWithDateAttribute(attributeUpdates, "lastModifiedDateUtc", networkParticipant.getLastModifiedDateUtc());
        populateUpdateItemSpecWithAttribute(attributeUpdates, "lastModifiedBy", networkParticipant.getLastModifiedBy());
        if (networkParticipant.getAddress() != null) {
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.type", networkParticipant.getAddress().getType());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.street1", networkParticipant.getAddress().getStreet1());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.street2", networkParticipant.getAddress().getStreet2());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.street3", networkParticipant.getAddress().getStreet3());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.street4", networkParticipant.getAddress().getStreet4());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.city", networkParticipant.getAddress().getCity());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.subdivision", networkParticipant.getAddress().getSubdivision());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.country", networkParticipant.getAddress().getCountry());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.latitude", networkParticipant.getAddress().getLatitude());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.longitude", networkParticipant.getAddress().getLongitude());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.geoLocationId", networkParticipant.getAddress().getGeoLocationId());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.url", networkParticipant.getAddress().getUrl());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.createdBy", networkParticipant.getAddress().getCreatedBy());
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.lastModifiedBy", networkParticipant.getAddress().getLastModifiedBy());
            populateUpdateItemSpecWithDateAttribute(attributeUpdates, "address.createdDateUtc", networkParticipant.getAddress().getCreatedDateUtc());
            populateUpdateItemSpecWithDateAttribute(attributeUpdates, "address.lastModifiedDateUtc", networkParticipant.getAddress().getLastModifiedDateUtc());
        }
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "version", networkParticipant.getVersion() != null ? networkParticipant.getVersion().toString() : null);

        updateItemSpec.withAttributeUpdate(attributeUpdates);

        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public UpdateItemSpec buildUpdateItemSpecIgnoreNulls(NetworkParticipant networkParticipant) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", networkParticipant.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "type", networkParticipant.getType());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "globalId", networkParticipant.getGlobalId());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "name", networkParticipant.getName());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "name1", networkParticipant.getName1());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "name2", networkParticipant.getName2());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "status", networkParticipant.getStatus());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "statusDateUtc", networkParticipant.getStatusDateUtc());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "createdDateUtc", networkParticipant.getCreatedDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "createdBy", networkParticipant.getCreatedBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "lastModifiedDateUtc", networkParticipant.getLastModifiedDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "lastModifiedBy", networkParticipant.getLastModifiedBy());
        if (networkParticipant.getAddress() != null) {
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.type", networkParticipant.getAddress().getType());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.street1", networkParticipant.getAddress().getStreet1());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.street2", networkParticipant.getAddress().getStreet2());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.street3", networkParticipant.getAddress().getStreet3());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.street4", networkParticipant.getAddress().getStreet4());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.city", networkParticipant.getAddress().getCity());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.subdivision", networkParticipant.getAddress().getSubdivision());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.country", networkParticipant.getAddress().getCountry());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.latitude", networkParticipant.getAddress().getLatitude());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.longitude", networkParticipant.getAddress().getLongitude());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.geoLocationId", networkParticipant.getAddress().getGeoLocationId());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.url", networkParticipant.getAddress().getUrl());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.createdBy", networkParticipant.getAddress().getCreatedBy());
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.lastModifiedBy", networkParticipant.getAddress().getLastModifiedBy());
            populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "address.createdDateUtc", networkParticipant.getAddress().getCreatedDateUtc());
            populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates, "address.lastModifiedDateUtc", networkParticipant.getAddress().getLastModifiedDateUtc());
        }
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "version", networkParticipant.getVersion() != null ? networkParticipant.getVersion().toString() : null);

        updateItemSpec.withAttributeUpdate(attributeUpdates);

        return updateItemSpec;
    }

    /**
     * {@inheritdoc}
     */
    @Override
    public DeleteItemSpec buildDeleteItemSpec(NetworkParticipant networkParticipant) {
        DeleteItemSpec deleteItemSpec = new DeleteItemSpec().withPrimaryKey("id", networkParticipant.getId());
        return deleteItemSpec;
    }

    private String formatDatetoString(Date d) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("E MMM dd HH:mm:ss Z yyyy", Locale.ENGLISH);
        return simpleDateFormat.format(d);
    }

    private Date formatStringToDate(String d) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("E MMM dd HH:mm:ss Z yyyy", Locale.ENGLISH);
        try {
            return simpleDateFormat.parse(d);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
            //TODO: Handle exceptions
        }
    }


}
