package com.inttra.mercury.integrationprofileformat.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatInttraDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class SubscriptionIPFInttraService {

    private IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao;

    @Inject
    public SubscriptionIPFInttraService(IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao) {
        this.integrationProfileFormatInttraDao = integrationProfileFormatInttraDao;
    }

    public List<SubscriptionIPF> getIntegrationProfileFormatsByCompany(NetworkParticipant networkParticipant, int module) {
        List<SubscriptionIPF> subscriptionIPFList = new ArrayList<>();
        for(SubscriptionIPF sIPF:integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(networkParticipant.getInttraCompanyId(), module)){
            sIPF.setNetworkParticipantId(networkParticipant.getId());
            sIPF.setActive(true);
            sIPF.setParent(networkParticipant.getGlobalParentId() != null && networkParticipant.getGlobalParentId() == networkParticipant.getId());
            subscriptionIPFList.add(sIPF);
        }
        return subscriptionIPFList;
    }

    public List<SubscriptionIPF> getAllShippingInstructionIntegrationProfileFormats() {
        return integrationProfileFormatInttraDao.getAllShippingInstructionIntegrationProfileFormats();
    }
}
