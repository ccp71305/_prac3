package com.inttra.mercury.oceanschedules.process.commons.networkservices.participant;

import com.inttra.mercury.oceanschedules.process.commons.networkservices.participant.model.NetworkParticipant;

import java.util.List;

public interface NetworkParticipantService {
    String PATH_KEY = "networkParticipantPath";

    List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query);
}
