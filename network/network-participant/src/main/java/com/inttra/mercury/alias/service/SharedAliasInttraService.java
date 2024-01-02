package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.SharedAlias;
import com.inttra.mercury.alias.persistence.SharedAliasInttraRepository;

import jakarta.inject.Inject;
import java.math.BigDecimal;

public class SharedAliasInttraService {

    private final SharedAliasInttraRepository sharedAliasInttraRepository;

    @Inject
    public SharedAliasInttraService(SharedAliasInttraRepository sharedAliasInttraRepository) {
        this.sharedAliasInttraRepository = sharedAliasInttraRepository;
    }

    public void saveSharedAlias(String sharedAlias, Boolean isDefaultSharedAlias, String companyId,
                                String aliasForCompanyId, BigDecimal userId) {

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

        SharedAlias existingAlias = sharedAliasInttraRepository.getExistingAlias(sharedAlias, companyId, aliasForCompanyId);
        if(existingAlias == null) {
            createSharedAlias(sharedAlias, isDefaultSharedAlias, companyId, aliasForCompanyId, userId);
        }
        ensurePrime(sharedAlias, companyId, aliasForCompanyId, userId);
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

    public void deactivateSharedAlias(String companyId, String aliasForCompanyId, BigDecimal userId) {
        sharedAliasInttraRepository.deactivateSharedAlias(companyId, aliasForCompanyId, userId);
    }

    public boolean companyHasSharedAlias(String companyId, String sharedAlias) {
        return sharedAliasInttraRepository.getCompanySharedAliasCount(companyId, sharedAlias) > 0;
    }

}
