package com.inttra.mercury.user.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.client.AuthClient;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.user.persistence.inttra.model.ESUserContact;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.configurationservice.service.ConfigurationReadOnlyService;
import com.inttra.mercury.user.model.CookieConsentAttributeType;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.persistence.mercury.model.OfacStatusType;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserOfacStatus;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import com.inttra.mercury.user.service.email.EmailSender;
import com.inttra.mercury.user.service.rps.UserComplianceService;
import com.inttra.mercury.user.utils.EmailValidator;
import com.inttra.mercury.user.utils.Utils;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.mybatis.guice.transactional.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.inttra.mercury.user.utils.Constants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.user.utils.Constants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.user.utils.Constants.NETWORK_ADMIN_ROLE;

@Slf4j
public class UserService implements UserReadOnlyService {

    public static final List<String> EMAIL_TEMPLATE_LIST = Arrays.asList("ActivateUserEmailTemplate.json", "ChangePasswordConfirmationEmailTemplate.json",
            "MigrateUserEmailTemplate.json", "MigrationConfirmationEmailTemplate.json", "ResetPasswordEmailTemplate.json");

    public static final String USER_ALREADY_EXISTS_ERROR_MESSAGE = "User Already Exists";
    public static final String MISSING_COMPANY_ID_ERROR_MESSAGE = "Missing Company Id";
    public static final String EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Email Address should be valid";
    public static final String SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Secondary Email should be valid";
    public static final String MISSING_USER_NAME = "Missing User's First or Sur Name";
    public static final String IDP_PROVIDER_INTTRA = "INTTRA";
    public static final String NEW_USER = "New";
    public static final String CLIENT_PRINCIPAL_TYPE = "Client";
    public static final String E2_PROXY_ENABLED = "e2ProxyEnabled";
    public static final String E2_PROXY_ENABLED_MESSAGE = "Request has been Blocked as E2Proxy Flag is Enabled";

    private EmailValidator emailValidator;
    private MercuryUserService mercuryUserService;
    private InttraUserService inttraUserService;
    private AuthClient authClient;
    private SecurityResources securityResources;
    private EmailSender emailSender;
    private UserComplianceService userComplianceService;
    private ConfigurationReadOnlyService configurationReadOnlyService;
    private UserDao userDao;

    @Inject
    public UserService(MercuryUserService mercuryUserService,
                       InttraUserService inttraUserService,
                       EmailValidator emailValidator,
                       EmailSender emailSender,
                       AuthClient authClient,
                       UserDao userDao,
                       ApplicationConfiguration applicationConfiguration,
                       UserComplianceService userComplianceService,
                       ConfigurationReadOnlyService configurationReadOnlyService) {
        this.mercuryUserService = mercuryUserService;
        this.inttraUserService = inttraUserService;
        this.emailValidator = emailValidator;
        this.authClient = authClient;
        this.userDao = userDao;
        this.securityResources = applicationConfiguration.getSecurityResources();
        this.emailSender = emailSender;
        this.userComplianceService = userComplianceService;
        this.configurationReadOnlyService = configurationReadOnlyService;
    }

    public User createUser(InttraPrincipal inttraPrincipal, User user, String token) {
        //get the e2ProxyEnabled status from database
        boolean e2proxyEnabled = getE2ProxyEnabledStatus();
        if (!e2proxyEnabled) {
            //If e2ProxyEnabled status is False
            verifyUserCompany(inttraPrincipal, user);

            //prep user
            if (Strings.isNullOrEmpty(user.getIdpProvider())) {
                user.setIdpProvider(IDP_PROVIDER_INTTRA);
            }
            user.setUserType(NEW_USER);
            user.setCreatedBy(inttraPrincipal.getId());
            validateRolesBeforeAdding(user);
            validateUserBeforeAdd(user);

            User newUser = createUser(inttraPrincipal, user);
            if (complianceCheckPassed(inttraPrincipal, newUser)) {
                sendActivationEmail(user, token);
            }
            CompletableFuture.runAsync(() -> upsertUserCompanies(inttraPrincipal, user));
            return newUser;
        }
        else {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }

    }

