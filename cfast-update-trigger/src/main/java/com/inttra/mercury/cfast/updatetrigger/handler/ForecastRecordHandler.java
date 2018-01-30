package com.inttra.mercury.cfast.updatetrigger.handler;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.model.Record;
import com.inttra.mercury.cfast.updatetrigger.SourceTable;
import com.inttra.mercury.cfast.updatetrigger.handler.model.CustomerReference;
import com.inttra.mercury.cfast.updatetrigger.handler.model.ForecastItemAttribute;
import com.inttra.mercury.cfast.updatetrigger.handler.model.ModifiedItem;
import com.inttra.mercury.cfast.updatetrigger.handler.repository.CustomerReferenceRepository;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.cfast.updatetrigger.handler.ItemUtil.getCreatedItems;
import static com.inttra.mercury.cfast.updatetrigger.handler.ItemUtil.getModifiedItems;
import static com.inttra.mercury.cfast.updatetrigger.handler.ItemUtil.getRemovedItems;
import static com.inttra.mercury.cfast.updatetrigger.handler.model.ForecastItemAttribute.DETAILS;
import static com.inttra.mercury.cfast.updatetrigger.handler.model.ForecastItemAttribute.FORECAST_KEY;

public class ForecastRecordHandler implements StreamRecordHandler {

    private static final Logger LOG = Logger.getLogger(ForecastRecordHandler.class);

    private final CustomerReferenceRepository repository;

    public ForecastRecordHandler(CustomerReferenceRepository repository) {
        this.repository = repository;
    }

    public void handle(List<Record> records) {
        List<Item> createdForecasts = getCreatedItems(records);
        List<Item> removedForecasts = getRemovedItems(records);
        List<ModifiedItem> modifiedForecasts = getModifiedItems(records);

        createdForecasts.forEach(this::onCreate);
        removedForecasts.forEach(this::onRemove);
        modifiedForecasts.forEach(this::onModified);
    }

    @Override
    public void onModified(ModifiedItem modifiedItem) {
        Optional<String> oldCustomerKeyOptional = getCustomerKey(modifiedItem.getOldItem());
        Optional<String> newCustomerKeyOptional = getCustomerKey(modifiedItem.getNewItem());

        if (oldCustomerKeyOptional.isPresent() && newCustomerKeyOptional.isPresent()) {

            String oldCustomerKey = oldCustomerKeyOptional.get();
            String newCustomerKey = newCustomerKeyOptional.get();

            Optional<String> forecastKeyOptional = getForecastKey(modifiedItem.getNewItem());
            if (!StringUtils.equals(oldCustomerKey, newCustomerKey) && forecastKeyOptional.isPresent()) {
                String forecastKey = forecastKeyOptional.get();
                updateReference(forecastKey, newCustomerKey);
            }
        }
    }

    @Override
    public void onCreate(Item createdItem) {
        Optional<String> forecastKeyOptional = getForecastKey(createdItem);
        Optional<String> customerKeyOptional = getCustomerKey(createdItem);

        if (forecastKeyOptional.isPresent() && customerKeyOptional.isPresent()) {
            String forecastKey = forecastKeyOptional.get();
            String customerKey = customerKeyOptional.get();

            CustomerReference customerReference = CustomerReference.builder()
                    .customerId(customerKey)
                    .forecastId(forecastKey)
                    .build();

            repository.save(customerReference);
        }
    }

    @Override
    public void onRemove(Item removedItem) {
        Optional<String> forecastKeyOptional = getForecastKey(removedItem);
        if (forecastKeyOptional.isPresent()) {
            String forecastKey = forecastKeyOptional.get();
            List<CustomerReference> references = repository.findByForecastId(forecastKey);
            if (references.isEmpty()) {
                throw new RuntimeException(String.format("Unable to delete reference: forecastKey=%s", forecastKey));
            }

            repository.deleteAll(references);
        }

    }

    private Optional<String> getForecastKey(Item item) {
        return Optional.ofNullable(item.getString(FORECAST_KEY));
    }

    private Optional<String> getCustomerKey(Item item) {
        Map<String, Object> forecastDetails = item.getRawMap(DETAILS);
        if (forecastDetails == null) {
            return Optional.empty();
        }
        return Optional.ofNullable((String) forecastDetails.get(ForecastItemAttribute.CUSTOMER_KEY));
    }

    private void updateReference(String forecastKey, String customerKey) {
        List<CustomerReference> references = repository.findByForecastId(forecastKey);

        if (references.isEmpty()) {
            throw new RuntimeException(String.format("Unable to update reference: forecastKey=%s, customerKey=%s", forecastKey, customerKey));
        }

        references.forEach(ref -> ref.setCustomerId(customerKey));
        repository.saveAll(references);
    }

    @Override
    public SourceTable getSourceTable() {
        return SourceTable.FORECAST;
    }
}
