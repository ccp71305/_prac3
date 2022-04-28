package com.inttra.mercury.sharedAlias.service;

import com.inttra.mercury.sharedAlias.model.SharedAlias;
import com.inttra.mercury.sharedAlias.persistence.SharedAliasInttraRepository;

import javax.inject.Inject;

public class SharedAliasInttraService {

    private final SharedAliasInttraRepository sharedAliasInttraRepository;

    @Inject
    public SharedAliasInttraService(SharedAliasInttraRepository sharedAliasInttraRepository) {
        this.sharedAliasInttraRepository = sharedAliasInttraRepository;
    }

    public void saveSharedAlias(String sharedAlias, Boolean isDefaultSharedAlias, String carrierId,
                                String customerId, String userId) {

        deactiveAllSharedAliasForCarrierCustomerPair(sharedAlias, carrierId, customerId, userId);

        SharedAlias existingAlias = sharedAliasInttraRepository.getExistingAlias(sharedAlias, carrierId, customerId);
        if (existingAlias != null) {
            if (!isExistingSharedAliasActive(existingAlias)) {
                activateExistingSharedAlias(existingAlias, userId);
            }
        } else {
            createSharedAlias(sharedAlias, isDefaultSharedAlias, carrierId, customerId, userId);
        }

    }


    private void deactiveAllSharedAliasForCarrierCustomerPair(String sharedAlias, String carrierId, String customerId, String userId) {
        sharedAliasInttraRepository.deactiveAllSharedAliasForCarrierCustomerPair(sharedAlias, carrierId, customerId, userId);
    }


    private boolean isExistingSharedAliasActive(SharedAlias existingAlias) {
        return existingAlias.getActive() == 1;
    }


    private void activateExistingSharedAlias(SharedAlias existingAlias, String userId) {
        sharedAliasInttraRepository.activeSharedAlias(existingAlias, userId);
    }


    private void createSharedAlias(String sharedAlias, Boolean isDefaultSharedAlias, String carrierId, String customerId, String userId) {
        sharedAliasInttraRepository.createSharedAlias(sharedAlias, isDefaultSharedAlias, carrierId, customerId, userId);
    }

}
