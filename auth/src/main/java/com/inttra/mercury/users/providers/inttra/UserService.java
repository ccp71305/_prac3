package com.inttra.mercury.users.providers.inttra;

import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.OfacCheckType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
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
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.CookieConsentAttributeType;
import com.inttra.mercury.users.model.GLVParticipantModule;
import com.inttra.mercury.users.model.InttraCurrentUser;
import com.inttra.mercury.users.model.OfacStatusType;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.model.ValidateEmailAddressResponse;
import com.inttra.mercury.users.model.ESUserContact;
import com.inttra.mercury.users.persistence.InttraUserDao;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.CommonConstants;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.misc.Constants;
import com.inttra.mercury.utils.misc.JsonHelper;
import com.inttra.mercury.validator.AccountValidator;
import com.inttra.mercury.xlog.model.CreateXlogEntryResponse;
import com.inttra.mercury.xlog.service.XlogService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.exceptions.PersistenceException;

import jakarta.validation.constraints.NotNull;
import java.net.MalformedURLException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.inttra.mercury.users.resources.UserResource.CARRIER_ROLES_CATEGORY;
import static com.inttra.mercury.users.resources.UserResource.COMPANY_CARRIER_FUNCTION;
import static com.inttra.mercury.users.resources.UserResource.CUSTOMER_ROLES_CATEGORY;
import static com.inttra.mercury.users.resources.UserResource.EBL_PROVIDER_ROLES;
import static com.inttra.mercury.users.resources.UserResource.INTTRA_ROLES_CATEGORY;
import static com.inttra.mercury.utils.misc.Constants.GLV_ENABLED_SCOPE_VALUE;

@Slf4j
public class UserService {

    public static final Integer INTTRA_COMPANY_ID = 1000;

    public static final String USER_ALREADY_EXISTS_ERROR_MESSAGE = "User Already Exists";
    public static final String USER_CREATION_FAILED_ERROR_MESSAGE = "User Creation Failed";
    public static final String MISSING_COMPANY_ID_ERROR_MESSAGE = "Missing Company Id";
    public static final String EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Email Address should be valid";
    public static final String SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Secondary Email should be valid";
    public static final String MISSING_USER_NAME = "Missing User's First or Sur Name";
    private static final String NEW_LOGIN_NAME_ALREADY_EXISTS_ERROR_MESSAGE = "Update failed login already exists.";

    public static final String NETWORK_USER_ROLE = "NETWORK_USER";
    public static final String NETWORK_ADMIN_ROLE = "NETWORK_ADMIN";
    public static final String COMPANY_USER_ADMIN = "COMPANY_USER_ADMIN";
    public static final String OCEANSCHEDULE_USER_ROLE = "OCEANSCHEDULE_USER";
    public static final String SUDO_ADMIN_ROLE = "SUDO_ADMIN";
    public static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    public static final String BOOKING_CPD_ROLE = "BOOKING_CPD";
    public static final String BOOKING_RAC_ROLE = "BOOKING_RAC";

    public static final String WEB_CHANNEL = "WEB";
    public static final String USER_PRINCIPAL_TYPE = "User";
    public static final String BOOKING_MODULE = "Booking";

    public static final String CARRIER_VO_FUNCTION = "Carrier_VO";
    public static final String CARRIER_NVO_FUNCTION = "Carrier_NVO";

    private static final String USER_STATUS_ACTIVE = "ACTIVE";
    private static final String USER_STATUS_SUSPENDED = "SUSPENDED" ;
    private static final String USER_STATUS_LOCKED_OUT = "LOCKED_OUT";
    private static final String USER_STATUS_STAGED = "STAGED" ;
    private static final String COMPANY_USER_ADMIN_ROLE = "COMPANY_USER_ADMIN";
    public static final String IDP_PROVIDER_INTTRA = "INTTRA";
    private static final String DUMMY_PHONE_NUMBER = "9999999999";

    private final UserDao userDao;
    private final EntitlementsService entitlementsService;
    private final AccuityValidationService accuityValidationService;
    private final EmailValidator emailValidator;
    private final PTUIUserService ptuiUserService;
    private final PTUIUserMgmtService ptuiUserMgmtService;
    private final TokenService tokenService;
    private final PasswordValidationService passwordValidator;
    private final EmailSender emailSender;
    private final InttraUserDao inttraUserDao;

    private final String resetPasswordLink;
    private final String resetPasswordLinkExpiryDays;
    private final String activateLink;
    private final String activateLinkExpiryDays;
    private final String userMgmtCommEmailAddress;
    private final int resetTokenTTLSeconds;
    private final String shipLandingPage;
    private final CryptoLib cryptoLib;
    private final XlogService xlogService;
    private final OfacCheckType ofacCheckType;
    private final RestrictedPartyScreeningService rpsService;

    private  DomainWhiteListService domainWhiteListService;

    @Inject
    public UserService(AuthServiceConfig applicationConfiguration,
                       UserDao userDao, EntitlementsService entitlementsService,
                       PTUIUserService ptuiUserService, PTUIUserMgmtService ptuiUserMgmtService, TokenService tokenService,
                       AccuityValidationService accuityValidationService, EmailSender emailSender,
                       EmailValidator emailValidator, PasswordValidationService passwordValidationService, CryptoLib cryptoLib,
                       XlogService xlogService, InttraUserDao inttraUserDao, RestrictedPartyScreeningService rpsService, DomainWhiteListService domainWhiteListService) {
        this.userDao = userDao;
        this.entitlementsService = entitlementsService;
        this.accuityValidationService = accuityValidationService;
        this.emailValidator = emailValidator;
        this.emailSender = emailSender;
        this.ptuiUserService = ptuiUserService;
        this.ptuiUserMgmtService = ptuiUserMgmtService;
        this.tokenService = tokenService;
        this.passwordValidator = passwordValidationService;
        this.resetPasswordLink = applicationConfiguration.getSecurityResources().getResetPasswordUri();
        this.resetPasswordLinkExpiryDays = applicationConfiguration.getSecurityResources().getResetPasswordLinkExpiryDays();
        this.activateLink = applicationConfiguration.getSecurityResources().getActivateUri();
        this.activateLinkExpiryDays = applicationConfiguration.getSecurityResources().getActivateLinkExpiryDays();
        this.userMgmtCommEmailAddress = applicationConfiguration.getSecurityResources().getUserMgmtCommEmailAddress();
        this.shipLandingPage = applicationConfiguration.getSecurityResources().getLandingPage();
        this.resetTokenTTLSeconds = Integer.parseInt(resetPasswordLinkExpiryDays) * 24 * 60 * 60;
        this.cryptoLib = cryptoLib;
        this.xlogService = xlogService;
        this.inttraUserDao = inttraUserDao;
        this.ofacCheckType = OfacCheckType.fromString(applicationConfiguration.getOfacCheckType());
        this.rpsService = rpsService;
        this.domainWhiteListService = domainWhiteListService;
        log.info("Ofac Check Type: " + ofacCheckType.name());
    }

