package com.inttra.mercury.booking.networkservices.participant;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;

import java.util.List;

public interface NetworkParticipantService {
    String PATH_KEY = "networkParticipantPath";

    List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query);
}
