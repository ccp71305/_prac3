package com.inttra.mercury.providers.ebl.wavebl.connection.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.ebl.wavebl.connection.model.WaveBLInttraConnectRequest;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInvocationStatus;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ValidationException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.ProcessingException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_CONNECTION_URL;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_CONNECTION_URL_QUERY_PARAMS_FORMAT;

/**
 * WaveBL Connection Service
 */

@Slf4j
public class WaveBLProviderConnectionService extends ProviderInvocationService {

    @Inject
    private GeographyService geographyService;

    @Override
    protected void preProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        if(providerInvocation == null) {
            throw new IllegalArgumentException("Provider Invocation cannot be empty");
        }

        NetworkParticipant requestorNetworkParticipant = getNetworkParticipantById(providerInvocation.getRequestorNetworkParticipantId())
                .orElseThrow(() -> new NotFoundException("Requestor Network Participant not found."));

        // Set inttra Company id
        ((WaveBLInttraConnectRequest) providerInvocation.getRequest()).setRequestorCompanyId(requestorNetworkParticipant.getInttraCompanyId());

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

    /**
     * Overide the parent Provider Invocation and include additional dynamic attributes.
     * @param id
     * @return
     */
    @Override
    protected ProviderInvocation getProviderInvocation(int id) {
        ProviderInvocation invocation =  super.getProviderInvocation(id);
        Map<String, String> attributes = new HashMap<>();
        attributes.put(WAVE_BL_CONNECTION_URL, buildQueryStringForConnectionUrl(invocation));
        invocation.setDynamicAttributes(attributes);
        return invocation;
    }

    private String buildQueryStringForConnectionUrl(ProviderInvocation invocation) {

        Map<String, Object> providerConfigurations = getProviderConfigurationByProviderId(ProviderType.EBillOfLadingProvider, invocation.getProviderNetworkParticipantId());
        String connectionBaseUrl = providerConfigurations.containsKey(WAVE_BL_CONNECTION_URL) ?
                (String) providerConfigurations.getOrDefault(WAVE_BL_CONNECTION_URL, null) : null;

        if (Strings.isNullOrEmpty(connectionBaseUrl)) {
            throw new IllegalStateException("Wave BL Connection URL is not set");
        }

        NetworkParticipant requestorNetworkParticipant = getNetworkParticipantById(invocation.getRequestorNetworkParticipantId())
                                                            .orElseThrow(() -> new IllegalStateException("Wave BL Connection URL is not set"));
        String countryCode = geographyService.getCountryByName(requestorNetworkParticipant.getCustomerPrimaryCountry())
                                             .map(Country::getISOAlpha2Code).orElse("");
        return String.format(WAVE_BL_CONNECTION_URL_QUERY_PARAMS_FORMAT, connectionBaseUrl, requestorNetworkParticipant.getInttraCompanyId().toString(), countryCode, invocation.getRequestId());
    }
}
