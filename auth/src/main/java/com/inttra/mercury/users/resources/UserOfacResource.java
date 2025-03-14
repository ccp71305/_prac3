package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.OfacStatusType;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;


import java.util.Date;
import java.util.List;

@Singleton
@Path("/users/{userId}/ofac")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserOfacResource {

    private static final String USER_STATUS_SUSPENDED = "SUSPENDED" ;
    private static final String USER_STATUS_STAGED = "STAGED";
    public static final int INTTRA_COMPANY_ID = 1000;
    public static final String E2_PROXY_ENABLED_MESSAGE = "Access Denied";

    private final UserDao persistenceLayer;
    private final UserService userService;
    private final PTUIUserService ptuiUserService;
    private final UIConfigurationService uiConfigurationService;

    @Inject
    public UserOfacResource(UserService userService, PTUIUserService ptuiUserService, UserDao persistenceLayer, UIConfigurationService uiConfigurationService) {
        this.persistenceLayer = persistenceLayer;
        this.userService = userService;
        this.ptuiUserService = ptuiUserService;
        this.uiConfigurationService = uiConfigurationService;
    }

    @GET
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public List<UserOfacStatus> getUserOFACStatus(@PathParam("userId") int userId) {
        return persistenceLayer.getUserOfacStatusForUserId(userId);
    }

    @POST
    @Timed
    @Path("/override")
    @RolesAllowed({"NETWORK_ADMIN"})
    public UserOfacStatus overrideOFAC(@Context SecurityContext securityContext,
                                       @PathParam("userId") Integer userId,
                                       UserOfacStatus userOfacStatus) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            verifyIfInttraUser(loggedInUser);

            UserOfacStatus ofacStatus = persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());
            User user = userService.getUserById(userId);

            if (!userOfacStatus.getUserId().equals(userId) || ofacStatus == null || !user.getUserId().equals(userId)) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            ofacStatus.setOfacStatus(OfacStatusType.USER_APPROVED);
            ofacStatus.setLastModifiedBy(loggedInUser.getId());
            persistenceLayer.updateUserOfacStatus(ofacStatus);

            unsuspendUser(userService.getUserById(userId));
            userService.activateSSOUser(user);
            // Audit information
            user.setLastModifiedDateUtc(new Date());
            user.setLastModifiedBy(loggedInUser.getId());
            userService.updateUser(user, user);

            return persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());
        }
    }

    @POST
    @Timed
    @Path("/recheck")
    @RolesAllowed({"NETWORK_ADMIN"})
    public UserOfacStatus recheckOFAC(@Context SecurityContext securityContext,
                                      @PathParam("userId") Integer userId,
                                      UserOfacStatus userOfacStatus) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            verifyIfInttraUser(loggedInUser);

            UserOfacStatus ofacStatus = persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());

            if (!userOfacStatus.getUserId().equals(userId) || ofacStatus == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            User user = userService.getUserById(userId);
            userService.checkOFACHit(user, loggedInUser.getId());

            unsuspendUser(user);
            userService.activateSSOUser(user);

            return persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());
        }
    }

    @POST
    @Timed
    @Path("/deny")
    @RolesAllowed({"NETWORK_ADMIN"})
    public UserOfacStatus rejectUser(@Context SecurityContext securityContext,
                            @PathParam("userId") Integer userId,
                            UserOfacStatus userOfacStatus) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            if (userOfacStatus == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            verifyIfInttraUser(loggedInUser);

            UserOfacStatus ofacStatus = persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());
            User user = userService.getUserById(userId);

            if (!userOfacStatus.getUserId().equals(userId) || ofacStatus == null || !user.getUserId().equals(userId)) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            userOfacStatus.setOfacStatus(OfacStatusType.USER_DENIED);
            userOfacStatus.setLastModifiedBy(loggedInUser.getId());
            persistenceLayer.updateUserOfacStatus(userOfacStatus);

            // Audit information
            user.setLastModifiedDateUtc(new Date());
            user.setLastModifiedBy(loggedInUser.getId());
            userService.updateUser(user, user);

            return persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());
        }
    }


    private void verifyIfInttraUser(InttraPrincipal loggedInUser) {
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    private void unsuspendUser(User user) {
        if (user.getUserStatus().equals(USER_STATUS_SUSPENDED)) {
            if (user.isLegacyUser()) {
                ptuiUserService.unsuspend(user.getLegacyUserId());
            } else {
                userService.unsuspendUser(user.getUserId());
            }
        } else if (user.getUserStatus().equals(USER_STATUS_STAGED)) {
            userService.sendActivationEmail(user, false);
        }
    }
}
