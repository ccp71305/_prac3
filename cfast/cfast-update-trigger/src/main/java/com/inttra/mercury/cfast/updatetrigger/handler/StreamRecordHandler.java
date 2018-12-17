package com.inttra.mercury.cfast.updatetrigger.handler;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.model.Record;
import com.inttra.mercury.cfast.updatetrigger.SourceTable;
import com.inttra.mercury.cfast.updatetrigger.handler.model.ModifiedItem;

import java.util.List;

public interface StreamRecordHandler {

    void handle(List<Record> records);

    void onModified(ModifiedItem modifiedItem);

    void onCreate(Item createdItem);

    void onRemove(Item removedItem);

    SourceTable getSourceTable();
}
