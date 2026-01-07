package com.inttra.mercury.users.resources;

import com.google.common.cache.LoadingCache;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserLegalAgreement;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.auth.model.User;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.concurrent.ExecutionException;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/**
 * Unit test for UserLegalAgreementResource using JUnit 4 and Mockito.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class UserLegalAgreementResourceUnitTest {

    @Mock
    private UserDao userDao;

    @Mock
    private LegalAgreementDao legalAgreementDao;

    @Mock
    private PTUIUserService ptuiUserService;

    @Mock
    private UIConfigurationService uiConfigurationService;

    @Mock
    private LoadingCache<String, Integer> mockCache;

    private UserLegalAgreementResource resource;

    private User testUser;
    private PTUIUserDetails testPTUIUser;
    private LegalAgreement testLegalAgreement;

    @Before
    public void setUp() throws Exception {
        resource = new UserLegalAgreementResource(userDao, legalAgreementDao, ptuiUserService, uiConfigurationService);
        
        // Replace the cache with our mock using reflection
        Field cacheField = UserLegalAgreementResource.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(resource, mockCache);

        testUser = User.builder()
                .userId(12345)
                .loginName("testuser@example.com")
                .lastLegalAgreementId(10)
                .lastLegalAgreementDate(new Date())
                .build();

        testPTUIUser = PTUIUserDetails.builder()
                .userId(12345)
                .loginName("legacyuser@example.com")
                .lastLegalAgreementId(10)
                .lastLegalAgreementDate(new Date())
                .build();

        testLegalAgreement = LegalAgreement.builder()
                .id(15)
                .version("1.0")
                .build();

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(mockCache.get("LatestLegal")).thenReturn(15);
    }

    // ==================== POST addUserLegalAgreement Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testAddUserLegalAgreement_E2ProxyEnabled() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        
        resource.addUserLegalAgreement(12345, UserLegalAgreement.builder().build());
    }

    @Test
    public void testAddUserLegalAgreement_CloudUser_Success() {
        when(userDao.getUserById(12345)).thenReturn(testUser);
        
        UserLegalAgreement agreement = UserLegalAgreement.builder()
                .lastLegalAgreementId(15)
                .build();

        resource.addUserLegalAgreement(12345, agreement);

        verify(userDao).updateUserLegalAgreement(any(User.class));
        verify(ptuiUserService, never()).updateUserLegalAgreement(any());
    }

    @Test
    public void testAddUserLegalAgreement_LegacyUser_Success() {
        when(userDao.getUserById(12345)).thenReturn(null);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(testPTUIUser);
        
        UserLegalAgreement agreement = UserLegalAgreement.builder()
                .lastLegalAgreementId(15)
                .build();

        resource.addUserLegalAgreement(12345, agreement);

        verify(ptuiUserService).updateUserLegalAgreement(any(PTUIUserDetails.class));
        verify(userDao, never()).updateUserLegalAgreement(any());
    }

    @Test(expected = WebApplicationException.class)
    public void testAddUserLegalAgreement_UserNotFound() {
        when(userDao.getUserById(12345)).thenReturn(null);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(null);
        
        resource.addUserLegalAgreement(12345, UserLegalAgreement.builder().build());
    }

    // ==================== GET getUserLegalAgreement Tests ====================

    @Test
    public void testGetUserLegalAgreement_CloudUser_Success() {
        when(userDao.getUserById(12345)).thenReturn(testUser);

        UserLegalAgreement result = resource.getUserLegalAgreement(12345);

        assertNotNull(result);
        assertEquals(10, result.getLastLegalAgreementId());
        assertNotNull(result.getLastLegalAgreementDate());
        verify(userDao).getUserById(12345);
    }

    @Test
    public void testGetUserLegalAgreement_LegacyUser_Success() {
        when(userDao.getUserById(12345)).thenReturn(null);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(testPTUIUser);

        UserLegalAgreement result = resource.getUserLegalAgreement(12345);

        assertNotNull(result);
        assertEquals(10, result.getLastLegalAgreementId());
        verify(ptuiUserService).getUserDetailsByUserId(12345);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetUserLegalAgreement_CloudUser_NoAgreement() {
        User userWithNoAgreement = User.builder()
                .userId(12345)
                .lastLegalAgreementId(0)
                .build();
        when(userDao.getUserById(12345)).thenReturn(userWithNoAgreement);

        resource.getUserLegalAgreement(12345);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetUserLegalAgreement_LegacyUser_NoAgreement() {
        when(userDao.getUserById(12345)).thenReturn(null);
        PTUIUserDetails userWithNoAgreement = PTUIUserDetails.builder()
                .userId(12345)
                .lastLegalAgreementId(0)
                .build();
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(userWithNoAgreement);

        resource.getUserLegalAgreement(12345);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetUserLegalAgreement_UserNotFound() {
        when(userDao.getUserById(12345)).thenReturn(null);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(null);

        resource.getUserLegalAgreement(12345);
    }

    // ==================== GET validateLatestUserLegalAgreement Tests ====================

    @Test
    public void testValidateLatestUserLegalAgreement_CloudUser_Valid() throws ExecutionException {
        User userWithLatest = User.builder()
                .userId(12345)
                .lastLegalAgreementId(15)
                .build();
        when(userDao.getUserById(12345)).thenReturn(userWithLatest);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(null);

        UserLegalAgreement result = resource.validateLatestUserLegalAgreement(12345);

        assertNotNull(result);
        assertEquals(15, result.getLastLegalAgreementId());
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateLatestUserLegalAgreement_CloudUser_Outdated() throws ExecutionException {
        User userWithOld = User.builder()
                .userId(12345)
                .lastLegalAgreementId(10)
                .build();
        when(userDao.getUserById(12345)).thenReturn(userWithOld);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(null);

        resource.validateLatestUserLegalAgreement(12345);
    }

    @Test
    public void testValidateLatestUserLegalAgreement_LegacyUser_Valid() throws ExecutionException {
        PTUIUserDetails legacyWithLatest = PTUIUserDetails.builder()
                .userId(12345)
                .lastLegalAgreementId(15)
                .build();
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(legacyWithLatest);

        UserLegalAgreement result = resource.validateLatestUserLegalAgreement(12345);

        assertNotNull(result);
        assertEquals(15, result.getLastLegalAgreementId());
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateLatestUserLegalAgreement_LegacyUser_Outdated() throws ExecutionException {
        PTUIUserDetails legacyWithOld = PTUIUserDetails.builder()
                .userId(12345)
                .lastLegalAgreementId(10)
                .build();
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(legacyWithOld);

        resource.validateLatestUserLegalAgreement(12345);
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateLatestUserLegalAgreement_NoAgreement() throws ExecutionException {
        User userWithNo = User.builder()
                .userId(12345)
                .lastLegalAgreementId(0)
                .build();
        when(userDao.getUserById(12345)).thenReturn(userWithNo);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(null);

        resource.validateLatestUserLegalAgreement(12345);
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateLatestUserLegalAgreement_UserNotFound() {
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(null);
        when(userDao.getUserById(12345)).thenReturn(null);

        resource.validateLatestUserLegalAgreement(12345);
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateLatestUserLegalAgreement_CacheFailure() throws ExecutionException {
        when(mockCache.get("LatestLegal")).thenThrow(new ExecutionException(new RuntimeException("Cache error")));
        when(userDao.getUserById(12345)).thenReturn(testUser);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(null);

        resource.validateLatestUserLegalAgreement(12345);
    }

    @Test
    public void testValidateLatestUserLegalAgreement_CacheFailure_VerifyMessage() throws ExecutionException {
        when(mockCache.get("LatestLegal")).thenThrow(new ExecutionException(new RuntimeException("Cache error")));
        when(userDao.getUserById(12345)).thenReturn(testUser);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(null);

        try {
            resource.validateLatestUserLegalAgreement(12345);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), e.getResponse().getStatus());
            assertEquals("Cache Failure", e.getMessage());
        }
    }

    // ==================== Edge Cases ====================

    @Test
    public void testAddUserLegalAgreement_E2ProxyEnabled_VerifyMessage() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        try {
            resource.addUserLegalAgreement(12345, UserLegalAgreement.builder().build());
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals("Access Denied", e.getMessage());
        }
    }

    @Test
    public void testGetUserLegalAgreement_CloudUser_NoAgreement_VerifyStatus() {
        User userWithNoAgreement = User.builder()
                .userId(12345)
                .lastLegalAgreementId(0)
                .build();
        when(userDao.getUserById(12345)).thenReturn(userWithNoAgreement);

        try {
            resource.getUserLegalAgreement(12345);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testAddUserLegalAgreement_UserNotFound_VerifyStatus() {
        when(userDao.getUserById(12345)).thenReturn(null);
        when(ptuiUserService.getUserDetailsByUserId(12345)).thenReturn(null);

        try {
            resource.addUserLegalAgreement(12345, UserLegalAgreement.builder().build());
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }
}
