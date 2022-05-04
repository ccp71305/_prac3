package com.inttra.mercury.sharedAlias.service;

import com.inttra.mercury.sharedAlias.model.SharedAlias;
import com.inttra.mercury.sharedAlias.persistence.SharedAliasInttraRepository;

import javax.inject.Inject;
import java.math.BigDecimal;

public class SharedAliasInttraService {

    private final SharedAliasInttraRepository sharedAliasInttraRepository;

    @Inject
    public SharedAliasInttraService(SharedAliasInttraRepository sharedAliasInttraRepository) {
        this.sharedAliasInttraRepository = sharedAliasInttraRepository;
    }

    public void saveSharedAlias(String sharedAlias, Boolean isDefaultSharedAlias, String carrierId,
                                String customerId, BigDecimal userId) {

        /**
         * Existing ShareAlias
         *       Deactivate existing Alias (all)
         *       Activate requested alias for existing pair
         */


        /**
         * New ShareAlias
         *      Deactivate all existing Alias for this pair
         *      Create & activate new Share Alias for this pair
         */

        SharedAlias existingAlias = sharedAliasInttraRepository.getExistingAlias(sharedAlias, carrierId, customerId);
        if(existingAlias == null) {
            createSharedAlias(sharedAlias, isDefaultSharedAlias, carrierId, customerId, userId);
        }
        ensurePrime(sharedAlias, carrierId, customerId, userId);
    }


    /**
     * Ensure only one Shared Alias is active for the given company pair
     * @param sharedAlias
     * @param carrierId
     * @param customerId
     * @param userId
     */
    private void ensurePrime(String sharedAlias, String carrierId, String customerId, BigDecimal userId) {
        sharedAliasInttraRepository.deactivateAllSharedAliasForCarrierCustomerPair(carrierId, customerId, userId);
        sharedAliasInttraRepository.activateSharedAliasForGivenCompanyPair(sharedAlias, carrierId, customerId, userId);
    }

    private void createSharedAlias(String sharedAlias, Boolean isDefaultSharedAlias, String carrierId, String customerId, BigDecimal userId) {
        sharedAliasInttraRepository.createSharedAlias(sharedAlias, isDefaultSharedAlias, carrierId, customerId, userId);
    }

}