    private void validateRolesBeforeAdding(User user) {
        List<String> invalidRoles = new ArrayList<>();
        if(!user.getRoles().isEmpty() && user.getRoles() != null) {
            user.getRoles().forEach(role -> {
                if (!userDao.getAllRoles().contains(role) && !userDao.getAllRoles().isEmpty()) {
                    invalidRoles.add(role);
                }
            });
        }
        if(!user.getLegacyRoles().isEmpty() && user.getLegacyRoles() != null) {
            user.getLegacyRoles().forEach(role -> {
                if (!userDao.getAllLegacyRoles().contains(role) && !userDao.getAllLegacyRoles().isEmpty()) {
                    invalidRoles.add(role);
                }
            });
        }

        if(invalidRoles != null && !invalidRoles.isEmpty()){
            throw new ForbiddenException("Invalid roles found = "+ invalidRoles);
        }

    }

    public User createSSOUser(InttraPrincipal inttraPrincipal, User user, String token) {

        verifyUserCompany(inttraPrincipal, user);

        //prep user
        if (Strings.isNullOrEmpty(user.getIdpProvider()) || IDP_PROVIDER_INTTRA.equalsIgnoreCase(user.getIdpProvider())) {
            throw new IllegalArgumentException("Invalid or empty IDPProvider ID.");
        }

        List<String> configuredSSOAuthProviders =  authClient.getAuthProviderNames(token);
        if(!configuredSSOAuthProviders.stream().anyMatch(provider -> provider.equalsIgnoreCase(user.getIdpProvider()))) {
            throw new IllegalArgumentException("Invalid Auth Provider ID.");
        }

        user.setUserType(NEW_USER);
        user.setCreatedBy(inttraPrincipal.getId());
        validateUserBeforeAdd(user);
        User newUser = createUser(inttraPrincipal, user);
        if(complianceCheckPassed(inttraPrincipal, newUser)) {
            mercuryUserService.activateUser(newUser);
        }
        CompletableFuture.runAsync(() -> upsertUserCompanies(inttraPrincipal, user));
        return mercuryUserService.getUserById(newUser.getUserId(), true);
    }

    private boolean complianceCheckPassed(InttraPrincipal loggedInUser, User user) {

        OfacStatusType statusType = OfacStatusType.USER_REJECTED;
        boolean passed = false;
        try {
            if(userComplianceService.doCompliance(user)) {
                statusType = OfacStatusType.USER_APPROVED;
                passed = true;
            }
        }
        catch (Exception ex) {
            log.error("Exception while user compliance check: ", ex);
            statusType = OfacStatusType.OFAC_CHECK_ERROR;
        }

        UserOfacStatus latestUserOfacStatus = mercuryUserService.getLatestUserOfacStatusForUserId(user.getUserId());
        if(latestUserOfacStatus == null) {
            latestUserOfacStatus = UserOfacStatus.builder()
                    .userId(user.getUserId())
                    .firstName(user.getFirstName()).middleName(user.getMiddleName()).surName(user.getSurName())
                    .ofacStatus(statusType).lastModifiedBy(loggedInUser.getName())
                    .build();
            mercuryUserService.addUserOfacStatus(latestUserOfacStatus);
        }
        else {
            latestUserOfacStatus.setLastModifiedBy(loggedInUser.getName());
            latestUserOfacStatus.setLastModifiedDateUtc(new Date());
            latestUserOfacStatus.setOfacStatus(statusType);
            mercuryUserService.updateUserOfacStatus(latestUserOfacStatus);
        }
        user.setUserOfacStatus(statusType.name());
        return passed;
    }

    private void sendActivationEmail(User newUser, String token) {
        if(!IDP_PROVIDER_INTTRA.equals(newUser.getIdpProvider())) {
            return;
        }

        Token oneTimeToken = getOneTimeTokenForUser(newUser.getUserId().toString(), token);
        String activationLink = securityResources.getResetPasswordUri() + "?token=" + oneTimeToken.getAccessToken()
                + "&activate=true" + "&redirect_url=" + Base64.encodeBase64URLSafeString(securityResources.getLandingPage().getBytes())
                + "&preferredLanguage=" + newUser.getPreferredLanguage() + "&userName=" + Base64.encodeBase64URLSafeString(newUser.getLoginName().getBytes()) ;
        emailSender.sendUserActivationEmail(newUser.getFirstName(), newUser.getSurName(), newUser.getLoginName(),
                newUser.getEmailAddress(), activationLink, securityResources.getResetPasswordLinkExpiryDays() + " days",
                securityResources.getUserMgmtCommEmailAddress(), newUser.getPreferredLanguage());
    }

