package com.inttra.mercury.compliance.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.compliance.model.Request.Contacts;
import com.inttra.mercury.compliance.model.Request.NPComplianceRequest;
import com.inttra.mercury.compliance.model.Response.NPComplianceResponse;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.Contact;
import com.inttra.mercury.rps.model.ContactType;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerIn;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.BadRequestException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class ComplianceScreeningService {

    private RestrictedPartyScreeningService rpsService;

    @Inject
    public ComplianceScreeningService(RestrictedPartyScreeningService restrictedPartyScreeningService) {
        rpsService = restrictedPartyScreeningService;
    }

    public NPComplianceResponse doCompliance(NPComplianceRequest npComplianceRequest) {

        validateFieldForEmpty(npComplianceRequest.getInttraCompanyId(), "InttraCompanyId cannot be empty");
        validateFieldForEmpty(npComplianceRequest.getCompanyName(), "Company name cannot be empty");

        log.info(String.format("Compliance Screening Service started for inttraCompanyId: %s",
                npComplianceRequest.getInttraCompanyId()));

        try {
            PartnerInboundRequest request = buildPartnerInboundRequest(npComplianceRequest);
            PartnerOutboundResponse response = rpsService.screenParty(request);

            if(response == null) {
                throw new RuntimeException("Invalid/empty response from rps service");
            }
            return NPComplianceResponse.builder()
                    .inttraCompanyId(npComplianceRequest.getInttraCompanyId())
                    .rpsStatus(response.getResponseStatus()).build();

        }
        catch (Exception ex) {
            log.error(String.format("Error during compliance check for company Id: %s", npComplianceRequest.getInttraCompanyId()), ex);
            return NPComplianceResponse.builder()
                    .inttraCompanyId(npComplianceRequest.getInttraCompanyId())
                    .error(ex.getMessage()).build();
        }

    }

    private PartnerInboundRequest buildPartnerInboundRequest(NPComplianceRequest npComplianceRequest) {
        IntegrationMessageControl integrationMessageControl = IntegrationMessageControl.builder()
                .action(Action.FULL_UPDATE) // Updated to FULL update as recommended by Gardner Hutchins
                .businessKey(BusinessKey.builder().partnerId(npComplianceRequest.getInttraCompanyId()).build())
                .build();

        PartnerIn partnerIn = PartnerIn.builder()
                .addressLine1(npComplianceRequest.getAddress() != null ? npComplianceRequest.getAddress().getAddressLine1() : null)
                .addressLine2(npComplianceRequest.getAddress() != null ? npComplianceRequest.getAddress().getAddressLine2() : null)
                .addressLine3(npComplianceRequest.getAddress() != null ? npComplianceRequest.getAddress().getAddressLine3() : null)
                .city(npComplianceRequest.getAddress() != null ? npComplianceRequest.getAddress().getCityName() : null)
                .countryCode(npComplianceRequest.getAddress() != null ? npComplianceRequest.getAddress().getCountryCode() : null)
                .postalCode(npComplianceRequest.getAddress() != null ? npComplianceRequest.getAddress().getPostalCode() : null)
                .active("Y")
                .name(npComplianceRequest.getCompanyName())
                .partnerId(npComplianceRequest.getInttraCompanyId())
                .skipNewDPL("Y")
                .contacts(getContacts(npComplianceRequest.getContacts()))
                .build();

        return PartnerInboundRequest.builder()
                .integrationMessageControl(integrationMessageControl)
                .partnerIn(partnerIn)
                .build();

    }

    private List<Contact> getContacts(Contacts contacts) {
        List<Contact> contactList = new ArrayList<>();
        if(contacts != null) {
            if (contacts.getEmailAddresses() != null && !contacts.getEmailAddresses().isEmpty()) {
                contacts.getEmailAddresses().stream().forEach(emailAddress -> {
                    contactList.add(Contact.builder()
                            .contactName(contacts.getName())
                            .email(emailAddress)
                            .contactType(ContactType.IC)
                            .build());
                });
            }

            if (contacts.getMobileNumbers() != null && !contacts.getMobileNumbers().isEmpty()) {
                contacts.getMobileNumbers().stream().forEach(mobile -> {
                    contactList.add(Contact.builder()
                            .contactName(contacts.getName())
                            .phone(mobile)
                            .contactType(ContactType.IC)
                            .build());
                });
            }

            if (contacts.getPhoneNumbers() != null && !contacts.getPhoneNumbers().isEmpty()) {
                contacts.getPhoneNumbers().stream().forEach(phone -> {
                    contactList.add(Contact.builder()
                            .contactName(contacts.getName())
                            .phone(phone)
                            .contactType(ContactType.IC)
                            .build());
                });
            }
        }

        return contactList;
    }

    private void validateFieldForEmpty(String value, String errorMessage) {
        if(Strings.isNullOrEmpty(value) || Strings.isNullOrEmpty(value.trim())) {
            throw new BadRequestException(errorMessage);
        }
    }
}
