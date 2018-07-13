package com.inttra.mercury.users.providers.inttra;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.ibatis.exceptions.PersistenceException;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Slf4j
public class UserService {

    public static final String CFAST_ENTITLEMENT = "ContainerAllocationManagement";

    public static final String USER_CREATION_FAILED_ERROR_MESSAGE = "User Creation Failed";
    public static final String ROLE_CREATION_FAILED_ERROR_MESSAGE = "Role Creation Failed";
    public static final String MISSING_COMPANY_ID_ERROR_MESSAGE = "Missing Company Id";
    public static final String LOGIN_SHOULD_BE_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Login Should be valid Email Address";
    public static final String EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Email Address should be valid";
    public static final String SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Secondary Email should be valid";
    public static final String MISSING_USER_NAME = "Missing User's First or Sur Name";

    public static final String WEB_CHANNEL = "WEB";
    public static final String USER_PRINCIPAL_TYPE = "User";

    private final UserDao userDao;
    private final EntitlementsService entitlementsService;
    private final OktaUserService oktaUserService;
    private final AccuityValidationService accuityValidationService;
    private final EmailValidator emailValidator;
    private final PTUIUserService ptuiUserService;
    private final PTUIUserMgmtService ptuiUserMgmtService;
    private final TokenService tokenService;
    private final PasswordValidationService passwordValidator;
    private final EmailSender emailSender;

    private final String resetPasswordLink;
    private final String resetPasswordLinkExpiryDays;
    private final String userMgmtCommEmailAddress;
    private final int resetTokenTTLSeconds;
    private final String cfastLandingPage;
    private final String shipLandingPage;

    @Inject
    public UserService(ApplicationConfiguration applicationConfiguration,
                       UserDao userDao, EntitlementsService entitlementsService, OktaUserService oktaUserService,
                       PTUIUserService ptuiUserService, PTUIUserMgmtService ptuiUserMgmtService, TokenService tokenService,
                       AccuityValidationService accuityValidationService, EmailSender emailSender,
                       EmailValidator emailValidator, PasswordValidationService passwordValidationService) {
        this.userDao = userDao;
        this.entitlementsService = entitlementsService;
        this.oktaUserService = oktaUserService;
        this.accuityValidationService = accuityValidationService;
        this.emailValidator = emailValidator;
        this.emailSender = emailSender;
        this.ptuiUserService = ptuiUserService;
        this.ptuiUserMgmtService = ptuiUserMgmtService;
        this.tokenService = tokenService;
        this.passwordValidator = passwordValidationService;
        this.resetPasswordLink = applicationConfiguration.getSecurityResources().getResetPasswordUri();
        this.resetPasswordLinkExpiryDays = applicationConfiguration.getSecurityResources().getResetPasswordLinkExpiryDays();
        this.userMgmtCommEmailAddress = applicationConfiguration.getSecurityResources().getUserMgmtCommEmailAddress();
        this.cfastLandingPage = applicationConfiguration.getSecurityResources().getCfastLandingPage();
        this.shipLandingPage = applicationConfiguration.getSecurityResources().getShipLandingPage();
        this.resetTokenTTLSeconds = Integer.parseInt(resetPasswordLinkExpiryDays) * 24 * 60 * 60;

    }

    public User getUserByLogin(String loginName) throws WebApplicationException {
        if (Strings.isNullOrEmpty(loginName)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        User user = userDao.getUserbyLogin(loginName);

        if (user == null) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByLogin(loginName);

            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }

            user = ptuiUserService.buildUserFromLegacyUser(ptuiUserDetails);
        }

        if (!(user.isLegacyUser())) {
            prepareUser(loginName, user);
        }

