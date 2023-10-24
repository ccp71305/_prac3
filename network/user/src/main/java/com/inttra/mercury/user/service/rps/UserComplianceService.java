package com.inttra.mercury.user.service.rps;


import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.Contact;
import com.inttra.mercury.rps.model.ContactType;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerIn;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ProcessingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class UserComplianceService {

    private RestrictedPartyScreeningService restrictedPartyScreeningService;

    @Inject
    public UserComplianceService(RestrictedPartyScreeningService restrictedPartyScreeningService) {
        this.restrictedPartyScreeningService = restrictedPartyScreeningService;
    }

    public boolean doCompliance(User user) {

        try{
            PartnerInboundRequest request = buildPartnerInboundRequest(user);
            PartnerOutboundResponse response = restrictedPartyScreeningService.screenParty(request);

            if(response == null) {
                throw new ProcessingException("Invalid/empty response from rps service");
            }
            return RpsStatus.PASS.equals(response.getResponseStatus());
        }
        catch (Exception ex) {
            String errorMessage = String.format("Error during compliance check for User: %s - %s", user.getLoginName(), user.getUserId());
            log.error(errorMessage, ex);
            throw new RuntimeException(ex);
        }
    }


    private PartnerInboundRequest buildPartnerInboundRequest(User user) {
        if(user == null || user.getUserId() == null) {
            throw new BadRequestException("User/UserId cannot be null");
        }

        IntegrationMessageControl integrationMessageControl = IntegrationMessageControl.builder()
                .action(Action.FULL_UPDATE)
                .businessKey(BusinessKey.builder().partnerId(user.getUserId().toString()).build())
                .build();

        String userName = String.join(" ", Arrays.asList(Strings.nullToEmpty(user.getFirstName()),
                Strings.nullToEmpty(user.getMiddleName()), Strings.nullToEmpty(user.getSurName())));
        PartnerIn partnerIn = PartnerIn.builder()
                .active("Y")
                .name(userName)
                .partnerId(user.getUserId().toString())
                .skipNewDPL("Y")
                .contacts(getUserContacts(user))
                .build();

        return PartnerInboundRequest.builder()
                .integrationMessageControl(integrationMessageControl)
                .partnerIn(partnerIn)
                .build();
    }

    private List<Contact> getUserContacts(User user) {
        List<Contact> userContacts = new ArrayList<>();

        if(user != null) {
            String contactName = String.join(" ", Arrays.asList(Strings.nullToEmpty(user.getFirstName()), Strings.nullToEmpty(user.getMiddleName()), Strings.nullToEmpty(user.getSurName())));

            // primary contacts
            if(!Strings.isNullOrEmpty(user.getEmailAddress())) {
                userContacts.add(Contact.builder().contactName(contactName).contactType(ContactType.IC).email(user.getEmailAddress()).build());
            }

            if(!Strings.isNullOrEmpty(user.getPrimaryPhone())) {
                userContacts.add(Contact.builder().contactName(contactName).contactType(ContactType.IC).phone(user.getPrimaryPhone()).build());
            }

            if(!Strings.isNullOrEmpty(user.getSecondaryEmailAddress())) {
                userContacts.add(Contact.builder().contactName(contactName).contactType(ContactType.IC).email(user.getSecondaryEmailAddress()).build());
            }

            if(!Strings.isNullOrEmpty(user.getMobilePhone())) {
                userContacts.add(Contact.builder().contactName(contactName).contactType(ContactType.IC).phone(user.getSecondaryEmailAddress()).build());
            }

        }
        return userContacts;
    }
}
