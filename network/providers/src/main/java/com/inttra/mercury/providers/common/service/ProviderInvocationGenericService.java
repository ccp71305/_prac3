package com.inttra.mercury.providers.common.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserForAccess;

/**
 * Generic Implementation
 */
@Slf4j
public class ProviderInvocationGenericService {

    private ProviderInvocationDao dao;
    private NetworkParticipantReadService networkParticipantService;

    @Inject
    public ProviderInvocationGenericService(ProviderInvocationDao dao, NetworkParticipantReadService networkParticipantService) {
        this.dao = dao;
        this.networkParticipantService = networkParticipantService;
    }

    public List<ProviderInvocation> getInvocations(InttraPrincipal inttraPrincipal, @NotNull ProviderType providerType, int requestorNetworkParticipantId) {
        validateLoggedInUserForAccess(inttraPrincipal, requestorNetworkParticipantId,
                () -> networkParticipantService.getChildrenNetworkParticipantIds(inttraPrincipal.getNetworkParticipantId()));

        List<ProviderInvocation> providerInvocationList = dao.getProviderInvocations(providerType, requestorNetworkParticipantId);

        // Group by ProviderNetworkParticipantId
        Map<Integer, List<ProviderInvocation>> invocationGroupedByProviderNpId = providerInvocationList.stream().collect(Collectors.groupingBy(ProviderInvocation::getProviderNetworkParticipantId));

        // Sort (desc) by LastModified and Get latest One from each group.
        return invocationGroupedByProviderNpId.values().stream()
                .map(pInvocationList ->
                        pInvocationList.stream()
                                .sorted(Comparator.comparing(ProviderInvocation::getLastModifiedDate).reversed())
                                .findFirst()
                                .orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
