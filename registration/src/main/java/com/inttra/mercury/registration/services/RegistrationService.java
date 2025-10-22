package com.inttra.mercury.registration.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.registration.exceptions.SendEmailException;
import com.inttra.mercury.registration.model.AssignUserRequest;
import com.inttra.mercury.registration.model.Audit;
import com.inttra.mercury.registration.model.CompanyRole;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.EmailType;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.networkservices.blacklist.BlackListService;
import com.inttra.mercury.registration.networkservices.company.CompanyComplianceService;
import com.inttra.mercury.registration.networkservices.company.CompanyService;
import com.inttra.mercury.registration.networkservices.company.model.Address;
import com.inttra.mercury.registration.networkservices.company.model.CompanyCreationRequest;
import com.inttra.mercury.registration.networkservices.networkparticipant.NetworkParticipantService;
import com.inttra.mercury.registration.networkservices.uiconfiguration.UIConfigurationService;
import com.inttra.mercury.registration.networkservices.company.model.CompanyDomainWhitelist;
import com.inttra.mercury.registration.networkservices.company.model.Contacts;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceRequest;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceResponse;
import com.inttra.mercury.registration.networkservices.company.model.RpsStatus;
import com.inttra.mercury.registration.networkservices.domainwhitelist.DomainWhitelistService;
import com.inttra.mercury.registration.networkservices.user.UserService;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Named;
import jakarta.ws.rs.BadRequestException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

import static com.inttra.mercury.registration.model.Constants.DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_COMPANY_APPROVED;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_COMPANY_CREATED;
import static com.inttra.mercury.registration.model.Constants.BLACKLISTED_EMAIL_ERROR;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_COMPLIANCE_CHECK;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_EMAIL_SENT_ERROR;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_INTTRACOMPANY_ID_ASSIGNED;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_REGISTRATION_DECLINED;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_REGISTRATION_ON_HOLD;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_USER_CREATION_COMPLETED;
import static com.inttra.mercury.registration.model.Constants.LOG_MESSAGE_USER_CREATION_FAILED;

@Slf4j
public class RegistrationService {

    private final ExecutorService executorService;
    private CompanyService companyService;
    private CompanyComplianceService companyComplianceService;
    private RegistrationDetailService registrationDetailService;
    private EmailSender emailSender;
    private UserService userService;

    private BlackListService blackListService;
    private DomainWhitelistService domainWhitelistService;
    private UIConfigurationService uiConfigurationService;
    private NetworkParticipantService networkParticipantService;
    public static final int MAX_LENGTH_SCAC_CODE = 35;

    private final List<EmailType> declinedEmailTypeList = Arrays.asList(EmailType.DNR, EmailType.DDA, EmailType.DUA);

    private final Set<String> defaultMercuryUserRoles = new HashSet<>(Arrays.asList("NETWORK_USER", "COMPANY_USER_ADMIN", "OCEANSCHEDULE_USER", "BOOKING_ADMIN", "BOOKING_RAC"));
    private final Set<String> defaultLegacyUserRoles = new HashSet<>(Arrays.asList("3003", // Customer Security Administrator
                                                                                   "3009", // Booking User
                                                                                   "3021", // Customer Web BL Approval Use
                                                                                   "3023", // Customer Web BL Edit User
                                                                                   "3022", // Customer Web BL Share User
                                                                                   "3024", // Customer Web BL View User
                                                                                   "3020", // Reports User
                                                                                   "800020", //Shipping Instructions User
                                                                                   "3004" //Track and Trace User
                                                                                   ));
    private final Map<String, String> defaultLanguageMap = getDefaultLanguageMapping();

