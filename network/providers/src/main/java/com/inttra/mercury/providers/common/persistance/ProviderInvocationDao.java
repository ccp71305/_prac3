package com.inttra.mercury.providers.common.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
public class ProviderInvocationDao {

    private ProviderInvocationMapper mapper;

    @Inject
    public ProviderInvocationDao(ProviderInvocationMapper mapper) {
        this.mapper = mapper;
    }

    public void insertProviderInvocation(ProviderInvocation invocation) {
        mapper.insertProviderInvocation(invocation);
    }

    public ProviderInvocation getProviderInvocationById(int id) {
        return mapper.getProviderInvocationById(id);
    }

    public void updateProviderInvocationResponse(ProviderInvocation providerInvocation) {
        mapper.updateProviderInvocationResponse(providerInvocation);
    }

    public void updateProviderInvocationStatus(ProviderInvocation providerInvocation) {
        mapper.updateProviderInvocationStatus(providerInvocation);
    }

    public List<ProviderInvocation> getProviderInvocations(ProviderType providerType, int requestorNetworkParticipantId) {
        return mapper.getProviderInvocations(providerType, requestorNetworkParticipantId);
    }

    public List<ProviderInvocation> getProviderInvocationByPartnership(ProviderType providerType,
                                                     int providerNetworkParticipantId,
                                                     int requestorNetworkParticipantId) {
        return mapper.getProviderInvocationByPartnership(providerType, providerNetworkParticipantId, requestorNetworkParticipantId);
    }

    public Optional<ProviderInvocation> getLatestProviderInvocationByPartnership(ProviderType providerType,
                                                                                 int providerNetworkParticipantId,
                                                                                 int requestorNetworkParticipantId) {
        return Optional.ofNullable(mapper.getLatestProviderInvocationByPartnership(providerType, providerNetworkParticipantId, requestorNetworkParticipantId));
    }

    public ProviderInvocation getProviderInvocationByRequestId(ProviderType providerType, String requestId) {
        return mapper.getProviderInvocationByRequestId(providerType, requestId);
    }

    public Optional<ProviderInvocation> getFirstProviderInvocationForOrganization(ProviderType providerType,
                                                                                  @NotNull String status,
                                                                                  int providerNetworkParticipantId,
                                                                                  int requestorNetworkParticipantId) {
        return Optional.ofNullable(mapper.getFirstProviderInvocationForOrganization(providerType, status, providerNetworkParticipantId, requestorNetworkParticipantId));
    }
}
