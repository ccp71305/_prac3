package com.inttra.atlantida.network.participant;

public interface NetworkParticipantByCompanyIdClient {

    NetworkParticipant getNetworkParticipantByInttraCompanyId(Integer inttraCompanyId) throws NetworkParticipantNotFoundException;
}
