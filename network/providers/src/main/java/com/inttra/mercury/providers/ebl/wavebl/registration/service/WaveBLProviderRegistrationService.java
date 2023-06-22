package com.inttra.mercury.providers.ebl.wavebl.registration.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.WaveBlClient;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.Invitation;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.LegalEntityFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.OrganizationFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.UserFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraRegisterRequest;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraResponse;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInvocationStatus;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ValidationException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.ProcessingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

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

        if(isRequestSubmitted(providerInvocation.getProviderType(), providerInvocation.getProviderNetworkParticipantId(), providerInvocation.getRequestorNetworkParticipantId())) {
            throw new ValidationException("Integration with WaveBL is already initiated.");
        }

        providerInvocation.setRequestId(UUID.randomUUID().toString());
    }

    private boolean isRequestSubmitted(ProviderType providerType, int providerNetworkParticipantId, int requestorNetworkParticipantId) {
        List<ProviderInvocation> providerInvocationListFromDB = getProviderInvocationByPartnership(providerType, providerNetworkParticipantId, requestorNetworkParticipantId);
        if(providerInvocationListFromDB == null || providerInvocationListFromDB.isEmpty()) {
            return false;
        }
        return providerInvocationListFromDB.stream()
                .anyMatch(pInvocation -> !WaveBLInvocationStatus.FAILED.name().equalsIgnoreCase(pInvocation.getStatus()));
    }

    @Override
    protected void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        WaveBLInttraRegisterRequest request = (WaveBLInttraRegisterRequest) providerInvocation.getRequest();
        WaveBLRegistrationFormRequestDto waveBlRegistrationFormRequestDto = new WaveBLRegistrationFormRequestDto();
        waveBlRegistrationFormRequestDto.setThirdPartyId(String.valueOf(request.getRequestorCompanyId()));
        waveBlRegistrationFormRequestDto.setThirdParty("INTTRA");
        waveBlRegistrationFormRequestDto.setRequestToken(providerInvocation.getRequestId());
        waveBlRegistrationFormRequestDto.setCampaign("Generic Wave Form");

        OrganizationFormAdto organizationFormAdto = new OrganizationFormAdto();
        organizationFormAdto.setMainIndustry(request.getIndustry());
        organizationFormAdto.setName(request.getCompanyName());
        organizationFormAdto.setCountry(request.getAddress().getCountry());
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
        legalEntityFormAdto.setCity(request.getAddress().getCity());
        legalEntityFormAdto.setRegion(request.getAddress().getSubdivision());
        legalEntityFormAdto.setCountry(request.getAddress().getCountry());
        legalEntityFormAdto.setZipCode(request.getAddress().getPostalCode());
        legalEntityFormAdto.setPhone(request.getPhoneNumber());
        waveBlRegistrationFormRequestDto.setLegalEntity(legalEntityFormAdto);

        UserFormAdto userFormAdto = new UserFormAdto();
        userFormAdto.setFirstName(request.getFirstName());
        userFormAdto.setLastName(request.getLastName());
        userFormAdto.setEmail(request.getEmailAddress());
        userFormAdto.setPhone(request.getPhoneNumber());
        waveBlRegistrationFormRequestDto.setUser(userFormAdto);

        List<Invitation> invitations = new ArrayList<>();
        for (NetworkParticipant carrier : request.getAssociatedCarriers()) {
            Invitation invitation = new Invitation();
            invitation.setInviter(carrier.getScacCode());
            invitations.add(invitation);
        }
        waveBlRegistrationFormRequestDto.setInvitations(invitations.toArray(Invitation[]::new));
        // Follow wavebl integration doc and provide unique invitation code like 'wave123' for each registration call
        String invitationCode = "wave" + providerInvocation.getId();
        Optional<WaveBLResponse> optionalWaveBLResponse = waveBlClient.registerWaveBlBusinessUnit(waveBlRegistrationFormRequestDto, invitationCode);
        providerInvocation.setStatus(WaveBLInvocationStatus.FAILED.name());
        optionalWaveBLResponse.ifPresent(response -> {
            log.info("wave bl response {}", response);
            providerInvocation.setResponse(WaveBLInttraResponse.builder().waveBLResponse(response).build());
            if (response.getErrorCode() == SUCCESS_CODE) {
                providerInvocation.setStatus(WaveBLInvocationStatus.SUBMITTED.name());
            }
        });
        updateResponse(inttraPrincipal, providerInvocation);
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
