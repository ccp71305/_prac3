package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastToReactorStreamer;
import com.inttra.mercury.cfast.dashboards.framework.EventConsumer;
import com.inttra.mercury.cfast.ddbmodel.Allocation;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.TypedEntity;

import java.util.Map;

@Singleton
public class TypedEntityConvertingConsumer implements EventConsumer<Map<String, AttributeValue>> {
    public static final String ENTITY_TYPE = "distinguishedName";
    private final EventConsumer<Forecast> forecastConsumer;
    private final DynamoDBMapperTableModel<Forecast> forecastModel;
    private final EventConsumer<Allocation> allocationConsumer;
    private final DynamoDBMapperTableModel<Allocation> allocationModel;

    @Inject
    public TypedEntityConvertingConsumer(ForecastToReactorStreamer forecastConsumer, DynamoDBMapperTableModel<Forecast> forecastModel,
                                         AllocationToReactorStreamer allocationConsumer, DynamoDBMapperTableModel<Allocation> allocationModel) {
        this.forecastConsumer = forecastConsumer;
        this.forecastModel = forecastModel;
        this.allocationConsumer = allocationConsumer;
        this.allocationModel = allocationModel;
    }
    @Override
    public void onAdd(Map<String, AttributeValue> item) {
        final String type = item.get(ENTITY_TYPE).getS();
        if (TypedEntity.ALLOCATION_ENTITY_TYPE.equals(type)) {
            allocationConsumer.onAdd(allocationModel.unconvert(item));
        } else if (TypedEntity.MAIN_ENTITY_TYPE.equals(type)) {
            forecastConsumer.onAdd(forecastModel.unconvert(item));
        }
    }

    @Override
    public void onUpdate(Map<String, AttributeValue> oldItem, Map<String, AttributeValue> newItem) {
        final String type = oldItem.get(ENTITY_TYPE).getS();
        if (TypedEntity.ALLOCATION_ENTITY_TYPE.equals(type)) {
            allocationConsumer.onUpdate(allocationModel.unconvert(oldItem), allocationModel.unconvert(newItem));
        } else if (TypedEntity.MAIN_ENTITY_TYPE.equals(type)) {
            forecastConsumer.onUpdate(forecastModel.unconvert(oldItem), forecastModel.unconvert(newItem));
        }
    }

    @Override
    public void onRemove(Map<String, AttributeValue> removedItem) {
        final String type = removedItem.get(ENTITY_TYPE).getS();
        if (TypedEntity.ALLOCATION_ENTITY_TYPE.equals(type)) {
            allocationConsumer.onRemove(allocationModel.unconvert(removedItem));
        } else if (TypedEntity.MAIN_ENTITY_TYPE.equals(type)) {
            forecastConsumer.onRemove(forecastModel.unconvert(removedItem));
        }
    }
}
