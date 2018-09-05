package com.inttra.mercury.cfast.dashboards.core;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;

import java.util.Map;

public class ItemConvertingConsumer<T> implements Subscriber<Map<String, AttributeValue>> {
    private final Subscriber<T> consumer;
    private DynamoDBMapperTableModel<T> tableModel;

    public ItemConvertingConsumer(Subscriber<T> consumer, DynamoDBMapperTableModel<T> tableModel) {
        this.consumer = consumer;
        this.tableModel = tableModel;
    }

    @Override
    public void onAdd(Map<String, AttributeValue> item) {
        T unconverted = tableModel.unconvert(item);
        consumer.onAdd(unconverted);
    }

    @Override
    public void onUpdate(Map<String, AttributeValue> oldItem, Map<String, AttributeValue> newItem) {
        T oldUnconverted = tableModel.unconvert(oldItem);
        T newUnconverted = tableModel.unconvert(newItem);
        consumer.onUpdate(oldUnconverted, newUnconverted);
    }

    @Override
    public void onRemove(Map<String, AttributeValue> removedItem) {
        T unconverted = tableModel.unconvert(removedItem);
        consumer.onRemove(unconverted);
    }
}
