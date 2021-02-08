package com.inttra.mercury.registration.services;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.model.AssignUserRequest;
import com.inttra.mercury.registration.model.Audit;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.model.VersionMismatchException;
import com.inttra.mercury.registration.networkservices.company.CompanyComplianceService;
import com.inttra.mercury.registration.networkservices.company.CompanyService;
import com.inttra.mercury.registration.networkservices.company.model.Address;
import com.inttra.mercury.registration.networkservices.company.model.CompanyCreationRequest;
import com.inttra.mercury.registration.networkservices.company.model.Contacts;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceRequest;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceResponse;
import com.inttra.mercury.registration.networkservices.company.model.RpsStatus;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

import static com.inttra.mercury.registration.model.Constants.DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_COMPANY_CREATED;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_COMPLIANCE_CHECK;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_INTTRACOMPANY_ID_ASSIGNED;

@Slf4j
public class RegistrationService {

    private RegistrationDao registrationDao;
    private final ExecutorService executorService;
    private CompanyService companyService;
    private CompanyComplianceService companyComplianceService;

    @Inject
    public RegistrationService(RegistrationDao registrationDao,
                               @Named("processor") ExecutorService executorService,
                               CompanyService companyService,
                               CompanyComplianceService companyComplianceService) {
        this.registrationDao = registrationDao;
        this.executorService = executorService;
        this.companyService = companyService;
        this.companyComplianceService = companyComplianceService;
    }

    public RegistrationDetail register(InttraPrincipal loggedInUser, RegistrationDetail registrationDetail) {
        log.info("Registration Started for company: " + registrationDetail.getCompanyName());
        // Supplement registration message
        registrationDetail.setRegistrationStatus(RegistrationStatus.SUBMITTED);
        registrationDetail.setAudit(new Audit(loggedInUser));
        registrationDetail.setExpiresOn(calcExpiresOn(registrationDetail.getAudit().getCreatedDateUtc()));
        registrationDetail.addToMessageLog(Constants.LOG_MESSAGE_SUBMITTED, registrationDetail.getAudit());
        registrationDetail.setSubmittedOn(OffsetDateTime.now(Clock.systemUTC()));

        RegistrationDetail savedRegistration = null;
        try {
            // Initial save to DynamoDB
            savedRegistration = registrationDao.save(registrationDetail);
            process(loggedInUser, savedRegistration);
        }
        catch (Exception ex) {
            log.error("Error during registration for company:  " + registrationDetail.getCompanyName(), ex);
            throw ex;
        }

        return savedRegistration;
    }

    public RegistrationDetail updateRegistration(InttraPrincipal loggedInUser, RegistrationDetail registrationDetailToBeUpdated, boolean triggerOfacCheck) {
        if(registrationDetailToBeUpdated == null) {
            throw new BadRequestException("Registration cannot be empty");
        }
        if(Strings.isNullOrEmpty(registrationDetailToBeUpdated.getRegistrationId())) {
            throw new IllegalArgumentException("RegistrationId cannot be empty");
        }
        RegistrationDetail registrationFromDB = getRegistrationDetailForId(registrationDetailToBeUpdated.getRegistrationId(), registrationDetailToBeUpdated.getVersion());
        supplementRegistrationDetailForUpdate(registrationDetailToBeUpdated, registrationFromDB, loggedInUser, registrationDetailToBeUpdated.getLogMessage());
        RegistrationDetail updatedRegistration = updateRegistrationDetail(registrationDetailToBeUpdated);

        if(triggerOfacCheck) {
            return doComplianceCheck(loggedInUser, updatedRegistration);
        }
        return updatedRegistration;
    }

