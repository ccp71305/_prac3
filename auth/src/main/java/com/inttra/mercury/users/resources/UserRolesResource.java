package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
@Path("/users/{userId}/roles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserRolesResource {

    public static final String NETWORK_ROLE_TYPE = "new";
    public static final String LEGACY_ROLE_TYPE = "legacy";
    private final UserDao persistenceLayer;
    private final UserService userService;
    private final PTUIUserMgmtService ptuiUserMgmtService;

    @Inject
    public UserRolesResource(ApplicationConfiguration applicationConfiguration, UserDao persistenceLayer,
                             UserService userService, PTUIUserMgmtService ptuiUserMgmtService) {
        this.persistenceLayer = persistenceLayer;
        this.userService = userService;
        this.ptuiUserMgmtService = ptuiUserMgmtService;
    }

    @GET
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<UserRole> getUserRoles(@PathParam("userId") int userId) {
        User user = userService.getUserById(userId);
        return userService.getConsolidatedRoleObjects(user);
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void addUserRole(@PathParam("userId") int userId, List<UserRole> userRoles) {
        User user = userService.getUserById(userId);

        for (UserRole userRole : userRoles) {
            if (!(userRole.getUserId() == userId) ||
                    userRole.getInttraCompanyId().equals(0) ||
                    isRoleTypeMismatch(userRole.getType())) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }

        List<UserRole> networkRoles = userRoles.stream().filter(userRole -> userRole.getType().equals(NETWORK_ROLE_TYPE)).collect(Collectors.toList());
        List<UserRole> legacyRoles = userRoles.stream().filter(userRole -> userRole.getType().equals(LEGACY_ROLE_TYPE)).collect(Collectors.toList());

        if (networkRoles.size() > 0) {
            persistenceLayer.deleteRoles(userId);
            for (UserRole userRole : networkRoles) {
                persistenceLayer.addUserRole(userRole);
            }
        }

        if (legacyRoles.size() > 0) {
            ptuiUserMgmtService.updateUserRoles(user.getLegacyUserId(), user.getCompanyId(), legacyRoles);
        }
    }

    @DELETE
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void deleteUserRoles(@PathParam("userId") int userId) {
        persistenceLayer.deleteRoles(userId);
    }

    private boolean isRoleTypeMismatch(String roleType) {
        if (Strings.isNullOrEmpty(roleType)) {
            return true;
        }

        if (!(roleType.equals(NETWORK_ROLE_TYPE) || roleType.equals(LEGACY_ROLE_TYPE))) {
            return true;
        }

        return false;
    }
}
