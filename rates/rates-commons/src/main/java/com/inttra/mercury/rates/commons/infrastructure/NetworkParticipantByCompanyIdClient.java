package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.infrastructure.external.NetworkParticipant;

import java.util.Optional;

public interface NetworkParticipantByCompanyIdClient {

    Optional<NetworkParticipant> getNetworkParticipantByInttraCompanyId(Integer inttraCompanyId);
}
