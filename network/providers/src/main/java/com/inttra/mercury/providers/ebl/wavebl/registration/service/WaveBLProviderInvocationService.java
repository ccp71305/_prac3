package com.inttra.mercury.providers.ebl.wavebl.registration.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.WaveBlClient;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.Invitation;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.LegalEntityFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.OrganizationFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.UserFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraRequest;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInvocationStatus;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class WaveBLProviderInvocationService extends ProviderInvocationService {

    public static final int SUCCESS_CODE = 0;
    private WaveBlClient waveBlClient;

    @Inject
    public WaveBLProviderInvocationService(WaveBlClient waveBlClient) {
        super();
        this.waveBlClient = waveBlClient;
    }

    @Override
    protected void preProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        providerInvocation.setRequestId(UUID.randomUUID().toString());
    }

    @Override
    protected void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        WaveBLInttraRequest request = (WaveBLInttraRequest) providerInvocation.getRequest();
        WaveBLRegistrationFormRequestDto waveBlRegistrationFormRequestDto = new WaveBLRegistrationFormRequestDto();
        waveBlRegistrationFormRequestDto.setThirdPartyId(String.valueOf(request.getRequestorCompanyId()));
        waveBlRegistrationFormRequestDto.setThirdParty("INTTRA");
        waveBlRegistrationFormRequestDto.setRequestToken(request.getRequestId());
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
        Optional<WaveBLResponse> optionalWaveBLResponse = waveBlClient.registerWaveBlBusinessUnit(waveBlRegistrationFormRequestDto, request.getRequestId());
        providerInvocation.setStatus(WaveBLInvocationStatus.FAILED.name());
        optionalWaveBLResponse.ifPresent(response -> {
            log.info("wave bl response {}", response);
            providerInvocation.setResponse(response);
            if (response.getErrorCode() == SUCCESS_CODE) {
                providerInvocation.setStatus(WaveBLInvocationStatus.SUBMITTED.name());
            }
        });
        updateResponse(inttraPrincipal, providerInvocation);
    }

    @Override
    protected void postProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {

    }

    @Override
    protected List<String> getProviderSpecificStatus() {
        return Arrays.stream(WaveBLInvocationStatus.values()).map(Enum::name).collect(Collectors.toList());
    }
}
