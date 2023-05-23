package com.inttra.mercury.providers.common.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.common.model.ProviderIdentifierType;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderRequest;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.utils.Constants;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Slf4j
public class ProviderService {

    private static final String SPLIT_CHAR = "\\|";
    private static final String STATUS_INITIATED = "Initiated";

    private Map<String, ProviderInvocationService> providerTypeProviderInvocationServiceMap;

    private ProviderInvocationGenericService providerInvocationGenericService;

    @Inject
    public ProviderService(Map<String, ProviderInvocationService> providerTypeProviderInvocationServiceMap,
                           ProviderInvocationGenericService providerInvocationGenericService) {
        this.providerTypeProviderInvocationServiceMap = providerTypeProviderInvocationServiceMap;
        this.providerInvocationGenericService = providerInvocationGenericService;
    }

    public ProviderInvocation processProviderInvocation(InttraPrincipal inttraPrincipal, ProviderRequest providerRequest) {
        ProviderInvocation invocation = buildProviderInvocation(inttraPrincipal, providerRequest);
        return getProviderInvocationService(invocation).process(inttraPrincipal, invocation);
    }

    public List<ProviderInvocation> getInvocations(InttraPrincipal inttraPrincipal, ProviderType providerType, int requestorNetworkParticipantId) {
        return providerInvocationGenericService.getInvocations(inttraPrincipal, providerType, requestorNetworkParticipantId);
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
                .status(STATUS_INITIATED)
                .active(true)
                .build();
    }
}
