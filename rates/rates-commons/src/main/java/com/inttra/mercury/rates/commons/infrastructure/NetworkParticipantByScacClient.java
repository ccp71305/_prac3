package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;

public interface NetworkParticipantByScacClient {

    NetworkParticipant getNetworkParticipantByScac(String scac) throws NetworkParticipantNotFoundException;
}
