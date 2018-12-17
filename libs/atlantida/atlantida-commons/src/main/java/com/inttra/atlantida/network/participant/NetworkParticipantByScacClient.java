package com.inttra.atlantida.network.participant;

public interface NetworkParticipantByScacClient {

    NetworkParticipant getNetworkParticipantByScac(String scac) throws NetworkParticipantNotFoundException;
}
