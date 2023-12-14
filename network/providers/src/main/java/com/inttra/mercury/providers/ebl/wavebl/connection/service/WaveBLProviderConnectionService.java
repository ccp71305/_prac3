package com.inttra.mercury.providers.ebl.wavebl.connection.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLTransitionMapping;
import com.inttra.mercury.providers.ebl.wavebl.connection.model.WaveBLInttraConnectRequest;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.providers.common.utils.Constants.PRINCIPAL_TYPE_USER;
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

        String userEmailAddress = null;
        if(PRINCIPAL_TYPE_USER.equalsIgnoreCase(inttraPrincipal.getPrincipalType())) {
            userEmailAddress = ((User) inttraPrincipal).getEmailAddress();
        }
        // Set requestor Email Address
        ((WaveBLInttraConnectRequest) providerInvocation.getRequest()).setRequestorEmailAddress(Strings.nullToEmpty(userEmailAddress));

        if(!RequestType.Connect.equals(providerInvocation.getRequestType())) {
            throw new IllegalArgumentException("Request type has to be connect");
        }

        providerInvocation.setRequestId(UUID.randomUUID().toString());

        // Set the status
        Optional<ProviderInvocation> latestProviderInvocationFromDB = getLatestProviderInvocationByPartnership(providerInvocation.getProviderType(),
                providerInvocation.getProviderNetworkParticipantId(),
                providerInvocation.getRequestorNetworkParticipantId());

        // Once the previous status is Connected, All future requests should be connected.
        if(latestProviderInvocationFromDB.isPresent() &&
                (WaveBLInvocationStatus.CONNECTED.name().equalsIgnoreCase(latestProviderInvocationFromDB.get().getStatus()))) {
            providerInvocation.setStatus(WaveBLInvocationStatus.CONNECTED.name());

            // update with same response as previous.
            if(latestProviderInvocationFromDB.get().getResponse() != null) {
                providerInvocation.setResponse(latestProviderInvocationFromDB.get().getResponse());
                providerInvocation.setResponseId(latestProviderInvocationFromDB.get().getResponseId());
            }
        }
        else {
            providerInvocation.setStatus(WaveBLInvocationStatus.CONNECTION_REQUESTED.name());
        }
    }

    @Override
    protected void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        // NA
    }

    @Override
    protected void postProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        if(WaveBLInvocationStatus.ERROR.name().equals(providerInvocation.getStatus())) {
            throw new ProcessingException(providerInvocation.getErrorText());
        }
    }

    @Override
    protected List<Status> getProviderSpecificStatus() {
        return Arrays.asList(WaveBLInvocationStatus.values());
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

    @Override
    protected Map<Transition, TransitionResult> getStatusTransitionMap() {
        return WaveBLTransitionMapping.WAVEBL_TRANSITION_MAPPING;
    }

    @Override
    protected Status getNoneStatus() {
        return WaveBLInvocationStatus.NONE;
    }

    @Override
    protected Status getToStatus(String statusValue) {
        Status toStatus = getProviderStatusFromValue(statusValue);
        return getNoneStatus().equals(toStatus) ? WaveBLInvocationStatus.CONNECTION_REQUESTED : toStatus;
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

        String userEmailAddress = ((WaveBLInttraConnectRequest) invocation.getRequest()).getRequestorEmailAddress();
        return String.format(WAVE_BL_CONNECTION_URL_QUERY_PARAMS_FORMAT, connectionBaseUrl, requestorNetworkParticipant.getInttraCompanyId().toString(), countryCode, invocation.getRequestId(), Strings.nullToEmpty(userEmailAddress));
    }
}
