package com.inttra.mercury.networkparticipant.service;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessContact;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class CompanyService {

    private static final String BRAZIL = "BRAZIL";
    private static final String ARGENTINA = "ARGENTINA";
    private static final String MY_ADMIN_HOST = "MY_ADMIN";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APR = "APR";
    private static final String COMPANY_APPROVED_RESPONSE = "APPROVED";
    private static Map<String, String> ROLESMAP = new HashMap<>();

    private final InttraCompanyDao inttraCompanyDao;
    private final CompanyCreationConfig companyCreationConfig;
    private final NetworkParticipantService networkParticipantService;

    @Inject
    public CompanyService(CompanyCreationConfig companyCreationConfig, InttraCompanyDao inttraCompanyDao, NetworkParticipantService networkParticipantService) {
        this.inttraCompanyDao = inttraCompanyDao;
        this.companyCreationConfig = companyCreationConfig;
        this.networkParticipantService = networkParticipantService;

        ROLESMAP.put("Customs House Broker", "Customshouse Broker");
        ROLESMAP.put("Freight Forwarder", "ExportForwarder");
        ROLESMAP.put("Notify Party", "NotifyParty");
    }

    @Transactional
    public void createInttraCompany(InttraPrincipal inttraPrincipal, CompanyCreationRequest companyCreationRequest) {
        log.info(String.format("Company creation (in legacy) started. CompanyId: %s", companyCreationRequest.getInttraCompanyId()));

        try {
            long startTime = System.currentTimeMillis();
            Long requestForAccessId = createCompanyAccessRequest(companyCreationRequest);
            log.debug("Request for access inserted: RequestForAccessId: " + requestForAccessId);


            log.debug(companyCreationConfig.getApproverUserId());
            log.debug(companyCreationRequest.getInttraCompanyId());
            ESApproveProcess approveResult = approveCompanyRequest(requestForAccessId,
                    Long.parseLong(companyCreationConfig.getApproverUserId()),
                    Long.parseLong(companyCreationRequest.getInttraCompanyId()),
                    companyCreationRequest.getCompanyRole());
            log.info(String.format("Time taken to create company %s in legacy is %s ms", companyCreationRequest.getInttraCompanyId(), System.currentTimeMillis() - startTime));
            log.info("Approve company completed: response: " + JsonSupport.toJson(approveResult));

            if(approveResult == null || !COMPANY_APPROVED_RESPONSE.equalsIgnoreCase(approveResult.getResponseMessage())) {
                throw new RuntimeException("Company Creation failed in legacy with response: " + JsonSupport.toJson(approveResult));
            }

        }
        catch (Exception ex) {
            log.error(String.format("Error during Company creation (in legacy). CompanyName: %s, CompanyId: %s", companyCreationRequest.getCompanyName(), companyCreationRequest.getInttraCompanyId()), ex);
            throw new RuntimeException(ex);
        }
    }

    public void createNetworkParticipant(InttraPrincipal inttraPrincipal, CompanyCreationRequest companyCreationRequest) {
        log.info(String.format("Network Participant creation started. CompanyId: %s", companyCreationRequest.getInttraCompanyId()));

        try {
            long startTime = System.currentTimeMillis();
            NetworkParticipant newNetworkParticipant = networkParticipantService.addNetworkParticipant(buildNetworkParticipant(inttraPrincipal, companyCreationRequest));
            getBaseEntitlements(newNetworkParticipant.getId()).forEach(entitlement -> networkParticipantService.addEntitlement(entitlement));
            log.info(String.format("Time taken to create NetworkParticipant %s is %s ms", companyCreationRequest.getInttraCompanyId(), System.currentTimeMillis() - startTime));
        }
        catch (Exception ex) {
            log.error(String.format("Error during NetworkParticipant creation. CompanyName: %s, CompanyId: %s", companyCreationRequest.getCompanyName(), companyCreationRequest.getInttraCompanyId()), ex);
            throw new RuntimeException(ex);
        }

    }

    private NetworkParticipant buildNetworkParticipant(InttraPrincipal loggedInUser, CompanyCreationRequest companyCreationRequest) {
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(Integer.valueOf(companyCreationRequest.getInttraCompanyId()))
                .createdDateUtc(new Date())
                .createdBy(loggedInUser.calcFullName())
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(loggedInUser.calcFullName())
                .status("Active")
                .build();

        buildCompanyInfo(networkParticipant, companyCreationRequest);
        buildCompanyAddress(networkParticipant, companyCreationRequest);
        buildCompanyContact(networkParticipant, companyCreationRequest);
        return networkParticipant;
    }

    private void buildCompanyContact(NetworkParticipant networkParticipant, CompanyCreationRequest companyCreationRequest) {
        networkParticipant.setContact(Contact.builder()
                .firstName(companyCreationRequest.getFirstName())
                .surname(companyCreationRequest.getLastName())
                .emailAddress(companyCreationRequest.getEmailAddress())
                .primaryPhone(companyCreationRequest.getTelephoneNumber())
                .mobilePhone(companyCreationRequest.getMobileNumber())
                .fax(companyCreationRequest.getFaxNumber())
                .position(companyCreationRequest.getPosition())
                .preferredLanguage(networkParticipantService.getLanguageName(companyCreationRequest.getPreferredLanguage()))
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(networkParticipant.getLastModifiedBy())
                .build());
    }

    private void buildCompanyAddress(NetworkParticipant networkParticipant, CompanyCreationRequest companyCreationRequest) {
        networkParticipant.setAddress(Collections.singletonList(Address.builder()
                .street1(companyCreationRequest.getAddress1())
                .street2(companyCreationRequest.getAddress2())
                .street3(companyCreationRequest.getAddress3())
                .postalCode(companyCreationRequest.getPostalCode())
                .city(companyCreationRequest.getCity())
                .subdivision(companyCreationRequest.getStateOrProvince())
                .country(companyCreationRequest.getCountry())
                .type(Address.AddressType.Primary)
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(networkParticipant.getLastModifiedBy())
                .build()));
    }

    private void buildCompanyInfo(NetworkParticipant networkParticipant, CompanyCreationRequest companyCreationRequest) {
        networkParticipant.setNetworkFunction(Collections.singletonList(NetworkFunction.builder()
                .functionCode(getFunctionCode(companyCreationRequest.getCompanyRole()))
                .active(true)
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy(networkParticipant.getLastModifiedBy())
                .build()));
        networkParticipant.setName(companyCreationRequest.getCompanyName());
        networkParticipant.setRegistered(true);
        networkParticipant.setHeadquarter(true); // Todo: Assumption
        networkParticipant.setGlobalId(null);

        //NetworkParticipantIdentifiers
        networkParticipant.setIdentifier(Collections.singletonList(Identifier.<NetworkParticipantIdentifierType>builder()
                .type(NetworkParticipantIdentifierType.inttraCompanyId)
                .value(companyCreationRequest.getInttraCompanyId())
                .effectiveFromUtc(new Date())
                .build()));
    }

    private NetworkFunctionCodeType getFunctionCode(String companyFunction) {
        switch (companyFunction) {
            case "ExportForwarder" :
            case "Freight Forwarder":
                return NetworkFunctionCodeType.Forwarder;

            case "Carrier":
                return NetworkFunctionCodeType.Carrier_VO;

            case "Customs House Broker":
                return NetworkFunctionCodeType.CustomsBroker;

                default:
                    return NetworkFunctionCodeType.valueOf(companyFunction);
        }
    }

    private List<Entitlement> getBaseEntitlements(int networkParticipantId) {
        List<Entitlement> baseEntitlements = new ArrayList<>();

        baseEntitlements.add(Entitlement.builder()
                .module(ModuleType.Booking)
                .networkParticipantId(networkParticipantId)
                .effectiveStartDateUtc(new Date())
                .build());


        baseEntitlements.add(Entitlement.builder()
                .module(ModuleType.Network)
                .networkParticipantId(networkParticipantId)
                .effectiveStartDateUtc(new Date())
                .build());

        baseEntitlements.add(Entitlement.builder()
                .module(ModuleType.OceanSchedule)
                .networkParticipantId(networkParticipantId)
                .effectiveStartDateUtc(new Date())
                .build());

        return baseEntitlements;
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

    private ESRequestForAccess buildESRequestForAccess(CompanyCreationRequest companyCreationRequest) {
        String country = companyCreationRequest.getCountry();
        String companyPassword  = UUID.randomUUID().toString(); // Dummy password.
        Integer languageId = inttraCompanyDao.getLanguageId(companyCreationRequest.getPreferredLanguage());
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
                .preferredLanguageId(languageId)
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
