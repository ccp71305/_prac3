package com.inttra.mercury.model.networkparticipant;

import com.amazonaws.services.dynamodbv2.document.AttributeUpdate;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.spec.DeleteItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.document.spec.UpdateItemSpec;
import com.amazonaws.services.dynamodbv2.model.ReturnValue;
import com.google.common.base.Strings;
import com.inttra.mercury.model.IDynamoItemBuilder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Created by rnd001 on 2/13/2017.
 */
public class NetworkParticipantItemBuilder implements IDynamoItemBuilder<NetworkParticipant>{

    private String tableName = "NetworkParticipant";
    private SimpleDateFormat simpleDateFormat = new SimpleDateFormat("E MMM dd HH:mm:ss Z yyyy", Locale.ENGLISH);

    @Override
    public Item buildItem(NetworkParticipant networkParticipant) {
        Item item = new Item().withPrimaryKey("id", networkParticipant.getId());
        populateItemWithString(item,"type", networkParticipant.getType());
        populateItemWithString(item,"globalId", networkParticipant.getGlobalId());
        populateItemWithString(item,"name", networkParticipant.getName());
        populateItemWithString(item,"name1", networkParticipant.getName1());
        populateItemWithString(item,"name2", networkParticipant.getName2());
        populateItemWithString(item,"status", networkParticipant.getStatus());
        populateItemWithDate(item,"statusDateUtc", networkParticipant.getStatusDateUtc());
        populateItemWithDate(item,"createdDateUtc", networkParticipant.getCreatedDateUtc());
        populateItemWithString(item,"createdBy", networkParticipant.getCreatedBy());
        populateItemWithDate(item,"lastModifiedDateUtc", networkParticipant.getLastModifiedDateUtc());
        populateItemWithString(item,"lastModifiedBy", networkParticipant.getLastModifiedBy());
        populateItemWithString(item,"address.street1", networkParticipant.getAddress().getStreet1());
        //.withKeyComponent("address", this.address)
        populateItemWithString(item,"version", networkParticipant.getVersion() != null ? networkParticipant.getVersion().toString() : null);
        return item;
    }

    @Override
    public NetworkParticipant buildObject(Item item) throws ParseException {
        NetworkParticipant networkParticipant = null;
        if (item != null) {
            networkParticipant =  new NetworkParticipant()
                    .setId(item.getString("id"))
                    .setType(item.getString("type"))
                    .setGlobalId(item.getString("globalId"))
                    .setName(item.getString("name"))
                    .setName1(item.getString("name1"))
                    .setName2(item.getString("name2"))
                    .setStatus(item.getString("status"))
                    .setStatusDateUtc(item.getString("statusDateUtc") != null ? simpleDateFormat.parse(item.getString("statusDateUtc")) : null)
                    .setCreatedDateUtc(item.getString("createdDateUtc") != null ? simpleDateFormat.parse(item.getString("createdDateUtc")) : null)
                    .setCreatedBy(item.getString("createdBy"))
                    .setLastModifiedDateUtc(item.getString("createdDateUtc") != null ? simpleDateFormat.parse(item.getString("lastModifiedDateUtc")) : null)
                    .setLastModifiedBy(item.getString("lastModifiedBy"))
                    .setAddress(new Address().setStreet1(item.getString("address.street1")));
        }
        return networkParticipant;
    }

    @Override
    public GetItemSpec buildGetItemSpec(NetworkParticipant networkParticipant) {
        GetItemSpec getItemSpec = new GetItemSpec().withPrimaryKey("id", networkParticipant.getId()).withConsistentRead(true);
        return  getItemSpec;
    }

