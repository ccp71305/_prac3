package com.inttra.mercury.entitlements.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;

import java.util.List;

public class EntitlementsDao {

    @Inject
    private EntitlementsMapper mapper;

    public List<Entitlement> getEntitlements(int networkParticipantId) {
        return mapper.getEntitlements(networkParticipantId);
    }

    public List<Entitlement> getEntitlements(String inttraCompanyId) {
        return mapper.getEntitlementsForCompany(inttraCompanyId);
    }

    public List<Entitlement> getAllEntitlements() {
        return mapper.getAllEntitlements();
    }

    public boolean isCompanyEBillOfLadingProvider(Integer inttraCompanyId) {
      return mapper.isCompanyEBillOfLadingProvider(inttraCompanyId) == 1;
    }
}
