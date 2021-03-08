package com.inttra.mercury.compliance.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.compliance.model.ComplianceListScreenRequest;
import com.inttra.mercury.compliance.model.ComplianceListScreenResponse;
import com.inttra.mercury.compliance.model.Coordinate;
import com.inttra.mercury.compliance.model.ExceptionType;
import com.inttra.mercury.compliance.model.Party;
import com.inttra.mercury.compliance.model.ProcessingException;
import com.inttra.mercury.compliance.model.RequestHeader;
import com.inttra.mercury.compliance.model.ResponseHeader;
import com.inttra.mercury.compliance.model.ResponseStatus;
import com.inttra.mercury.compliance.model.Results;
import com.inttra.mercury.registration.service.RegistrationService;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.Contact;
import com.inttra.mercury.rps.model.ContactType;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerIn;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.model.PartnerType;
import com.inttra.mercury.rps.model.PartnerTypeType;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ValidationException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class ComplianceService {

    private RestrictedPartyScreeningService rpsService;
    private RegistrationService registrationService;

    @Inject
    public ComplianceService(RestrictedPartyScreeningService rpsService, RegistrationService registrationService){
        this.rpsService = rpsService;
        this.registrationService = registrationService;
    }

    public ComplianceListScreenResponse doCompliance(ComplianceListScreenRequest complianceListScreenRequest) {
        try {
            String registrationId = getRegistrationId(complianceListScreenRequest);

            log.info("Compliance Check for registrationId: "  + registrationId);
            List<Party> partyList = complianceListScreenRequest.getRequestPayload().getPartyGroup().getPartyList();

            if(partyList.size() > 1) {
                throw new ValidationException("Only one party can be validated at a time");
            }

            PartnerInboundRequest inboundRequest = buildPartnerInboundRequest(partyList.get(0), registrationId);
            PartnerOutboundResponse response = rpsService.screenParty(inboundRequest);

            if(response == null) {
                throw new RuntimeException("Invalid/emtpy response from rps service");
            }

            registrationService.updateOfacStatus(registrationId, Long.parseLong(inboundRequest.getPartner_Id()), response.getResponseStatus().name());

            return buildResponse(complianceListScreenRequest.getRequestHeader(), response, null);
        }
        catch (Exception ex) {
            log.error(String.format("Error during compliance check: %s", registrationService), ex);
            return buildResponse(complianceListScreenRequest.getRequestHeader(), null, ex.getMessage());
        }
    }

    private PartnerInboundRequest buildPartnerInboundRequest(Party party, String registrationId) {

        if(party == null) {
            throw new RuntimeException("Party cannot be null");
        }
        if( Strings.isNullOrEmpty(registrationId)) {
            throw new RuntimeException("RegistrationId cannot be null");
        }

        Long inttraCompanyId = registrationService.getInttraCompanyId(registrationId);
        if (inttraCompanyId == null) {
            throw new RuntimeException("CompanyId not found for registrationId : " + registrationId);
        }

        log.info(String.format("InttraCompanyId %s for registrationId: %s", inttraCompanyId.toString(), registrationId));

        IntegrationMessageControl integrationMessageControl = IntegrationMessageControl.builder()
                .action(Action.FULL_UPDATE)  // Updated to FULL update as recommended by Gardner Hutchins
                .businessKey(BusinessKey.builder().partnerId(inttraCompanyId.toString()).build())
                .build();

        PartnerIn partnerIn = PartnerIn.builder()
                .addressLine1(party.getAddress() != null ? party.getAddress().getStreetAddress() : null)
                .city(party.getAddress() != null ? party.getAddress().getCityName() : null)
                .countryCode(party.getAddress() != null ? party.getAddress().getCountryCode() : null)
                .postalCode(party.getAddress() != null ? party.getAddress().getPostalCode() : null)
                .active("Y")
                .name(party.getName())
                .partnerId(inttraCompanyId.toString())
                .skipNewDPL("Y")
                .contacts(getPartyContacts(party))
                .partnerTypes(Collections.singletonList(PartnerType.builder().partnerType(PartnerTypeType.EXPORTER).build()))
                .build();

        return PartnerInboundRequest.builder()
                .integrationMessageControl(integrationMessageControl)
                .partnerIn(partnerIn)
                .build();
    }

    private List<Contact> getPartyContacts(Party party) {
        List<Contact> contactList = new ArrayList<>();
        if (party!= null && party.getContactList() != null) {
            party.getContactList().stream().filter(Objects::nonNull)
                    .forEach(pContact -> {
                        if(pContact != null && pContact.getCoordinateList() != null && !pContact.getCoordinateList().isEmpty()) {
                            String contactName = pContact.getName();
                            contactList.addAll(getContacts(pContact.getCoordinateList(), contactName));
                        }
            });

            return contactList;
        }

        return Collections.emptyList();
    }

    private List<Contact> getContacts(List<Coordinate> coordinateList , String contactName) {
        List<Contact> contactList = new ArrayList<>();

        if(coordinateList != null && !coordinateList.isEmpty()) {
            coordinateList.stream().filter(Objects::nonNull)
                    .forEach(coordinate -> {
                            if(coordinate != null && coordinate.getEmailList() != null && !coordinate.getEmailList().isEmpty()) {
                                contactList.addAll(coordinate.getEmailList().stream()
                                        .filter(Objects::nonNull)
                                        .map(email ->buildContactFromEmail(email, contactName))
                                        .filter(Objects::nonNull)
                                        .collect(Collectors.toList()));

                            }

                            if(coordinate != null && coordinate.getPhoneList() != null && !coordinate.getPhoneList().isEmpty()) {
                                contactList.addAll(coordinate.getPhoneList().stream()
                                        .filter(Objects::nonNull)
                                        .map(phone -> buildContactFromPhone(phone ,contactName))
                                        .filter(Objects::nonNull)
                                        .collect(Collectors.toList()));

                            }
                    });
        }
        return contactList;
    }

    private Contact buildContactFromEmail(String emailAddress, String contactName) {
        if(Strings.isNullOrEmpty(emailAddress)) {
            return null;
        }

        return Contact.builder()
                .contactName(contactName)
                .contactType(ContactType.IC)
                .email(emailAddress)
                .build();
    }

    private Contact buildContactFromPhone(String phoneNumber, String contactName) {
        if(Strings.isNullOrEmpty(phoneNumber)) {
            return null;
        }
        return Contact.builder()
                .contactName(contactName)
                .contactType(ContactType.IC)
                .phone(phoneNumber)
                .build();
    }

    private String getRegistrationId(ComplianceListScreenRequest request) {
        BigDecimal xlogId = null;
        if(request != null && request.getRequestHeader() != null) {
            xlogId = request.getRequestHeader().getRequestXlogID();
        }

        if(xlogId == null) {
           throw new ValidationException("XlogId cannot be null");
        }
        return xlogId.toPlainString();
    }

    private ComplianceListScreenResponse buildResponse(RequestHeader requestHeader, PartnerOutboundResponse partnerOutboundResponse, String exceptionMessage) {

        ProcessingException processingException  = null;
        ResponseStatus responseStatus = ResponseStatus.ProcessingCompleted;

        if(!Strings.isNullOrEmpty(exceptionMessage))  {
            processingException = new ProcessingException();
            ExceptionType exceptionType = new ExceptionType();
            exceptionType.setDescription(exceptionMessage);
            processingException.setExceptionTypeList(Collections.singletonList(exceptionType));
            responseStatus = ResponseStatus.ProcessingFailed;
        }

        ResponseHeader header = ResponseHeader.builder()
                                .correlationId(requestHeader.getRequestId())
                .receiverId(requestHeader.getReceiverId())
                .requestXlogID(requestHeader.getRequestXlogID())
                .responseDateTimeStamp(new Date())
                .responseStatus(responseStatus)
                .senderId(requestHeader.getSenderId())
                .processingException(processingException)
                .build();

        Results results = getResult(partnerOutboundResponse);
        return ComplianceListScreenResponse.builder()
                .responseHeader(header)
                .results(results)
                .build();
    }

    private Results getResult(PartnerOutboundResponse response) {
        if (response != null) {
            if(RpsStatus.PASS.equals(response.getResponseStatus())) {
                return Results.builder().failureReported(false).build();
            }
            else {
                return Results.builder().failureReported(true).build();
            }
        }
        return Results.builder().failureReported(true).build();
    }
}
