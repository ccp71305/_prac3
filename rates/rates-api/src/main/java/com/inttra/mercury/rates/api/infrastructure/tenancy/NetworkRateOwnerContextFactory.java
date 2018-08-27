package com.inttra.mercury.rates.api.infrastructure.tenancy;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.api.infrastructure.NetworkParticipantClient;
import com.inttra.mercury.rates.api.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.api.infrastructure.RateOwnerContextFactory;
import com.inttra.mercury.rates.api.infrastructure.external.NetworkParticipant;

import java.security.Principal;
import java.util.Optional;

@Singleton
public class NetworkRateOwnerContextFactory implements RateOwnerContextFactory {
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public NetworkRateOwnerContextFactory(NetworkParticipantClient networkParticipantClient) {
        this.networkParticipantClient = networkParticipantClient;
    }

    @Override
    public RateOwnerContext createContext(Principal userPrincipal) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) userPrincipal;
        Optional<NetworkParticipant> networkParticipantOptional = networkParticipantClient
                .getNetworkParticipantByInttraCompanyId(inttraPrincipal.getCompanyId());

        NetworkParticipant participant = networkParticipantOptional
                .orElseThrow(() -> new UnableObtainRateOwnerContextException(inttraPrincipal.getCompanyId()));
        int globalParticipantId = getGlobalParticipantId(participant);

        return GlobalRateOwnerContext.builder()
                .globalRateOwnerId(globalParticipantId)
                .build();
    }

    private int getGlobalParticipantId(NetworkParticipant networkParticipant) {
        final Integer globalParentId = networkParticipant.getGlobalParentId();
        return globalParentId != null ? globalParentId : networkParticipant.getId();
    }

    public static class UnableObtainRateOwnerContextException extends RuntimeException {
        public UnableObtainRateOwnerContextException(Integer inttraCompanyId) {
            super("Unable to obtain rate owner context with companyId=" + inttraCompanyId);
        }
    }
}
