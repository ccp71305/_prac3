package com.inttra.mercury.booking.networkservices.participant;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;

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
