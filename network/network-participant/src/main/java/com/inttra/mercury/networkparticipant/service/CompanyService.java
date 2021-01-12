package com.inttra.mercury.networkparticipant.service;

import com.google.common.base.Strings;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.InttraUserDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessContact;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.validation.ValidationException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class CompanyService {

    private static final String BRAZIL = "BRAZIL";
    private static final String ARGENTINA = "ARGENTINA";
    private static final String MY_ADMIN_HOST = "MY_ADMIN";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APR = "APR";
    private static Map<String, String> ROLESMAP = new HashMap<>();

    private InttraCompanyDao inttraCompanyDao;
    private InttraUserDao inttraUserDao;
    @Inject
    public CompanyService(InttraCompanyDao inttraCompanyDao, InttraUserDao inttraUserDao) {
        this.inttraCompanyDao = inttraCompanyDao;
        this.inttraUserDao = inttraUserDao;

        ROLESMAP.put("Customs House Broker", "Customshouse Broker");
        ROLESMAP.put("Freight Forwarder", "ExportForwarder");
        ROLESMAP.put("Notify Party", "NotifyParty");
    }

    public void createCompanyInLegacy(CompanyCreationRequest companyCreationRequest) {
        log.info(String.format("Company creation (in legacy) started. CompanyName: %s, CompanyId: %s", companyCreationRequest.getCompanyName(), companyCreationRequest.getInttraCompanyId()));
        Long requestForAccessId = createCompanyAccessRequest(companyCreationRequest);
        log.debug("Request for access inserted: RequestForAccessId: " + requestForAccessId);

        ESApproveProcess approveResult = approveCompanyRequest(requestForAccessId, );
        log.debug("Approve company completed: response: " + JsonSupport.toJson(approveResult));

    }


    public long getNextInttraCompanyId() {
        return inttraCompanyDao.getNextInttraCompanyId();
    }



    private Long createCompanyAccessRequest(CompanyCreationRequest companyCreationRequest) {

        // insert ES_REQUEST_FOR_ACCESS
        ESRequestForAccess esRequestForAccess = buildESRequestForAccess(companyCreationRequest);
        inttraCompanyDao.insertESRequestForAccess(esRequestForAccess);
        log.debug("ES RequestFor access inserted: RegistrationId: " + companyCreationRequest.getRegistrationId());

        // insert ES_REQUEST_FOR_ACCESS_ADDRESSE
        inttraCompanyDao.insertESRequestForAccessAddress(buildESRequestForAccessAddress(companyCreationRequest, esRequestForAccess.getRequestForAccessId()));
        log.debug("Address inserted: RegistrationId: " + companyCreationRequest.getRegistrationId());

        // insert into ES_REQUEST_FOR_ACCESS_CONTACT_INFO
        inttraCompanyDao.insertESRequestForAccessContactInfo(buildESRequestForAccessContact(companyCreationRequest, esRequestForAccess.getRequestForAccessId()));
        log.debug("Contact Info inserted : RegistrationId: " + companyCreationRequest.getRegistrationId());

        return esRequestForAccess.getRequestForAccessId();
    }

    private Long getApproverUserId(String approverLoginName) {
        return inttraCompanyDao
    }

    private ESRequestForAccess buildESRequestForAccess(CompanyCreationRequest companyCreationRequest) {
        String country = companyCreationRequest.getCountry();
        String companyPassword  = UUID.randomUUID().toString(); // Dummy password.
        return ESRequestForAccess.builder()
                .requestForAccessId(inttraCompanyDao.getNextSequenceNumberForESRequestForAccess())
                .companyName(companyCreationRequest.getCompanyName())
                .status(STATUS_PENDING)
                .loginName(companyCreationRequest.getEmailAddress())
                .password(companyPassword)
                .role(companyCreationRequest.getCompanyRole())
                .dsiFlag(0)
                .legalAgreementId(2L)
                .clientHost(MY_ADMIN_HOST)
                .accessTypeId(1)
                .cuit(ARGENTINA.equalsIgnoreCase(country) ? Strings.emptyToNull(companyCreationRequest.getGovernmentId()) : null)
                .cnpj(BRAZIL.equalsIgnoreCase(country) ? Strings.emptyToNull(companyCreationRequest.getGovernmentId()) : null)
                .governmentId(!(ARGENTINA.equalsIgnoreCase(country) || BRAZIL.equalsIgnoreCase(country)) ? Strings.emptyToNull(companyCreationRequest.getGovernmentId()) : null)
                .externalReferenceId(companyCreationRequest.getRegistrationId()) // TODO: Validate RegistrationID In place of XlogID
                .build();
    }

    private ESRequestForAccessAddress buildESRequestForAccessAddress(CompanyCreationRequest companyCreationRequest, Long esRequestForAccessId) {
        return ESRequestForAccessAddress.builder()
                .requestForAccessId(esRequestForAccessId)
                .addressId(0L)
                .addressLine1(companyCreationRequest.getAddress1())
                .addressLine2(companyCreationRequest.getAddress2())
                .addressLine3(companyCreationRequest.getAddress3())
                .cityName(companyCreationRequest.getCity())
                .stateName(companyCreationRequest.getStateOrProvince())
                .countryName(companyCreationRequest.getCountry())
                .postalCode(companyCreationRequest.getPostalCode())
                .build();
    }

    private ESRequestForAccessContact buildESRequestForAccessContact(CompanyCreationRequest companyCreationRequest, Long esRequestForAccessId) {
        return ESRequestForAccessContact.builder()
                .requestForAccessId(esRequestForAccessId)
                .contactId(inttraCompanyDao.getNextSequenceNumberForESReqAccessContactInfo())
                .firstName(companyCreationRequest.getFirstName())
                .lastName(companyCreationRequest.getLastName())
                .email(companyCreationRequest.getEmailAddress())
                .phone(companyCreationRequest.getTelephoneNumber())
                .fax("0")
                .build();

    }

    private

    private ESApproveProcess approveCompanyRequest(Long requestForAccessId, Long sessionUserId, Long inttraCompanyId, String companyRole) {
        ESApproveProcess approvalResponse =  inttraCompanyDao.approveCompany(ESApproveProcess.builder()
                .requestAccessId(requestForAccessId)
                .sessionUserId(sessionUserId)
                .updateStatus(STATUS_APR)
                .activityType(resolveActivityRoleType(companyRole))
                .clientHost(MY_ADMIN_HOST)
                .companyId(inttraCompanyId)
                .build());
        return approvalResponse;
    }

    private String resolveActivityRoleType(String role) {
        return ROLESMAP.getOrDefault(role, role);
    }



}
