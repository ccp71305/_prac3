package com.inttra.mercury.rates.commons.infrastructure.tenancy;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContextFactory;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;

import java.security.Principal;

@Singleton
public class NetworkRateOwnerContextFactory implements RateOwnerContextFactory {
    private final NetworkParticipantByCompanyIdClient networkParticipantByCompanyIdClient;

    @Inject
    public NetworkRateOwnerContextFactory(NetworkParticipantByCompanyIdClient networkParticipantByCompanyIdClient) {
        this.networkParticipantByCompanyIdClient = networkParticipantByCompanyIdClient;
    }

    @Override
    public RateOwnerContext createContext(Principal userPrincipal) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) userPrincipal;
        try {
            NetworkParticipant participant = networkParticipantByCompanyIdClient
                    .getNetworkParticipantByInttraCompanyId(inttraPrincipal.getCompanyId());
            int globalParticipantId = getGlobalParticipantId(participant);
            return GlobalRateOwnerContext.builder()
                    .globalRateOwnerId(globalParticipantId)
                    .build();
        } catch (NetworkParticipantNotFoundException e) {
            throw new UnableObtainRateOwnerContextException(inttraPrincipal.getCompanyId());
        }
    }

    @Override
    public RateOwnerContext createContext(RateOwner rateOwner) {
        return GlobalRateOwnerContext.builder()
                .globalRateOwnerId(rateOwner.getGlobalParentId())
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
