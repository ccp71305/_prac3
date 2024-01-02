package com.inttra.mercury.providers.common.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderIdentifierType;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderRequest;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.model.status.DefaultStatus;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.common.utils.Constants;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserForAccess;

@Slf4j
public class ProviderService {

    private static final String SPLIT_CHAR = "\\|";

    private Map<String, ProviderInvocationService> providerTypeProviderInvocationServiceMap;
    private ProviderInvocationDao dao;
    private NetworkParticipantReadService networkParticipantService;

    @Inject
    public ProviderService(Map<String, ProviderInvocationService> providerTypeProviderInvocationServiceMap,
                           ProviderInvocationDao dao,
                           NetworkParticipantReadService networkParticipantService) {
        this.providerTypeProviderInvocationServiceMap = providerTypeProviderInvocationServiceMap;
        this.dao = dao;
        this.networkParticipantService = networkParticipantService;
    }

    public ProviderInvocation processProviderInvocation(InttraPrincipal inttraPrincipal, ProviderRequest providerRequest) {
        ProviderInvocation invocation = buildProviderInvocation(inttraPrincipal, providerRequest);
        return getProviderInvocationService(invocation).process(inttraPrincipal, invocation);
    }

    public List<ProviderInvocation> getInvocations(InttraPrincipal inttraPrincipal, @NotNull ProviderType providerType,
                                                   int requestorNetworkParticipantId,
                                                   String requestorInttraCompanyId) {
        ParticipantIdentifier participantIdentifier = ParticipantIdentifier.builder()
                .networkParticipantId(requestorNetworkParticipantId)
                .type(requestorNetworkParticipantId > 0 ? ParticipantIdentifierType.NetworkParticipantId : ParticipantIdentifierType.INTTRACompanyId)
                .inttraCompanyId(requestorInttraCompanyId)
                .build();

        NetworkParticipant requestorNetworkParticipant =  networkParticipantService.getNetworkParticipant(participantIdentifier).orElseThrow(() -> new IllegalArgumentException("Invalid requestor identifier"));

        validateLoggedInUserForAccess(inttraPrincipal, requestorNetworkParticipant.getId(),
                () -> networkParticipantService.getChildrenNetworkParticipantIds(inttraPrincipal.getNetworkParticipantId()));

        List<ProviderInvocation> providerInvocationList = dao.getProviderInvocations(providerType, requestorNetworkParticipant.getId());

        // Group by ProviderNetworkParticipantId
        Map<Integer, List<ProviderInvocation>> invocationGroupedByProviderNpId = providerInvocationList.stream().collect(Collectors.groupingBy(ProviderInvocation::getProviderNetworkParticipantId));

        // Sort (desc) by LastModified and Get latest One from each group.
        List<ProviderInvocation> providerInvocations = invocationGroupedByProviderNpId.values().stream()
                .map(pInvocationList ->
                        pInvocationList.stream()
                                .sorted(Comparator.comparing(ProviderInvocation::getLastModifiedDate).reversed())
                                .findFirst()
                                .orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return providerInvocations.stream().map(pInvocation -> prepProviderInvocation(pInvocation)).collect(Collectors.toList());
    }

    private ProviderInvocation prepProviderInvocation(ProviderInvocation providerInvocation) {
        ProviderInvocationService providerInvocationService = getProviderInvocationService(providerInvocation);
        providerInvocation.setStatusDisplayValue(providerInvocationService.getProviderStatusFromValue(providerInvocation.getStatus(), providerInvocationService.getNoneStatus()).getDisplayValue());
        return providerInvocation;
    }

    private ProviderInvocationService getProviderInvocationService(@NotNull ProviderInvocation providerInvocation) {
        String providerIdentifier = String.format(Constants.PROVIDER_IDENTIFIER_FORMAT,
                providerInvocation.getProviderType().name(),
                providerInvocation.getProviderId().name(),
                providerInvocation.getRequestType().name());
        ProviderInvocationService invocationService =  providerTypeProviderInvocationServiceMap.getOrDefault(providerIdentifier, null);
        if(invocationService == null) {
            throw new IllegalStateException("Invalid ProviderType and Provider Id. Missing implementation");
        }
        return invocationService;
    }

    private ProviderInvocation buildProviderInvocation(InttraPrincipal inttraPrincipal, ProviderRequest providerRequest) {
        if(Strings.isNullOrEmpty(providerRequest.getMessageIdentifier())) {
            throw new IllegalArgumentException("Message Identifier cannot be empty");
        }
        String[] identifierPartsArr = providerRequest.getMessageIdentifier().split(SPLIT_CHAR);
        if(identifierPartsArr.length != 4) {
            throw new IllegalArgumentException("Invalid message Identifier: expected $ProviderType|$ProviderIdentifier|$RequestType|Request");
        }

        if(!"Request".equalsIgnoreCase(identifierPartsArr[3])) {
            throw new IllegalArgumentException("Invalid message Identifier: expected $ProviderType|$ProviderIdentifier|$RequestType|Request");
        }

        return ProviderInvocation.builder()
                .providerType(ProviderType.from(identifierPartsArr[0]))
                .providerId(ProviderIdentifierType.from(identifierPartsArr[1]))
                .providerNetworkParticipantId(providerRequest.getProviderNetworkParticipantId())
                .requestorNetworkParticipantId(providerRequest.getRequestorNetworkParticipantId())
                .requestType(RequestType.from(identifierPartsArr[2]))
                .request(providerRequest)
                .status(DefaultStatus.NONE.name())
                .active(true)
                .build();
    }
}
