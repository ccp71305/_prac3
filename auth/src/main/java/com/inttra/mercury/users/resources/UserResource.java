package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.users.model.*;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import lombok.extern.slf4j.Slf4j;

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
    public static final String CARRIER_ROLES_CATEGORY = "CARRIER";
    private static final int DAY_IN_MS = 1000 * 60 * 60 * 24;
    public static final int INTTRA_COMPANY_ID = 1000;
    public static final String INTTRA_ROLES_CATEGORY = "INTTRA";
    public static final String COMPANY_CARRIER_FUNCTION = "Carrier_VO";
    public static final String CUSTOMER_ROLES_CATEGORY = "CUSTOMER";
    public static final String OTHER_ROLES_CATEGORY = "OTHER";
    public static final String USER_STAGED_STATUS = "STAGED";

    private final UserDao persistenceLayer;
    private final OktaUserService oktaUserService;
    private final UserService userService;
    private final EntitlementsService entitlementsService;
    private final TokenService tokenService;
    private final PTUIUserService ptuiUserService;

    @Inject
    public UserResource(UserDao persistenceLayer, OktaUserService oktaUserService,
                        UserService userService, EntitlementsService entitlementsService,
                        TokenService tokenService, PTUIUserService ptuiUserService) {
        this.persistenceLayer = persistenceLayer;
        this.oktaUserService = oktaUserService;
        this.userService = userService;
        this.entitlementsService = entitlementsService;
        this.tokenService = tokenService;
        this.ptuiUserService = ptuiUserService;
    }

    @GET
    @Timed
    @Path("/{userId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public User getUser(@PathParam("userId") Integer userId) {
        return userService.getUserById(userId);
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public User addUser(@Context SecurityContext securityContext, User user) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();

        userService.validateUserBeforeAdd(user);
        if (userService.checkLoginExists(user.getLoginName())) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
        }

        User newUser = userService.createUser(user);

        userService.checkOFACHit(newUser, loggedInUser.getId());
        userService.sendActivationEmail(newUser);
        log.info("User Created : " + newUser);

        if (user.getLinkedCompanies() != null && user.getLinkedCompanies().size() > 0) {
            newUser.setLinkedCompanies(user.getLinkedCompanies());
            userService.linkCompanies(newUser, user.getLegacyRoles(), loggedInUser.getId());
        }

        return newUser;
    }

    @PUT
    @Timed
    @Path("/{userId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public User updateUser(@Context SecurityContext securityContext, User user, @PathParam("userId") int userId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        user.setLastModifiedBy(loggedInUser.getId());
        User updatedUser = userService.updateUser(userId, user);

        try {
            userService.checkOFACHit(updatedUser, loggedInUser.getId());
        } catch (WebApplicationException wae) {
            if (wae.getResponse().getStatus() == Response.Status.PRECONDITION_FAILED.getStatusCode()) {
                suspendUser(updatedUser);
            } else {
                throw wae;
            }
        }

        return userService.getUserById(userId);
    }

    @POST
    @Timed
    @Path("/migrate")
    public void migrateUser(@Context SecurityContext securityContext, MigrateUserRequest migrateUserRequest){
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();

        if (migrateUserRequest == null
                || Strings.isNullOrEmpty(migrateUserRequest.getLoginName())
                || Strings.isNullOrEmpty(migrateUserRequest.getNewLoginName())
                || (!userService.validateEmailAddress(migrateUserRequest.getNewLoginName()))
                || Strings.isNullOrEmpty(migrateUserRequest.getNewPassword())
                || (!userService.validatePassword(migrateUserRequest.getNewPassword()))) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        User userToMigrate = userService.getUserByLogin(migrateUserRequest.getLoginName());
        Integer legacyUserIdToMigrate = userToMigrate.getUserId();

        if(!userToMigrate.isLegacyUser() || userToMigrate.getMigrated()) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (userService.checkLoginExists(migrateUserRequest.getNewLoginName())) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
        }

        userToMigrate.setLoginName(migrateUserRequest.getNewLoginName());
        userToMigrate.setPassword(migrateUserRequest.getNewPassword());
        userToMigrate.setRoles(userService.getRolesForMigratedUser(userToMigrate.getCompanyId()));
        userToMigrate.setCreatedDateUtc(new Date());
        userToMigrate.setCreatedBy(loggedInUser.getId());

        if (Strings.isNullOrEmpty(migrateUserRequest.getEmailAddress())) {
            userToMigrate.setEmailAddress(migrateUserRequest.getNewLoginName());
        } else {
            userToMigrate.setEmailAddress(migrateUserRequest.getEmailAddress());
        }

        userService.validateUserBeforeAdd(userToMigrate);

        User newUser = userService.createUser(userToMigrate);
        newUser.setLegacyUserId(legacyUserIdToMigrate);
        ptuiUserService.migrateUser(newUser);
        userService.sendMigrationEmail(newUser);
        log.info("User Migrated : " + newUser);
    }

    @GET
    @Timed
    @Path("/validate")
    public void validateLogin(@QueryParam("login") String loginName){
        if (!userService.validateEmailAddress(loginName)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        if (userService.checkLoginExists(loginName)) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @Path("/activate")
    public void activateUser(ChangePasswordRequest changePasswordRequest){
        if (Strings.isNullOrEmpty(changePasswordRequest.getToken())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        Token tokenObj = tokenService.validateToken(changePasswordRequest.getToken());
        User user = persistenceLayer.getUserById(tokenObj.getUserId());

        if (tokenObj.getTokenExpiryType().equals(ONE_TIME_USE)) {
            if (Strings.isNullOrEmpty(changePasswordRequest.getNewPassword())) {
                if (user.isLegacyUser()) {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                } else {
                    //TODO: Implement feature on Okta Sunset
                    userService.sendMigrationConfirmationEmail(user);
                }
            } else {
                if (userService.validatePassword(changePasswordRequest.getNewPassword())) {
                    if (user.isLegacyUser()) {
                        ptuiUserService.setPassword(changePasswordRequest);
                        ptuiUserService.unlockUser(changePasswordRequest.getLoginName());
                    } else {
                        oktaUserService.activateUser(user.getLoginName(), changePasswordRequest.getNewPassword());
                    }
                    userService.sendChangePwdConfEmail(user);
                } else {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                }
            }
           tokenService.invalidateToken(changePasswordRequest.getToken());
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    @POST
    @Timed
    @Path("/activate/resend")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void resendActivationEmail(ChangePasswordRequest changePasswordRequest){
        if (changePasswordRequest == null || Strings.isNullOrEmpty(changePasswordRequest.getLoginName())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User user = userService.getUserByLogin(changePasswordRequest.getLoginName());
        if ((!Strings.isNullOrEmpty(user.getUserStatus())) && user.getUserStatus().equals("STAGED")){
            tokenService.invalidateActiveOTTForUser(user.getUserId());
            userService.sendActivationEmail(user);
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @Path("/migrate/resend")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void resendMigrationEmail(MigrateUserRequest migrateUserRequest){
        if (migrateUserRequest == null || Strings.isNullOrEmpty(migrateUserRequest.getLoginName())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User user = userService.getUserByLogin(migrateUserRequest.getLoginName());
        if ((!Strings.isNullOrEmpty(user.getUserStatus())) && user.getUserStatus().equals(USER_STAGED_STATUS)){
            tokenService.invalidateActiveOTTForUser(user.getUserId());
            userService.sendMigrationEmail(user);
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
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

    @POST
    @Timed
    @Path("/{userId}/companies")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<UserCompany> linkCompanies(@Context SecurityContext securityContext,
                              @PathParam("userId") int userId,
                              List<UserCompany> userCompanies) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();

        if (userCompanies == null || userCompanies.size() == 0) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        userCompanies.forEach(userCompany -> {
            userCompany.setLastModifiedBy(loggedInUser.getId());
            userCompany.setPreferred(false);
        });

        return userService.addUserCompanies(userId, userCompanies);
    }

    @GET
    @Timed
    @Path("/list")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<User> listUsersForACompany(@QueryParam("inttraCompanyId") Integer inttraCompanyId,
                                           @QueryParam("firstName") String firstName,
                                           @QueryParam("surName") String surName,
                                           @QueryParam("login") String login,
                                           @QueryParam("emailAddress") String emailAddress,
                                           @QueryParam("status") String status,
                                           @QueryParam("daysSinceLogin") Integer daysSinceLogin) {

        //TODO: Need to get requirements for Legacy Users & Mashup of User profile from IAM

        UserSearchRequest userSearchRequest = UserSearchRequest.builder()
                                                .companyId(inttraCompanyId)
                                                .firstName(padWildcard(firstName))
                                                .surName(padWildcard(surName))
                                                .loginName(padWildcard(login))
                                                .emailAddress(padWildcard(emailAddress))
                                                .build();

        List<User> userList = persistenceLayer.searchUsers(userSearchRequest);
        List<User> legacyUserList = ptuiUserService.searchUsers(userSearchRequest);

        for (User user : userList) {
            User oktaUser = oktaUserService.getUser(user.getLoginName());
            user.setLastLogin(oktaUser.getLastLogin());
            user.setUserStatus(oktaUser.getUserStatus());
        }

        userList.addAll(legacyUserList);

        if (!Strings.isNullOrEmpty(status)) {
            userList = userList.stream().filter(user -> user.getUserStatus().equals(status)).collect(Collectors.toList());
        }

        if (daysSinceLogin != null && !daysSinceLogin.equals(0)) {
            userList = userList.stream().filter(user -> {
                if (user.getLastLogin() != null) {
                    return user.getLastLogin().after(new Date(System.currentTimeMillis() - (daysSinceLogin * DAY_IN_MS)));
                } else {
                    return false;
                }
            }).collect(Collectors.toList());
        }

        userList.sort(Comparator.comparing(user -> user.getFirstName() + user.getSurName(), Comparator.nullsFirst(Comparator.naturalOrder())));
        return userList.stream().limit(100).collect(Collectors.toList());
    }

    @GET
    @Timed
    @Path("/ofac")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<UserOfacStatus> getUserOfacStatus() {
        return persistenceLayer.getUserOfacStatus();
    }

    @GET
    @Timed
    @Path("/roles")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<UserRole> listUserRoles(@Context SecurityContext securityContext, @QueryParam("inttraCompanyId") Integer userCompanyId) {
        if(userCompanyId == null || userCompanyId.equals(0)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        final String entitlementsForCompany = entitlementsService.getEntitlementsString(String.valueOf(userCompanyId));
        final List<String> userCompanyFunctions = persistenceLayer.getUserCompanyFunctions(userCompanyId);

        List<UserRole> userRoles = persistenceLayer.getAllRoles();
        userRoles = userRoles.stream().filter(userRole -> (entitlementsForCompany.contains(userRole.getModule()))).collect(Collectors.toList());

        if (!userCompanyId.equals(INTTRA_COMPANY_ID) ) {
            userRoles = userRoles.stream().filter(userRole -> (!userRole.getCategory().equals(INTTRA_ROLES_CATEGORY))).collect(Collectors.toList());
        }

        if (!userCompanyFunctions.contains(COMPANY_CARRIER_FUNCTION)) {
            userRoles = userRoles.stream().filter(userRole -> (!userRole.getCategory().equals(CARRIER_ROLES_CATEGORY))).collect(Collectors.toList());
        }

        List<UserRole> legacyUserRoles = getPTUIRoles(userCompanyId, userCompanyFunctions);

        userRoles.addAll(legacyUserRoles);
        return userRoles;
    }

    private List<UserRole> getPTUIRoles(Integer userCompanyId, List<String> userCompanyFunctions) {
        List<UserRole> legacyRoles = ptuiUserService.getLegacyRoles();
        if (userCompanyId.equals(INTTRA_COMPANY_ID)) {
            legacyRoles = legacyRoles.stream().filter(userRole -> userRole.getCategory().equals(INTTRA_ROLES_CATEGORY)).collect(Collectors.toList());
        } else {
            if (userCompanyFunctions.contains(COMPANY_CARRIER_FUNCTION)) {
                legacyRoles = legacyRoles.stream().filter(userRole -> userRole.getCategory().equals(CARRIER_ROLES_CATEGORY)).collect(Collectors.toList());
            } else {
                legacyRoles = legacyRoles.stream().filter(userRole -> userRole.getCategory().equals(CUSTOMER_ROLES_CATEGORY)).collect(Collectors.toList());
            }
        }

        return legacyRoles;
    }

    private String padWildcard(String string) {
        if (Strings.isNullOrEmpty(string)) {
            return string;
        } else {
            return "%" + string + "%";
        }
    }
}
