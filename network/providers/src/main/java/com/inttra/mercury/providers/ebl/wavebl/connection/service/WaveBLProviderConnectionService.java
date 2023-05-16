package com.inttra.mercury.providers.ebl.wavebl.connection.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInvocationStatus;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ValidationException;
import javax.ws.rs.ProcessingException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * WaveBL Connection Service
 */

@Slf4j
public class WaveBLProviderConnectionService extends ProviderInvocationService {

    @Override
    protected void preProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        if(providerInvocation == null) {
            throw new IllegalArgumentException("Provider Invocation cannot be empty");
        }

        if(!RequestType.Connect.equals(providerInvocation.getRequestType())) {
            throw new IllegalArgumentException("Request type has to be connect");
        }

        if(isRequestSubmitted(providerInvocation)) {
            throw new ValidationException("Integration with WaveBL is already completed.");
        }

        providerInvocation.setRequestId(UUID.randomUUID().toString());
    }

    private boolean isRequestSubmitted(ProviderInvocation providerInvocation) {
        return (findProviderInvocation(providerInvocation.getProviderType(),
                providerInvocation.getProviderNetworkParticipantId(),
                providerInvocation.getRequestorNetworkParticipantId(),
                RequestType.Register,
                WaveBLInvocationStatus.SUBMITTED.name()) != null) ||
                (findProviderInvocation(providerInvocation.getProviderType(),
                        providerInvocation.getProviderNetworkParticipantId(),
                        providerInvocation.getRequestorNetworkParticipantId(),
                        RequestType.Connect,
                        WaveBLInvocationStatus.CONNECTED.name()) != null);
    }

    @Override
    protected void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        providerInvocation.setStatus(WaveBLInvocationStatus.SUBMITTED.name());
        updateInvocationStatus(inttraPrincipal, providerInvocation);
    }

    @Override
    protected void postProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        if(WaveBLInvocationStatus.FAILED.name().equals(providerInvocation.getStatus())) {
            throw new ProcessingException(providerInvocation.getErrorText());
        }
    }

    @Override
    protected List<String> getProviderSpecificStatus() {
        return Arrays.stream(WaveBLInvocationStatus.values()).map(Enum::name).collect(Collectors.toList());
    }
}
