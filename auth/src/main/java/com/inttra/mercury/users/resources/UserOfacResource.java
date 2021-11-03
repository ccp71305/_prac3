package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.OfacStatusType;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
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

    private final UserDao persistenceLayer;
    private final UserService userService;
    private final PTUIUserService ptuiUserService;

    @Inject
    public UserOfacResource(UserService userService, PTUIUserService ptuiUserService, UserDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
        this.userService = userService;
        this.ptuiUserService = ptuiUserService;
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

    @POST
    @Timed
    @Path("/recheck")
    @RolesAllowed({"NETWORK_ADMIN"})
    public UserOfacStatus recheckOFAC(@Context SecurityContext securityContext,
                                      @PathParam("userId") Integer userId,
                                      UserOfacStatus userOfacStatus) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        verifyIfInttraUser(loggedInUser);

        UserOfacStatus ofacStatus = persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());

        if (!userOfacStatus.getUserId().equals(userId) || ofacStatus == null) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        User user = userService.getUserById(userId);
        user.setFirstName(userOfacStatus.getFirstName());
        user.setSurName(userOfacStatus.getSurName());
        user.setMiddleName(userOfacStatus.getMiddleName());
        user.setLastModifiedDateUtc(new Date());
        user.setLastModifiedBy(loggedInUser.getId());

        userService.checkOFACHit(user, loggedInUser.getId());
        user = userService.updateUser(user, user);

        unsuspendUser(user);
        userService.activateSSOUser(user);

        return persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());
    }

    @POST
    @Timed
    @Path("/deny")
    @RolesAllowed({"NETWORK_ADMIN"})
    public UserOfacStatus rejectUser(@Context SecurityContext securityContext,
                            @PathParam("userId") Integer userId,
                            UserOfacStatus userOfacStatus) {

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
