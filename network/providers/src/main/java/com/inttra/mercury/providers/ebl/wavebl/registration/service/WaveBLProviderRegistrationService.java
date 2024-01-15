package com.inttra.mercury.providers.ebl.wavebl.registration.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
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
import com.inttra.mercury.providers.ebl.wavebl.registration.client.WaveBlClient;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.LegalEntityFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.OrganizationFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.TrustedIssuerDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.UserFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraRegisterRequest;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraResponse;
import com.inttra.mercury.util.JsonSupport;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_CARRIER_CUSTOM_NAME_KEY_PATTERN;

@Slf4j
public class WaveBLProviderRegistrationService extends ProviderInvocationService {

    public static final int SUCCESS_CODE = 0;
    private WaveBlClient waveBlClient;

    @Inject
    public WaveBLProviderRegistrationService(WaveBlClient waveBlClient) {
        super();
        this.waveBlClient = waveBlClient;
    }

    @Override
    protected void preProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        if(providerInvocation == null) {
            throw new IllegalArgumentException("Provider Invocation cannot be empty");
        }

        NetworkParticipant requestorNetworkParticipant = getNetworkParticipantById(providerInvocation.getRequestorNetworkParticipantId())
                .orElseThrow(() -> new NotFoundException("Requestor Network Participant not found."));

        // set inttra companyId
        ((WaveBLInttraRegisterRequest) providerInvocation.getRequest()).setRequestorCompanyId(requestorNetworkParticipant.getInttraCompanyId());

        if(!RequestType.Register.equals(providerInvocation.getRequestType())) {
            throw new IllegalArgumentException("Request type has to be Register");
        }

        // validate the integrationType has to be Register
        if(!IntegrationType.Register.equals(getIntegrationType(providerInvocation.getRequestorNetworkParticipantId(), providerInvocation.getProviderNetworkParticipantId()))) {
            throw new ForbiddenException("Only registration Integration is allowed for this integration");
        }

