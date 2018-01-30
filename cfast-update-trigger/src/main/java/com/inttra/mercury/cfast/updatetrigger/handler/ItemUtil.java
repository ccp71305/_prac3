package com.inttra.mercury.cfast.updatetrigger.handler;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.internal.InternalUtils;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.dynamodbv2.model.Record;
import com.inttra.mercury.cfast.updatetrigger.handler.model.ModifiedItem;

import java.util.List;
import java.util.Map;

import static com.amazonaws.services.dynamodbv2.document.internal.InternalUtils.toSimpleMapValue;
import static java.util.stream.Collectors.toList;

public class ItemUtil {

    public static List<Item> getCreatedItems(List<Record> records) {
        List<Map<String, AttributeValue>> rawRecords = records.stream()
                .filter(record -> record.getEventName().equals(OperationType.INSERT.toString()))
                .map(record -> record.getDynamodb().getNewImage())
                .collect(toList());
        return InternalUtils.toItemList(rawRecords);
    }

    public static List<Item> getRemovedItems(List<Record> records) {
        List<Map<String, AttributeValue>> rawRecords = records.stream()
                .filter(record -> record.getEventName().equals(OperationType.REMOVE.toString()))
                .map(record -> record.getDynamodb().getOldImage())
                .collect(toList());
        return InternalUtils.toItemList(rawRecords);
    }

    public static List<ModifiedItem> getModifiedItems(List<Record> records) {
        return records.stream()
                .filter(record -> record.getEventName().equals(OperationType.MODIFY.toString()))
                .map(record -> new ModifiedItem(Item.fromMap(toSimpleMapValue(record.getDynamodb().getOldImage())),
                        Item.fromMap(toSimpleMapValue(record.getDynamodb().getNewImage()))
                )).collect(toList());
    }
}
