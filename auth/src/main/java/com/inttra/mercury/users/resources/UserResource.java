package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.utils.email.EmailSender;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.*;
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

    private final UserDao persistenceLayer;
    private final OktaUserService oktaUserService;
    private final UserService userService;
    private final EntitlementsService entitlementsService;
    private final TokenService tokenService;
    private final EmailSender emailSender;
    private final String resetPasswordLink;
    private final String resetPasswordLinkExpiryDays;
    private final String userMgmtCommEmailAddress;
    private final int resetTokenTTLSeconds;
    private final PTUIUserService ptuiUserService;
    private final String cfastLandingPage;

    @Inject
    public UserResource(ApplicationConfiguration applicationConfiguration,
                        UserDao persistenceLayer, OktaUserService oktaUserService,
                        UserService userService, EntitlementsService entitlementsService, TokenService tokenService, EmailSender emailSender,
                        PTUIUserService ptuiUserService) {
        this.persistenceLayer = persistenceLayer;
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
        this.ptuiUserService = ptuiUserService;
    }

    @GET
    @Timed
    @Path("/{login}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public User getUser(@PathParam("login") String loginName) {
        User user = userService.getUserByLogin(loginName);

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
    public User addUser(@Context SecurityContext securityContext, User user) {
        User loggedInUser = (User) securityContext.getUserPrincipal();

        userService.validateUserBeforeAdd(user);
        if (userService.checkLoginExists(user.getLoginName())) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
        }

        User newUser = null;
        try {
            newUser = userService.createInttraUser(user);
            oktaUserService.createUser(newUser);
            tokenService.invalidateActiveOTTForUser(newUser.getUserId());

            if (userService.isOFACHit(newUser.getFirstName(), newUser.getMiddleName(), newUser.getSurName(), newUser.getUserId())) {
                persistenceLayer.addUserOfacStatus(UserOfacStatus.builder().firstName(newUser.getFirstName())
                        .middleName(newUser.getMiddleName()).surName(newUser.getSurName())
                        .lastModifiedBy(String.valueOf(loggedInUser.getUserId())).build());
                throw new WebApplicationException("User Created - OFAC Check Failed", Response.Status.PRECONDITION_FAILED);
            } else {
                sendActivationEmail(newUser);
            }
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
    public User updateUser(@Context SecurityContext securityContext, User user, @PathParam("userId") int userId) {
        User loggedInUser = (User) securityContext.getUserPrincipal();
        if (userId == user.getUserId()) {
            User updatedUser = persistenceLayer.updateUser(userId, user);
            if (userService.isOFACHit(updatedUser.getFirstName(), updatedUser.getMiddleName(), updatedUser.getSurName(), updatedUser.getUserId())) {
                suspendUser(updatedUser);
                persistenceLayer.addUserOfacStatus(UserOfacStatus.builder().firstName(updatedUser.getFirstName())
                        .middleName(updatedUser.getMiddleName()).surName(updatedUser.getSurName())
                        .lastModifiedBy(String.valueOf(loggedInUser.getUserId())).build());
                throw new WebApplicationException("User Created - OFAC Check Failed", Response.Status.PRECONDITION_FAILED);
            } else {
                return updatedUser;
            }
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @POST
    @Timed
    @Path("/activate")
    public void activateUser(ChangePasswordRequest changePasswordRequest){
        if (Strings.isNullOrEmpty(changePasswordRequest.getNewPassword()) ||
                !(userService.validatePassword(changePasswordRequest.getNewPassword())) ||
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
    @Path("/unlock")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void unlockUser(User user){
        User targetUser = userService.getUserByLogin(user.getLoginName());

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
        User targetUser = userService.getUserByLogin(user.getLoginName());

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
        User targetUser = userService.getUserByLogin(user.getLoginName());

        if (targetUser.isLegacyUser()) {
            ptuiUserService.unsuspend(user.getLoginName());
        } else {
            oktaUserService.unsuspendUser(user.getLoginName());
        }
    }

    @GET
    @Timed
    @Path("/{userId}/companies")
    public List<UserCompany> getUserCompanies(@PathParam("userId") int userId) {
        return persistenceLayer.getUserCompanies(userId);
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


    private void sendActivationEmail(User newUser) {
        Token token = tokenService.generateOneTimeToken(newUser, resetTokenTTLSeconds);
        String activationLink = resetPasswordLink + "?token=" + token.getAccessToken()
                + "&activate=true" + "&redirect_url=" + Base64.encodeBase64URLSafeString(cfastLandingPage.getBytes());
        emailSender.sendUserActivationEmail(newUser.getFirstName(), newUser.getSurName(), newUser.getLoginName(),
                newUser.getEmailAddress(), activationLink, resetPasswordLinkExpiryDays + " days",
                userMgmtCommEmailAddress);
    }
}