    @Inject
    public RegistrationService(@Named("processor") ExecutorService executorService,
                               CompanyService companyService,
                               CompanyComplianceService companyComplianceService,
                               RegistrationDetailService registrationDetailService,
                               EmailSender emailSender,
                               UserService userService,
                               BlackListService blackListService,
                               DomainWhitelistService domainWhitelistService,
                               UIConfigurationService uiConfigurationService,
                               NetworkParticipantService networkParticipantService) {
        this.executorService = executorService;
        this.companyService = companyService;
        this.companyComplianceService = companyComplianceService;
        this.registrationDetailService = registrationDetailService;
        this.emailSender = emailSender;
        this.userService = userService;
        this.blackListService = blackListService;
        this.domainWhitelistService = domainWhitelistService;
        this.uiConfigurationService = uiConfigurationService;
        this.networkParticipantService = networkParticipantService;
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

    public RegistrationDetail get(String registrationId) {
        return registrationDetailService.get(registrationId);
    }

    /**
     * Normalizes and validates the SCAC code in the given RegistrationDetail.
     * - Trims leading/trailing spaces.
     * - Checks for spaces inside the code (not allowed).
     * - Checks for non-alphanumeric characters (not allowed).
     * - Converts to uppercase.
     * - Checks if the SCAC code is already taken via networkParticipantService.
     * Throws BadRequestException if any validation fails.
     */
    private void normalizeAndValidateScacCode(RegistrationDetail registrationDetail) {
        if (!Strings.isNullOrEmpty(registrationDetail.getScacCode())) {
            String trimmedValue = registrationDetail.getScacCode().trim();
            // Check for spaces inside the SCAC code
            if (trimmedValue.contains(" ")) {
                log.error("SCAC code '{}' contains spaces for company '{}'",
                        trimmedValue, registrationDetail.getCompanyName());
                throw new BadRequestException("SCAC Code must not contain spaces.");
            }

            if (trimmedValue.length() > MAX_LENGTH_SCAC_CODE) {
                log.error("SCAC code '{}' exceeds max length {} for company '{}'",
                        trimmedValue, MAX_LENGTH_SCAC_CODE, registrationDetail.getCompanyName());
                throw new BadRequestException("SCAC Code size must be between 0 and 35");
            }
            // Check for non-alphanumeric characters
            if (!trimmedValue.matches("^[a-zA-Z0-9]+$")) {
                log.error("SCAC code '{}' is not alphanumeric for company '{}'",
                        trimmedValue, registrationDetail.getCompanyName());
                throw new BadRequestException("SCAC Code must be alphanumeric.");
            }
            // Convert SCAC code to uppercase
            String upperCaseValue = trimmedValue.toUpperCase();
            registrationDetail.setScacCode(upperCaseValue);
            // Check if SCAC code is already taken
            if(networkParticipantService.checkIfScacCodeExists(registrationDetail.getScacCode())) {
                log.error("SCAC code '{}' is already taken for company.", registrationDetail.getScacCode());
                throw new BadRequestException("SCAC code is already taken");
            }
        }
    }

    public RegistrationDetail register(InttraPrincipal loggedInUser, RegistrationDetail registrationDetail) {
        log.info("Registration Started for company: {}", registrationDetail.getCompanyName());
        // Normalize and validate SCAC code:
        // - Trims, checks for spaces, checks for alphanumeric, converts to uppercase, and checks for uniqueness.
        //if the SCAC code is already taken, it will throw BadRequestException
        normalizeAndValidateScacCode(registrationDetail);

        // Supplement registration message
        registrationDetail.setRegistrationStatus(RegistrationStatus.SUBMITTED);
        registrationDetail.setAudit(new Audit(loggedInUser));
        registrationDetail.setExpiresOn(calcExpiresOn(registrationDetail.getAudit().getCreatedDateUtc()));
        registrationDetail.addToMessageLog(Constants.LOG_MESSAGE_SUBMITTED, registrationDetail.getAudit());
        registrationDetail.setSubmittedOn(OffsetDateTime.now(Clock.systemUTC()));
        
        // Set primary key for the Registration
        registrationDetail.setRegistrationId(UUID.randomUUID().toString());

        if (!(registrationDetail.getCompanyRole() == CompanyRole.Carrier_NVO ||
                registrationDetail.getCompanyRole() == CompanyRole.Carrier_VO) &&
                !Strings.isNullOrEmpty(registrationDetail.getScacCode())) {
            String errorMsg = "SCAC code is not allowed for non-carrier roles.";
            log.error("{} for company: {}, registrationId: {}", errorMsg, registrationDetail.getCompanyName(), registrationDetail.getRegistrationId());
            throw new BadRequestException(errorMsg);
        }

        RegistrationDetail savedRegistration = null;
        try {
            // Initial save to DynamoDB
            savedRegistration = registrationDetailService.save(registrationDetail);
            process(loggedInUser, savedRegistration);
        }
        catch (Exception ex) {
            log.error("Error during registration for company:  " + registrationDetail.getCompanyName(), ex);
            throw ex;
        }

        return savedRegistration;
    }

    public RegistrationDetail update(InttraPrincipal loggedInUser, RegistrationDetail registrationDetailToBeUpdated, boolean triggerOfacCheck) {
        log.info("Registration Update Started for company: {}", registrationDetailToBeUpdated.getCompanyName());
        if(registrationDetailToBeUpdated == null) {
            throw new BadRequestException("Registration cannot be empty");
        }
        if(Strings.isNullOrEmpty(registrationDetailToBeUpdated.getRegistrationId())) {
            throw new IllegalArgumentException("RegistrationId cannot be empty");
        }
        // Trim and validate SCAC code before any logic
        normalizeAndValidateScacCode(registrationDetailToBeUpdated);

        // Remove SCAC code if company role is changed to non-carrier
        if (!(registrationDetailToBeUpdated.getCompanyRole() == CompanyRole.Carrier_NVO ||
                registrationDetailToBeUpdated.getCompanyRole() == CompanyRole.Carrier_VO) &&
                !Strings.isNullOrEmpty(registrationDetailToBeUpdated.getScacCode())) {
            log.info("Removing SCAC code '{}' as company role is updated to non-carrier for registrationId: {}", registrationDetailToBeUpdated.getScacCode(), registrationDetailToBeUpdated.getRegistrationId());
            registrationDetailToBeUpdated.setScacCode(null);
        }

        RegistrationDetail updatedRegistration = registrationDetailService.validateAndOverride(registrationDetailToBeUpdated, loggedInUser);

        if(triggerOfacCheck) {
            return doComplianceCheck(loggedInUser, updatedRegistration);
        }
        return updatedRegistration;
    }



    public RegistrationDetail assignUser(InttraPrincipal loggedInUser, AssignUserRequest assignUserRequest) {

        RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                .assignedToUserId(assignUserRequest.getAssignToUserId())
                .assignedToUser(assignUserRequest.getAssignToUserName())
                .version(assignUserRequest.getVersionNumber())
                .registrationId(assignUserRequest.getRegistrationId())
                .logMessage(String.format(Constants.LOG_MESSAGE_ASSIGNED_FORMAT, assignUserRequest.getAssignToUserName(), assignUserRequest.getAssignToUserId()))
                .build();
        log.info("Assign User Details : {}", registrationDetailToUpdate.toString());
        RegistrationDetail savedRegistrationDetail = registrationDetailService.validateAndGet(assignUserRequest.getRegistrationId(), assignUserRequest.getVersionNumber());
        return registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, savedRegistrationDetail, loggedInUser);
    }

