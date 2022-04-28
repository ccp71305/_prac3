package com.inttra.mercury.sharedAlias.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.sharedAlias.model.SharedAlias;

import javax.inject.Inject;
import java.math.BigDecimal;

@Singleton
public class SharedAliasInttraRepository {

    private final SharedAliasInttraMapper mapper;

    @Inject
    public SharedAliasInttraRepository(SharedAliasInttraMapper mapper) {
        this.mapper = mapper;
    }


    public void deactiveAllSharedAliasForCarrierCustomerPair(String sharedAlias, String carrierId, String customerId, String userId) {
        mapper.updateSharedAlias(sharedAlias, carrierId, customerId, userId);
    }


    public SharedAlias getExistingAlias(String sharedAlias, String carrierId, String customerId) {
        return mapper.getExistingAlias(sharedAlias, carrierId, customerId);
    }

    public void activeSharedAlias(SharedAlias existingAlias, String userId) {
        mapper.activeSharedAlias(existingAlias.getId(), userId);
    }

    public void createSharedAlias(String sharedAlias, Boolean isDefaultSharedAlias, String carrierId, String customerId, String userId) {
        mapper.createSharedAlias(getAliasSequenceValue(), sharedAlias, isDefaultSharedAlias, carrierId, customerId, userId);
    }

    public BigDecimal getAliasSequenceValue() {
        return new BigDecimal(mapper.getNextAliasSequenceNumber());
    }
}