        return user;
    }

    public User getUserById(int userId) throws WebApplicationException {
        User user = userDao.getUserById(userId);

        if (user == null) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);

            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }

            user = ptuiUserService.buildUserFromLegacyUser(ptuiUserDetails);
        }

        if (!(user.isLegacyUser())) {
            prepareUser(user.getLoginName(), user);
        }

        return user;
    }

    private void prepareUser(String loginName, User user) {
        User oktaUser = oktaUserService.getUser(loginName);
        setPreferredCompany(user);

        if (oktaUser == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        setPreferredCompany(user);
        setUserEntitlementsAndRoles(user);

        user.setLastLogin(oktaUser.getLastLogin());
        user.setId(user.getUserId().toString());
        user.setChannel(WEB_CHANNEL);
        user.setPrincipalType(USER_PRINCIPAL_TYPE);
    }

    private void setPreferredCompany(User user) {
        List<UserCompany> userCompanies = userDao.getUserCompanies(user.getUserId());
        UserCompany preferredCompany = userCompanies.stream().filter((userCompany -> userCompany.getPreferred().equals(true))).findAny().get();

        user.setCompanyId(preferredCompany.getInttraCompanyId());
        user.setNetworkParticipantId(preferredCompany.getNetworkParticipantId());

        user.setLegacyUserId(ptuiUserService.getLegacyUserId(user.getUserId(), user.getCompanyId()));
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

        return user;
    }

    public boolean isOFACHit(String firstName, String middleName, String surName, Integer userId) {
        return accuityValidationService.checkOFAC(firstName, middleName, surName, userId);
    }

    public boolean validateCompanyForUser(Integer userId, Integer switchCompanyId) {
        List<UserCompany> userCompanies = userDao.getUserCompanies(userId);
        return userCompanies.stream().filter((userCompany -> userCompany.getInttraCompanyId().equals(switchCompanyId))).findAny().isPresent();
    }

    public User createInttraUser(User user) {
        try {
            User newUser = userDao.addUser(user);
            Set<String> roles = user.getRoles();

            try {
                if (roles != null && roles.size() > 0) {
                    newUser.setRoles(new HashSet<>());
                    roles.forEach(role -> {
                        UserRole userRole = UserRole.builder().userId(newUser.getUserId()).inttraCompanyId(user.getCompanyId()).role(role).effectiveStartDateUtc(new Date()).lastModifiedDateUtc(new Date()).build();
                        userDao.addUserRole(userRole);
                        newUser.getRoles().add(role);
                    });
                }

                newUser.setEntitlements(entitlementsService.getEntitlementModules(String.valueOf(newUser.getCompanyId())));
            } catch (PersistenceException pe) {
                log.error("Persistence Error in Role Creation", pe);
                throw new WebApplicationException(ROLE_CREATION_FAILED_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
            }
            return newUser;
        } catch (PersistenceException pe) {
            log.error("Persistence Error", pe);
            throw new WebApplicationException(USER_CREATION_FAILED_ERROR_MESSAGE, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    public List<String> getMigratedModulesForCompany(Integer inttraCompanyId) {
        return userDao.getMigratedModulesForCompany(inttraCompanyId);
    }

    public void validateUserBeforeAdd(User user) {
        if (Strings.isNullOrEmpty(user.getLoginName())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (Strings.isNullOrEmpty(user.getFirstName()) || Strings.isNullOrEmpty(user.getSurName())) {
            throwUserCreationError(user, MISSING_USER_NAME);
        }

        if (user.getCompanyId() == null || user.getCompanyId() == 0) {
            throwUserCreationError(user, MISSING_COMPANY_ID_ERROR_MESSAGE);
        }

        if (!(emailValidator.validate(user.getLoginName()))) {
            throwUserCreationError(user, LOGIN_SHOULD_BE_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
        }

        if (Strings.isNullOrEmpty(user.getEmailAddress()) || (!emailValidator.validate(user.getEmailAddress()))) {
            throwUserCreationError(user, EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
        }

        if (!(Strings.isNullOrEmpty(user.getSecondaryEmailAddress()))) {
            if (!(emailValidator.validate(user.getSecondaryEmailAddress()))) {
                throwUserCreationError(user, SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
            }
        }

    }

    private void throwUserCreationError(User user, String errorMessage) {
        WebApplicationException wae = new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        log.error("User Creation Failed : " + user, wae);
        throw wae;
    }

    public boolean checkLoginExists(String loginName) {
        if (Strings.isNullOrEmpty(loginName)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (userDao.getUserbyLogin(loginName) != null || oktaUserService.checkUserExists(loginName)) {
            return true;
        } else {
            return false;
        }
    }

    public boolean validatePassword(String password) {
        List<PasswordValidation> passwordValidations = passwordValidator.validatePassword(password);

        AtomicBoolean validationSuccess = new AtomicBoolean(true);
        passwordValidations.forEach(passwordValidation -> {
            if (!passwordValidation.isValidationStatus()) {
                validationSuccess.set(false);
            }
        });

        return validationSuccess.get();
    }

    public void sendActivationEmail(User newUser) {
        Token token = tokenService.generateOneTimeToken(newUser, resetTokenTTLSeconds);

        String landingPage = shipLandingPage;
        if (newUser.getEntitlements().contains(CFAST_ENTITLEMENT)) {
            landingPage = cfastLandingPage;
        }

        String activationLink = resetPasswordLink + "?token=" + token.getAccessToken()
                + "&activate=true" + "&redirect_url=" + Base64.encodeBase64URLSafeString(landingPage.getBytes());

        emailSender.sendUserActivationEmail(newUser.getFirstName(), newUser.getSurName(), newUser.getLoginName(),
                newUser.getEmailAddress(), activationLink, resetPasswordLinkExpiryDays + " days",
                userMgmtCommEmailAddress);
    }

    public void sendChangePwdConfEmail(User user) {
        emailSender.sendChangePwdConfirmationEmail(user.getFirstName(), user.getSurName(), user.getLoginName(), user.getEmailAddress(), userMgmtCommEmailAddress);
    }

    public List<UserRole> getConsolidatedRoleObjects(User user) {
        List<UserRole> userRoles = userDao.getUserRoles(user.getUserId());
        if (user.getLegacyUserId() != null && (!user.getLegacyUserId().equals(0))) {
            List<UserRole> legacyRoles = ptuiUserMgmtService.getUserRoles(user.getLegacyUserId());
            userRoles.addAll(legacyRoles);
        }
        return userRoles;
    }

    public Set<String> getConsolidatedRoles(User user) {
        return getConsolidatedRoleObjects(user).stream().map(UserRole::getRole).collect(Collectors.toSet());
    }

    public List<String> getUserCompanyFunctions(Integer inttraCompanyId){
        return userDao.getUserCompanyFunctions(inttraCompanyId);
    }

}
