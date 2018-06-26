package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.utils.email.EmailSender;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Singleton
@Path("/users/{userId}/roles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserRolesResource {

    private final UserDao persistenceLayer;

    @Inject
    public UserRolesResource(ApplicationConfiguration applicationConfiguration, UserDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    @GET
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<UserRole> getUserRoles(@PathParam("userId") int userId, @QueryParam("inttraCompanyId") Integer inttraCompanyId) {
        if (inttraCompanyId == null || inttraCompanyId == 0) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        return persistenceLayer.getUserRoles(userId, inttraCompanyId);
    }

    @POST
    @Timed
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
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void deleteUserRoles(@PathParam("userId") int userId) {
        persistenceLayer.deleteRoles(userId);
    }
}