    public List<RegistrationDetail> getAllRegistrationRecords() {
        return Arrays.stream(RegistrationStatus.values())
                .map(status -> getRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN))
                .flatMap(List::stream)
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }

    public List<RegistrationDetail> getAllOpenedRegistrationRecords() {
        return Arrays.stream(RegistrationStatus.values())
                .filter(status -> !status.isTerminal())
                .map(status -> getRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN))
                .flatMap(List::stream)
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }

    public List<RegistrationDetail> getAllAssignedToUserRegistrationRecords(String userId) {
        return Arrays.stream(RegistrationStatus.values())
                .filter(status -> !status.isTerminal())
                .map(status -> getAssignedRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN, userId))
                .flatMap(List::stream)
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }

    public List<RegistrationDetail> getAllUnassignedRegistrationRecords() {
        return Arrays.stream(RegistrationStatus.values())
                .filter(status -> !status.isTerminal())
                .map(status -> getUnAssignedRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN))
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .filter(reg -> Strings.isNullOrEmpty(reg.getAssignedToUserId()))
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }


    public List<RegistrationDetail> getAllRegistrationStatusWithTerminalStatus() {
        return Arrays.stream(RegistrationStatus.values())
                .filter(status -> status.isTerminal())
                .map(status -> getRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN))
                .flatMap(List::stream)
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }

    public RegistrationDetail getRegistrationDetailForId(String registrationId) {
        return getRegistrationDetailForId(registrationId, null);
    }

    public RegistrationDetail assignUser(InttraPrincipal actor, AssignUserRequest assignUserRequest) {
        RegistrationDetail registrationDetailFromDB = getRegistrationDetailForId(assignUserRequest.getRegistrationId());
        RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                .assignedToUserId(assignUserRequest.getAssignToUserId())
                .assignedToUser(assignUserRequest.getAssignToUserName())
                .version(assignUserRequest.getVersionNumber())
                .build();

        supplementRegistrationDetailForUpdate(registrationDetailToUpdate, registrationDetailFromDB, actor,
                String.format(Constants.LOG_MESSAGE_ASSIGNED_FORMAT, assignUserRequest.getAssignToUserName(), assignUserRequest.getAssignToUserId()));

        return updateRegistrationDetail(registrationDetailToUpdate);
    }

    public RegistrationDetail createCompany(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        RegistrationDetail persistedRegistrationDetail = getRegistrationDetailForId(registrationId, versionNumber);
        if(!RegistrationStatus.OFAC_PASSED.equals(persistedRegistrationDetail.getRegistrationStatus())) {
            throw new IllegalStateException("Company can only be created when compliance check status is passed for registrationId: " + registrationId);
        }

        RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                .version(persistedRegistrationDetail.getVersion())
                .build();
        String logMessage = LOG_MESSAGE_COMPANY_CREATED;
        try {
            companyService.createCompany(buildCompanyCreationRequest(persistedRegistrationDetail));
            log.info("Company created for registration: " + registrationId);
            registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.COMPANY_CREATED);
        }
        catch (Exception ex) {
            log.error("Company creation failed for registration: " + registrationId, ex);
            registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.FAILED);
            logMessage = "Company creation failed error: " + ex.getMessage();
        }

        supplementRegistrationDetailForUpdate(registrationDetailToUpdate, persistedRegistrationDetail, loggedInUser, logMessage);
        return updateRegistrationDetail(registrationDetailToUpdate);
    }

    public RegistrationDetail assignInttraCompanyIdToRegistration(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        return assignInttraCompanyIdToRegistration(loggedInUser, getRegistrationDetailForId(registrationId, versionNumber));
    }

    public RegistrationDetail doComplianceCheck(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        return doComplianceCheck(loggedInUser, getRegistrationDetailForId(registrationId, versionNumber));
    }

    public RegistrationDetail sendHoldEmail(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        // TODO: to be implemented
        return getRegistrationDetailForId(registrationId, versionNumber);
    }


    private RegistrationDetail getRegistrationDetailForId(String registrationId, Integer versionNumber) {
        RegistrationDetail registrationDetail = registrationDao.getRegistrationDetailByID(registrationId);
        if(registrationDetail == null) {
            throw new NotFoundException("No registration detail found for registrationId : " + registrationId);
        }

        if(versionNumber != null && !versionNumber.equals(registrationDetail.getVersion())) {
            throw new VersionMismatchException("Version number provided did not database version. please refresh and try again");
        }

        return registrationDetail;
    }

    private void supplementRegistrationDetailForUpdate(RegistrationDetail registrationDetailToUpdate,
                                                       RegistrationDetail registrationDetailFromDB,
                                                       InttraPrincipal actor,
                                                       String logMessage) {
        // registrationId
        registrationDetailToUpdate.setRegistrationId(registrationDetailFromDB.getRegistrationId());

        // Update Audit log
        registrationDetailToUpdate.setAudit(registrationDetailFromDB.getAudit());
        registrationDetailToUpdate.getAudit().updateLastModified(actor);

        // update activity message
        registrationDetailToUpdate.setActivityMessageLogs(registrationDetailFromDB.getActivityMessageLogs());
        if(!Strings.isNullOrEmpty(logMessage)) {
            registrationDetailToUpdate.addToMessageLog(logMessage, registrationDetailToUpdate.getAudit());
        }
    }

    private RegistrationDetail updateRegistrationDetail(RegistrationDetail registrationDetailToUpdate) {
         try {
             registrationDao.update(registrationDetailToUpdate);
             return registrationDao.getRegistrationDetailByID(registrationDetailToUpdate.getRegistrationId());
         }
         catch (ConditionalCheckFailedException ccfe) {
             String errorMessage = String.format("Version Number mismatch during registration update for registrationId: %s", registrationDetailToUpdate.getRegistrationId());
             log.error(errorMessage, ccfe);
             throw new VersionMismatchException(errorMessage);
         }
         catch (Exception ex) {
             log.error("Error during registration update: " + registrationDetailToUpdate.getRegistrationId(), ex);
             throw ex;
         }

    }


    private void process(InttraPrincipal loggedInUser, RegistrationDetail persistedRegistration) {
        executorService.submit(() -> {
            try {
                log.info("Processor executor: {}", executorService);
                processRegistration(loggedInUser, persistedRegistration);
            } catch (Exception ex) {
                log.error("Error wile executing processor executor: ", ex);
            }
        });
    }

    private void processRegistration(InttraPrincipal principal, RegistrationDetail persistedRegistration) {

        // 1. create inttra companyId:
        RegistrationDetail updatedRegistrationDetail = assignInttraCompanyIdToRegistration(principal, persistedRegistration);

        // 2. OFAC check (send previously update registration detail
        updatedRegistrationDetail = doComplianceCheck(principal, updatedRegistrationDetail);

    }



    private CompanyCreationRequest buildCompanyCreationRequest(RegistrationDetail persistedRegistrationDetail) {
        return CompanyCreationRequest.builder()
                .registrationId(persistedRegistrationDetail.getRegistrationId())
                .companyName(persistedRegistrationDetail.getCompanyName())
                .inttraCompanyId(persistedRegistrationDetail.getInttraCompanyId())
                .companyRole(persistedRegistrationDetail.getCompanyRole())
                .governmentId(persistedRegistrationDetail.getTaxId())
                .address1(persistedRegistrationDetail.getStreetAddress())
                .address2(persistedRegistrationDetail.getStreetAddress2())
                .city(persistedRegistrationDetail.getCityName())
                .stateOrProvince(persistedRegistrationDetail.getSubdivisionName())
                .country(persistedRegistrationDetail.getCountryName())
                .postalCode(persistedRegistrationDetail.getPostalCode())
                .emailAddress(persistedRegistrationDetail.getBusinessEmail())
                .firstName(persistedRegistrationDetail.getFirstName())
                .lastName(persistedRegistrationDetail.getLastName())
                .telephoneNumber(persistedRegistrationDetail.getPhoneNumber())
                .position(persistedRegistrationDetail.getJobFunction())
                .preferredLanguage(persistedRegistrationDetail.getPreferredLanguage())
                .build();
    }



    private RegistrationDetail doComplianceCheck(InttraPrincipal loggedInUser, RegistrationDetail persistedRegistration) {

        if(Strings.isNullOrEmpty(persistedRegistration.getInttraCompanyId())) {
            persistedRegistration = assignInttraCompanyIdToRegistration(loggedInUser, persistedRegistration);
        }

        NPComplianceResponse response;
        try {
            response = companyComplianceService.doCompanyCompliance(buildNpComplianceRequest(persistedRegistration));
        }
        catch (Exception ex) {
            log.error("Error during compliance check: ", ex);
            response = NPComplianceResponse.builder().error(ex.getMessage()).rpsStatus(RpsStatus.HOLD).build();
        }

         if(response == null || !Strings.isNullOrEmpty(response.getError())) {
             log.error("Error during compliance check: " + JsonSupport.toJson(response));
             throw new RuntimeException(String.format("Error during Compliance check for registrationId %s", persistedRegistration.getRegistrationId()));
         }

         RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                 .registrationStatus(RpsStatus.PASS.equals(response.getRpsStatus()) ? RegistrationStatus.OFAC_PASSED : RegistrationStatus.OFAC_FAILED)
                 .version(persistedRegistration.getVersion())
                 .build();

         String logMessage = String.format(LOG_MESSAGE_COMPLIANCE_CHECK, response.getRpsStatus());
         supplementRegistrationDetailForUpdate(registrationDetailToUpdate, persistedRegistration, loggedInUser, logMessage);
         return updateRegistrationDetail(registrationDetailToUpdate);
    }

    private NPComplianceRequest buildNpComplianceRequest(RegistrationDetail registrationDetail) {
        return NPComplianceRequest.builder()
                .inttraCompanyId(registrationDetail.getInttraCompanyId())
                .companyName(registrationDetail.getCompanyName())
                .address(Address.builder()
                        .addressLine1(registrationDetail.getStreetAddress())
                        .addressLine2(registrationDetail.getStreetAddress2())
                        .cityName(registrationDetail.getCityName())
                        .countryCode(registrationDetail.getCountryCode())
                        .postalCode(registrationDetail.getPostalCode())
                        .build())
                .contacts(Contacts.builder()
                        .name(registrationDetail.getFirstName() + " " + registrationDetail.getLastName())
                        .emailAddresses(Collections.singletonList(registrationDetail.getBusinessEmail()))
                        .phoneNumbers(Collections.singletonList(registrationDetail.getPhoneNumber()))
                        .build())
                .build();
    }

    private RegistrationDetail assignInttraCompanyIdToRegistration(InttraPrincipal loggedInUser, RegistrationDetail persistedRegistration) {

        if(!Strings.isNullOrEmpty(persistedRegistration.getInttraCompanyId())) {
            throw new IllegalStateException("InttraCompanyId already exists for the registration: " + persistedRegistration.getRegistrationId());
        }

        Long inttraCompanyId = companyService.generateInttraCompanyId();
        if(inttraCompanyId == null || inttraCompanyId <= 0) {
            throw new RuntimeException(String.format("Error during generating inttraCompanyId for registrationId %s", persistedRegistration.getRegistrationId()));
        }

        RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                .inttraCompanyId(inttraCompanyId.toString())
                .version(persistedRegistration.getVersion())
                .build();

        String logMessage = String.format(LOG_MESSAGE_INTTRACOMPANY_ID_ASSIGNED, inttraCompanyId.toString());
        supplementRegistrationDetailForUpdate(registrationDetailToUpdate, persistedRegistration, loggedInUser, logMessage);
        return updateRegistrationDetail(registrationDetailToUpdate);
    }


    /**
     * Compute a 400 day expiry date from the given instant.
     */
    private final Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt == null ? OffsetDateTime.now().plusDays(400) : odt.plusDays(400);
        Date expiresOnDate = Date.from(expiresOn.toInstant());
        // drop millisec precision
        expiresOnDate.setTime((expiresOnDate.getTime() / 1000) * 1000);
        return expiresOnDate;
    }

    private List<RegistrationDetail> getAssignedRegistrationDetailsForStatus(RegistrationStatus registrationStatus, int numberOfDaysOld, String assignedUserId) {
        List<RegistrationDetail> resultList = registrationDao.getIndexedRegistrationDetails(registrationStatus, numberOfDaysOld);
        if(resultList != null && !resultList.isEmpty()) {
            return resultList.stream().filter(Objects::nonNull)
                    .filter(regDetail -> assignedUserId.trim().equalsIgnoreCase(regDetail.getAssignedToUserId()))
                    .map(regDetail -> registrationDao.getRegistrationDetailByID(regDetail.getRegistrationId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<RegistrationDetail> getUnAssignedRegistrationDetailsForStatus(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        List<RegistrationDetail> resultList = registrationDao.getIndexedRegistrationDetails(registrationStatus, numberOfDaysOld);
        if(resultList != null && !resultList.isEmpty()) {
            return resultList.stream().filter(Objects::nonNull)
                    .filter(regDetail -> Strings.isNullOrEmpty(regDetail.getAssignedToUserId()))
                    .map(regDetail -> registrationDao.getRegistrationDetailByID(regDetail.getRegistrationId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<RegistrationDetail> getRegistrationDetailsForStatus(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        List<RegistrationDetail> resultList = registrationDao.getIndexedRegistrationDetails(registrationStatus, numberOfDaysOld);
        if(resultList != null && !resultList.isEmpty()) {
            return resultList.stream().filter(Objects::nonNull)
                    .map(regDetail -> registrationDao.getRegistrationDetailByID(regDetail.getRegistrationId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

}
