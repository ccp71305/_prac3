package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Singleton
@Path("/users/{userId}/roles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserRolesResource {

    public static final String NETWORK_ROLE_TYPE = "new";
    public static final String LEGACY_ROLE_TYPE = "legacy";
    public static final String E2_PROXY_ENABLED_MESSAGE = "Access Denied";
    private final UserDao persistenceLayer;
    private final UserService userService;
    private final PTUIUserMgmtService ptuiUserMgmtService;
    private final PTUIUserService ptuiUserService;
    private final UIConfigurationService uiConfigurationService;

    @Inject
    public UserRolesResource(ApplicationConfiguration applicationConfiguration, UserDao persistenceLayer,
                             UserService userService, PTUIUserMgmtService ptuiUserMgmtService,
                             PTUIUserService ptuiUserService, UIConfigurationService uiConfigurationService) {
        this.persistenceLayer = persistenceLayer;
        this.userService = userService;
        this.ptuiUserMgmtService = ptuiUserMgmtService;
        this.ptuiUserService = ptuiUserService;
        this.uiConfigurationService = uiConfigurationService;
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
    public void addUserRole(@Context SecurityContext securityContext, @PathParam("userId") int userId, List<UserRole> userRoles) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
            User user = userService.getUserById(userId);
            userService.validateLoggedInUserForUserMgmt(inttraPrincipal, user);
            validateUserRolesForUpdate(inttraPrincipal, user, userRoles);
            //ION-14123 -Remove any duplicate roles from the list before processing 
            userRoles = new ArrayList<>(new LinkedHashSet<>(userRoles));

            for (UserRole userRole : userRoles) {
                userRole.setUserId(userId);
                userRole.setInttraCompanyId(user.getCompanyId());
            }

            List<UserRole> networkRoles = userRoles.stream().filter(userRole -> userRole.getType().equals(NETWORK_ROLE_TYPE)).collect(Collectors.toList());
            List<UserRole> legacyRoles = userRoles.stream().filter(userRole -> userRole.getType().equals(LEGACY_ROLE_TYPE)).collect(Collectors.toList());
            List<String> nwRolesFromDB = persistenceLayer.getAllRoles(false).stream().map(n -> n.getRole()).toList();
            List<String> legacyRolesFromDb = persistenceLayer.getAllLegacyRoles();

            //checking for the Roles from NW DB
            networkRoles.stream().filter(role -> !nwRolesFromDB.contains(role.getRole())).findFirst().ifPresent(missingRole -> {
                throw new ForbiddenException(missingRole.getRole()+" is not a New Role , please check the Role type");
            });

            //checking for the Roles from Legacy DB
            legacyRoles.stream().filter(role -> !legacyRolesFromDb.contains(role.getRole())).findFirst().ifPresent(missingLegacyrole -> {
                throw new ForbiddenException(missingLegacyrole.getRole()+" is not a Legacy Role , please check the Role type");
            });

            // or any other terminal operation
            if (!user.isLegacyUser()) {
                persistenceLayer.deleteRoles(userId);

                if (networkRoles.size() > 0) {
                    for (UserRole userRole : networkRoles) {
                        persistenceLayer.addUserRole(userRole);
                    }
                }
            }

            // Update roles for primary User.
            ptuiUserMgmtService.updateUserRoles(user.getLegacyUserId(), user.getCompanyId(), legacyRoles);
            ptuiUserService.updateUserRoles(user.getLegacyUserId(), legacyRoles);

            // Update users for PTUI accounts.
            CompletableFuture.runAsync(() -> updateRolesForPTUIAccounts(user, legacyRoles));
        }
    }

    private void updateRolesForPTUIAccounts(User user, List<UserRole> legacyRoles) {
        try {
            if(legacyRoles == null) {
                legacyRoles = Collections.emptyList();
            }
            List<PTUIUserDetails> legacyUserEntities = ptuiUserService.getLegacyUsers(user.getUserId());
            for (PTUIUserDetails legacyUser: legacyUserEntities) {
                // exclude primary account. It is already completed.
                if(legacyUser.getUserId() != user.getLegacyUserId()) {
                    ptuiUserMgmtService.updateUserRoles(legacyUser.getUserId(), Integer.parseInt(legacyUser.getInttraCompanyId()), legacyRoles);
                    ptuiUserService.updateUserRoles(legacyUser.getUserId(), legacyRoles);
                }
            }
        }
        catch (Exception ex) {
            log.error(String.format("Error while updating roles for user %s", user.getUserId()), ex);
        }
    }

    @DELETE
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void deleteUserRoles(@Context SecurityContext securityContext,  @PathParam("userId") int userId) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
            User user = userService.getUserById(userId);
            userService.validateLoggedInUserForUserMgmt(inttraPrincipal, user);
            persistenceLayer.deleteRoles(userId);
        }
    }


    /**
     * Validate the roles in the parameter with the eligible roles to update.
     * This validation prevents any unauthorized role updates.
     * @param inttraPrincipal
     * @param user
     * @param userRolesToUpdate
     */
    private void validateUserRolesForUpdate(InttraPrincipal inttraPrincipal,  User user, List<UserRole> userRolesToUpdate) {
        if(userRolesToUpdate == null || userRolesToUpdate.isEmpty() ) {
            throw new IllegalArgumentException("Atleast one role should be provided for updates");
        }

        final List<UserRole> eligibleUserRoles = Optional.ofNullable(userService.listUserRolesByCompany(inttraPrincipal, user.getCompanyId()))
                .orElse(Collections.emptyList());
         List<UserRole> invalidRoles = userRolesToUpdate.stream().filter(Objects::nonNull)
                .filter(roleToUpdate  -> !eligibleUserRoles.stream().anyMatch(eligibleRole -> eligibleRole.getRole().equalsIgnoreCase(roleToUpdate.getRole())))
                .collect(Collectors.toList());
         if(invalidRoles != null && !invalidRoles.isEmpty())  {
             throw new ForbiddenException("User is not allowed to update the following roles : "
                     + invalidRoles.stream().map(UserRole::getRole).collect(Collectors.joining(",  ")));
         }
    }

}
