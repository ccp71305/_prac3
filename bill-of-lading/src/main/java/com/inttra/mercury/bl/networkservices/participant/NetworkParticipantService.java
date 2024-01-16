package com.inttra.mercury.bl.networkservices.participant;

import com.inttra.mercury.bl.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.bl.networkservices.participant.model.ParticipantHierarchy;

import java.util.List;
import java.util.Optional;

public interface NetworkParticipantService {

    List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query);

    Optional<NetworkParticipant> getByNetworkParticipantId(int networkParticipantId);

    Optional<NetworkParticipant> getByScacCode(String scacCode);

    Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId);

    List<NetworkParticipant> getParticipantsByParentId(Integer networkParticipantId);

    List<NetworkParticipant> getOrganizations(String inttraCompanyId);

    Optional<List<ParticipantHierarchy>> getAllChildren(String inttraCompanyId);

}
