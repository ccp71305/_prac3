package com.inttra.mercury.alias.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.SharedAlias;

import jakarta.inject.Inject;
import java.math.BigDecimal;

@Singleton
public class SharedAliasInttraRepository {

    private final SharedAliasInttraMapper mapper;

    @Inject
    public SharedAliasInttraRepository(SharedAliasInttraMapper mapper) {
        this.mapper = mapper;
    }


    public void deactivateAllSharedAliasForCarrierCustomerPair(String companyId, String aliasForCompanyId, BigDecimal userId) {
        mapper.deActivateAllAliasForGivenPair(companyId, aliasForCompanyId, userId);
    }

    public void activateSharedAliasForGivenCompanyPair(String sharedAlias, String companyId, String aliasForCompanyId, BigDecimal userId) {
        mapper.activateAllAliasForGivenPair(sharedAlias, companyId, aliasForCompanyId, userId);
    }


    public SharedAlias getExistingAlias(String sharedAlias, String companyId, String aliasForCompanyId) {
        return mapper.getExistingAlias(sharedAlias, companyId, aliasForCompanyId);
    }


    public void createSharedAlias(String sharedAlias, Boolean isDefaultSharedAlias, String companyId, String aliasForCompanyId, BigDecimal userId) {
        mapper.createSharedAlias(getAliasSequenceValue(), sharedAlias, isDefaultSharedAlias, companyId, aliasForCompanyId, userId);
    }

    public BigDecimal getAliasSequenceValue() {
        return new BigDecimal(mapper.getNextAliasSequenceNumber());
    }

    public void deactivateSharedAlias(String companyId, String aliasForCompanyId, BigDecimal userId) {
        mapper.deactivateSharedAlias(companyId, aliasForCompanyId, userId);
    }

    public int getCompanySharedAliasCount(String companyId, String sharedAlias) {
        return mapper.getCompanySharedAliasCount(companyId, sharedAlias);
    }
}
