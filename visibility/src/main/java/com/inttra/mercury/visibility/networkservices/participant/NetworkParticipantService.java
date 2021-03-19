package com.inttra.mercury.visibility.networkservices.participant;


import com.inttra.mercury.visibility.networkservices.participant.model.NetworkParticipant;

import java.util.List;
import java.util.Optional;

public interface NetworkParticipantService {

    List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query);

    Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId);

    Optional<NetworkParticipant> getByGlobalId(String globalId);
}
