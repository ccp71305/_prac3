package com.inttra.mercury.providers.common.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import java.util.List;

import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserForReadAccess;

/**
 * Generic Implementation
 */
@Slf4j
public class ProviderInvocationGenericService {

    private ProviderInvocationDao dao;
    private NetworkParticipantService networkParticipantService;

    @Inject
    public ProviderInvocationGenericService(ProviderInvocationDao dao, NetworkParticipantService networkParticipantService) {
        this.dao = dao;
        this.networkParticipantService = networkParticipantService;
    }

    public List<ProviderInvocation> getInvocations(InttraPrincipal inttraPrincipal, @NotNull ProviderType providerType, int requestorNetworkParticipantId) {
        validateLoggedInUserForReadAccess(inttraPrincipal, requestorNetworkParticipantId,
                () -> networkParticipantService.getChildrenNetworkParticipantIds(inttraPrincipal.getNetworkParticipantId()));

        return dao.getProviderInvocations(providerType, requestorNetworkParticipantId);
    }

}
