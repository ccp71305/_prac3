package com.inttra.mercury.users.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.OfacStatusType;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class UserOfacResourceUnitTest {

    @Mock
    private UserService userService;

    @Mock
    private PTUIUserService ptuiUserService;

    @Mock
    private UserDao persistenceLayer;

    @Mock
    private UIConfigurationService uiConfigurationService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private UserOfacResource resource;

    private InttraPrincipal inttraPrincipal;
    private InttraPrincipal nonInttraPrincipal;
    private User testUser;
    private UserOfacStatus testOfacStatus;

    @Before
    public void setUp() {
        inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setId("999");
        inttraPrincipal.setCompanyId(1000);

        nonInttraPrincipal = new InttraPrincipal();
        nonInttraPrincipal.setId("888");
        nonInttraPrincipal.setCompanyId(2000);

        testUser = new User();
        testUser.setUserId(12345);
        testUser.setUserStatus("ACTIVE");
        testUser.setLegacyUser(false);

        testOfacStatus = UserOfacStatus.builder()
                .id(100)
                .userId(12345)
                .ofacStatus(OfacStatusType.USER_ACTIVATED)
                .lastModifiedBy("999")
                .build();

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
    }

    // ==================== GET getUserOFACStatus Tests ====================

    @Test
    public void testGetUserOFACStatus_Success() {
        List<UserOfacStatus> expectedStatuses = Arrays.asList(testOfacStatus);
        when(persistenceLayer.getUserOfacStatusForUserId(12345)).thenReturn(expectedStatuses);

        List<UserOfacStatus> result = resource.getUserOFACStatus(12345);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(persistenceLayer).getUserOfacStatusForUserId(12345);
    }

    @Test
    public void testGetUserOFACStatus_EmptyList() {
        when(persistenceLayer.getUserOfacStatusForUserId(12345)).thenReturn(Arrays.asList());

        List<UserOfacStatus> result = resource.getUserOFACStatus(12345);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ==================== POST overrideOFAC Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testOverrideOFAC_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        resource.overrideOFAC(securityContext, 12345, testOfacStatus);
    }

    @Test(expected = WebApplicationException.class)
    public void testOverrideOFAC_NonInttraUser_ThrowsForbidden() {
        when(securityContext.getUserPrincipal()).thenReturn(nonInttraPrincipal);
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(testOfacStatus);
        when(userService.getUserById(12345)).thenReturn(testUser);

        resource.overrideOFAC(securityContext, 12345, testOfacStatus);
    }

    @Test(expected = WebApplicationException.class)
    public void testOverrideOFAC_UserIdMismatch_ThrowsBadRequest() {
        UserOfacStatus mismatchedStatus = UserOfacStatus.builder()
                .id(100)
                .userId(99999)
                .build();
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(testOfacStatus);
        when(userService.getUserById(12345)).thenReturn(testUser);

        resource.overrideOFAC(securityContext, 12345, mismatchedStatus);
    }

    @Test
    public void testOverrideOFAC_ActiveUser_Success() {
        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .id(100)
                .userId(12345)
                .ofacStatus(OfacStatusType.USER_ACTIVATED)
                .build();
        
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(existingStatus);
        when(userService.getUserById(12345)).thenReturn(testUser);

        UserOfacStatus result = resource.overrideOFAC(securityContext, 12345, testOfacStatus);

        assertNotNull(result);
        verify(persistenceLayer).updateUserOfacStatus(existingStatus);
        verify(userService).activateSSOUser(testUser);
        verify(userService).updateUser(eq(testUser), any(User.class));
    }

    @Test
    public void testOverrideOFAC_SuspendedCloudUser_Unsuspends() {
        User suspendedUser = new User();
        suspendedUser.setUserId(12345);
        suspendedUser.setUserStatus("SUSPENDED");
        suspendedUser.setLegacyUser(false);

        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .id(100)
                .userId(12345)
                .build();
        
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(existingStatus);
        when(userService.getUserById(12345)).thenReturn(suspendedUser);

        resource.overrideOFAC(securityContext, 12345, testOfacStatus);

        verify(userService).unsuspendUser(12345);
        verify(userService).activateSSOUser(suspendedUser);
    }

    @Test
    public void testOverrideOFAC_SuspendedLegacyUser_UsesLegacyService() {
        User legacyUser = new User();
        legacyUser.setUserId(12345);
        legacyUser.setLegacyUserId(54321);
        legacyUser.setUserStatus("SUSPENDED");
        legacyUser.setLegacyUser(true);

        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .id(100)
                .userId(12345)
                .build();
        
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(existingStatus);
        when(userService.getUserById(12345)).thenReturn(legacyUser);

        resource.overrideOFAC(securityContext, 12345, testOfacStatus);

        verify(ptuiUserService).unsuspend(54321);
    }

    @Test
    public void testOverrideOFAC_StagedUser_SendsEmail() {
        User stagedUser = new User();
        stagedUser.setUserId(12345);
        stagedUser.setUserStatus("STAGED");
        stagedUser.setLegacyUser(false);

        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .id(100)
                .userId(12345)
                .build();
        
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(existingStatus);
        when(userService.getUserById(12345)).thenReturn(stagedUser);

        resource.overrideOFAC(securityContext, 12345, testOfacStatus);

        verify(userService).sendActivationEmail(stagedUser, false);
    }

    // ==================== POST recheckOFAC Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testRecheckOFAC_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        resource.recheckOFAC(securityContext, 12345, testOfacStatus);
    }

    @Test(expected = WebApplicationException.class)
    public void testRecheckOFAC_NonInttraUser_ThrowsForbidden() {
        when(securityContext.getUserPrincipal()).thenReturn(nonInttraPrincipal);
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(testOfacStatus);

        resource.recheckOFAC(securityContext, 12345, testOfacStatus);
    }

    @Test
    public void testRecheckOFAC_Success() {
        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .id(100)
                .userId(12345)
                .build();
        
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(existingStatus);
        when(userService.getUserById(12345)).thenReturn(testUser);

        resource.recheckOFAC(securityContext, 12345, testOfacStatus);

        verify(userService).checkOFACHit(eq(testUser), eq("999"));
        verify(userService).activateSSOUser(testUser);
    }

    // ==================== POST rejectUser Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testRejectUser_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        resource.rejectUser(securityContext, 12345, testOfacStatus);
    }

    @Test(expected = WebApplicationException.class)
    public void testRejectUser_NullStatus_ThrowsBadRequest() {
        resource.rejectUser(securityContext, 12345, null);
    }

    @Test(expected = WebApplicationException.class)
    public void testRejectUser_NonInttraUser_ThrowsForbidden() {
        when(securityContext.getUserPrincipal()).thenReturn(nonInttraPrincipal);
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(testOfacStatus);
        when(userService.getUserById(12345)).thenReturn(testUser);

        resource.rejectUser(securityContext, 12345, testOfacStatus);
    }

    @Test
    public void testRejectUser_Success() {
        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .id(100)
                .userId(12345)
                .build();
        
        when(persistenceLayer.getUserOfacStatusById(100)).thenReturn(existingStatus);
        when(userService.getUserById(12345)).thenReturn(testUser);

        resource.rejectUser(securityContext, 12345, testOfacStatus);

        assertEquals(OfacStatusType.USER_DENIED, testOfacStatus.getOfacStatus());
        verify(persistenceLayer).updateUserOfacStatus(testOfacStatus);
        verify(userService).updateUser(eq(testUser), any(User.class));
    }

    // ==================== Verification Tests ====================

    @Test
    public void testE2ProxyMessage_IsCorrect() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        try {
            resource.overrideOFAC(securityContext, 12345, testOfacStatus);
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals("Access Denied", e.getMessage());
        }
    }

    @Test
    public void testInttraCompanyIdConstant() {
        assertEquals(1000, UserOfacResource.INTTRA_COMPANY_ID);
    }
}
