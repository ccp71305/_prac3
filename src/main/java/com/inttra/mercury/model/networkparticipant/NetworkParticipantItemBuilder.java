package com.inttra.mercury.model.networkparticipant;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.google.common.base.Strings;
import com.inttra.mercury.model.IDynamoItemBuilder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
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
        return new NetworkParticipant()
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

    @Override
    public GetItemSpec buildGetItemSpec(NetworkParticipant networkParticipant) {
        return new GetItemSpec().withPrimaryKey("id", networkParticipant.getId());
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

}
