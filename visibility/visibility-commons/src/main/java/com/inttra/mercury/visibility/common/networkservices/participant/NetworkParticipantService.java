package com.inttra.mercury.visibility.common.networkservices.participant;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Entitlement;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;

import java.util.List;
import java.util.Optional;

@ImplementedBy(NetworkParticipantServiceImpl.class)
public interface NetworkParticipantService {

    List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query);

    Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId);

    Optional<NetworkParticipant> getByGlobalId(String globalId);

    Optional<NetworkParticipant> getById(int id);

    Optional<NetworkParticipant> getByScacCode(String scacCode);

    List<Entitlement> getEntitlements(int id);
}
