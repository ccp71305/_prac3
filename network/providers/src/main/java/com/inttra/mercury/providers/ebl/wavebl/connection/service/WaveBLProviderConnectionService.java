package com.inttra.mercury.providers.ebl.wavebl.connection.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationType;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationTypeMapping;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLTransitionMapping;
import com.inttra.mercury.providers.ebl.wavebl.connection.model.WaveBLInttraConnectRequest;
import jakarta.ws.rs.ForbiddenException;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.providers.common.utils.Constants.PRINCIPAL_TYPE_USER;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.ORGANIZATION_DOMAIN_KEY;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID;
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

        // validate the integrationType has to be Connect
        Optional<ProviderInvocation> latestProviderInvocationFromDB = getLatestProviderInvocationByPartnership(providerInvocation.getProviderType(),
                providerInvocation.getProviderNetworkParticipantId(),
                providerInvocation.getRequestorNetworkParticipantId());
        Optional<ProviderInvocation> firstConnectedProviderInvocationForOrganization = getFirstConnectedProviderInvocationForOrganization(requestorNetworkParticipant.getId());

        if(!IntegrationType.Connect.equals(getIntegrationType(firstConnectedProviderInvocationForOrganization, latestProviderInvocationFromDB))) {
            throw new ForbiddenException("Invalid Integration type, only connection is allowed.");
        }
        else {
            // firstConnectedProviderInvocationForOrganization is present
            String organizationDomain = getOrganizationDomain(firstConnectedProviderInvocationForOrganization.get());
            if(Strings.isNullOrEmpty(organizationDomain)) {
                throw new IllegalArgumentException("Organization Domain missing from the Connected response");
            }
        }

        providerInvocation.setRequestId(UUID.randomUUID().toString());

        // Set the status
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

    private IntegrationType getIntegrationType(Optional<ProviderInvocation> firstConnectedProviderInvocationForOrganization, Optional<ProviderInvocation> latestCustomerProviderInvocation) {
        return IntegrationTypeMapping.getIntegrationTypeStatus(firstConnectedProviderInvocationForOrganization, latestCustomerProviderInvocation);
    }

    private String getOrganizationDomain(ProviderInvocation firstApprovedProviderInvocationForOrganization) {
        ProviderResponse providerResponse = firstApprovedProviderInvocationForOrganization.getResponse();
        if(providerResponse != null && providerResponse.responseDetails() != null) {
            return providerResponse.responseDetails().getOrDefault(ORGANIZATION_DOMAIN_KEY, "");
        }
        return null;
    }

    private void setDynamicAttribute(ProviderInvocation providerInvocation, String attributeName, String attributeValue) {
        Objects.requireNonNull(providerInvocation);
        if(providerInvocation.getDynamicAttributes() == null) {
            providerInvocation.setDynamicAttributes(new HashMap<>());
        }
        providerInvocation.getDynamicAttributes().put(attributeName, attributeValue);
    }

    private Optional<ProviderInvocation> getFirstConnectedProviderInvocationForOrganization(int requestorNetworkParticipantId) {
        int waveBLProviderNetworkParticipantId = getProviderNetworkParticipantId(ProviderType.EBillOfLadingProvider, WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID, WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID);
        return getFirstProviderInvocationForOrganization(ProviderType.EBillOfLadingProvider,
                WaveBLInvocationStatus.CONNECTED.name(), waveBLProviderNetworkParticipantId, requestorNetworkParticipantId);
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
        setDynamicAttribute(invocation, WAVE_BL_CONNECTION_URL, buildQueryStringForConnectionUrl(invocation));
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
        String organizationDomain = getOrganizationDomain(getFirstConnectedProviderInvocationForOrganization(invocation.getRequestorNetworkParticipantId()).orElse(null));
        NetworkParticipant requestorNetworkParticipant = getNetworkParticipantById(invocation.getRequestorNetworkParticipantId())
                                                            .orElseThrow(() -> new IllegalStateException("Requestor not found"));
        String countryCode = geographyService.getCountryByName(requestorNetworkParticipant.getCustomerPrimaryCountry())
                                             .map(Country::getISOAlpha2Code).orElse("");

        String userEmailAddress = ((WaveBLInttraConnectRequest) invocation.getRequest()).getRequestorEmailAddress();
        return String.format(WAVE_BL_CONNECTION_URL_QUERY_PARAMS_FORMAT, organizationDomain, requestorNetworkParticipant.getInttraCompanyId().toString(), countryCode, invocation.getRequestId(), Strings.nullToEmpty(userEmailAddress));
    }
}
