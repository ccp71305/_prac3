package com.inttra.mercury.users.resources;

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
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class UserRolesResourceUnitTest {

    @Mock
    private UserDao persistenceLayer;

    @Mock
    private UserService userService;

    @Mock
    private PTUIUserMgmtService ptuiUserMgmtService;

    @Mock
    private PTUIUserService ptuiUserService;

    @Mock
    private UIConfigurationService uiConfigurationService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private ApplicationConfiguration applicationConfiguration;

    private UserRolesResource resource;
    private User testUser;
    private InttraPrincipal inttraPrincipal;
    private UserRole networkRole;
    private UserRole legacyRole;

    @Before
    public void setUp() {
        resource = new UserRolesResource(
                applicationConfiguration,
                persistenceLayer,
                userService,
                ptuiUserMgmtService,
                ptuiUserService,
                uiConfigurationService
        );

        testUser = new User();
        testUser.setUserId(12345);
        testUser.setLegacyUserId(54321);
        testUser.setCompanyId(1000);
        testUser.setLegacyUser(false);

        inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setId("999");
        inttraPrincipal.setCompanyId(1000);

        networkRole = UserRole.builder()
                .role("NETWORK_ROLE")
                .type("new")
                .build();

        legacyRole = UserRole.builder()
                .role("LEGACY_ROLE")
                .type("legacy")
                .build();

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
    }

    // ==================== GET getUserRoles Tests ====================

    @Test
    public void testGetUserRoles_Success() {
        List<UserRole> expectedRoles = Arrays.asList(networkRole, legacyRole);
        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.getConsolidatedRoleObjects(testUser)).thenReturn(expectedRoles);

        List<UserRole> result = resource.getUserRoles(12345);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(userService).getUserById(12345);
        verify(userService).getConsolidatedRoleObjects(testUser);
    }

    @Test
    public void testGetUserRoles_EmptyList() {
        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.getConsolidatedRoleObjects(testUser)).thenReturn(Collections.emptyList());

        List<UserRole> result = resource.getUserRoles(12345);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ==================== POST addUserRole Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testAddUserRole_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        List<UserRole> roles = Arrays.asList(networkRole);

        resource.addUserRole(securityContext, 12345, roles);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddUserRole_NullRoles_ThrowsIllegalArgument() {
        when(userService.getUserById(12345)).thenReturn(testUser);

        resource.addUserRole(securityContext, 12345, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddUserRole_EmptyRoles_ThrowsIllegalArgument() {
        when(userService.getUserById(12345)).thenReturn(testUser);

        resource.addUserRole(securityContext, 12345, Collections.emptyList());
    }

    @Test
    public void testAddUserRole_NetworkRoles_CloudUser_Success() {
        List<UserRole> rolesToAdd = Arrays.asList(networkRole);
        List<String> nwRolesFromDB = Arrays.asList("NETWORK_ROLE");
        List<String> legacyRolesFromDB = Arrays.asList("LEGACY_ROLE");

        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.listUserRolesByCompany(inttraPrincipal, 1000)).thenReturn(rolesToAdd);
        when(persistenceLayer.getAllRoles(false)).thenReturn(rolesToAdd);
        when(persistenceLayer.getAllLegacyRoles()).thenReturn(legacyRolesFromDB);
        when(ptuiUserService.getLegacyUsers(12345)).thenReturn(Collections.emptyList());

        resource.addUserRole(securityContext, 12345, rolesToAdd);

        verify(persistenceLayer).deleteRoles(12345);
        verify(persistenceLayer).addUserRole(any(UserRole.class));
        verify(ptuiUserMgmtService).updateUserRoles(eq(54321), eq(1000), anyList());
        verify(ptuiUserService).updateUserRoles(eq(54321), anyList());
    }

    @Test
    public void testAddUserRole_LegacyRoles_Success() {
        List<UserRole> rolesToAdd = Arrays.asList(legacyRole);
        List<String> nwRolesFromDB = Arrays.asList("NETWORK_ROLE");
        List<String> legacyRolesFromDB = Arrays.asList("LEGACY_ROLE");

        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.listUserRolesByCompany(inttraPrincipal, 1000)).thenReturn(rolesToAdd);
        when(persistenceLayer.getAllRoles(false)).thenReturn(Collections.emptyList());
        when(persistenceLayer.getAllLegacyRoles()).thenReturn(legacyRolesFromDB);
        when(ptuiUserService.getLegacyUsers(12345)).thenReturn(Collections.emptyList());

        resource.addUserRole(securityContext, 12345, rolesToAdd);

        verify(ptuiUserMgmtService).updateUserRoles(eq(54321), eq(1000), anyList());
        verify(ptuiUserService).updateUserRoles(eq(54321), anyList());
        verify(persistenceLayer).deleteRoles(12345);
        verify(persistenceLayer, never()).addUserRole(any());
    }

    @Test
    public void testAddUserRole_MixedRoles_Success() {
        List<UserRole> rolesToAdd = Arrays.asList(networkRole, legacyRole);
        List<String> nwRolesFromDB = Arrays.asList("NETWORK_ROLE");
        List<String> legacyRolesFromDB = Arrays.asList("LEGACY_ROLE");

        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.listUserRolesByCompany(inttraPrincipal, 1000)).thenReturn(rolesToAdd);
        when(persistenceLayer.getAllRoles(false)).thenReturn(Arrays.asList(networkRole));
        when(persistenceLayer.getAllLegacyRoles()).thenReturn(legacyRolesFromDB);
        when(ptuiUserService.getLegacyUsers(12345)).thenReturn(Collections.emptyList());

        resource.addUserRole(securityContext, 12345, rolesToAdd);

        verify(persistenceLayer).deleteRoles(12345);
        verify(persistenceLayer).addUserRole(any(UserRole.class));
        verify(ptuiUserMgmtService).updateUserRoles(eq(54321), eq(1000), anyList());
    }

    @Test
    public void testAddUserRole_LegacyUser_SkipsNetworkRoleDelete() {
        testUser.setLegacyUser(true);
        List<UserRole> rolesToAdd = Arrays.asList(legacyRole);
        List<String> legacyRolesFromDB = Arrays.asList("LEGACY_ROLE");

        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.listUserRolesByCompany(inttraPrincipal, 1000)).thenReturn(rolesToAdd);
        when(persistenceLayer.getAllRoles(false)).thenReturn(Collections.emptyList());
        when(persistenceLayer.getAllLegacyRoles()).thenReturn(legacyRolesFromDB);
        when(ptuiUserService.getLegacyUsers(12345)).thenReturn(Collections.emptyList());

        resource.addUserRole(securityContext, 12345, rolesToAdd);

        verify(persistenceLayer, never()).deleteRoles(12345);
        verify(persistenceLayer, never()).addUserRole(any());
    }

    @Test(expected = ForbiddenException.class)
    public void testAddUserRole_InvalidNetworkRole_ThrowsForbidden() {
        UserRole invalidRole = UserRole.builder()
                .role("INVALID_NETWORK_ROLE")
                .type("new")
                .build();
        List<UserRole> rolesToAdd = Arrays.asList(invalidRole);
        List<String> nwRolesFromDB = Arrays.asList("NETWORK_ROLE");

        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.listUserRolesByCompany(inttraPrincipal, 1000)).thenReturn(rolesToAdd);
        when(persistenceLayer.getAllRoles(false)).thenReturn(Collections.emptyList());
        when(persistenceLayer.getAllLegacyRoles()).thenReturn(Collections.emptyList());

        resource.addUserRole(securityContext, 12345, rolesToAdd);
    }

    @Test(expected = ForbiddenException.class)
    public void testAddUserRole_InvalidLegacyRole_ThrowsForbidden() {
        UserRole invalidRole = UserRole.builder()
                .role("INVALID_LEGACY_ROLE")
                .type("legacy")
                .build();
        List<UserRole> rolesToAdd = Arrays.asList(invalidRole);
        List<String> legacyRolesFromDB = Arrays.asList("LEGACY_ROLE");

        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.listUserRolesByCompany(inttraPrincipal, 1000)).thenReturn(rolesToAdd);
        when(persistenceLayer.getAllRoles(false)).thenReturn(Collections.emptyList());
        when(persistenceLayer.getAllLegacyRoles()).thenReturn(legacyRolesFromDB);

        resource.addUserRole(securityContext, 12345, rolesToAdd);
    }

    @Test(expected = ForbiddenException.class)
    public void testAddUserRole_UnauthorizedRole_ThrowsForbidden() {
        UserRole unauthorizedRole = UserRole.builder()
                .role("UNAUTHORIZED_ROLE")
                .type("new")
                .build();
        List<UserRole> rolesToAdd = Arrays.asList(unauthorizedRole);
        List<UserRole> eligibleRoles = Arrays.asList(networkRole);

        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.listUserRolesByCompany(inttraPrincipal, 1000)).thenReturn(eligibleRoles);

        resource.addUserRole(securityContext, 12345, rolesToAdd);
    }

    // ==================== DELETE deleteUserRoles Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testDeleteUserRoles_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        resource.deleteUserRoles(securityContext, 12345);
    }

    @Test
    public void testDeleteUserRoles_Success() {
        when(userService.getUserById(12345)).thenReturn(testUser);

        resource.deleteUserRoles(securityContext, 12345);

        verify(userService).validateLoggedInUserForUserMgmt(inttraPrincipal, testUser);
        verify(persistenceLayer).deleteRoles(12345);
    }

    @Test
    public void testDeleteUserRoles_ValidatesUser() {
        when(userService.getUserById(12345)).thenReturn(testUser);

        resource.deleteUserRoles(securityContext, 12345);

        verify(userService).validateLoggedInUserForUserMgmt(inttraPrincipal, testUser);
    }

    // ==================== Constant Tests ====================

    @Test
    public void testConstants() {
        assertEquals("new", UserRolesResource.NETWORK_ROLE_TYPE);
        assertEquals("legacy", UserRolesResource.LEGACY_ROLE_TYPE);
        assertEquals("Access Denied", UserRolesResource.E2_PROXY_ENABLED_MESSAGE);
    }
}