    public User createUser(User user) {
        User newUser = null;
        try {
            newUser = createInttraUser(user);
            createPTUIUserForCompany(user);
        } catch (WebApplicationException wae) {
            if (newUser != null) {
                userDao.deleteUser(newUser.getUserId());
            }
            log.error("User Creation Failed ", wae);
            throw wae;
        } catch (IllegalArgumentException iae) {
            throw new WebApplicationException(iae.getMessage(), Response.Status.BAD_REQUEST);
        }
        newUser.setPassword("");
        log.debug("User Created in Network -> " + newUser);
        return getUserById(newUser.getUserId());
    }

    private User createPTUIUserForCompany(User user) {
        User ptuiLegacyUser = ptuiUserMgmtService.createUser(user);
        user.setLegacyUserId(ptuiLegacyUser.getLegacyUserId());
        return ptuiUserService.buildUserFromLegacyUser(ptuiUserService.createUser(user));
    }

    public void linkCompanies(User newUser, Set<String> legacyRoles, String requestingPrincipal) {
        List<UserCompany> userCompanies = new ArrayList<>();
        newUser.getLinkedCompanies().forEach(linkedCompany -> userCompanies.add(UserCompany.builder().inttraCompanyId(linkedCompany).preferred(false).lastModifiedBy(requestingPrincipal).build()));
        CompletableFuture.runAsync(() -> addUserCompanies(newUser, userCompanies, legacyRoles));
    }

    public List<UserCompany> addUserCompanies(InttraPrincipal loggedInUser, Integer requestingUserId, List<UserCompany> userCompanies) {
        User requestingUser = getUserById(requestingUserId);

        // validate if the loggedIn user has access to update made the request for requested user
        validateLoggedInUserForUserMgmt(loggedInUser, requestingUser);

        // validate primary company
        UserCompany primaryUserCompany = userCompanies.stream().filter(UserCompany::getPreferred).findFirst().orElse(null);
        if(primaryUserCompany != null && !requestingUser.getCompanyId().equals(primaryUserCompany.getInttraCompanyId())) {
            throw new BadRequestException("Primary company Updates are not supported");
        }

        // validate request
        validateLinkedCompanies(requestingUser.getNetworkParticipantId(), userCompanies.stream().map(UserCompany::getInttraCompanyId).collect(Collectors.toSet()));

        List<UserRole> legacyRoles = getLegacyRoleObjects(requestingUser);
        Set<String> legacyRoleSet = legacyRoles.stream().map(legacyRole -> legacyRole.getRole()).collect(Collectors.toSet());
        return addUserCompanies(requestingUser, userCompanies, legacyRoleSet);
    }

    private List<UserCompany> addUserCompanies(User requestingUser, List<UserCompany> userCompanies, Set<String> legacyRoles) {
        try {
            log.info("Starting Linking Companies for User: " + requestingUser.getUserId());
            String requestingUserLogin = requestingUser.getLoginName();
            requestingUser.setLegacyRoles(legacyRoles);

            Map<Integer, Integer> legacyUserCompanyMap = getLegacyUsersForUserMap(requestingUser);
            List<Integer> existingLinkedCompanies = getLinkedCompaniesListForUser(requestingUser);
            userCompanies.forEach(userCompany -> {
                if (legacyUserCompanyMap.keySet().contains(userCompany.getInttraCompanyId())) {
                    if (!existingLinkedCompanies.contains(userCompany.getInttraCompanyId())) {
                        log.info("Linked User Exists in Legacy, Linking in Network: " + requestingUser.getUserId() + ", " + userCompany.getInttraCompanyId() + ", " + legacyUserCompanyMap.get(userCompany.getInttraCompanyId()));
                        userCompany.setUserId(requestingUser.getUserId());
                        userDao.addUserCompany(userCompany);
                    } else {
                        log.info("Company Already Linked: " + requestingUser.getUserId() + ", " + userCompany.getInttraCompanyId() + ", " + legacyUserCompanyMap.get(userCompany.getInttraCompanyId()));
                        userDao.updateUserCompany(userCompany);
                    }
                } else {
                    if (existingLinkedCompanies.contains(userCompany.getInttraCompanyId())) {
                        log.info("Company Linked in Network, Creating in Legacy: " + requestingUser.getUserId() + ", " + userCompany.getInttraCompanyId());
                        requestingUser.setLoginName(requestingUserLogin);
                        userDao.updateUserCompany(userCompany);
                        createLegacyUserForCompany(requestingUser, userCompany);
                    } else {
                        log.info("Linking Company in Legacy and Network: " + requestingUser.getUserId() + ", " + userCompany.getInttraCompanyId());
                        userCompany.setUserId(requestingUser.getUserId());
                        requestingUser.setLoginName(requestingUserLogin);
                        createLegacyUserForCompany(requestingUser, userCompany);
                        userDao.addUserCompany(userCompany);
                    }
                }
            });
            deleteUnmappedCompanies(getUserById(requestingUser.getUserId()), userCompanies, existingLinkedCompanies);
            log.info("Completed Linking Companies for User: " + requestingUser.getUserId());
            return userDao.getUserCompanies(requestingUser.getUserId());
        } catch (Exception e) {
            log.error("User Company Link Creation failure: ", e);
            throw e;
        }
    }

    private void deleteUnmappedCompanies(User requestingUser, List<UserCompany> userCompanies, List<Integer> existingLinkedCompanies) {
        List<Integer> requestedLinkCompanies = userCompanies.stream().map(userCompany -> userCompany.getInttraCompanyId()).collect(Collectors.toList());
        requestedLinkCompanies.add(requestingUser.getCompanyId());
        existingLinkedCompanies.forEach(linkedCompany -> {
            if (!requestedLinkCompanies.contains(linkedCompany)) {
                userDao.deleteUserCompany(requestingUser.getUserId(), linkedCompany);
            }
        });
    }

    private void createLegacyUserForCompany(User requestingUser, UserCompany userCompany) {
        User legUser = requestingUser;
        legUser.setCompanyId(userCompany.getInttraCompanyId());
        createPTUIUserForCompany(legUser);
    }

    private List<Integer> getLinkedCompaniesListForUser(User requestingUser) {
        List<UserCompany> existingUserCompanies = userDao.getUserCompanies(requestingUser.getUserId());
        List<Integer> linkedUserCompanies = new ArrayList<>();

        if (existingUserCompanies != null && existingUserCompanies.size() > 0) {
            existingUserCompanies.forEach(existingUserCompany -> linkedUserCompanies.add(existingUserCompany.getInttraCompanyId()));
        }

        return linkedUserCompanies;
    }

    private Map<Integer, Integer> getLegacyUsersForUserMap(User requestingUser) {
        List<User> legacyUsers = ptuiUserService.getLegacyUsersForNetworkUser(requestingUser.getUserId());
        Map<Integer, Integer> legacyUserCompanyMap = new HashMap<>();

        if (legacyUsers != null && legacyUsers.size() > 0) {
            legacyUsers.forEach(legacyUser -> legacyUserCompanyMap.put(legacyUser.getCompanyId(), legacyUser.getLegacyUserId()));
        } return legacyUserCompanyMap;
    }

