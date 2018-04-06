package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.utils.email.EmailValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

import javax.annotation.security.RolesAllowed;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
    public static final String USER_CREATION_FAILED_ERROR_MESSAGE = "User Creation Failed";
    public static final String ROLE_CREATION_FAILED_ERROR_MESSAGE = "Role Creation Failed";

    private final UserDao persistenceLayer;
    private final EmailValidator emailValidator;
    private final OktaUserService oktaUserService;
    private final EntitlementsService entitlementsService;
    private final TokenService tokenService;

    @Inject
    public UserResource(UserDao persistenceLayer, EmailValidator emailValidator, OktaUserService oktaUserService, EntitlementsService entitlementsService, TokenService tokenService) {
        this.persistenceLayer = persistenceLayer;
        this.emailValidator = emailValidator;
        this.oktaUserService = oktaUserService;
        this.entitlementsService = entitlementsService;
        this.tokenService = tokenService;
    }

    @GET
    @Timed
    @Path("/{login}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public User getUser(@PathParam("login") String loginName) {
        User user = persistenceLayer.getUserbyLogin(loginName);

        List<Entitlement> entitlements = entitlementsService.getEntitlements(user.getNetworkParticipantId());
        if (entitlements != null) {
            user.setEntitlements(entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
        }

        List<UserRole> userRoles = persistenceLayer.getUserRoles(user.getUserId());
        if (userRoles != null) {
            user.setRoles(userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet()));
        }

        return user;
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public User addUser(User user) {
        validateUserBeforeAdd(user);
        User newUser = null;
        try {
            newUser = createInttraUser(user);
            oktaUserService.createUser(newUser);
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

    @POST
    @Timed
    @Path("/{login}/resetpassword")
    public void resetPassword(@PathParam("login") String loginName){
        oktaUserService.resetPassword(loginName);
    }

    @POST
    @Timed
    @Path("/{login}/unlock")
    public void unlockUser(@PathParam("login") String loginName){
        oktaUserService.unlockUser(loginName);
    }

    @POST
    @Timed
    @Path("/changepassword")
    public void changepassword(@QueryParam("userName") String loginName,
                               @QueryParam("oldPassword") String oldPassword,
                               @QueryParam("token") String token,
                               @NotNull @QueryParam("newPassword") String newPassword){
        if (Strings.isNullOrEmpty(oldPassword)) {
            if (Strings.isNullOrEmpty(token)) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            } else {
                Token tokenObj = tokenService.validateToken(token);
                if (tokenObj.getTokenType().equals(ONE_TIME_USE)) {
                    oktaUserService.changePassword(loginName, newPassword);
                    tokenService.invalidateToken(token);
                } else {
                    throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                }
            }
        } else {
            oktaUserService.changePassword(loginName, oldPassword, newPassword);
        }
    }

    @PUT
    @Timed
    @Path("/{userId}")
    @RolesAllowed({"NETWORK_ADMIN"})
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
    @Path("/{userId}/roles")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void addUserRole(@PathParam("userId") int userId, List<UserRole> userRoles) {
        for (UserRole userRole : userRoles) {
            if (!(userRole.getUserId() == userId)) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }

        for (UserRole userRole : userRoles) {
            persistenceLayer.addUserRole(userRole);
        }
    }

    @GET
    @Timed
    @Path("/{userId}/roles")
    @RolesAllowed({"NETWORK_ADMIN"})
    public List<UserRole> getUserRoles(@PathParam("userId") int userId) {
        return persistenceLayer.getUserRoles(userId);
    }

    @DELETE
    @Timed
    @Path("/{userId}/roles")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteUserRoles(@PathParam("userId") int userId) {
        persistenceLayer.deleteRoles(userId);
    }

    private void validateUserBeforeAdd(User user) {
        if (Strings.isNullOrEmpty(user.getLoginName())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (user.getCompanyId() == null || user.getCompanyId() == 0) {
            throwError(user, MISSING_COMPANY_ID_ERROR_MESSAGE);
        }

        if (!(emailValidator.validate(user.getLoginName()))) {
            throwError(user, LOGIN_SHOULD_BE_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
        }

        if (Strings.isNullOrEmpty(user.getEmailAddress()) || (!emailValidator.validate(user.getEmailAddress()))) {
            throwError(user, EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
        }

        if (!(Strings.isNullOrEmpty(user.getSecondaryEmailAddress()))) {
            if (!(emailValidator.validate(user.getSecondaryEmailAddress()))) {
                throwError(user, SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
            }
        }

        if (persistenceLayer.getUserbyLogin(user.getLoginName()) != null) {
            throwError(user, USER_ALREADY_EXISTS_ERROR_MESSAGE);
        }
    }

    private void throwError(User user, String errorMessage) {
        WebApplicationException wae = new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        log.error("User Creation Failed: " + user, wae);
        throw wae;
    }

    private User createInttraUser(User user) {
        try {
            User newUser = persistenceLayer.addUser(user);
            Set<String> roles = user.getRoles();

            try {
                if (roles != null && roles.size() > 0) {
                    newUser.setRoles(new HashSet<>());
                    roles.forEach(role -> {
                        UserRole userRole = UserRole.builder().userId(newUser.getUserId()).role(role).effectiveStartDateUtc(new Date()).lastModifiedDateUtc(new Date()).build();
                        persistenceLayer.addUserRole(userRole);
                        newUser.getRoles().add(role);
                    });
                }
            } catch (PersistenceException pe) {
                throw new WebApplicationException(ROLE_CREATION_FAILED_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
            }
            return newUser;
        } catch (PersistenceException pe) {
            throw new WebApplicationException(USER_CREATION_FAILED_ERROR_MESSAGE, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

}