    private Token getOneTimeTokenForUser(String userId, String authorization) {

        try {
            return authClient.getOneTimeToken(authorization, userId);
        }
        catch (Exception ex) {
            log.error("Error while generating one time token for user: " + userId, ex);
            throw new RuntimeException(ex);
        }
    }

    @Transactional
    private User createUser(InttraPrincipal inttraPrincipal, User user) {
        /**
         * Skip usercreation in legacy if its legacy userId is provided (Already created).
         */
        if(user.getLegacyUserId() == null || user.getLegacyUserId() == 0) {
            User userInLegacy = inttraUserService.createUser(user);
            user.setLegacyUserId(userInLegacy.getLegacyUserId());
        }
        return mercuryUserService.createUser(inttraPrincipal, user);
    }


    public String getInttraCompanyIdForUserLogin(String loginName) {
        return mercuryUserService.getInttraCompanyIdForUserLogin(loginName);
    }

    public boolean validateUserEmailAddress(String emailAddress) {
        return emailValidator.validate(emailAddress);
    }

    public boolean emailAddressExists(String emailAddress) {
        return mercuryUserService.emailAddressExists(emailAddress);
    }

    public void validateUserBeforeAdd(User user) {
        if (Strings.isNullOrEmpty(Strings.nullToEmpty(user.getLoginName()).trim())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (mercuryUserService.checkLoginExists(user.getLoginName(), user.getIdpProvider())) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
        }

        if (Strings.isNullOrEmpty(user.getFirstName()) || Strings.isNullOrEmpty(user.getSurName())) {
            throwUserCreationError(user, MISSING_USER_NAME);
        }

        if (user.getCompanyId() == null || user.getCompanyId() == 0) {
            throwUserCreationError(user, MISSING_COMPANY_ID_ERROR_MESSAGE);
        }

        if (Strings.isNullOrEmpty(user.getEmailAddress()) || (!emailValidator.validate(user.getEmailAddress()))) {
            throwUserCreationError(user, EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
        }

        if (!(Strings.isNullOrEmpty(user.getSecondaryEmailAddress()))) {
            if (!(validateEmailAddress(user.getSecondaryEmailAddress()))) {
                throwUserCreationError(user, SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
            }
        }
        // Check for legacy user
        if (mercuryUserService.getUserDetailsByLogin(user.getLoginName()) != null) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
        }

        // Validate Email address for whitelisted domain
        if (!mercuryUserService.isWhitelistedDomain(user.getEmailAddress(), user.getCompanyId())) {
            log.info("Domain of the email {} is not whitelisted for company id {} ", user.getEmailAddress(), user.getCompanyId());
            throwUserCreationError(user, "Email Domain is not whitelisted");
        }

    }

    public boolean validateEmailAddress(String emailAddress) {
        return emailValidator.validate(emailAddress);
    }


    public User updateUser(InttraPrincipal loggedInUser, @Positive int userId, User updatedUser) {
        updatedUser.setUserId(userId);
        updatedUser.setLegacyUserId(updatedUser.getLegacyUserId());
        ESUserContact esUserContact = InttraUserService.buildESUserContact(updatedUser);
        List<Long> legacyRoles = Optional.ofNullable(updatedUser.getLegacyRoles()).orElse(Collections.emptySet())
                .stream().map(role -> Long.parseLong(role)).collect(Collectors.toList());
        if(updatedUser.isLegacyUser()) {
            updateLegacyUser(loggedInUser, updatedUser, esUserContact, legacyRoles);
        }
        else {
            updateCloudUser(loggedInUser, updatedUser, esUserContact, legacyRoles);
        }
        return mercuryUserService.getUserById(userId, true);
    }

    private void updateLegacyUser(InttraPrincipal loggedInUser, User updatedUser, ESUserContact esUserContact, List<Long> legacyRoles) {
//        if(updatedUser.isLegacyUser()) {
        inttraUserService.updateUser(updatedUser.getLegacyUserId(), updatedUser.getCompanyId().toString(), esUserContact, legacyRoles);
        mercuryUserService.updateLegacyUser(loggedInUser, updatedUser);
//        }
    }

    public void updateCloudUser(InttraPrincipal loggedInUser, User updatedUser, ESUserContact esUserContact, List<Long> legacyRoles) {
        if(!updatedUser.isLegacyUser()) {
            if (updatedUser.getLegacyUserId() != null && updatedUser.getLegacyUserId() != 0) {
                // Remove legacy userId if the user is not legacy user anymore
                inttraUserService.updateUser(updatedUser.getLegacyUserId(), updatedUser.getCompanyId().toString(), esUserContact, legacyRoles);
            }

            mercuryUserService.updateMecuryUser(loggedInUser, updatedUser);
            mercuryUserService.updateLegacyUser(loggedInUser, updatedUser);

            // Update user in legacy
            CompletableFuture.runAsync(() -> {
                List<LegacyUserDetails> legacyUserDetailsList = mercuryUserService.getUserDetailsByMercuryUserId(updatedUser.getUserId());
                if(legacyUserDetailsList != null && !legacyUserDetailsList.isEmpty()) {
                    legacyUserDetailsList.forEach(legacyUserDetails -> {
                        inttraUserService.updateUser(legacyUserDetails.getUserId(), legacyUserDetails.getInttraCompanyId(), esUserContact, legacyRoles);
                    });
                }
            });
        }
    }

    /**
     *
     *   INTTRA User         Same Company           Outcome
     *   False                False                 Forbidden
     *   True                 False                 Success
     *   True                 True                  Success
     *   False                True                  Success
     *
     * @param loggedInUser
     * @param user
     */

    private void verifyUserCompany(InttraPrincipal loggedInUser, User user) {
        if ((!INTTRA_COMPANY_ID.equalsIgnoreCase(loggedInUser.getCompanyId().toString())) && (!loggedInUser.getCompanyId().equals(user.getCompanyId()))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    private void throwUserCreationError(User user, String errorMessage) {
        WebApplicationException wae = new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        log.error("User Creation Failed : " + user, wae);
        throw wae;
    }

    @Transactional
    public void upsertUserCompanies(InttraPrincipal loggedInUser, User requestUser) {
        if(requestUser.getLinkedCompanies() != null && !requestUser.getLinkedCompanies().isEmpty()) {
            try {
                log.info("Starting Linking Companies for User: " + requestUser.getUserId());
                Set<UserCompany> userCompanies = requestUser.getLinkedCompanies() == null ? Collections.emptySet() :
                        requestUser.getLinkedCompanies().stream()
                                .filter(companyId -> companyId != null && companyId > 0)
                                .map(companyId -> UserCompany.builder().inttraCompanyId(companyId).preferred(false).lastModifiedBy(loggedInUser.getName()).build())
                                .collect(Collectors.toSet());

                Set<Integer> legacyUserCompanySet = mercuryUserService.getCompaniesFromLegacyUser(requestUser.getUserId());
                Set<Integer> existingLinkedCompanies = mercuryUserService.getUserLinkedCompanies(requestUser.getUserId());

                log.debug("Existing companies for legacyUser : "  + legacyUserCompanySet);
                log.debug("Existing companies for mercury user : "  + existingLinkedCompanies);

                for (UserCompany userCompany : userCompanies) {

                    if(!legacyUserCompanySet.contains(userCompany.getInttraCompanyId())) {
                        log.info(String.format("Linking company %s in legacy for user %s", userCompany.getInttraCompanyId(), requestUser.getUserId()));
                        User legacyUser = Utils.clone(requestUser, User.class);
                        legacyUser.setCompanyId(userCompany.getInttraCompanyId());
                        User userCreatedInlegacy = inttraUserService.createUser(legacyUser);
                        legacyUser.setLegacyUserId(userCreatedInlegacy.getLegacyUserId());
                        mercuryUserService.createLegacyUser(legacyUser);
                    }
                    else {
                        log.info(String.format("Already company %s is linked in legacy for user %s. No action required", userCompany.getInttraCompanyId(), requestUser.getUserId()));
                    }

                    if(!existingLinkedCompanies.contains(userCompany.getInttraCompanyId())) {
                        log.info(String.format("Linking company %s in Networks for user %s", userCompany.getInttraCompanyId(), requestUser.getUserId()));
                        mercuryUserService.addUserCompany(userCompany, requestUser.getUserId());
                    }
                    else {
                        log.info(String.format("Already company %s is linked in Networks for user %s. Updating UserCompany", userCompany.getInttraCompanyId(), requestUser.getUserId()));
                        mercuryUserService.updateUserCompany(userCompany, requestUser.getUserId());
                    }
                }

                // delete non-mapped companies
                for (Integer existingCompanyId : existingLinkedCompanies) {

                    /**
                     * delete company link if
                     *          existing companyId is not present in the request.linkedCompanies
                     */

                    if(!userCompanies.stream().anyMatch(userCompany -> existingCompanyId.equals(userCompany.getInttraCompanyId()))) {
                        log.info(String.format("Unlinking company %s in Networks for user %s", existingCompanyId, requestUser.getUserId()));
                        mercuryUserService.deleteUserCompany(requestUser.getUserId(), existingCompanyId);
                    }
                }
            }
            catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    public User getUserInternal(int userId) {
        return mercuryUserService.getUserById(userId);
    }

    public User getUserByLoginName(String loginName) {
        return mercuryUserService.getUserByLoginName(loginName);
    }

    public User getUser(InttraPrincipal loggedInUser, int userId) {
        if (loggedInUser.getId().equals(String.valueOf(userId))) {
            return mercuryUserService.getUserById(userId);
        }

        if (INTTRA_COMPANY_ID.equalsIgnoreCase(loggedInUser.getCompanyId().toString())
                && (loggedInUser.getRoles().contains(NETWORK_ADMIN_ROLE) || loggedInUser.getRoles().contains(COMPANY_USER_ADMIN_ROLE))) {
            return mercuryUserService.getUserById(userId);
        }

        if(INTTRA_COMPANY_ID.equalsIgnoreCase(loggedInUser.getCompanyId().toString()) &&
            loggedInUser.getPrincipalType().equalsIgnoreCase(CLIENT_PRINCIPAL_TYPE)) {
            return mercuryUserService.getUserById(userId);
        }

        if (loggedInUser.getRoles().contains(COMPANY_USER_ADMIN_ROLE)) {
            User user = mercuryUserService.getUserById(userId);
            if (loggedInUser.getCompanyId().equals(user.getCompanyId())) {
                return user;
            }
        }
        throw new WebApplicationException(Response.Status.FORBIDDEN);
    }

    @Override
    public List<User> getCompanyAdmins(InttraPrincipal loggedInUser, int networkParticipantId) {
        if(isInttraAdmin(loggedInUser) || isCustomerAdmin(loggedInUser, networkParticipantId)) {
            return mercuryUserService.getCompanyAdmins(networkParticipantId);
        }
        throw new WebApplicationException(Response.Status.FORBIDDEN);
    }

    /**
     * Logged in user is INTTRA admin of the loggedInUser inttraCompany ID is 1000
     *  And has (NetworkAdminRole Or Client Principal type)
     * @param loggedInUser
     * @return
     */
    private boolean isInttraAdmin(InttraPrincipal loggedInUser) {
        return (INTTRA_COMPANY_ID.equalsIgnoreCase(loggedInUser.getCompanyId().toString())) &&
                (loggedInUser.getRoles().contains(NETWORK_ADMIN_ROLE) || loggedInUser.getPrincipalType().equalsIgnoreCase(CLIENT_PRINCIPAL_TYPE));
    }

    private boolean isCustomerAdmin(InttraPrincipal loggedInUser, int requestNetworkParticipantId) {
        int loggedInUserNpId = loggedInUser.getNetworkParticipantId() != null ? loggedInUser.getNetworkParticipantId().intValue() : 0;
        return loggedInUser.getRoles().contains(COMPANY_USER_ADMIN_ROLE) && requestNetworkParticipantId == loggedInUserNpId;
    }

    public LinkedUser addLinkedUser(InttraPrincipal loggedInUser, int userId, int linkedUserId) {
        //get the e2ProxyEnabled status from database
        boolean e2proxyEnabled = getE2ProxyEnabledStatus();
        if (!e2proxyEnabled) {
            //If e2ProxyEnabled status is False
            return mercuryUserService.addLinkedUser(loggedInUser,userId, linkedUserId);
        }else {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
    }

    public LinkedUser updateLinkedUser(InttraPrincipal loggedInUser, LinkedUser linkedUser) {
        //get the e2ProxyEnabled status from database
        boolean e2proxyEnabled = getE2ProxyEnabledStatus();
        if (!e2proxyEnabled) {
            //If e2ProxyEnabled status is False
        return mercuryUserService.updateLinkedUser(loggedInUser, linkedUser);
        }else {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
    }

    public void deleteLinkedUser(int id) {
        //get the e2ProxyEnabled status from database
        boolean e2proxyEnabled = getE2ProxyEnabledStatus();
        if (!e2proxyEnabled) {
            //If e2ProxyEnabled status is False
        mercuryUserService.deleteLinkedUser(id);
        }else {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
    }

    public LinkedUser getLinkedUserById(int id) {
        return mercuryUserService.getLinkedUserById(id);
    }

    public boolean updatePayCargoLegal (User user, boolean accepted) {
        return mercuryUserService.updatePayCargoLegal(user, accepted);
    }

    public void removeUser(Integer userId) {
        mercuryUserService.removeUser(userId);
    }

    public void upsertCookieConsentAttributes(InttraPrincipal inttraPrincipal, int userId, Map<CookieConsentAttributeType, Object> consentAttributes) {
        if(!inttraPrincipal.getId().equals(String.valueOf(userId))) {
            throw new ForbiddenException("Only user can consent for the cookies");
        }
        validateCookieConsentAttributes(consentAttributes);
        mercuryUserService.upsertCookieConsentAttributes(userId, consentAttributes);
    }

    private void validateCookieConsentAttributes(Map<CookieConsentAttributeType, Object> consentAttributes) {
        // validate Values
        List<Map.Entry<CookieConsentAttributeType, Object>> invalidAttributeList = consentAttributes.entrySet().stream().filter(entry -> !entry.getValue().getClass().equals(entry.getKey().getValueType()))
                .collect(Collectors.toList());
        if(!invalidAttributeList.isEmpty()) {
            String errorMessage =  invalidAttributeList.stream()
                    .map(entry -> String.format("Cookie Consent Attribute %s accepts %s values, but received %s",
                            entry.getKey().name(),
                            entry.getKey().getValueType().getName(),
                            entry.getValue().toString())).collect(Collectors.joining(","));
            throw new IllegalArgumentException(errorMessage);
        }

        // Validate Perf & Functional Cookie settings.
        /*
        By definition, Performance cookies must be set to false if the functional cookies is false.
         */

        boolean functionalCookieValue = (Boolean) consentAttributes.getOrDefault(CookieConsentAttributeType.Functional_Cookie_Consent, false);
        boolean performanceCookieValue = (Boolean) consentAttributes.getOrDefault(CookieConsentAttributeType.Performance_Cookie_Consent, false);
        if(!functionalCookieValue && performanceCookieValue) {
            throw new IllegalArgumentException("Performance Cookie cannot be set to 'true' when Functional Cookie is set to false");
        }

        if(consentAttributes.containsKey(CookieConsentAttributeType.Cookie_Consent)) {
            throw new IllegalArgumentException("Cookie consent attribute : 'Cookie_Consent' is not allowed as parameter. It is set by default to true");
        }
    }

    public Map<CookieConsentAttributeType, Object> getCookieConsentAttributes(InttraPrincipal inttraPrincipal, int userId) {
        User user = getUser(inttraPrincipal, userId);
        return mercuryUserService.getCookieConsentAttributes(user);
    }

    public List<UserCompany> getUserCompanies(int userId) {
        return mercuryUserService.getUserCompanies(userId);
    }

    public boolean getE2ProxyEnabledStatus() {
        Map<String,String> e2proxyEnabled = configurationReadOnlyService.getNamedConfiguration(E2_PROXY_ENABLED);
        String proxyEnabledValue = e2proxyEnabled.get("e2ProxyEnabled");
        return Boolean.parseBoolean(proxyEnabledValue);
    }

    public List<UserCompany> getLinkedUsersForInttraCompanyId(int inttraCompanyId) {
        return userDao.getUserListBasedOnInttraCompanyIdPreferredZero(inttraCompanyId);
    }


    public int getPreferredOneUserDetails(Integer userId) {
        return userDao.getInttracompanyIdForUserWithPreferredCompany(userId);
    }

    public void deleteUserCompanyById(Integer userCompanyId) {
            userDao.deleteUserCompanyById(userCompanyId);
    }


    public List<UserCompany> getPreferredOneUserDetailsForInttraCompanyId(int parentInttraCompanyId) {
        return userDao.getPreferredOneUserDetailsForInttraCompanyId(parentInttraCompanyId);
    }

    public List<UserCompany> getLinkedUserByUserId(Integer userId) {
        return userDao.getLinkedUserByUserId(userId);
    }
}