    public User updateUser(User user, User existingUser){
        validateUserBeforeUpdate(user, existingUser);
        user.setUserId(existingUser.getUserId());
        user.setLegacyUserId(existingUser.getLegacyUserId());
        //check user present in Oracle
        int esContactDetailsPresent = inttraUserDao.getESContactDetails(existingUser.getLegacyUserId());
        if(esContactDetailsPresent>0) {
            // Build ES_contact and Update
            inttraUserDao.updateESContact(buildESContactForUserUpdate(user),esContactDetailsPresent);
        }
        if(existingUser.isLegacyUser()) {
            return ptuiUserService.updateUser(user);
        } else {
            return userDao.updateUser(user);
        }
    }

    private ESUserContact buildESContactForUserUpdate(User user) {
        return ESUserContact.builder()
                .firstName(user.getFirstName())
                .surName(user.getSurName())
                .middleName(user.getMiddleName())
                .primaryPhone(Strings.isNullOrEmpty(user.getPrimaryPhone()) ? DUMMY_PHONE_NUMBER : user.getPrimaryPhone())
                .mobilePhone(user.getMobilePhone())
                .emailAddress(user.getEmailAddress())
                .fax(user.getFax())
                .build();
    }

    public User updateIdpProvider(User user) {
        return userDao.updateIdpProvider(user);
    }

