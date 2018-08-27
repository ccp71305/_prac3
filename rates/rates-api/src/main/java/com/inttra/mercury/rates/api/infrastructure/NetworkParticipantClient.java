package com.inttra.mercury.rates.api.infrastructure;

import com.inttra.mercury.rates.api.infrastructure.external.NetworkParticipant;

import java.util.Optional;

public interface NetworkParticipantClient {

    Optional<NetworkParticipant> getNetworkParticipantByInttraCompanyId(Integer inttraCompanyId);

    Optional<NetworkParticipant> findNetworkParticipantByScac(String scac);
}
