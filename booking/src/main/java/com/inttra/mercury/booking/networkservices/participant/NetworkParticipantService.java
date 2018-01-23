package com.inttra.mercury.booking.networkservices.participant;

import com.inttra.mercury.booking.networkservices.participant.model.NetworkParticipant;

import java.util.List;

public interface NetworkParticipantService {
    String PATH_KEY = "networkParticipantPath";

    List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query);
}