    @Override
    public UpdateItemSpec buildUpdateItemSpec(NetworkParticipant networkParticipant) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", networkParticipant.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithAttribute(attributeUpdates,"type", networkParticipant.getType());
        populateUpdateItemSpecWithAttribute(attributeUpdates,"globalId", networkParticipant.getGlobalId());
        populateUpdateItemSpecWithAttribute(attributeUpdates,"name", networkParticipant.getName());
        populateUpdateItemSpecWithAttribute(attributeUpdates,"name1", networkParticipant.getName1());
        populateUpdateItemSpecWithAttribute(attributeUpdates,"name2", networkParticipant.getName2());
        populateUpdateItemSpecWithAttribute(attributeUpdates,"status", networkParticipant.getStatus());
        populateUpdateItemSpecWithDateAttribute(attributeUpdates,"statusDateUtc", networkParticipant.getStatusDateUtc());
        populateUpdateItemSpecWithDateAttribute(attributeUpdates,"createdDateUtc", networkParticipant.getCreatedDateUtc());
        populateUpdateItemSpecWithAttribute(attributeUpdates,"createdBy", networkParticipant.getCreatedBy());
        populateUpdateItemSpecWithDateAttribute(attributeUpdates,"lastModifiedDateUtc", networkParticipant.getLastModifiedDateUtc());
        populateUpdateItemSpecWithAttribute(attributeUpdates,"lastModifiedBy", networkParticipant.getLastModifiedBy());
        if (networkParticipant.getAddress() != null) {
            populateUpdateItemSpecWithAttribute(attributeUpdates, "address.street1", networkParticipant.getAddress().getStreet1());
        }
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"version", networkParticipant.getVersion() != null ? networkParticipant.getVersion().toString() : null);

        updateItemSpec.withAttributeUpdate(attributeUpdates);

        return updateItemSpec;
    }

    @Override
    public UpdateItemSpec buildUpdateItemSpecIgnoreNulls(NetworkParticipant networkParticipant) {
        UpdateItemSpec updateItemSpec = new UpdateItemSpec();

        updateItemSpec.withPrimaryKey("id", networkParticipant.getId());
        updateItemSpec.withReturnValues(ReturnValue.ALL_NEW);

        List<AttributeUpdate> attributeUpdates = new ArrayList<AttributeUpdate>();

        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"type", networkParticipant.getType());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"globalId", networkParticipant.getGlobalId());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"name", networkParticipant.getName());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"name1", networkParticipant.getName1());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"name2", networkParticipant.getName2());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"status", networkParticipant.getStatus());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates,"statusDateUtc", networkParticipant.getStatusDateUtc());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates,"createdDateUtc", networkParticipant.getCreatedDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"createdBy", networkParticipant.getCreatedBy());
        populateUpdateItemSpecWithDateAttributeIgnoreNulls(attributeUpdates,"lastModifiedDateUtc", networkParticipant.getLastModifiedDateUtc());
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"lastModifiedBy", networkParticipant.getLastModifiedBy());
        if (networkParticipant.getAddress() != null) {
            populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates, "address.street1", networkParticipant.getAddress().getStreet1());
        }
        populateUpdateItemSpecWithAttributeIgnoreNulls(attributeUpdates,"version", networkParticipant.getVersion() != null ? networkParticipant.getVersion().toString() : null);

        updateItemSpec.withAttributeUpdate(attributeUpdates);

        return updateItemSpec;
    }

    @Override
    public DeleteItemSpec buildDeleteItemSpec(NetworkParticipant networkParticipant) {
        DeleteItemSpec deleteItemSpec = new DeleteItemSpec().withPrimaryKey("id", networkParticipant.getId());
        return deleteItemSpec;
    }


    @Override
    public String getTableName() {
        return this.tableName;
    }

    private Item populateItemWithString(Item item, String attribute, String value) {
        if (!Strings.isNullOrEmpty(value)) {
            item.withString(attribute, value);
        }
        return item;
    }

    private Item populateItemWithDate(Item item, String attribute, Date date) {
        if (date != null) {
            item.withString(attribute, date.toString());
        }
        return item;
    }

    private List<AttributeUpdate> populateUpdateItemSpecWithAttribute(List<AttributeUpdate> attributeUpdates, String attribute, String value) {
        if (!Strings.isNullOrEmpty(value)) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        } else {
            attributeUpdates.add(new AttributeUpdate(attribute).delete());
        }
        return attributeUpdates;
    }

    private List<AttributeUpdate> populateUpdateItemSpecWithAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, String value) {
        if (!Strings.isNullOrEmpty(value)) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value));
        }
        return attributeUpdates;
    }

    private List<AttributeUpdate> populateUpdateItemSpecWithDateAttribute(List<AttributeUpdate> attributeUpdates, String attribute, Date value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value.toString()));
        } else {
            attributeUpdates.add(new AttributeUpdate(attribute).delete());
        }
        return attributeUpdates;
    }

    private List<AttributeUpdate> populateUpdateItemSpecWithDateAttributeIgnoreNulls(List<AttributeUpdate> attributeUpdates, String attribute, Date value) {
        if (value != null) {
            attributeUpdates.add(new AttributeUpdate(attribute).put(value.toString()));
        }
        return attributeUpdates;
    }


    private GetItemSpec populateGetItemSpecWithString(GetItemSpec itemSpec, String attribute, String value) {
        if (!Strings.isNullOrEmpty(value)) {
        }
        return itemSpec;
    }


}
