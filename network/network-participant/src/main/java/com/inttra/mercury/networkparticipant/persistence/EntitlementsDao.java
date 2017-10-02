package com.inttra.mercury.networkparticipant.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;

import java.util.List;

public class EntitlementsDao {

    @Inject
    private NetworkParticipantEntitlementsMapper mapper;

    public List<Entitlement> getEntitlements(int networkParticipantId) {
        return mapper.getEntitlements(networkParticipantId);
    }

}