    public User getUserByLogin(String loginName) throws WebApplicationException {
        if (Strings.isNullOrEmpty(loginName)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByLogin(loginName);
        if (ptuiUserDetails == null) {
            User user = userDao.getUserbyLogin(loginName);
            if (user == null) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            return prepareUser(user);
        } else {
            User user = ptuiUserService.buildUserFromLegacyUser(ptuiUserDetails);
            user.setLegacyRoles(getLegacyRoleObjects(user).stream().map(UserRole::getRole).collect(Collectors.toSet()));
            user.setRoles(getRolesForMigratedUser(user.getCompanyId(), user.isLegacyAdmin()));
            return user;
        }
    }

    public User getSSOUserByLogin(String loginName, String idpProvider) {
        if (Strings.isNullOrEmpty(loginName) || Strings.isNullOrEmpty(idpProvider)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User user = userDao.getUserbyLogin(loginName, idpProvider);
        if (user == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return prepareUser(user);
    }

    public User getUserById(int userId) throws WebApplicationException {
        PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);
        User user;
        if (ptuiUserDetails == null) {
            user = userDao.getUserById(userId);
            if (user == null) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            user = prepareUser(user);
        } else {
            user = ptuiUserService.buildUserFromLegacyUser(ptuiUserDetails);
            user.setLegacyRoles(getLegacyRoleObjects(user).stream().map(UserRole::getRole).collect(Collectors.toSet()));
            user.setRoles(getRolesForMigratedUser(user.getCompanyId(), user.isLegacyAdmin()));
        }

        /* Regressed to avoid UserAttribute dependency.
        List<UserAttribute> userAttributes = userDao.getUserAttributes(
                user.isLegacyUser() ? user.getLegacyUserId() : user.getUserId(),
                user.isLegacyUser());
        if(userAttributes != null && userAttributes.size() > 0) {
            user.setUserAttributes(userAttributes);
        }
         */
        return user;
    }

    // Only used for Email Based Users.
    private User prepareUser(User user) {
        setPreferredCompany(user);
        setUserEntitlementsAndRoles(user);
        user.setPassword(null);
        user.setId(user.getUserId().toString());
        user.setChannel(WEB_CHANNEL);
        user.setPrincipalType(USER_PRINCIPAL_TYPE);
        return user;
    }

    private void setPreferredCompany(User user) {
        List<UserCompany> userCompanies = userDao.getUserCompanies(user.getUserId());
        UserCompany preferredCompany = userCompanies.stream().filter((userCompany -> userCompany.getPreferred().equals(true))).findFirst().get();
        user.setCompanyId(preferredCompany.getInttraCompanyId());
        user.setNetworkParticipantId(preferredCompany.getNetworkParticipantId());
        user.setLegacyUserId(preferredCompany.getLegacyUserId());
    }

    private User setUserEntitlementsAndRoles(User user) {
        List<Entitlement> entitlements = entitlementsService.getEntitlements(user.getNetworkParticipantId());
        if (entitlements != null) {
            user.setEntitlements(entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
        }

        List<UserRole> userRoles = userDao.getUserRoles(user.getUserId());
        if (userRoles != null) {
            user.setRoles(userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet()));
        }
        user.setLegacyRoles(getLegacyRoleObjects(user).stream().map(UserRole::getRole).collect(Collectors.toSet()));
        return user;
    }

    public boolean checkOFACHit(User user, String requestingPrincipalId) {
        try {
            if (ofacHitFound(user)) {
                tokenService.invalidateActiveOTTForUser(user.getUserId());
                if ((!USER_STATUS_STAGED.equals(user.getUserStatus())) && (!USER_STATUS_SUSPENDED.equals(user.getUserStatus()))) {
                    if (user.isLegacyUser()) {
                        ptuiUserService.suspendUser(user.getLegacyUserId());
                    } else {
                        suspendUser(user.getUserId());
                    }
                }
                UserOfacStatus userOfacStatus = userDao.getLatestUserOfacStatusForUserId(user.getUserId());
                if (null == userOfacStatus) {
                    userDao.addUserOfacStatus(UserOfacStatus.builder().userId(user.getUserId())
                            .firstName(user.getFirstName()).middleName(user.getMiddleName()).surName(user.getSurName())
                            .ofacStatus(OfacStatusType.USER_REJECTED).lastModifiedBy(requestingPrincipalId).build());
                } else {
                    userOfacStatus.setOfacStatus(OfacStatusType.USER_REJECTED);
                    userOfacStatus.setLastModifiedBy(requestingPrincipalId);
                    userOfacStatus.setLastModifiedDateUtc(new Date());
                    userOfacStatus.setFirstName(user.getFirstName());
                    userOfacStatus.setMiddleName(user.getMiddleName());
                    userOfacStatus.setSurName(user.getSurName());
                    userDao.updateUserOfacStatus(userOfacStatus);
                }
                throw new WebApplicationException("User OFAC Check Failed", Response.Status.PRECONDITION_FAILED);
            } else {
                UserOfacStatus userOfacStatus = userDao.getLatestUserOfacStatusForUserId(user.getUserId());
                if (null != userOfacStatus) {
                    userOfacStatus.setLastModifiedBy(requestingPrincipalId);
                    userOfacStatus.setLastModifiedDateUtc(new Date());
                    userOfacStatus.setFirstName(user.getFirstName());
                    userOfacStatus.setMiddleName(user.getMiddleName());
                    userOfacStatus.setSurName(user.getSurName());
                    if (USER_STATUS_SUSPENDED.equals(user.getUserStatus())) {
                        userOfacStatus.setOfacStatus(OfacStatusType.USER_ACTIVATED);
                        userDao.updateUserOfacStatus(userOfacStatus);
                    } else if (USER_STATUS_STAGED.equals(user.getUserStatus())) {
                        userOfacStatus.setOfacStatus(OfacStatusType.USER_STAGED);
                        userDao.updateUserOfacStatus(userOfacStatus);
                    }
                }
                return false;
            }
        } catch (MalformedURLException | RemoteException ex) {
            UserOfacStatus userOfacStatus = userDao.getLatestUserOfacStatusForUserId(user.getUserId());
            if (null != userOfacStatus) {
                userOfacStatus.setLastModifiedBy(requestingPrincipalId);
                userOfacStatus.setLastModifiedDateUtc(new Date());
                userOfacStatus.setOfacStatus(OfacStatusType.OFAC_CHECK_ERROR);
                userOfacStatus.setFirstName(user.getFirstName());
                userOfacStatus.setMiddleName(user.getMiddleName());
                userOfacStatus.setSurName(user.getSurName());
                userDao.updateUserOfacStatus(userOfacStatus);
            } else {
                userDao.addUserOfacStatus(UserOfacStatus.builder().userId(user.getUserId())
                        .firstName(user.getFirstName()).middleName(user.getMiddleName()).surName(user.getSurName())
                        .ofacStatus(OfacStatusType.OFAC_CHECK_ERROR).lastModifiedBy(requestingPrincipalId).build());
            }
            throw new WebApplicationException("User OFAC Check Error", Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private boolean ofacHitFound(User user) throws MalformedURLException, RemoteException {
        return OfacCheckType.RPS.equals(ofacCheckType) ? checkRPSHit(user) : checkAccuityHit(user);
    }

    private boolean checkAccuityHit(User user) throws MalformedURLException, RemoteException {
        if(user == null || user.getUserId() == null) {
            throw new BadRequestException("User/UserId cannot be null");
        }

        return accuityValidationService.checkOFACHit(user.getFirstName(), user.getMiddleName(), user.getSurName(), user.getUserId());
    }

    private boolean checkRPSHit(User user) {
        PartnerOutboundResponse response = rpsService.screenParty(buildOfacRequest(user));
        if(response == null) {
            throw new RuntimeException("Empty response from RPS service.");
        }
        return RpsStatus.HOLD.equals(response.getResponseStatus());

    }

    private PartnerInboundRequest buildOfacRequest(User user) {
        if(user == null || user.getUserId() == null) {
            throw new BadRequestException("User/UserId cannot be null");
        }

        IntegrationMessageControl integrationMessageControl = IntegrationMessageControl.builder()
                .action(Action.FULL_UPDATE)
                .businessKey(BusinessKey.builder().partnerId(user.getUserId().toString()).build())
                .build();

        String userName = String.join(" ", Arrays.asList(Strings.nullToEmpty(user.getFirstName()), Strings.nullToEmpty(user.getMiddleName()), Strings.nullToEmpty(user.getSurName())));
        PartnerIn partnerIn = PartnerIn.builder()
                .active("Y")
                .name(userName)
                .partnerId(user.getUserId().toString())
                .skipNewDPL("Y")
                .contacts(getUserContacts(user))
                .partnerTypes(Collections.singletonList(PartnerType.builder().partnerType(PartnerTypeType.EXPORTER).build()))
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


    public boolean validateCompanyForUser(Integer userId, Integer switchCompanyId) {
        List<UserCompany> userCompanies = userDao.getUserCompanies(userId);
        return userCompanies.stream().filter((userCompany -> userCompany.getInttraCompanyId().equals(switchCompanyId))).findAny().isPresent();
    }

    public User createInttraUser(User user) {
        try {
            if (!Strings.isNullOrEmpty(user.getPassword())) {
                user.setPassword(cryptoLib.hash(user.getPassword()));
            }
            User newUser = userDao.addUser(user);
            newUser.setEntitlements(getEntitlementModules(String.valueOf(newUser.getCompanyId())));
            return newUser;
        } catch (PersistenceException pe) {
            log.error("Persistence Error", pe);
            throw new WebApplicationException(USER_CREATION_FAILED_ERROR_MESSAGE, pe, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    public Set<String> getRolesForMigratedUser(Integer companyId, boolean isLegacyAdmin) {

        List<String> companyFunctions = getUserCompanyFunctions(companyId);

        Set<String> roles;
        roles = new HashSet<>(Arrays.asList(NETWORK_USER_ROLE, OCEANSCHEDULE_USER_ROLE));

        if (companyFunctions != null && companyFunctions.size() > 0
                && (companyFunctions.contains(CARRIER_VO_FUNCTION) || companyFunctions.contains(CARRIER_NVO_FUNCTION))) {
            roles.add(BOOKING_CPD_ROLE);
        } else {
            List<String> migratedModules = getMigratedModulesForCompany(companyId);
            if ((migratedModules != null && migratedModules.size() > 0 && migratedModules.contains(BOOKING_MODULE)) || (INTTRA_COMPANY_ID.equals(companyId))) {
                roles.add(BOOKING_RAC_ROLE);
            }
        }

        if (INTTRA_COMPANY_ID.equals(companyId)) {
            roles.add(NETWORK_ADMIN_ROLE);
            roles.add(SUDO_ADMIN_ROLE);
        }

        if (isLegacyAdmin) {
            roles.add(COMPANY_USER_ADMIN_ROLE);
        }

        return roles;
    }

    public List<String> getMigratedModulesForCompany(Integer inttraCompanyId) {
        return userDao.getMigratedModulesForCompany(inttraCompanyId);
    }

    public void validateUserBeforeAdd(User user) {
        if (Strings.isNullOrEmpty(Strings.nullToEmpty(user.getLoginName()).trim())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (checkLoginExists(user.getLoginName())) {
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
        if (ptuiUserService.getUserDetailsByLogin(user.getLoginName()) != null) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
        }

        // Validate Email address for whitelisted domain
        if (!domainWhiteListService.isWhitelistedDomain(user.getEmailAddress(), user.getCompanyId())) {
            log.info("Domain of the email {} is not whitelisted for company id {} ", user.getEmailAddress(), user.getCompanyId());
            throwUserCreationError(user, "Email Domain is not whitelisted");
        }

        if (user.getLinkedCompanies() != null && !user.getLinkedCompanies().isEmpty()) {
            int primaryCompanyNetworkParticipantId = userDao.getNetworkParticipantIdForCompany(user.getCompanyId());
            validateLinkedCompanies(primaryCompanyNetworkParticipantId, user.getLinkedCompanies());
        }

    }

    private void validateLinkedCompanies(int primaryNetworkParticipantId, Set<Integer> linkedCompanies) {
        if(linkedCompanies != null || !linkedCompanies.isEmpty()) {
            List<Integer> allowedUserCompanies = getAllRelatedINTTRACompanyIds(primaryNetworkParticipantId);
            linkedCompanies.forEach(linkedCompany -> {
                if (!allowedUserCompanies.stream().filter(Objects::nonNull).anyMatch(allowedUserCompany -> allowedUserCompany.equals(linkedCompany))) {
                    throw new ForbiddenException("User does not have access to link company: " + linkedCompany);
                }
            });
        }
    }


    public void validateUserBeforeUpdate(User user, User userFromDB) {
        if (Strings.isNullOrEmpty(user.getFirstName()) || Strings.isNullOrEmpty(user.getSurName())) {
            throwUserUpdateError(user, MISSING_USER_NAME);
        }

        if (!Strings.isNullOrEmpty(user.getEmailAddress())) {
            if(!emailValidator.validate(user.getEmailAddress())){
                throwUserUpdateError(user, EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
            }
        }

        if (!(Strings.isNullOrEmpty(user.getSecondaryEmailAddress()))) {
            if (!validateEmailAddress(user.getSecondaryEmailAddress())) {
                throwUserUpdateError(user, SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
            }
        }

        /*
        If login name from DB does not match with the request login name
        request login name already exists
         */
        if (!Strings.isNullOrEmpty(user.getLoginName())) {
            if (!userFromDB.getLoginName().equalsIgnoreCase(user.getLoginName()) && checkLoginExists(user.getLoginName())) {
                throwUserUpdateError(user, NEW_LOGIN_NAME_ALREADY_EXISTS_ERROR_MESSAGE);
            }
        }


        // Validate Email address for whitelisted domain
        if (StringUtils.isNotBlank(user.getEmailAddress())) {
            log.info("Update user domain whitelist check. Company id from payload {} . Company id from DB {} ", user.getCompanyId(),userFromDB.getCompanyId());
            Integer companyIdForWhitelist = user.getCompanyId() == null ? userFromDB.getCompanyId() : user.getCompanyId();
            if (!domainWhiteListService.isWhitelistedDomain(user.getEmailAddress(), companyIdForWhitelist)) {
                log.info("Domain of the email {} is not whitelisted for company id {} ", user.getEmailAddress(), companyIdForWhitelist);
                throwUserUpdateError(user, "Email Domain is not whitelisted");
            }
        }

    }

    public ValidateEmailAddressResponse validateEmailAddressForRegistration(String emailAddress) {
        if(!validateEmailAddress(emailAddress)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (checkLoginExists(emailAddress)) {
            return ValidateEmailAddressResponse.builder().errorText(USER_ALREADY_EXISTS_ERROR_MESSAGE)
                    .isValid(false).build();
        }

        String escapedEmailAddress = StringEscapeUtils.escapeXml(emailAddress);
        Map<String, String> params = new HashMap<>();
        params.put("${EMAIL_ADDRESS}", escapedEmailAddress);

        CreateXlogEntryResponse xlogEntryResponse = xlogService.createLogEntry(xlogService.getRegistrationCreateLogKey(), params);

        return ValidateEmailAddressResponse.builder()
                .isValid(true)
                .xLogId(xlogEntryResponse != null ? xlogEntryResponse.getXlogId() : null)
                .errorText(xlogEntryResponse != null ? xlogEntryResponse.getErrorText() : null)
                .build();
    }

    public boolean validateEmailAddress(String emailAddress) {
        return emailValidator.validate(emailAddress);
    }

    private void throwUserCreationError(User user, String errorMessage) {
        WebApplicationException wae = new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        log.error("User Creation Failed : " + user, wae);
        throw wae;
    }

    private void throwUserUpdateError(User user, String errorMessage) {
        WebApplicationException wae = new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        log.error("User Update Failed : " + user, wae);
        throw wae;
    }

    public boolean checkLoginExists(String loginName) {
        if (Strings.isNullOrEmpty(loginName)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (userDao.validateLoginName(loginName) != null) {
            return true;
        } else {
            return false;
        }
    }

    public List<PasswordValidation> validatePassword(String password, User user) {
        return passwordValidator.validatePassword(password, user);
    }

    public void sendMigrationEmail(User newUser, Boolean resendFlag) {
        Token token = fetchOneTimeToken(newUser, resendFlag);

        String activationLink = activateLink
                + "?token=" + token.getAccessToken()
                + "&activate=true"
                + "&redirect_url=" + Base64.encodeBase64URLSafeString(shipLandingPage.getBytes())
                + "&preferredLanguage=" + newUser.getPreferredLanguage();

        emailSender.sendUserMigrationEmail(newUser.getFirstName(), newUser.getSurName(), newUser.getLoginName(),
                newUser.getEmailAddress(), activationLink, activateLinkExpiryDays + " days",
                userMgmtCommEmailAddress, newUser.getPreferredLanguage());
    }

    private Token fetchOneTimeToken(User newUser, Boolean resendFlag) {
        if (resendFlag) {
            List<Token> tokens = tokenService.getActiveOneTimeTokensForUser(newUser.getUserId());
            if (tokens != null && !tokens.isEmpty() && tokens.get(0).isValid()) {
                return tokens.get(0);
            }
            return tokenService.generateOneTimeToken(newUser, resetTokenTTLSeconds);

        } else {
            return tokenService.generateOneTimeToken(newUser, resetTokenTTLSeconds);
        }
    }

    public void sendActivationEmail(User newUser, Boolean resendFlag) {
        if(!IDP_PROVIDER_INTTRA.equals(newUser.getIdpProvider())) {
            return;
        }
        Token token = fetchOneTimeToken(newUser, resendFlag);

        String activationLink = resetPasswordLink + "?token=" + token.getAccessToken()
                + "&activate=true" + "&redirect_url=" + Base64.encodeBase64URLSafeString(shipLandingPage.getBytes())
                + "&preferredLanguage=" + newUser.getPreferredLanguage()
                + "&userName=" + Base64.encodeBase64URLSafeString(Strings.nullToEmpty(newUser.getLoginName()).getBytes());

        emailSender.sendUserActivationEmail(newUser.getFirstName(), newUser.getSurName(), newUser.getLoginName(),
                newUser.getEmailAddress(), activationLink, resetPasswordLinkExpiryDays + " days",
                userMgmtCommEmailAddress, newUser.getPreferredLanguage());
    }

    public int getResetTokenTTLSeconds() {
        return this.resetTokenTTLSeconds;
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

    public void verifyUserCompany(InttraPrincipal loggedInUser, User user) {
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)) && (!loggedInUser.getCompanyId().equals(user.getCompanyId()))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    public void sendChangePwdConfEmail(User user) {
        emailSender.sendChangePwdConfirmationEmail(user.getFirstName(), user.getSurName(), user.getLoginName(), user.getEmailAddress(), userMgmtCommEmailAddress, user.getPreferredLanguage());
    }

    public void sendMigrationConfirmationEmail(User user) {
        emailSender.sendMigrationConfirmationEmail(user.getFirstName(), user.getSurName(), user.getLoginName(), user.getEmailAddress(), userMgmtCommEmailAddress, user.getPreferredLanguage());
    }

    public List<UserRole> getConsolidatedRoleObjects(User user) {
        List<UserRole> userRoles = userDao.getUserRoles(user.getUserId());
        if (user.getLegacyUserId() != null && (!user.getLegacyUserId().equals(0))) {
            List<UserRole> legacyRoles = ptuiUserService.getUserRoles(user.getLegacyUserId());
            userRoles.addAll(legacyRoles);
        }
        return userRoles;
    }

    public List<UserRole> getLegacyRoleObjects(User user) {
        List<UserRole> legacyRoles = new ArrayList<>();
        if (user.getLegacyUserId() != null && (!user.getLegacyUserId().equals(0))) {
            legacyRoles.addAll(ptuiUserService.getUserRoles(user.getLegacyUserId()));
        }
        return legacyRoles;
    }

    public List<String> getUserCompanyFunctions(Integer inttraCompanyId){
        List<String> userCompanyFunctions = userDao.getUserCompanyFunctions(inttraCompanyId);
        if (INTTRA_COMPANY_ID.equals(inttraCompanyId)) {
            userCompanyFunctions.add("INTTRA");
        }
        return userCompanyFunctions;
    }

    public User validateUserLogin(String loginName, String password) {
        User user = userDao.getUserForLogin(loginName);
        validateLogin(user, password);

        user.setId(user.getUserId().toString());
        user.setChannel(WEB_CHANNEL);
        user.setPrincipalType(USER_PRINCIPAL_TYPE);
        return setUserEntitlementsAndRoles(user);
    }
    private User validateLogin(User user, String password) {
        if (user != null && !(Strings.isNullOrEmpty(user.getPassword()))) {
            if ((user.getUserStatus() == null || !user.getUserStatus().equals(USER_STATUS_ACTIVE))
                    || (user.getLoginFailure() >= 10)) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }

            Boolean passwordMatch;
            try {
                 passwordMatch = cryptoLib.verifyHash(password, user.getPassword());
            } catch (Exception e) {
                log.error("Crypto Lib Exception", e);
                throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
            }

            if (passwordMatch) {
                setLastLogin(user.getUserId());
                if (user.getLoginFailure() > 0) {
                    resetLoginFailCounter(user.getUserId());
                }
                return user;
            } else {
                incrementLoginFailCounterAndLockUser(user.getUserId());
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }

        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    public void setLastLogin(Integer userId) {
        userDao.updateLastLoginDate(userId);
    }

    private void incrementLoginFailCounterAndLockUser (Integer userId) {
        userDao.incrementLoginFailCounterAndLockUser(userId);
    }

    private void resetLoginFailCounter(Integer userId) {
        userDao.resetLoginFailCounter(userId);
    }

    public void suspendUser(int userId) {
        User user = userDao.getUserById(userId);
        if (user.getUserStatus().equals(USER_STATUS_SUSPENDED)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        userDao.suspendUser(userId);
    }

    public void unsuspendUser(int userId) {
        User user = userDao.getUserById(userId);
        if (user.getUserStatus().equals(USER_STATUS_ACTIVE) ||
                user.getUserStatus().equals(USER_STATUS_LOCKED_OUT)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        userDao.unsuspendUser(userId);
    }

    public User undeleteUser(int userId) {
        User user = userDao.getUserById(userId);
        if (user.getUserStatus().equals(USER_STATUS_ACTIVE) ||
                user.getUserStatus().equals(USER_STATUS_LOCKED_OUT)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        //Set the status to active if the user is a SSO user.
        if (user != null && !IDP_PROVIDER_INTTRA.equalsIgnoreCase(user.getIdpProvider())) {
            return userDao.activateUser(user.getUserId());
        }else {
            // Non SSO user flow.
            return userDao.undeleteUser(userId);
        }
    }

    public void unlockUser(String loginName) {
        userDao.unlockUser(loginName);
    }

    public void setPassword(ChangePasswordRequest changePasswordRequest) {
        try {
            changePasswordRequest.setNewPassword(cryptoLib.hash(changePasswordRequest.getNewPassword()));
        } catch (Exception e) {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
        userDao.setPassword(changePasswordRequest);
    }

    public void activateUser(ChangePasswordRequest changePasswordRequest) {
        try {
            changePasswordRequest.setNewPassword(cryptoLib.hash(changePasswordRequest.getNewPassword()));
        } catch (Exception e) {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
        userDao.setPasswordAndActivateUser(changePasswordRequest);
    }

    public void activateSSOUser(User user) {
        if (user != null
                && !Strings.isNullOrEmpty(user.getIdpProvider())
                && !IDP_PROVIDER_INTTRA.equalsIgnoreCase(user.getIdpProvider())) {
            userDao.activateUser(user.getUserId());
        }
    }

    public UserCompany getCompany(Integer inttraCompanyId) {
        return userDao.getCompany(inttraCompanyId);
    }

    public void deleteUser(Integer userId) {
        userDao.deleteUser(userId);
    }

    public List<UserCompany> getUserCompanies(int userId) {
        return userDao.getUserCompanies(userId);
    }

    public List<Integer> getAllRelatedINTTRACompanyIds(int networkWorkParticipantId) {
        return userDao.getAllRelatedINTTRACompanyIds(networkWorkParticipantId);
    }

    /**
     * Returns submodule entitlements for a network participant under a given module.
     */
    public List<String> getSubmodulesForNetworkParticipant(int networkParticipantId, String moduleName) {
        return userDao.getSubmodulesForNetworkParticipant(networkParticipantId, moduleName);
    }

    public void addUserCompany(Integer userId, Integer companyId) {
        userDao.addUserCompany(UserCompany.builder().userId(userId).inttraCompanyId(companyId).preferred(false).lastModifiedBy(String.valueOf(userId)).build());
    }

    public void setPreferredLanguage(User user) {
        CompletableFuture.runAsync(() -> {
            if (user.isLegacyUser()) {
                ptuiUserService.setPreferredLanguage(user);
            } else {
                userDao.setPreferredLanguage(user);
            }
        });
    }

    public void softDeleteUser(Integer userId, String requestingPrincipal) {
        userDao.softDeleteUser(userId, requestingPrincipal);
    }

    /**
     * Check if user companyId is part of GVL participants.
     * @param user
     * @return boolean
     */
    public boolean isGLVEnabled(User user) {
        return isGLVEnabledForCompanyId(user.getCompanyId());
    }

    /**
     * Check if companyId is part of GVL participants.
     * @param inttraCompanyId
     * @return boolean
     */
    public boolean isGLVEnabledForCompanyId(Integer inttraCompanyId) {
        GLVParticipantModule glvParticipantModule = userDao.getGLVParticipant(inttraCompanyId);
        return glvParticipantModule != null && glvParticipantModule.isActive();
    }


    /**
     *  Get the EnitityId for Login
     * @param loginName User login emailaddress
     * @return IDP provider's entityId
     */
    public String getEntityIdForLoginName(String loginName) {
        return userDao.getEntityIdForLoginName(loginName);
    }


    public String getScope(User user) {
        String scope = Joiner.on(" ").join(user.getAllRoles())  // Add both cloud and legacy roles.s
                + " " + Joiner.on(" ").join(user.getEntitlements());

        if(isGLVEnabled(user)) {
            scope = scope + " " + GLV_ENABLED_SCOPE_VALUE;
        }

        String cookieConsentScopes = getUserCookieConsent(user);
        if(!Strings.isNullOrEmpty(cookieConsentScopes)) {
            scope = scope + " " + cookieConsentScopes;
        }

        return scope;
    }

    private String getUserCookieConsent(User user) {
        int userId = user.isLegacyUser() ? user.getLegacyUserId() : user.getUserId();
        return Arrays.stream(CookieConsentAttributeType.values())
                    .map(consentAttribute -> userDao.getUserAttribute(userId, user.isLegacyUser(), consentAttribute.name()))
                    .filter(Objects::nonNull)
                    .filter(userAttribute -> Boolean.parseBoolean(userAttribute.getValue()))
                    .map(UserAttribute::getAttributeTypeCode)
                    .collect(Collectors.joining(" "));
    }

    public InttraCurrentUser createCurrentUser(InttraCurrentUser user) {
        try {
            user.setCurrentUserId(inttraUserDao.getCurrentUserSequenceFromDB());
            if (null == user.getLoginDate()) {
                user.setLoginDate(new Date());
            }
            user.setLastRequestDate(new Date());

            user.setIwSessionKey(user.getSessionKey());

            return inttraUserDao.createUser(user);
        } catch (PersistenceException pe) {
            log.error("Persistence Error", pe);
            throw new WebApplicationException(USER_CREATION_FAILED_ERROR_MESSAGE, pe, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private Set<String> getEntitlementModules(String inttraCompanyId) {
        List<Entitlement> entitlements = entitlementsService.getEntitlements(inttraCompanyId);
        if (entitlements != null && entitlements.size() > 0) {
            return entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet());
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    public Token generateToken(User user, String grantType) {
        String scope = getScope(user);
        return tokenService.generateToken(user, grantType, JsonHelper.toJson(user), scope);
    }

    public boolean isUserSuperAdmin(User user) {
        return user.getRoles() != null && user.getRoles().stream().anyMatch(role -> SUPER_ADMIN_ROLE.equalsIgnoreCase(role));
    }

    public List<User> searchUser(UserSearchRequest userSearchRequest) {
        List<User> userList = userDao.searchUsers(userSearchRequest);
        userList.forEach(user -> {
            user.setRoles(Optional.ofNullable(userDao.getUserRoles(user.getUserId())).stream().flatMap(List::stream).map(UserRole::getRole).collect(Collectors.toSet()));
            user.setLegacyRoles(Optional.ofNullable(ptuiUserService.getUserRoles(user.getLegacyUserId())).stream().flatMap(List::stream).map(UserRole::getRole).collect(Collectors.toSet()));
        });
        return userList;
    }

    public List<Integer> getChildrenInttraCompanyIds(Integer parentInttraCompanyId) {
        return userDao.getChildrenInttraCompanyIds(parentInttraCompanyId);
    }

    /**
     * Validation  on  LoggedIn User for UserManagement
     * 1. Allow for INTTRA  Admin
     * 2. Allow fo Company_Admin of same company
     * 3. Allow for Company Admin of Parent company
     * @param loggedInUser
     * @param userToManage
     */
    public void validateLoggedInUserForUserMgmt(@NotNull InttraPrincipal loggedInUser, User userToManage) {
        Map<String, String> rolesCompanyIds = null;
        if(loggedInUser.getCompanyId().equals(CommonConstants.INTTRA_COMPANY_ID_INTEGER)) {
            rolesCompanyIds = Map.of(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID.toString());
        }
        else {
            if (loggedInUser.getNetworkParticipantId().equals(userToManage.getNetworkParticipantId())) {
                rolesCompanyIds = Map.of(COMPANY_USER_ADMIN_ROLE, userToManage.getCompanyId().toString());
            }
            else {
                List<Integer> allChildrenInttraCompanyIds = getChildrenInttraCompanyIds(loggedInUser.getCompanyId());
                if(allChildrenInttraCompanyIds != null && !allChildrenInttraCompanyIds.isEmpty()) {
                    /**Child companies validation
                     * 1) User to be edited Company is in the list of child companies for the logged in user
                     * 2) Logged in User has COMPANY_USER_ADMIN role
                     * */
                    if(CollectionSupport.collectionHas(allChildrenInttraCompanyIds,userToManage.getCompanyId())){
                        rolesCompanyIds=Map.of(COMPANY_USER_ADMIN_ROLE, loggedInUser.getCompanyId().toString());
                    }
                }
            }
        }

        if(rolesCompanyIds != null && !rolesCompanyIds.isEmpty()) {
            AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIds);
        }
        else {
            throw new ForbiddenException("User is not authorized to perform this action");
        }
    }

    public List<Integer>  getChildrenInttraCompanyIds(int parentInttraCompanyId) {
        return userDao.getChildrenInttraCompanyIds(parentInttraCompanyId);
    }

    public List<UserRole> listUserRolesByCompany(InttraPrincipal inttraPrincipal,  Integer inttraCompanyId) {

        final List<String> modulesFromEntitlements = new ArrayList<>();
        modulesFromEntitlements.add(EntitlementsService.AUTH_ENTITLEMENT);// Default entitlement
        boolean displayOnlyRoles = !inttraPrincipal.getRoles().stream().anyMatch(role -> SUPER_ADMIN_ROLE.equalsIgnoreCase(role));

        modulesFromEntitlements.addAll(Optional.ofNullable(entitlementsService.getEntitlements(String.valueOf(inttraCompanyId))).orElse(Collections.emptyList())
                .stream().filter(Objects::nonNull)
                .map(Entitlement::getModule).filter(module -> !Strings.isNullOrEmpty(module))
                .collect(Collectors.toList()));

        List<UserRole> userRoles = userDao.getAllRoles(displayOnlyRoles).stream()
                .filter(userRole -> modulesFromEntitlements.contains(userRole.getModule()))
                .collect(Collectors.toList());

        if (INTTRA_COMPANY_ID.equals(inttraCompanyId)){
            userRoles = userRoles.stream().filter(userRole -> !(userRole.getRole().equals(COMPANY_USER_ADMIN))).collect(Collectors.toList());
        }

        if (!INTTRA_COMPANY_ID.equals(inttraCompanyId)) {
            userRoles = userRoles.stream().filter(userRole -> (!userRole.getCategory().equals(INTTRA_ROLES_CATEGORY))).collect(Collectors.toList());
        }

        final List<String> userCompanyFunctions = userDao.getUserCompanyFunctions(inttraCompanyId);

        if(!INTTRA_COMPANY_ID.equals(inttraPrincipal.getCompanyId())){
            if (userCompanyFunctions != null && userCompanyFunctions.stream()
                    .noneMatch(
                            userCompanyFunction -> Arrays.asList(COMPANY_CARRIER_FUNCTION).contains(userCompanyFunction))) {
                userRoles = userRoles.stream().filter(userRole -> (!userRole.getCategory().equals(CARRIER_ROLES_CATEGORY)))
                        .collect(Collectors.toList());
            }
        }

        if(!entitlementsService.isCompanyEBillOfLadingProvider(inttraCompanyId)) {
            // remove EBLProvider specific roles
            userRoles = userRoles.stream().filter(userRole -> !CollectionSupport.collectionHas(EBL_PROVIDER_ROLES, userRole.getRole())).collect(Collectors.toList());
        }

        userRoles.addAll(getPTUIRoles(inttraCompanyId, userCompanyFunctions,inttraPrincipal.getCompanyId()));
        return userRoles;
    }

    private List<UserRole> getPTUIRoles(Integer userCompanyId, List<String> userCompanyFunctions, Integer loggedInUserCompanyId) {
        List<UserRole> legacyRoles = ptuiUserService.getLegacyRoles();
        if (userCompanyId.equals(INTTRA_COMPANY_ID)) {
            legacyRoles = legacyRoles.stream().filter(userRole -> userRole.getCategory().equals(INTTRA_ROLES_CATEGORY)).collect(Collectors.toList());
        } else {
             legacyRoles = legacyRoles.stream().filter(userRole -> !userRole.getCategory().equals(INTTRA_ROLES_CATEGORY)).collect(Collectors.toList());

            if (!INTTRA_COMPANY_ID.equals(loggedInUserCompanyId)) {
                if (userCompanyFunctions != null && userCompanyFunctions.stream()
                        .anyMatch(userCompanyFunction -> Arrays.asList(COMPANY_CARRIER_FUNCTION)
                                .contains(userCompanyFunction))) {
                    legacyRoles = legacyRoles.stream()
                            .filter(userRole -> userRole.getCategory().equals(CARRIER_ROLES_CATEGORY))
                            .collect(Collectors.toList());
                } else {
                    legacyRoles = legacyRoles.stream()
                            .filter(userRole -> userRole.getCategory().equals(CUSTOMER_ROLES_CATEGORY))
                            .collect(Collectors.toList());
                }
            }else{
                //Logged in user is INTTRA user. Remove duplicate Legacy roles which may have different category.
                legacyRoles = legacyRoles.stream()
                        .sorted(Comparator.comparing(UserRole::getCategory))
                        .collect(Collectors.toMap(
                                UserRole::getRole,
                                userRole -> userRole,
                                (existing, duplicate) -> existing,
                                java.util.LinkedHashMap::new
                        ))
                        .values()
                        .stream()
                        .collect(Collectors.toList());
            }
        }

        return legacyRoles;
    }

    public boolean isLoggedInUserSameAsUserToManage(InttraPrincipal inttraPrincipal, @NotNull User userToManage) {
        if(inttraPrincipal instanceof User) {
            User loggedInUser = (User) inttraPrincipal;
            return loggedInUser.getNetworkParticipantId().equals(userToManage.getNetworkParticipantId())
                    && loggedInUser.getLoginName().equalsIgnoreCase(userToManage.getLoginName());
        }
        return false;

    }

    public void validateRolesBeforeAdding(User user) {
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
                if (!userDao.getAllLegacyRolesToCheck().contains(role) && !userDao.getAllLegacyRolesToCheck().isEmpty()) {
                    invalidRoles.add(role);
                }
            });
        }
        if(invalidRoles != null && !invalidRoles.isEmpty()){
            throw new ForbiddenException("Invalid roles found = "+ invalidRoles);
        }

    }

    public void updateAuditForSuspendOrUnsuspend(User targetUser, String id) {
        userDao.auditSuspendOrUnSuspendedUser(targetUser.getUserId(), id);
    }

    /**
     * Adds additional user attributes to the given User object.
     * <p>
     * This method can be used to append extra information (such as integration or SSO attributes)
     * to the user's attribute list, based on external data sources or business requirements.
     * If the user's attribute list is null, it initializes it to avoid NullPointerException.
     * <p>
     * Currently, this method adds the WT_ENTERPRISE_CODE attribute for SSO/SAML integration,
     * but can be extended to add other attributes as needed.
     *
     * @param user the User object to update
     */
    public void updatedUserWithAdditionalInfo(User user) {
        // Retrieve the WT Enterprise Code for the user's network participant
        String wt_enterprise_code = userDao.getNetworkParticipantIdentifier(
                user.getNetworkParticipantId(), Constants.WT_ENTERPRISE_CODE_KEY);

        boolean hasContainerEventEntitlement = Optional.ofNullable(user.getEntitlements())
                .orElse(Collections.emptySet())
                .stream()
                .filter(Objects::nonNull)
                .anyMatch(entitlement -> Constants.CONTAINER_EVENT_MODULE.equalsIgnoreCase(entitlement));

        String ssoRoles = "";
        if (hasContainerEventEntitlement) {
            ssoRoles = Optional.ofNullable(userDao.getSubmodulesForNetworkParticipant(
                            user.getNetworkParticipantId(),
                            Constants.CONTAINER_EVENT_MODULE))
                    .orElse(Collections.emptyList())
                    .stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .map(submodule -> {
                        if (Constants.BLUME_VISIBILITY_DASHBOARD_SUBMODULE.equalsIgnoreCase(submodule)) {
                            return Constants.BLUME_VISIBILITY_DASHBOARD_SUBMODULE;
                        }
                        if (Constants.BLUME_DND_SUBMODULE.equalsIgnoreCase(submodule)) {
                            return Constants.BLUME_DND_SUBMODULE;
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.joining(","));
        }

        Integer globalParentInttraCompanyId = userDao.getGlobalParentInttraCompanyId(user.getNetworkParticipantId());

        // Ensure the user attribute list is initialized
        if (user.getUserAttributes() == null) {
            user.setUserAttributes(new ArrayList<>());
        }

        // Replace transient attributes so repeated calls do not append duplicates.
        user.getUserAttributes().removeIf(attribute -> attribute != null
            && (Constants.WT_ENTERPRISE_CODE_KEY.equalsIgnoreCase(attribute.getAttributeTypeCode())
            || Constants.SSO_ROLES_KEY.equalsIgnoreCase(attribute.getAttributeTypeCode())
            || Constants.GLOBAL_PARENT_COMPANY_ID_KEY.equalsIgnoreCase(attribute.getAttributeTypeCode())));

        // Add the WT_ENTERPRISE_CODE attribute (used for SAML assertions)
        user.getUserAttributes().add(UserAttribute.builder()
                .attributeTypeCode(Constants.WT_ENTERPRISE_CODE_KEY)
                .value(wt_enterprise_code)
                .build());

        if (!Strings.isNullOrEmpty(ssoRoles)) {
            user.getUserAttributes().add(UserAttribute.builder()
                    .attributeTypeCode(Constants.SSO_ROLES_KEY)
                    .value(ssoRoles)
                    .build());
        }

        user.getUserAttributes().add(UserAttribute.builder()
            .attributeTypeCode(Constants.GLOBAL_PARENT_COMPANY_ID_KEY)
            .value(globalParentInttraCompanyId == null ? null : String.valueOf(globalParentInttraCompanyId))
            .build());
    }
}
