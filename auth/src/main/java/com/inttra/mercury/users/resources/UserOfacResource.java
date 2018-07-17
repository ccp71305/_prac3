package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.OfacStatusType;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.inttra.UserService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Singleton
@Path("/users/{userId}/ofac")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserOfacResource {

    private final UserDao persistenceLayer;
    private final UserService userService;

    @Inject
    public UserOfacResource(UserService userService, UserDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
        this.userService = userService;
    }

    @GET
    @Timed
    public List<UserOfacStatus> getUserOfacStatus(@PathParam("userId") int userId) {
        return persistenceLayer.getUserOfacStatusForUserId(userId);
    }

    @POST
    @Timed
    @Path("/override")
    public void overrideOfac(@Context SecurityContext securityContext,
                             @PathParam("userId") Integer userId,
                             UserOfacStatus userOfacStatus) {
        User loggedInUser = (User) securityContext.getUserPrincipal();
        UserOfacStatus ofacStatus = persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());

        if (!userOfacStatus.getUserId().equals(userId) || ofacStatus == null) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        ofacStatus.setOfacStatus(OfacStatusType.USER_APPROVED);
        ofacStatus.setLastModifiedBy(String.valueOf(loggedInUser.getUserId()));
        persistenceLayer.updateUserOfacStatus(ofacStatus);
        userService.sendActivationEmail(userService.getUserById(userId));
    }

    @POST
    @Timed
    @Path("/recheck")
    public void recheckOfac(@Context SecurityContext securityContext,
                            @PathParam("userId") Integer userId,
                            UserOfacStatus userOfacStatus) {
        User loggedInUser = (User) securityContext.getUserPrincipal();
        UserOfacStatus ofacStatus = persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());

        if (!userOfacStatus.getUserId().equals(userId) || ofacStatus == null) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (userService.isOFACHit(userOfacStatus.getFirstName(), userOfacStatus.getMiddleName(), userOfacStatus.getSurName(), userOfacStatus.getUserId())) {
            persistenceLayer.addUserOfacStatus(UserOfacStatus.builder().userId(userId).ofacStatus(OfacStatusType.USER_REJECTED)
                    .firstName(userOfacStatus.getFirstName()).middleName(userOfacStatus.getMiddleName()).surName(userOfacStatus.getSurName())
                    .lastModifiedBy(String.valueOf(loggedInUser.getUserId())).build());
            throw new WebApplicationException("User OFAC Check Failed", Response.Status.PRECONDITION_FAILED);
        }

        userOfacStatus.setOfacStatus(OfacStatusType.USER_APPROVED);
        userOfacStatus.setLastModifiedBy(String.valueOf(loggedInUser.getUserId()));
        persistenceLayer.updateUserOfacStatus(userOfacStatus);
        userService.sendActivationEmail(userService.getUserById(userId));
    }

    @POST
    @Timed
    @Path("/deny")
    public void rejectUser(@Context SecurityContext securityContext,
                            @PathParam("userId") Integer userId,
                            UserOfacStatus userOfacStatus) {
        User loggedInUser = (User) securityContext.getUserPrincipal();
        UserOfacStatus ofacStatus = persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());

        if (!userOfacStatus.getUserId().equals(userId) || ofacStatus == null) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        userOfacStatus.setOfacStatus(OfacStatusType.USER_DENIED);
        userOfacStatus.setLastModifiedBy(String.valueOf(loggedInUser.getUserId()));
        persistenceLayer.updateUserOfacStatus(userOfacStatus);
        userService.sendActivationEmail(userService.getUserById(userId));
    }
}
