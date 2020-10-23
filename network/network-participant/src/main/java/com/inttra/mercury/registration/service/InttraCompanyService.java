package com.inttra.mercury.registration.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.registration.model.AggregatedValidationException;
import com.inttra.mercury.registration.model.ExceptionBlock;
import com.inttra.mercury.registration.model.ExceptionType;
import com.inttra.mercury.registration.model.RegAccessAddress;
import com.inttra.mercury.registration.model.RegAccessContact;
import com.inttra.mercury.registration.model.ReqAccessCompany;
import com.inttra.mercury.registration.model.ReqAccessResult;
import com.inttra.mercury.registration.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.registration.persistence.inttra.InttraUserDao;
import com.inttra.mercury.registration.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.registration.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.registration.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.registration.persistence.inttra.model.ESRequestForAccessCarriers;
import com.inttra.mercury.registration.persistence.inttra.model.ESRequestForAccessContact;
import com.inttra.mercury.registration.persistence.inttra.model.InttraCarrier;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.model.XlogEventDetail;
import com.inttra.mercury.xlog.service.XlogService;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.validation.ValidationException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class InttraCompanyService {

    private static final String BRAZIL = "BRAZIL";
    private static final String ARGENTINA = "ARGENTINA";
    private static final String CARRIER_SPLIT_CHAR = ";";
    private static final String STATUS_APR = "APR";
    private static final String STATUS_PENDING = "PENDING";
    private static final String REG_CLIENT_HOST = "SDFC";
    private static final int REG_XLOG_ERROR_CODE = 15002;
    private static final int REGISTRTION_EVENT_TYPE_ID = 150;
    private static final String REG_COMPANY_APPROVED_RESPONSE = "APPROVED";
    private static final String SF_STATUS_APPROVED = "Successfully created";

    private InttraCompanyDao inttraCompanyDao;
    private InttraUserDao inttraUserDao;
    private XlogService xlogService;
    private RegistrationService registrationService;

    private static int MAX_PASSWORD_GENERATION_RETRY = 10;

    private static Map<String, String> ROLESMAP = new HashMap<>();

    @Inject
    public InttraCompanyService(InttraCompanyDao inttraCompanyDao, InttraUserDao inttraUserDao, XlogService xlogService, RegistrationService registrationService) {
        this.inttraCompanyDao = inttraCompanyDao;
        this.xlogService = xlogService;
        this.inttraUserDao = inttraUserDao;
        this.registrationService = registrationService;

        ROLESMAP.put("Customs House Broker", "Customshouse Broker");
        ROLESMAP.put("Freight Forwarder", "ExportForwarder");
        ROLESMAP.put("Notify Party", "NotifyParty");
    }


    @Transactional
    public ReqAccessResult createAccount(ReqAccessCompany account){
        log.debug("Create inttra account started - request: "  + JsonSupport.toJson(account));
        ReqAccessResult result = new ReqAccessResult();
        result.setExternalReferenceId(account.getExternalReferenceId().trim());
        XlogDetail xlogDetail = null;
        try {

            String externalId = Strings.nullToEmpty(account.getExternalReferenceId()).trim();
            validateExternalId(externalId);
            log.debug("External Id: " + externalId);

            xlogDetail = getXlogDetails(externalId);
            xlogDetail.startEvent(REGISTRTION_EVENT_TYPE_ID);
            log.debug("Registration XlogEvent started.");

            validFields(account, result, xlogDetail);

            if (SF_STATUS_APPROVED.equalsIgnoreCase(account.getSalesForceAccountCreationStatus())) {
                //Business Validations
                validatePrimaryBusinessFunctionValue(account.getPrimaryBusinessFunction());
                setApproverId(account);
                log.debug("Business Validation completed.");

                String companyAccessPassword = generateCompanyPassword();
                Long requestForAccessId = createCompanyAccessRequest(account, companyAccessPassword);
                log.debug("Request for access inserted: RequestForAccessId: " + requestForAccessId);

                Long inttraCompanyId = getInttraCompanyId(externalId);
                log.info("Creating company for inttraCompanyId: " + inttraCompanyId);
                ESApproveProcess approveResult = approveCompanyRequest(requestForAccessId, account, inttraCompanyId);
                log.debug("Approve company completed: response: " + JsonSupport.toJson(approveResult));

                registrationService.updateCompanyCreationStatus(externalId, inttraCompanyId,
                        approveResult.getResponseMessage().equalsIgnoreCase(REG_COMPANY_APPROVED_RESPONSE) ? "CREATED" : "FAILED");

                setResultResponse(account, approveResult, result);
                xlogDetail.getXlog().setCustomerCompanyId(Integer.valueOf(approveResult.getCompanyId().toString()));
            }
        }
        catch (AggregatedValidationException aEx) {
            log.error("Exception occured during validation:", aEx);
            aEx.getValidationExceptionSet().forEach(exception -> addException(result, exception.getMessage()));
        }
        catch (ValidationException vEx) {
            log.error("Exception occured during validation:", vEx);
            addException(result, vEx.getMessage());
        }

        if (xlogDetail != null) {
            populateXlogErrors(xlogDetail, result);
            xlogDetail.endEvent();
            xlogService.updateXLOG(xlogDetail);
        }
        return result;
    }

    private Long getInttraCompanyId(String registrationId) {
        Long inttraCompanyId = registrationService.getInttraCompanyId(registrationId);

        if(inttraCompanyId == null || inttraCompanyId == 0) {
            throw new ValidationException("InttraCompanyId was not found for registrationId: " + registrationId);
        }

        return  inttraCompanyId;
    }

    private void setResultResponse(ReqAccessCompany account, ESApproveProcess approveResult, ReqAccessResult result) {
        result.setIwLogin(account.getContactInformation().getIwLogin());
        result.setIwuserID(nullOrStringValue(approveResult.getUserId()));
        result.setContactID(nullOrStringValue(approveResult.getContactId()));
        result.setCompanyINTTRAID(nullOrStringValue(approveResult.getCompanyId()));
    }

    private String nullOrStringValue(Object object) {
        return object == null ? null : object.toString();
    }


    private void validFields(ReqAccessCompany account, ReqAccessResult result, XlogDetail xlogDetail) {
        Set<ValidationException> validationExceptionSet = ValidationSupport.validateFields(account);
        log.debug("Object validation completed.");
        if(validationExceptionSet != null && !validationExceptionSet.isEmpty()) {
            throw new AggregatedValidationException(validationExceptionSet);
        }
    }


    private void populateXlogErrors(XlogDetail xlogDetail, ReqAccessResult result) {
        if(xlogDetail != null && result != null && result.getExceptionBlock() != null && result.getExceptionBlock().getException() != null) {
            for (ExceptionType  exceptionType:  result.getExceptionBlock().getException()) {
                XlogEventDetail xlogEventDetail = XlogEventDetail.builder().xlogEventTypeId(REGISTRTION_EVENT_TYPE_ID)
                        .xlogCodeId(new BigDecimal(REG_XLOG_ERROR_CODE))
                        .xlogDate(new Date()).comments(exceptionType.getDetail()).build();
                xlogDetail.addEventDetail(xlogEventDetail);
            }
        }
    }

    private XlogDetail getXlogDetails(String externalRefId) {
        XlogDetail xlogDetail = xlogService.getXlogDetail(new BigDecimal(externalRefId));
        if(xlogDetail == null) {
            throw new ValidationException("No xlog details found for ExternalRefId: " + externalRefId);
        }
        return xlogDetail;
    }

    private void setApproverId(ReqAccessCompany reqAccessCompany) {
        Long userId = inttraUserDao.getUserIdFromloginName(reqAccessCompany.getApproveINTTRAUserName());
        if(userId == null) {
            throw new ValidationException("ApproverINTTRAUserName " + reqAccessCompany.getApproveINTTRAUserName() + "is not a valid user.");
        }
        reqAccessCompany.setApproverId(userId);
    }

    private void validateExternalId(String externalId) {
        if (Strings.isNullOrEmpty(externalId)) {
            throw new ValidationException("ExternalReferenceId cannot be empty");
        }
        else if (!isBigDecimal(externalId)) {
            throw new ValidationException("ExternalReferenceId is not in correct format (BigDecimal)");
        }
        else if (inttraCompanyDao.requestAccountFoundByExternalId(externalId.trim())) {
            throw new ValidationException("ExternalReferenceId [" + externalId + "] already exist");
        }
    }
    
    private boolean isBigDecimal(String externalId) {
        try {
            new BigDecimal(externalId);
        } catch (NullPointerException | NumberFormatException e) {
            return false;
        }
        return true;
    }

    private void validatePrimaryBusinessFunctionValue(String primaryBusinessFunction) {
        if ("Other".equalsIgnoreCase(primaryBusinessFunction)) {
           throw new ValidationException("Primary Business Function value 'Other' is not a supported Activity Type.");
        }
    }

    private void addException(ReqAccessResult result, String message) {
        log.error("Registration Exception: " + message);
        if (result.getExceptionBlock() == null) {
            result.setExceptionBlock(new ExceptionBlock());
        }
        result.getExceptionBlock().getException()
                .add(ExceptionType.builder().detail(message).build());
    }

    private Long createCompanyAccessRequest(ReqAccessCompany account, String dbPassword) {

        // insert ES_REQUEST_FOR_ACCESS
        ESRequestForAccess esRequestForAccess = buildESRequestForAccess(account, dbPassword);
        inttraCompanyDao.insertESRequestForAccess(esRequestForAccess);
        log.debug("ES RequestFor access inserted");

        // insert ES_REQUEST_FOR_ACCESS_ADDRESSE
        inttraCompanyDao.insertESRequestForAccessAddress(buildESRequestForAccessAddress(account.getAddressInformation(), esRequestForAccess.getRequestForAccessId()));
        log.debug("Address inserted");

        // insert into ES_REQUEST_FOR_ACCESS_CONTACT_INFO
        inttraCompanyDao.insertESRequestForAccessContactInfo(buildESRequestForAccessContact(account.getContactInformation(), esRequestForAccess.getRequestForAccessId()));
        log.debug("Contact Info inserted");

        Set<InttraCarrier> inttraCarrierSet = inttraCompanyDao.getInttraCarrierSet();
        String[] carrierNames = Strings.nullToEmpty(account.getCarrier()).trim().split(CARRIER_SPLIT_CHAR);
        Set<ESRequestForAccessCarriers> esRequestForAccessCarriersSet = Arrays.stream(carrierNames).filter(Objects::nonNull)
                .map(carrierName -> getInttraCarrier(inttraCarrierSet, carrierName))
                .filter(Objects::nonNull)
                .map(inttraCarrier -> ESRequestForAccessCarriers.builder()
                        .requestAccessId(esRequestForAccess.getRequestForAccessId())
                        .carrierId(inttraCarrier.getCarrierId())
                        .carrierName(inttraCarrier.getCarrierName())
                        .memberFlag(1)
                        .build())
                .collect(Collectors.toSet());
        inttraCompanyDao.insertESRequestAccessCarriers(esRequestForAccessCarriersSet);
        log.debug("Carriers inserted");
        return esRequestForAccess.getRequestForAccessId();
    }

    private ESApproveProcess approveCompanyRequest(Long requestForAccessId, ReqAccessCompany account, Long inttraCompanyId) {
        ESApproveProcess approvalResponse =  inttraCompanyDao.approveCompany(ESApproveProcess.builder()
                .requestAccessId(requestForAccessId)
                .sessionUserId(account.getApproverId())
                .updateStatus(STATUS_APR)
                .activityType(resolveActivityRoleType(account.getPrimaryBusinessFunction()))
                .clientHost(REG_CLIENT_HOST)
                .companyId(inttraCompanyId)
                .build());

        if (!REG_COMPANY_APPROVED_RESPONSE.equalsIgnoreCase(approvalResponse.getResponseMessage())) {
            throw new ValidationException("Company Approval denied: Error: " + approvalResponse.getResponseMessage());
        }
        return approvalResponse;
    }

    private InttraCarrier getInttraCarrier(Set<InttraCarrier> inttraCarrierSet, String carrierName) {
        return inttraCarrierSet.stream().filter(Objects::nonNull)
                .filter(inttraCarrier -> Strings.nullToEmpty(inttraCarrier.getCarrierName()).equalsIgnoreCase(carrierName))
                .filter(Objects::nonNull).findFirst().orElse(null);
    }

    private ESRequestForAccess buildESRequestForAccess(ReqAccessCompany account, String dbPassword) {
        String country = account.getAddressInformation().getCountry();
        return ESRequestForAccess.builder()
                .requestForAccessId(inttraCompanyDao.getNextSequenceNumberForESRequestForAccess())
                .companyName(account.getCompanyName())
                .status(STATUS_PENDING)
                .loginName(account.getContactInformation().getIwLogin())
                .password(dbPassword)
                .role(account.getPrimaryBusinessFunction())
                .dsiFlag(0)
                .legalAgreementId(2L)
                .clientHost(REG_CLIENT_HOST)
                .accessTypeId(1)
                .cuit(ARGENTINA.equalsIgnoreCase(country) ? Strings.emptyToNull(account.getGovernmentId()) : null)
                .cnpj(BRAZIL.equalsIgnoreCase(country) ? Strings.emptyToNull(account.getGovernmentId()) : null)
                .governmentId(!(ARGENTINA.equalsIgnoreCase(country) || BRAZIL.equalsIgnoreCase(country)) ? Strings.emptyToNull(account.getGovernmentId()) : null)
                .externalReferenceId(account.getExternalReferenceId().trim())
                .build();
    }

    private ESRequestForAccessAddress buildESRequestForAccessAddress(RegAccessAddress address, Long esRequestForAccessId) {
        return ESRequestForAccessAddress.builder()
                .requestForAccessId(esRequestForAccessId)
                .addressId(0L)
                .addressLine1(address.getAddress1())
                .addressLine2(address.getAddress2())
                .addressLine3(address.getAddress3())
                .cityName(address.getCity())
                .stateName(address.getStateOrProvince())
                .countryName(address.getCountry())
                .postalCode(address.getPostalCode())
                .build();
    }

    private ESRequestForAccessContact buildESRequestForAccessContact(RegAccessContact contact, Long esRequestForAccessId) {
        return ESRequestForAccessContact.builder()
                .requestForAccessId(esRequestForAccessId)
                .contactId(inttraCompanyDao.getNextSequenceNumberForESReqAccessContactInfo())
                .firstName(contact.getFirstName())
                .lastName(contact.getLastName())
                .email(contact.getEmailAddress())
                .phone(contact.getTelephoneNumber())
                .fax("0")
                .build();

    }

    private String generateCompanyPassword() {
        String dbPassword = null;
        for (int index = 0; index < MAX_PASSWORD_GENERATION_RETRY; index++) {
            dbPassword = CMD5Digest.generateDoubleDigest(UUID.randomUUID().toString());
            if (!inttraUserDao.doesUserPasswordExists(dbPassword)) {
                return dbPassword;
            }
        }
        throw  new RuntimeException("Error : Exceeded max retry attempts to created unqiue password.");
    }


    private String resolveActivityRoleType(String role) {
        return ROLESMAP.getOrDefault(role, role);
    }

}
