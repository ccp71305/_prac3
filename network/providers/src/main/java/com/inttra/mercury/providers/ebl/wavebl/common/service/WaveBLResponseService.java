package com.inttra.mercury.providers.ebl.wavebl.common.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.common.service.StatusTransitionService;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInttraIntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLTransitionMapping;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.NotFoundException;
import java.util.Map;

@Slf4j
public class WaveBLResponseService extends StatusTransitionService {

    private ProviderInvocationDao providerInvocationDao;
    private NetworkParticipantReadService networkParticipantReadService;

    @Inject
    public WaveBLResponseService(ProviderInvocationDao providerInvocationDao, NetworkParticipantReadService networkParticipantReadService) {
        this.providerInvocationDao = providerInvocationDao;
        this.networkParticipantReadService = networkParticipantReadService;
    }

    public void processWaveBLResponse(InttraPrincipal inttraPrincipal, IntegrationResponse integrationResponse) {
        validateIntegrationResponseAndUpdate(inttraPrincipal, integrationResponse);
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
            ProviderInvocation invocation = providerInvocationDao.getProviderInvocationByRequestId(ProviderType.EBillOfLadingProvider, integrationResponse.getRegistration().getRequestToken());
            if(invocation == null) {
                throw new NotFoundException("No invocation found for the given request token.");
            }

            NetworkParticipant requestorNetworkParticipant = networkParticipantReadService
                    .getNetworkParticipantByINTTRACompanyId(Integer.valueOf(integrationResponse.getRegistration().getThirdPartyId()))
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
            providerInvocationDao.updateProviderInvocationResponse(invocation);
        }
    }

    @Override
    protected Map<Transition, TransitionResult> getStatusTransitionMap() {
        return WaveBLTransitionMapping.WAVEBL_TRANSITION_MAPPING;
    }
}
