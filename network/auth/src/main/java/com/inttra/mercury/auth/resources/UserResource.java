package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserRole;
import com.inttra.mercury.auth.persistence.UserDao;
import com.inttra.mercury.auth.providers.okta.OktaUserService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

/**
 * {@inheritDoc}
 */
@Singleton
@Path("/user")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserResource {
    private final UserDao persistenceLayer;
    private final OktaUserService oktaUserService;

    @Inject
    public UserResource(UserDao persistenceLayer, OktaUserService oktaUserService) {
        this.persistenceLayer = persistenceLayer;
        this.oktaUserService = oktaUserService;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{userId}")
    public User getUser(@PathParam("userId") int userId) {
        return persistenceLayer.getUserById(userId);
    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @POST
    @Timed
    public User addUser(User user) {
        User newUser = persistenceLayer.addUser(user);
        oktaUserService.createUser(newUser);
        return persistenceLayer.addUser(newUser);
    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @PUT
    @Path("/{userId}")
    @Timed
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

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{userId}/roles")
    public List<UserRole> getUserRoles(@PathParam("userId") int userId) {
        return persistenceLayer.getUserRoles(userId);
    }

    @DELETE
    @Timed
    @Path("/{userId}/roles")
    public void deleteUserRoles(@PathParam("userId") int userId) {
        persistenceLayer.deleteRoles(userId);
    }


}
