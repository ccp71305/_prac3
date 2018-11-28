package com.inttra.mercury.aw.uploads.infrastructure.network;

import com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.NetworkParticipant;
import com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.NetworkParticipantNotFoundException;

public interface NetworkParticipantByCompanyIdClient {
    NetworkParticipant getNetworkParticipantByInttraCompanyId(Integer inttraCompanyId) throws NetworkParticipantNotFoundException;
}
