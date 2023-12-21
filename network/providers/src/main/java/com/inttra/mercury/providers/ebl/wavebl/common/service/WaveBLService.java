package com.inttra.mercury.providers.ebl.wavebl.common.service;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.providers.common.model.ProviderConfiguration;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInttraIntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLTransitionMapping;
import jakarta.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_CONFIG_INTEGRATION_TYPE;

@Slf4j
public class WaveBLService extends ProviderInvocationService {

    public void processWaveBLResponse(InttraPrincipal inttraPrincipal, IntegrationResponse integrationResponse) {
        validateIntegrationResponseAndUpdate(inttraPrincipal, integrationResponse);
    }

    public Map<String, Object> getWaveBLConfigurationsByCustomer(int customerNetworkParticipantId) {
        Map<String, Object> configuration = new HashMap<>();

        getNetworkParticipantById(customerNetworkParticipantId).orElseThrow(() -> new IllegalArgumentException("Invalid customer networkParticipantId : " + String.valueOf(customerNetworkParticipantId)));

        Optional<ProviderInvocation> firstConnectedProviderInvocationForOrganization =
                getFirstConnectedProviderInvocationForOrganization(customerNetworkParticipantId);
        String integrationType = firstConnectedProviderInvocationForOrganization.isPresent() ? RequestType.Connect.name() : RequestType.Register.name();
        configuration.put(WAVE_BL_CONFIG_INTEGRATION_TYPE, integrationType);
        return configuration;
    }

    private Optional<ProviderInvocation> getFirstConnectedProviderInvocationForOrganization(int customerNetworkParticipantId) {
        int waveBLProviderNetworkParticipantId = getWaveBLNetworkParticipantId();
        return getFirstProviderInvocationForOrganization(ProviderType.EBillOfLadingProvider,
                        WaveBLInvocationStatus.CONNECTED.name(), waveBLProviderNetworkParticipantId, customerNetworkParticipantId);
    }

    private void validateIntegrationResponseAndUpdate(InttraPrincipal inttraPrincipal, IntegrationResponse integrationResponse) {
        /**
         * validate response
         * Bean Validation is already handled and taken care by JS.
         * 1. if the error is 0
         *      a. requestToken should match an existing Provider Invocation.
         *      b. ThirdPartyId -> should be a valid Network Participant
         *      b. ThirdPartyId -> should match the requestorCompanyId.
         *      c. business unitId should be present.
         *
         * 2. if error code is not 0
         *      a. Error message should be present (no need to break if missing).
         */

        if(integrationResponse != null && integrationResponse.getRegistration() != null) {
            ProviderInvocation invocation = getProviderInvocationByRequestId(ProviderType.EBillOfLadingProvider, integrationResponse.getRegistration().getRequestToken());
            if(invocation == null) {
                throw new NotFoundException("No invocation found for the given request token.");
            }

            NetworkParticipant requestorNetworkParticipant = getNetworkParticipantByINTTRACompanyId(Integer.valueOf(integrationResponse.getRegistration().getThirdPartyId()))
                    .orElseThrow(() -> new IllegalArgumentException("Invalid thirdPartyId, no company found with the given id."));

            if(invocation.getRequestorNetworkParticipantId() != requestorNetworkParticipant.getId()) {
                throw new IllegalArgumentException("Requestor Participant from request and response don't match");
            }

            if(integrationResponse.isSuccess() && Strings.isNullOrEmpty(integrationResponse.getRegistration().getBusinessUnitId())) {
                throw new IllegalArgumentException("Business Unit id cannot be empty");
            }


            // Build INTTRA Integration Response
            WaveBLInttraIntegrationResponse inttraIntegrationResponse = WaveBLInttraIntegrationResponse.newBuilder(integrationResponse).build();
            invocation.setResponse(inttraIntegrationResponse);
            invocation.setResponseId(inttraIntegrationResponse.getResponseId());
            invocation.setLastModifiedBy(inttraPrincipal.getId());

            // State Transition Validation.
            Status fromStatus = WaveBLInvocationStatus.valueOf(invocation.getStatus());
            fromStatus = fromStatus == null ? WaveBLInvocationStatus.NONE : fromStatus;
            Status toStatus = inttraIntegrationResponse.getStatus(invocation.getRequestType());
            validateStateTransition(fromStatus, toStatus);


            // Update to DB
            invocation.setStatus(toStatus.name());
            updateResponse(inttraPrincipal, invocation);
        }
    }

    @Override
    protected void preProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        throw new IllegalCallerException("This method must be used only during initializing the request.");
    }

    @Override
    protected void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        throw new IllegalCallerException("This method must be used only during initializing the request.");
    }

    @Override
    protected void postProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        throw new IllegalCallerException("This method must be used only during initializing the request.");
    }

    @Override
    protected List<Status> getProviderSpecificStatus() {
        return Arrays.asList(WaveBLInvocationStatus.values());
    }

    @Override
    protected Map<Transition, TransitionResult> getStatusTransitionMap() {
        return WaveBLTransitionMapping.WAVEBL_TRANSITION_MAPPING;
    }

    @Override
    protected Status getNoneStatus() {
        return null;
    }

    @Override
    protected Status getToStatus(String statusValue) {
        return null;
    }

    private int getWaveBLNetworkParticipantId() {
        return getGroupedProviderConfigurations(ProviderType.EBillOfLadingProvider)
                .entrySet()
                .stream()
                .filter(Objects::nonNull)
                .filter(entry ->  configurationHasAttribute(entry.getValue(), WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID, WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID))
                .map(Map.Entry::getKey)
                .findFirst().orElseThrow(() -> new IllegalStateException("Wave BL Configuration is missing"));
    }

    private boolean configurationHasAttribute(List<ProviderConfiguration> providerConfigurations, String attributeName, String attributeValue) {
        if(providerConfigurations != null &&
                !providerConfigurations.isEmpty() &&
                !Strings.isNullOrEmpty(attributeName) &&
                !Strings.isNullOrEmpty(attributeValue)) {
            return  providerConfigurations.stream().filter(Objects::nonNull)
                    .anyMatch(config -> attributeName.equalsIgnoreCase(config.getAttributeName())
                            && attributeValue.equalsIgnoreCase(config.getAttributeValue()));
        }
        return false;
    }
}