    public RegistrationDetail approve(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        RegistrationDetail persistedRegistrationDetail = registrationDetailService.validateAndGet(registrationId, versionNumber, loggedInUser.getId());

        // Check if the registration is in a valid state for OFAC
        if(!RegistrationStatus.OFAC_PASSED.equals(persistedRegistrationDetail.getRegistrationStatus())) {
            throw new IllegalStateException("Company can only be approved when compliance check status is passed for registrationId: " + registrationId);
        }
        log.info("Approve process started for the registrationId: " + registrationId);
        RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                .registrationId(persistedRegistrationDetail.getRegistrationId())
                .version(persistedRegistrationDetail.getVersion())
                .build();

        try {
            /**
             * BlackList Email Check
             */

            // Validate if email is not Blacklisted
             boolean isEmailBlacklisted = blackListService.isEmailBlackListed(persistedRegistrationDetail.getBusinessEmail());
             if (isEmailBlacklisted) {
                 log.error("Email: {} provided is blacklisted for registrationId: {}", persistedRegistrationDetail.getBusinessEmail(), registrationId);
                 registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.EMAIL_BLACKLISTED);
                 registrationDetailToUpdate.setLogMessage(String.format(BLACKLISTED_EMAIL_ERROR, persistedRegistrationDetail.getBusinessEmail()));
                 throw new BadRequestException(String.format("Email: %s is blacklisted for registrationId: %s", persistedRegistrationDetail.getBusinessEmail(), registrationId));
             }


            /**
             * Company Creation
            */

            companyService.createCompany(buildCompanyCreationRequest(persistedRegistrationDetail));
            log.info("Company created for registration: " + registrationId);
            registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.COMPANY_CREATED);
            registrationDetailToUpdate.setLogMessage(LOG_MESSAGE_COMPANY_CREATED);
            registrationDetailToUpdate.setApprovedOn(OffsetDateTime.now(Clock.systemUTC()));
            registrationDetailToUpdate = registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, persistedRegistrationDetail, loggedInUser);


            /**Domain Whitelist*/

            try{
                //Add Domain white list for the email
                CompanyDomainWhitelist companyDomainWhitelist= domainWhitelistService.addCompanyDomainWhitelist(registrationDetailToUpdate.getInttraCompanyId(),persistedRegistrationDetail.getBusinessEmail());
                registrationDetailToUpdate.setLogMessage("Domain whitelisted for Company. Domain: "+companyDomainWhitelist.getDomain());
                registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.DOMAIN_WHITELISTED);
                registrationDetailToUpdate = registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, registrationDetailToUpdate, loggedInUser);

            }catch (Exception e){
                log.error("Domain whitelist failed on registration approval registration id {}",registrationId,e);
                registrationDetailToUpdate.setLogMessage("Domain whitelist failed");
                registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.DOMAIN_WHITELIST_FAILED);
            }

            /**
             *  User Creation
             */
            boolean e2proxyFlagEnabled = uiConfigurationService.getE2ProxyFlagEnabled();
            if(!e2proxyFlagEnabled) {
                log.info("User Creation Started for the registration id: {} as E2proxy flag is False", registrationId);
                try {

                    User newUser = userService.createUser(buildUserRequest(registrationDetailToUpdate));
                    registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.USER_CREATED);
                    registrationDetailToUpdate.setLogMessage(LOG_MESSAGE_USER_CREATION_COMPLETED + newUser.getUserId());
                    log.info("User Created for the registration id: {} and with userid: {}", registrationId, newUser.getUserId());
                } catch (Exception ex) {
                    log.error("User creation failed for registration :" + registrationId, ex);
                    registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.USER_CREATION_FAILED);
                    registrationDetailToUpdate.setLogMessage(LOG_MESSAGE_USER_CREATION_FAILED + ex.getMessage());
                }
                registrationDetailToUpdate = registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, registrationDetailToUpdate, loggedInUser);
            }


            /**
             * Send Approval Email.
             */
            registrationDetailToUpdate = sendEmail(loggedInUser, registrationDetailToUpdate, EmailType.APR);


            /**
             * Update registration to COMPLETED
             */
            registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.COMPLETED);
            registrationDetailToUpdate.setLogMessage(LOG_MESSAGE_COMPANY_APPROVED);
            registrationDetailToUpdate = registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, registrationDetailToUpdate, loggedInUser);

        }
        catch (Exception ex) {
            log.error("Company approval failed for registration: {} with exception {}", registrationId, ex.getMessage());
            registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.FAILED);
            registrationDetailToUpdate.setLogMessage("Company approval failed error: " + ex.getMessage());
            registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, loggedInUser);
            throw new BadRequestException(String.join(",",registrationDetailToUpdate.getLogMessage()));
        }

        return registrationDetailToUpdate;

    }

    public RegistrationDetail assignInttraCompanyIdToRegistration(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, versionNumber);
        return assignInttraCompanyIdToRegistration(loggedInUser, registrationDetail);
    }

    public RegistrationDetail doComplianceCheck(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, versionNumber, loggedInUser.getId());
        return doComplianceCheck(loggedInUser, registrationDetail);
    }

    public RegistrationDetail sendWelcomeEmail(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, versionNumber);
        return sendEmail(loggedInUser, registrationDetail, EmailType.WLC);
    }


    public RegistrationDetail sendApprovedEmail(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, versionNumber);
        return sendEmail(loggedInUser, registrationDetail, EmailType.APR);
    }

    public RegistrationDetail sendHoldEmail(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        RegistrationDetail updatedRegistration = registrationDetailService.validateAndGet(registrationId, versionNumber);
        return sendEmail(loggedInUser, updatedRegistration, EmailType.ONH);
    }

    public RegistrationDetail holdRegistration(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber) {
        RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                .registrationId(registrationId)
                .version(versionNumber)
                .registrationStatus(RegistrationStatus.ON_HOLD)
                .logMessage(LOG_MESSAGE_REGISTRATION_ON_HOLD)
                .build();
        RegistrationDetail updatedRegistration = registrationDetailService.validateAndUpdate(registrationDetailToUpdate, loggedInUser);
        return sendEmail(loggedInUser, updatedRegistration, EmailType.ONH);
    }

    public RegistrationDetail sendDeclinedEmail(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber, EmailType emailType) {
        if(!declinedEmailTypeList.contains(emailType)) {
            throw new IllegalArgumentException("Invalid email type for decline action: " + emailType.name());
        }
        RegistrationDetail registrationDetail = registrationDetailService.validateAndGet(registrationId, versionNumber);
        return sendEmail(loggedInUser, registrationDetail, emailType);
    }

    public RegistrationDetail declineRegistration(InttraPrincipal loggedInUser, String registrationId, Integer versionNumber, EmailType declinedEmailType) {
        if(!declinedEmailTypeList.contains(declinedEmailType)) {
            throw new IllegalArgumentException("Invalid email type for decline action: " + declinedEmailType.name());
        }

        RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                .registrationId(registrationId)
                .version(versionNumber)
                .registrationStatus(RegistrationStatus.DECLINED)
                .logMessage(LOG_MESSAGE_REGISTRATION_DECLINED)
                .build();

        RegistrationDetail updatedRegistration = registrationDetailService.validateAndUpdate(registrationDetailToUpdate, loggedInUser);
        return sendEmail(loggedInUser, updatedRegistration, declinedEmailType);
    }


    public List<RegistrationDetail> exportRegistrations() {
        return registrationDetailService.export();
    }


    public void deleteRegistration(String registrationId) {
        registrationDetailService.delete(registrationId);
    }


    /**  Private Methods  **/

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

        /**
         * version number is updated on every flow.
         */

        //1. Send Welcome email
        persistedRegistration = sendEmail(principal, persistedRegistration, EmailType.WLC);
        // 1. create inttra companyId:
        persistedRegistration = assignInttraCompanyIdToRegistration(principal, persistedRegistration);

        // 2. OFAC check (send previously update registration detail
        persistedRegistration = doComplianceCheck(principal, persistedRegistration);

    }



    private CompanyCreationRequest buildCompanyCreationRequest(RegistrationDetail persistedRegistrationDetail) {
        String prefferedLanguageCode = persistedRegistrationDetail.getPreferredLanguage();
        // if languagecode is greated than 2 (Simplified and Traditional china), assign only the last 2 character
        if(!Strings.isNullOrEmpty(prefferedLanguageCode) && prefferedLanguageCode.length() > 2) {
            prefferedLanguageCode = prefferedLanguageCode.substring(prefferedLanguageCode.length() - 2);
        }
        CompanyCreationRequest.CompanyCreationRequestBuilder builder = CompanyCreationRequest.builder()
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
                .preferredLanguage(prefferedLanguageCode);

        // Only set scacCode for carrier roles
        if (persistedRegistrationDetail.getCompanyRole() == CompanyRole.Carrier_NVO ||
            persistedRegistrationDetail.getCompanyRole() == CompanyRole.Carrier_VO) {
            builder.scacCode(persistedRegistrationDetail.getScacCode());
        }

        return builder.build();
    }



    private RegistrationDetail doComplianceCheck(InttraPrincipal loggedInUser, RegistrationDetail persistedRegistration) {

        if(Strings.isNullOrEmpty(persistedRegistration.getInttraCompanyId())) {
            persistedRegistration = assignInttraCompanyIdToRegistration(loggedInUser, persistedRegistration);
        }

        RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                .registrationId(persistedRegistration.getRegistrationId())
                .version(persistedRegistration.getVersion())
                .build();

        try {
            NPComplianceResponse response = companyComplianceService.doCompanyCompliance(buildNpComplianceRequest(persistedRegistration));
            if(response == null || !Strings.isNullOrEmpty(response.getError())) {
                throw new RuntimeException(response.getError());
            }

            registrationDetailToUpdate.setRegistrationStatus(RpsStatus.PASS.equals(response.getRpsStatus())
                    ? RegistrationStatus.OFAC_PASSED : RegistrationStatus.OFAC_FAILED);
            registrationDetailToUpdate.setLogMessage(String.format(LOG_MESSAGE_COMPLIANCE_CHECK, response.getRpsStatus()));

        }
        catch (Exception ex) {
            log.error("Error during compliance check: ", ex);
            registrationDetailToUpdate.setRegistrationStatus(RegistrationStatus.PENDING_OFAC);
            registrationDetailToUpdate.setLogMessage(String.format("Error during compliance check: %s", ex.getMessage()));
        }

        return registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, persistedRegistration, loggedInUser);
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
                .logMessage(String.format(LOG_MESSAGE_INTTRACOMPANY_ID_ASSIGNED, inttraCompanyId.toString()))
                .build();
        return registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, persistedRegistration, loggedInUser);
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
        List<RegistrationDetail> resultList = registrationDetailService.getIndexed(registrationStatus, numberOfDaysOld);
        if(resultList != null && !resultList.isEmpty()) {
            List<RegistrationDetail> filteredResultList = resultList.stream().filter(Objects::nonNull)
                    .filter(regDetail -> assignedUserId.trim().equalsIgnoreCase(regDetail.getAssignedToUserId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            if(filteredResultList != null && !filteredResultList.isEmpty()) {
                return filterDashboardProjections(registrationDetailService.findAll(filteredResultList));
            }
        }
        return Collections.emptyList();
    }

    private List<RegistrationDetail> getUnAssignedRegistrationDetailsForStatus(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        List<RegistrationDetail> resultList = registrationDetailService.getIndexed(registrationStatus, numberOfDaysOld);
        if(resultList != null && !resultList.isEmpty()) {

            List<RegistrationDetail> filteredResultList = resultList.stream().filter(Objects::nonNull)
                    .filter(regDetail -> Strings.isNullOrEmpty(regDetail.getAssignedToUserId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            if(filteredResultList != null && !filteredResultList.isEmpty()) {
                return filterDashboardProjections(registrationDetailService.findAll(filteredResultList));
            }
        }
        return Collections.emptyList();
    }

    private List<RegistrationDetail> getRegistrationDetailsForStatus(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        List<RegistrationDetail> resultList = registrationDetailService.getIndexed(registrationStatus, numberOfDaysOld);
        if(resultList != null && !resultList.isEmpty()) {
            return filterDashboardProjections(registrationDetailService.findAll(resultList));
        }
        return Collections.emptyList();
    }

    private RegistrationDetail sendEmail(InttraPrincipal loggedInUser, RegistrationDetail persistedRegistrationDetail, EmailType emailType) {

        log.debug("sendEmail called for registrationId: {}, version: {}, emailType: {}",
                persistedRegistrationDetail.getRegistrationId(),
                persistedRegistrationDetail.getVersion(),
                emailType);

        if (persistedRegistrationDetail.getVersion() == null) {
            log.error("persistedRegistrationDetail has null version! registrationId: {}", 
                    persistedRegistrationDetail.getRegistrationId());
        }

        final RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                .registrationId(persistedRegistrationDetail.getRegistrationId())
                .version(persistedRegistrationDetail.getVersion())
                .build();

        try{
            emailSender.sendEmail(persistedRegistrationDetail, emailType);
            registrationDetailToUpdate.setLogMessage(String.format(emailType.getEmailLogFormat(), persistedRegistrationDetail.getBusinessEmail()));


        }catch (SendEmailException se) {
            registrationDetailToUpdate.setLogMessage(String.format(LOG_MESSAGE_EMAIL_SENT_ERROR, emailType.getDescription(), persistedRegistrationDetail.getBusinessEmail(), se.getMessage()));
        }

        // Version number is updated here.
        return registrationDetailService.supplementAndUpdate(registrationDetailToUpdate, persistedRegistrationDetail, loggedInUser);
    }

    /**
     * Remove fields not used in dashboard.
     * @param registrationDetailList
     * @return
     */
    private List<RegistrationDetail> filterDashboardProjections(List<RegistrationDetail> registrationDetailList) {
        if(registrationDetailList != null && !registrationDetailList.isEmpty()) {
            registrationDetailList.forEach(registrationDetail -> {
                registrationDetail.setActivityMessageLogs(null);
            });
        }
        return registrationDetailList;
    }

    private User buildUserRequest(RegistrationDetail regDetail) {
       return User.builder()
                .firstName(regDetail.getFirstName())
                .surName(regDetail.getLastName())
                .companyId(Integer.valueOf(regDetail.getInttraCompanyId()))
                .loginName(regDetail.getBusinessEmail())
                .emailAddress(regDetail.getBusinessEmail())
                .primaryPhone(regDetail.getPhoneNumber())
                .taxId(regDetail.getTaxId())
                .roles(defaultMercuryUserRoles)
                .legacyRoles(defaultLegacyUserRoles)
                .preferredLanguage(defaultLanguageMap.getOrDefault(regDetail.getPreferredLanguage().toLowerCase(), regDetail.getPreferredLanguage()))
                .build();
    }

    private Map<String, String> getDefaultLanguageMapping() {
        Map<String, String> langaugeMap = new HashMap<>();
        langaugeMap.put("en", "en"); // English
        langaugeMap.put("es", "es"); // Spanish
        langaugeMap.put("pt", "pt"); // Portuguese
        langaugeMap.put("tr", "tr_TR"); // Turkish
        langaugeMap.put("fr", "fr_FR"); // French
        langaugeMap.put("zh-cn", "zh_CN"); // Simplified Chinese
        langaugeMap.put("zh-hk", "zh_TW"); // Traditional Chinese
        langaugeMap.put("jp", "ja_JP"); // Japanese
        return langaugeMap;
    }
}
