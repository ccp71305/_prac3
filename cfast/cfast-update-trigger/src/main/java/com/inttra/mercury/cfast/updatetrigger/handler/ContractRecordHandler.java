package com.inttra.mercury.cfast.updatetrigger.handler;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.model.Record;
import com.google.common.collect.Sets;
import com.inttra.mercury.cfast.updatetrigger.SourceTable;
import com.inttra.mercury.cfast.updatetrigger.handler.model.ContractItemAttribute;
import com.inttra.mercury.cfast.updatetrigger.handler.model.CustomerReference;
import com.inttra.mercury.cfast.updatetrigger.handler.model.ModifiedItem;
import com.inttra.mercury.cfast.updatetrigger.handler.repository.CustomerReferenceRepository;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import static com.inttra.mercury.cfast.updatetrigger.handler.ItemUtil.getCreatedItems;
import static com.inttra.mercury.cfast.updatetrigger.handler.ItemUtil.getModifiedItems;
import static com.inttra.mercury.cfast.updatetrigger.handler.ItemUtil.getRemovedItems;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;

public class ContractRecordHandler implements StreamRecordHandler {

    private static final Logger LOG = Logger.getLogger(ContractRecordHandler.class);

    private final CustomerReferenceRepository repository;

    public ContractRecordHandler(CustomerReferenceRepository repository) {
        this.repository = repository;
    }

    @Override
    public void handle(List<Record> records) {
        List<Item> createdContracts = getCreatedItems(records);
        List<Item> removedContracts = getRemovedItems(records);
        List<ModifiedItem> modifiedContracts = getModifiedItems(records);

        createdContracts.forEach(this::onCreate);
        removedContracts.forEach(this::onRemove);
        modifiedContracts.forEach(this::onModified);
    }

    @Override
    public void onModified(ModifiedItem modifiedItem) {
        String contractKey = modifiedItem.getNewItem().getString(ContractItemAttribute.CONTRACT_KEY);

        Set<String> oldKeys = getCustomerKeys(modifiedItem.getOldItem());
        Set<String> newKeys = getCustomerKeys(modifiedItem.getNewItem());

        Sets.SetView<String> notChangedKeys = Sets.intersection(oldKeys, newKeys);

        Sets.SetView<String> removedCustomerKeys = Sets.difference(oldKeys, notChangedKeys);
        Sets.SetView<String> addedCustomerKeys = Sets.difference(newKeys, notChangedKeys);

        removeRefs(contractKey, removedCustomerKeys);
        createRefs(contractKey, addedCustomerKeys);
    }

    @Override
    public void onCreate(Item createdItem) {
        Set<String> customerKeys = getCustomerKeys(createdItem);

        List<CustomerReference> references = customerKeys.stream().map(customerKey -> {
            String contractKey = createdItem.getString(ContractItemAttribute.CONTRACT_KEY);
            return CustomerReference.builder()
                    .customerId(customerKey)
                    .contractId(contractKey)
                    .build();
        }).collect(toList());

        repository.saveAll(references);
    }

    @Override
    public void onRemove(Item removedItem) {
        String contractKey = removedItem.getString(ContractItemAttribute.CONTRACT_KEY);
        List<CustomerReference> results = repository.findByContractId(contractKey);

        repository.deleteAll(results);
    }

    private Set<String> getCustomerKeys(Item item) {
        List<Map<String, Object>> commitments = item.getList(ContractItemAttribute.COMMITMENTS);
        return commitments.stream()
                .flatMap(commitment -> {
                    List<Map<String, Object>> customers = (List<Map<String, Object>>) commitment.get(ContractItemAttribute.CUSTOMERS);
                    String oldCustomer = (String) commitment.get(ContractItemAttribute.OLD_CUSTOMER_KEY);
                    if (customers != null && !customers.isEmpty()) {
                        return customers.stream().map(account -> (String) account.get(ContractItemAttribute.CUSTOMER_KEY));
                    } else if (StringUtils.isNotBlank(oldCustomer)) {
                        return Stream.of(oldCustomer);
                    }
                    return Stream.empty();
                })
                .filter(Objects::nonNull)
                .collect(toSet());
    }

    private void removeRefs(String contractKey, Set<String> removedCustomerKeys) {
        List<CustomerReference> references = findReferences(removedCustomerKeys, contractKey);
        repository.deleteAll(references);
    }

    private void createRefs(String contractKey, Set<String> addedCustomerKeys) {
        List<CustomerReference> references = addedCustomerKeys.stream()
                .map(customerKey -> CustomerReference.builder()
                        .customerId(customerKey)
                        .contractId(contractKey)
                        .build()).collect(toList());

        repository.saveAll(references);
    }

    private List<CustomerReference> findReferences(Set<String> customerKeySet, String contractKey) {
        List<CustomerReference> references = new ArrayList<>();
        for (String customerKey : customerKeySet) {
            references.addAll(repository.findByCustomerContract(contractKey, customerKey));
        }

        return references;
    }

    @Override
    public SourceTable getSourceTable() {
        return SourceTable.CONTRACT;
    }
}
