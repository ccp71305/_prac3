package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserLegalAgreement;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * Resource for User Management
 */
@Singleton
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserResource {
    public static final String ONE_TIME_USE = "OneTimeUse";
    public static final String USER_ALREADY_EXISTS_ERROR_MESSAGE = "User Already Exists";
    public static final String MISSING_COMPANY_ID_ERROR_MESSAGE = "Missing Company Id";
    public static final String LOGIN_SHOULD_BE_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Login Should be valid Email Address";
    public static final String EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Email Address should be valid";
    public static final String SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Secondary Email should be valid";
    public static final String MISSING_USER_NAME = "Missing User's First or Sur Name";

    private final UserDao persistenceLayer;
    private final EmailValidator emailValidator;
    private final OktaUserService oktaUserService;
    private final UserService userService;
    private final EntitlementsService entitlementsService;
    private final TokenService tokenService;
    private final EmailSender emailSender;
    private final String resetPasswordLink;
    private final String resetPasswordLinkExpiryDays;
    private final String userMgmtCommEmailAddress;
    private final int resetTokenTTLSeconds;
    private final LegalAgreementDao legalAgreementDao;
    private final PTUIUserService ptuiUserService;
    private final PasswordValidationService passwordValidator;
    private final String cfastLandingPage;

    @Inject
    public UserResource(ApplicationConfiguration applicationConfiguration,
                        UserDao persistenceLayer, EmailValidator emailValidator, OktaUserService oktaUserService,
                        UserService userService, EntitlementsService entitlementsService, TokenService tokenService, EmailSender emailSender,
                        LegalAgreementDao legalAgreementDao, PTUIUserService ptuiUserService, PasswordValidationService passwordValidator) {
        this.persistenceLayer = persistenceLayer;
        this.emailValidator = emailValidator;
        this.oktaUserService = oktaUserService;
        this.userService = userService;
        this.entitlementsService = entitlementsService;
        this.tokenService = tokenService;
        this.emailSender = emailSender;
        this.resetPasswordLink = applicationConfiguration.getSecurityResources().getResetPasswordUri();
        this.resetPasswordLinkExpiryDays = applicationConfiguration.getSecurityResources().getResetPasswordLinkExpiryDays();
        this.userMgmtCommEmailAddress = applicationConfiguration.getSecurityResources().getUserMgmtCommEmailAddress();
        this.cfastLandingPage = applicationConfiguration.getSecurityResources().getCfastLandingPage();
        this.resetTokenTTLSeconds = Integer.parseInt(resetPasswordLinkExpiryDays) * 24 * 60 * 60;
        this.legalAgreementDao = legalAgreementDao;
        this.ptuiUserService = ptuiUserService;
        this.passwordValidator = passwordValidator;
    }

    @GET
    @Timed
    @Path("/{login}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public User getUser(@PathParam("login") String loginName) {
        User user = getUserByLogin(loginName);

        if (!user.isLegacyUser()) {
            List<Entitlement> entitlements = entitlementsService.getEntitlements(user.getNetworkParticipantId());
            if (entitlements != null) {
                user.setEntitlements(entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
            }

            List<UserRole> userRoles = persistenceLayer.getUserRoles(user.getUserId(), user.getCompanyId());
            if (userRoles != null) {
                user.setRoles(userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet()));
            }
        }

        return user;
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public User addUser(User user) {
        validateUserBeforeAdd(user);
        User newUser = null;
        try {
            newUser = userService.createInttraUser(user);
            oktaUserService.createUser(newUser);
            tokenService.invalidateActiveOTTForUser(newUser.getUserId());
            Token token = tokenService.generateOneTimeToken(newUser, resetTokenTTLSeconds);

            String activationLink = resetPasswordLink + "?token=" + token.getAccessToken()
                    + "&activate=true" + "&redirect_url=" + Base64.encodeBase64URLSafeString(cfastLandingPage.getBytes());
            emailSender.sendUserActivationEmail(user.getFirstName(), user.getSurName(), user.getLoginName(),
                    user.getEmailAddress(), activationLink, resetPasswordLinkExpiryDays + " days",
                    userMgmtCommEmailAddress);
        } catch (WebApplicationException wae) {
            //TODO: delete user or not - depending on decision to share same identity across environments
            if (newUser != null) {
                persistenceLayer.deleteUser(newUser.getUserId());
            }
            throw wae;
        }

        log.info("User Created : " + newUser);

        return newUser;
    }

    @PUT
    @Timed
    @Path("/{userId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public User updateUser(User user, @PathParam("userId") int userId) {
        //ToDo: need to encrypt Client Secret
        if (userId == user.getUserId()) {
            return persistenceLayer.updateUser(userId, user);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @POST
    @Timed
    @Path("/activate")
    public void activateUser(ChangePasswordRequest changePasswordRequest){
        if (Strings.isNullOrEmpty(changePasswordRequest.getNewPassword()) ||
                !(validatePassword(changePasswordRequest.getNewPassword())) ||
                Strings.isNullOrEmpty(changePasswordRequest.getToken())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        Token tokenObj = tokenService.validateToken(changePasswordRequest.getToken());
        User user = persistenceLayer.getUserById(tokenObj.getUserId());

        if (tokenObj.getTokenExpiryType().equals(ONE_TIME_USE)) {
            oktaUserService.activateUser(user.getLoginName(), changePasswordRequest.getNewPassword());
            tokenService.invalidateToken(changePasswordRequest.getToken());
            emailSender.sendChangePwdConfirmationEmail(user.getFirstName(), user.getSurName(), user.getLoginName(), user.getEmailAddress(), userMgmtCommEmailAddress);
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    @POST
    @Timed
    @Path("/{userId}/legalagreement")
    public void addUserLegalAgreement(@PathParam("userId") int userId, UserLegalAgreement userLegalAgreement) {
        User user = persistenceLayer.getUserById(userId);

        if (user == null) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);
            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            } else {
                ptuiUserService.updateUserLegalAgreement(PTUIUserDetails.builder().userId(userId).lastLegalAgreementId(userLegalAgreement.getLastLegalAgreementId()).build());
            }
        } else {
            persistenceLayer.updateUserLegalAgreement(User.builder().userId(userId).lastLegalAgreementId(userLegalAgreement.getLastLegalAgreementId()).build());
        }
    }

    @GET
    @Timed
    @Path("/{userId}/legalagreement")
    public UserLegalAgreement getUserLegalAgreement(@PathParam("userId") int userId) {
        User user = persistenceLayer.getUserById(userId);

        if (user == null) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);
            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            } else {
                if (ptuiUserDetails.getLastLegalAgreementId() == 0) {
                    throw new WebApplicationException(Response.Status.NOT_FOUND);
                }
                return UserLegalAgreement.builder()
                        .lastLegalAgreementId(ptuiUserDetails.getLastLegalAgreementId())
                        .lastLegalAgreementDate(ptuiUserDetails.getLastLegalAgreementDate())
                        .build();
            }
        } else {
            if (user.getLastLegalAgreementId() == 0) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            return UserLegalAgreement.builder()
                    .lastLegalAgreementId(user.getLastLegalAgreementId())
                    .lastLegalAgreementDate(user.getLastLegalAgreementDate())
                    .build();
        }
    }

    @GET
    @Timed
    @Path("/{userId}/legalagreement/checkLatest")
    public UserLegalAgreement validateLatestUserLegalAgreement(@PathParam("userId") int userId) {
        LegalAgreement latestLegalAgreement = legalAgreementDao.getLatestLegalAgreement();

        User user = persistenceLayer.getUserById(userId);
        if (user == null) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);
            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            } else {
                if (ptuiUserDetails.getLastLegalAgreementId() == 0 || !(ptuiUserDetails.getLastLegalAgreementId() == latestLegalAgreement.getId())) {
                    throw new WebApplicationException(Response.Status.NOT_FOUND);
                }
                return UserLegalAgreement.builder().lastLegalAgreementId(ptuiUserDetails.getLastLegalAgreementId()).build();
            }
        } else {
            if (user.getLastLegalAgreementId() == 0 || !(user.getLastLegalAgreementId() == latestLegalAgreement.getId())) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            return UserLegalAgreement.builder().lastLegalAgreementId(user.getLastLegalAgreementId()).build();
        }
    }

    @POST
    @Timed
    @Path("/unlock")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void unlockUser(User user){
        User targetUser = getUserByLogin(user.getLoginName());

        if (targetUser.isLegacyUser()) {
            ptuiUserService.unlockUser(user.getLoginName());
        } else {
            oktaUserService.unlockUser(user.getLoginName());
        }
    }

    @POST
    @Timed
    @Path("/suspend")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void suspendUser(User user){
        User targetUser = getUserByLogin(user.getLoginName());

        if (targetUser.isLegacyUser()) {
            ptuiUserService.suspendUser(user.getLoginName());
        } else {
            oktaUserService.suspendUser(user.getLoginName());
        }
    }

    @POST
    @Timed
    @Path("/unsuspend")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void unsuspendUser(User user){
        User targetUser = getUserByLogin(user.getLoginName());

        if (targetUser.isLegacyUser()) {
            ptuiUserService.unsuspend(user.getLoginName());
        } else {
            oktaUserService.unsuspendUser(user.getLoginName());
        }
    }

    @POST
    @Timed
    @Path("/password/reset")
    public void resetPassword(User user){
        String loginName = user.getLoginName();

        if (Strings.isNullOrEmpty(loginName) || (!(emailValidator.validate(user.getLoginName())))) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        try {
            User oktaUser = oktaUserService.getUser(loginName);
            User inttraUser = getUser(loginName);

            tokenService.invalidateActiveOTTForUser(inttraUser.getUserId());
            Token token = tokenService.generateOneTimeToken(inttraUser, resetTokenTTLSeconds);

            String resetPwdLink = resetPasswordLink + "?token=" + token.getAccessToken() + "&redirect_url=" + Base64.encodeBase64URLSafeString(cfastLandingPage.getBytes());
            emailSender.sendResetPwdEmail(oktaUser.getFirstName(), oktaUser.getSurName(), oktaUser.getLoginName(),
                    oktaUser.getEmailAddress(), resetPwdLink, resetPasswordLinkExpiryDays + " days",
                    userMgmtCommEmailAddress);
        } catch (Exception e) {
            log.error("Reset Password Failure for user: " + user.getLoginName(), e);
        }
    }

    @POST
    @Timed
    @Path("/password/change")
    public void changePassword(ChangePasswordRequest changePasswordRequest){
        User user = null;

        if (Strings.isNullOrEmpty(changePasswordRequest.getNewPassword()) ||
                !(validatePassword(changePasswordRequest.getNewPassword()))) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (Strings.isNullOrEmpty(changePasswordRequest.getOldPassword())) {
            if (Strings.isNullOrEmpty(changePasswordRequest.getToken())) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            } else {
                Token tokenObj = tokenService.validateToken(changePasswordRequest.getToken());
                user = persistenceLayer.getUserById(tokenObj.getUserId());

                if (tokenObj.getTokenExpiryType().equals(ONE_TIME_USE)) {
                    oktaUserService.changePassword(user.getLoginName(), changePasswordRequest.getNewPassword());
                    tokenService.invalidateToken(changePasswordRequest.getToken());
                } else {
                    throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                }
            }
        } else {
            if (Strings.isNullOrEmpty(changePasswordRequest.getLoginName())
                    || (!(emailValidator.validate(changePasswordRequest.getLoginName())))) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            user = oktaUserService.getUser(changePasswordRequest.getLoginName());
            oktaUserService.changePassword(changePasswordRequest.getLoginName(), changePasswordRequest.getOldPassword(), changePasswordRequest.getNewPassword());
        }
        emailSender.sendChangePwdConfirmationEmail(user.getFirstName(), user.getSurName(), user.getLoginName(), user.getEmailAddress(), userMgmtCommEmailAddress);
    }

    @POST
    @Timed
    @Path("/password/set")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void setPassword(ChangePasswordRequest changePasswordRequest){

        if (Strings.isNullOrEmpty(changePasswordRequest.getLoginName()) ||
                Strings.isNullOrEmpty(changePasswordRequest.getNewPassword()) ||
                !(validatePassword(changePasswordRequest.getNewPassword()))) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        User user = getUserByLogin(changePasswordRequest.getLoginName());

        if (user.isLegacyUser()) {
            ptuiUserService.setPassword(changePasswordRequest);
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

    }

    @GET
    @Timed
    @Path("/{userId}/roles")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<UserRole> getUserRoles(@PathParam("userId") int userId, @QueryParam("inttraCompanyId") Integer inttraCompanyId) {
        if (inttraCompanyId == null || inttraCompanyId == 0) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        return persistenceLayer.getUserRoles(userId, inttraCompanyId);
    }

    @POST
    @Timed
    @Path("/{userId}/roles")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void addUserRole(@PathParam("userId") int userId, List<UserRole> userRoles) {
        for (UserRole userRole : userRoles) {
            if (!(userRole.getUserId() == userId) && userRole.getInttraCompanyId().equals(0)) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }

        for (UserRole userRole : userRoles) {
            persistenceLayer.addUserRole(userRole);
        }
    }

    @DELETE
    @Timed
    @Path("/{userId}/roles")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void deleteUserRoles(@PathParam("userId") int userId) {
        persistenceLayer.deleteRoles(userId);
    }

    @GET
    @Timed
    @Path("/{userId}/companies")
    public List<UserCompany> getUserCompanies(@PathParam("userId") int userId) {
        return persistenceLayer.getUserCompanies(userId);
    }

    @POST
    @Timed
    @Path("/password/validate")
    public List<PasswordValidation> validatePassword(AuthRequest authRequest) {
        if (authRequest == null) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        return passwordValidator.validatePassword(authRequest.getPassword());
    }

    @GET
    @Timed
    @Path("/list")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<User> listUsersForACompany(@QueryParam("inttraCompanyId") String inttraCompanyId) {
        if (Strings.isNullOrEmpty(inttraCompanyId)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        //TODO: Need to get requirements for Legacy Users & Mashup of User profile from IAM

        List<Integer> users = persistenceLayer.getUsersOfCompany(inttraCompanyId);
        List<Integer> legacyUsers = ptuiUserService.listUsersOfCompany(inttraCompanyId);

        if (users == null || users.size() == 0) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        List<User> userList = users.stream().map(persistenceLayer::getUserById).collect(Collectors.toList());
        for (User user : userList) {
            User oktaUser = oktaUserService.getUser(user.getLoginName());
            user.setLastLogin(oktaUser.getLastLogin());
            user.setUserStatus(oktaUser.getUserStatus());
        }

        List<PTUIUserDetails> legacyUserList = legacyUsers.stream().map(ptuiUserService::getUserDetailsByUserId).collect(Collectors.toList());
        for (PTUIUserDetails ptuiUserDetails : legacyUserList) {
            userList.add(ptuiUserService.buildUserFromLegacyUser(ptuiUserDetails));
        }

        return userList;
    }

    private void validateUserBeforeAdd(User user) {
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

        if (persistenceLayer.getUserbyLogin(user.getLoginName()) != null) {
            throwUserCreationError(user, USER_ALREADY_EXISTS_ERROR_MESSAGE);
        }
    }

    private void throwUserCreationError(User user, String errorMessage) {
        WebApplicationException wae = new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        log.error("User Creation Failed : " + user, wae);
        throw wae;
    }

    private boolean validatePassword(String password) {
        List<PasswordValidation> passwordValidations = passwordValidator.validatePassword(password);

        AtomicBoolean validationSuccess = new AtomicBoolean(true);
        passwordValidations.forEach(passwordValidation -> {
            if (!passwordValidation.isValidationStatus()) {
                validationSuccess.set(false);
            }
        });

        return validationSuccess.get();
    }

    private User getUserByLogin(String loginName) {
        if (Strings.isNullOrEmpty(loginName)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        User user = persistenceLayer.getUserbyLogin(loginName);

        if (user == null) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByLogin(loginName);

            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }

            user = ptuiUserService.buildUserFromLegacyUser(ptuiUserDetails);
        }

        return user;
    }
}
