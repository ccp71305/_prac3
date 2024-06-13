package com.inttra.mercury.networkparticipant.service.provider.inttra;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.InttraAddress;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.model.company.CompanyRole;
import com.inttra.mercury.networkparticipant.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessContact;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.UUID;

@Slf4j
public class InttraCompanyService {

    private final InttraCompanyDao inttraCompanyDao;
    private final CompanyCreationConfig companyCreationConfig;

    private static final String BRAZIL = "BRAZIL";
    private static final String ARGENTINA = "ARGENTINA";
    private static final String MY_ADMIN_HOST = "MY_ADMIN";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APR = "APR";
    private static final String COMPANY_APPROVED_RESPONSE = "APPROVED";
    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_DEN = "DEN";

    @Inject
    public InttraCompanyService(CompanyCreationConfig companyCreationConfig, InttraCompanyDao inttraCompanyDao) {
        this.inttraCompanyDao = inttraCompanyDao;
        this.companyCreationConfig = companyCreationConfig;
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
            log.info("Approve company completed: response: " + JsonSupport.toJson(approveResult));

            if(approveResult == null || !COMPANY_APPROVED_RESPONSE.equalsIgnoreCase(approveResult.getResponseMessage())) {
                String errorMessage = approveResult!= null ? errorMessage = approveResult.getResponseMessage():"";
                throw new RuntimeException("Company Creation failed in legacy with response: "+errorMessage);
            }
            log.info(String.format("Time taken to create company %s in legacy is %s ms", companyCreationRequest.getInttraCompanyId(), System.currentTimeMillis() - startTime));

        }
        catch (Exception ex) {
            log.error(String.format("Error during Company creation (in legacy). CompanyName: %s, CompanyId: %s", companyCreationRequest.getCompanyName(), companyCreationRequest.getInttraCompanyId()), ex);
            throw ex;
        }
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
                .role(resolveActivityRoleType(companyCreationRequest.getCompanyRole()))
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

    private ESApproveProcess approveCompanyRequest(Long requestForAccessId, Long sessionUserId, Long inttraCompanyId, CompanyRole companyRole) {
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

    private String resolveActivityRoleType(CompanyRole companyRole) {
        if(companyRole == null || companyRole.getNetworkFunctionCodeType() == null) {
            throw new IllegalArgumentException("Invalid company role :" +companyRole);
        }
        return companyRole.getLegacyCompanyRole();
    }

    public void updateCompanyStatus(Integer inttraCompanyId, InttraPrincipal inttraPrincipal, String status) {
        if (status.equalsIgnoreCase(STATUS_ACTIVE)) {
            inttraCompanyDao.activateCompany(inttraCompanyId, inttraPrincipal.getLegacyId());
        } else {
            inttraCompanyDao.deactivateCompany(inttraCompanyId, inttraPrincipal.getLegacyId());
        }
    }

    @Transactional
    public void updateCompanyName(NetworkParticipant networkParticipant, InttraPrincipal inttraPrincipal) {

        inttraCompanyDao.updateCompanyName(networkParticipant.getInttraCompanyId(),
                inttraPrincipal.getLegacyId(),
                networkParticipant.getName());
    }

    public void updateCompanyAddress(Address address, Integer inttraCompanyId) {

        InttraAddress inttraAddress = convertMercuryAddressToInttraAddress(address, inttraCompanyId);

        if (isMandatoryFieldsPresent(inttraAddress)) {
            boolean createCombo = false;

            Integer geoAreaId = inttraCompanyDao.getExistingGeoArea(inttraAddress);

            if (geoAreaId != null && geoAreaId > 0) {
                inttraAddress.setGeoArea(geoAreaId);
                inttraCompanyDao.updateGeographyArea(inttraAddress);
            } else {
                Long newGeoAreaId = inttraCompanyDao.getNextSequenceNumberForGeographyArea();
                createCombo = inttraCompanyDao.createGeographyArea(inttraAddress, newGeoAreaId);
                inttraAddress.setGeoArea(newGeoAreaId.intValue());
            }

            String postalCode = inttraCompanyDao.getExistingPostalCode(inttraAddress);
            if (!Strings.isNullOrEmpty(postalCode)) {
                if (!createCombo && !isGeoAreaAndPostalCodeComboExist(inttraAddress)) {
                    createCombo = true;
                }
            } else {
                createCombo = inttraCompanyDao.createPostalCode(inttraAddress);
            }

            if (createCombo) {
                inttraCompanyDao.createPostalCodeAndGeographyAreaIdCombo(inttraAddress);
            }

            inttraCompanyDao.updateCompanyAddress(inttraAddress);

        }
    }

    private boolean isGeoAreaAndPostalCodeComboExist(InttraAddress inttraaddress) {
        return inttraCompanyDao.isGeoAreaAndPostalCodeComboExist(inttraaddress);
    }

    private boolean isMandatoryFieldsPresent(InttraAddress inttraaddress) {
        return (!inttraaddress.getAddressLine1().isEmpty()
                && !inttraaddress.getCountry().isEmpty()
                && !inttraaddress.getCity().isEmpty()
                && !inttraaddress.getPostalCode().isEmpty()) ? true : false;
    }

    public InttraAddress convertMercuryAddressToInttraAddress(Address address, Integer inttraCompanyId) {
        return InttraAddress.builder()
                .addressId(getInttraAddressId(inttraCompanyId))
                .addressLine1(address.getStreet1() != null ? address.getStreet1() : "")
                .addressLine2(address.getStreet2() != null ? address.getStreet2() : "")
                .addressLine3(address.getStreet3() != null ? address.getStreet3() : "")
                .country(address.getCountry() != null ? address.getCountry() : "")
                .state(address.getSubdivision() != null ? address.getSubdivision() : "")
                .city(address.getCity()  != null ? address.getCity() : "")
                .postalCode(address.getPostalCode() != null ? address.getPostalCode() : "")
                .build();
    }

    private Long getInttraAddressId(Integer inttraCompanyId) {
        return inttraCompanyDao.getInttraAddressId(inttraCompanyId);
    }

    public void updateGovernmentTaxId(InttraPrincipal inttraPrincipal, String governmentTaxId, Integer inttraCompanyId) {
        inttraCompanyDao.updateGovernmentId(governmentTaxId, inttraCompanyId, inttraPrincipal.getLegacyId());
    }

    public void removeParent(int inttraCompany, int companyLevel){
        inttraCompanyDao.removeParent(inttraCompany, companyLevel);
    }

    public int insertParent(int inttraParentCompany, int inttraCompany, int companyLevel){
        return inttraCompanyDao.insertParent(inttraParentCompany, inttraCompany, companyLevel);
    }
}