        providerInvocation.setRequestId(UUID.randomUUID().toString());
    }

    private IntegrationType getIntegrationType(int requestorNetworkParticipantId, int waveBLProviderNetworkParticipantId) {
        Optional<ProviderInvocation> firstConnectedProviderInvocationForOrganization = getFirstProviderInvocationForOrganization(ProviderType.EBillOfLadingProvider,
                WaveBLInvocationStatus.CONNECTED.name(), waveBLProviderNetworkParticipantId, requestorNetworkParticipantId);
        Optional<ProviderInvocation> latestProviderInvocationForCustomer = getLatestProviderInvocationByPartnership(ProviderType.EBillOfLadingProvider,
                waveBLProviderNetworkParticipantId,
                requestorNetworkParticipantId);
        return IntegrationTypeMapping.getIntegrationTypeStatus(firstConnectedProviderInvocationForOrganization, latestProviderInvocationForCustomer);
    }

    @Override
    protected void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {

        Map<String, Object> providerConfigurations = getProviderConfigurationByProviderId(ProviderType.EBillOfLadingProvider, providerInvocation.getProviderNetworkParticipantId());

        WaveBLInttraRegisterRequest request = (WaveBLInttraRegisterRequest) providerInvocation.getRequest();
        WaveBLRegistrationFormRequestDto waveBlRegistrationFormRequestDto = new WaveBLRegistrationFormRequestDto();
        waveBlRegistrationFormRequestDto.setThirdPartyId(String.valueOf(request.getRequestorCompanyId()));
        waveBlRegistrationFormRequestDto.setThirdParty("INTTRA");
        waveBlRegistrationFormRequestDto.setRequestToken(providerInvocation.getRequestId());
        waveBlRegistrationFormRequestDto.setCampaign("INTTRA");

        OrganizationFormAdto organizationFormAdto = new OrganizationFormAdto();
        organizationFormAdto.setMainIndustry(request.getIndustry());
        organizationFormAdto.setName(request.getCompanyName());
        organizationFormAdto.setCountry(request.getAddress().getCountryCode());
        waveBlRegistrationFormRequestDto.setOrganization(organizationFormAdto);

        LegalEntityFormAdto legalEntityFormAdto = new LegalEntityFormAdto();
        legalEntityFormAdto.setName(request.getCompanyName());
        legalEntityFormAdto.setEmail(request.getEmailAddress());
        legalEntityFormAdto.setAddressLine1(request.getAddress().getStreet1());
        if (Strings.isNullOrEmpty(request.getAddress().getStreet3())) {
            legalEntityFormAdto.setAddressLine2(request.getAddress().getStreet2());
        } else {
            legalEntityFormAdto.setAddressLine2(request.getAddress().getStreet2() + " " + request.getAddress().getStreet3());
        }

        if (!Strings.isNullOrEmpty(request.getGovernmentTaxId())) {
            legalEntityFormAdto.setAddressLine2(legalEntityFormAdto.getAddressLine2() + " TaxID-" + request.getGovernmentTaxId());
        }
        legalEntityFormAdto.setCity(request.getAddress().getCity());
        legalEntityFormAdto.setRegion(request.getAddress().getSubdivision());
        legalEntityFormAdto.setCountry(request.getAddress().getCountryCode());
        legalEntityFormAdto.setZipCode(request.getAddress().getPostalCode());
        legalEntityFormAdto.setPhone(request.getPhoneNumber());
        waveBlRegistrationFormRequestDto.setLegalEntity(legalEntityFormAdto);

        UserFormAdto userFormAdto = new UserFormAdto();
        userFormAdto.setFirstName(request.getFirstName());
        userFormAdto.setLastName(request.getLastName());
        userFormAdto.setEmail(request.getEmailAddress());
        userFormAdto.setPhone(request.getPhoneNumber());
        waveBlRegistrationFormRequestDto.setUser(userFormAdto);

        List<TrustedIssuerDto> trustedIssuerDtos = new ArrayList<>();
        for (NetworkParticipant carrier : request.getAssociatedCarriers()) {
            TrustedIssuerDto trustedIssuerDto = new TrustedIssuerDto();
            trustedIssuerDto.setTrustedIssuer(getCarrierCustomName(providerConfigurations, carrier.getId()));
            String carrierReferenceNumber = request.getCarrierReferences() != null ?
                    request.getCarrierReferences().getOrDefault(String.valueOf(carrier.getId()), null) : null;
            if(!Strings.isNullOrEmpty(carrierReferenceNumber)) {
                trustedIssuerDto.setReferenceNumber(carrierReferenceNumber);
            }
            trustedIssuerDtos.add(trustedIssuerDto);
        }
        waveBlRegistrationFormRequestDto.setTrustedIssuers(trustedIssuerDtos.toArray(TrustedIssuerDto[]::new));
        // Follow wavebl integration doc and provide unique invitation code like 'wave123' for each registration call
        log.info(String.format("wave bl request for invocation id : %s  Request: %s ", providerInvocation.getId(), JsonSupport.toJson(waveBlRegistrationFormRequestDto)));
        Optional<WaveBLResponse> optionalWaveBLResponse = waveBlClient.registerWaveBlBusinessUnit(waveBlRegistrationFormRequestDto);
        providerInvocation.setStatus(WaveBLInvocationStatus.ERROR.name());
        optionalWaveBLResponse.ifPresent(response -> {
            log.info("wave bl response: %s", JsonSupport.toJson(response));
            providerInvocation.setResponse(WaveBLInttraResponse.newBuilder(response).build());
            if (response.getErrorCode() == SUCCESS_CODE) {
                providerInvocation.setStatus(WaveBLInvocationStatus.REGISTRATION_SUBMITTED.name());
            }
        });
        updateResponse(inttraPrincipal, providerInvocation);
    }

    private String getCarrierCustomName(Map<String, Object> providerConfigurations, int carrierNetworkParticipantId) {
        String key = String.format(WAVE_BL_CARRIER_CUSTOM_NAME_KEY_PATTERN, String.valueOf(carrierNetworkParticipantId));
        String carrierCustomName = providerConfigurations != null && providerConfigurations.containsKey(key) ?
                (String) providerConfigurations.getOrDefault(key, null) : null;
        if(Strings.isNullOrEmpty(carrierCustomName)) {
            throw new NotFoundException("Carrier Custom Name configuration missing: " + key);
        }
        return carrierCustomName;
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
        return getNoneStatus().equals(toStatus) ? WaveBLInvocationStatus.REGISTRATION_SUBMITTED : toStatus;
    }
}
