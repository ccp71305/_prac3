package com.inttra.mercury.booking.networkservices.userservice;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceCacheImplTest {

    private UserServiceImpl mockUserService;
    private ServiceCache<String, User> mockUserCache;
    private UserServiceCacheImpl userServiceCache;


    @BeforeEach
    void setUp() {
        mockUserService = mock(UserServiceImpl.class);
        mockUserCache = mock(ServiceCache.class);
        userServiceCache = new UserServiceCacheImpl(mockUserService, mockUserCache);
    }

    @Test
    void constructor_initializesSuccessfully() {
        UserServiceImpl mockUserService = mock(UserServiceImpl.class);
        ServiceCache<String, User> mockUserCache = mock(ServiceCache.class);

        UserServiceCacheImpl userServiceCache = new UserServiceCacheImpl(mockUserService, mockUserCache);

        assertNotNull(userServiceCache);
        assertEquals(mockUserService, userServiceCache.userService);
    }

    @Test
    void getUserCompanyId_returnsCompanyIdWhenLoginNameIsValid() {
        String loginName = "validUser";
        String expectedCompanyId = "COMP123";

        when(mockUserService.getUserCompanyId(loginName)).thenReturn(expectedCompanyId);

        String result = userServiceCache.getUserCompanyId(loginName);

        assertNotNull(result);
        assertEquals(expectedCompanyId, result);
        verify(mockUserService).getUserCompanyId(loginName);
    }

    @Test
    void getUserCompanyId_returnsNullWhenLoginNameIsNull() {
        String result = userServiceCache.getUserCompanyId(null);

        assertNull(result);
        verify(mockUserService).getUserCompanyId(null);
    }

    @Test
    void getUserCompanyId_returnsNullWhenLoginNameIsBlank() {
        String loginName = "   ";

        when(mockUserService.getUserCompanyId(loginName)).thenReturn(null);

        String result = userServiceCache.getUserCompanyId(loginName);

        assertNull(result);
        verify(mockUserService).getUserCompanyId(loginName);
    }

    @Test
    void getUserById_returnsUserWhenFoundInCache() {
        String userId = "USER123";
        User expectedUser = mock(User.class);

        when(mockUserCache.getValue(userId)).thenReturn(Optional.of(expectedUser));

        User result = userServiceCache.getUserById(userId);

        assertNotNull(result);
        assertEquals(expectedUser, result);
        verify(mockUserCache).getValue(userId);
    }

    @Test
    void getUserById_returnsNullWhenUserIdIsBlank() {
        String userId = "   ";

        User result = userServiceCache.getUserById(userId);

        assertNull(result);
        verify(mockUserCache, never()).getValue(anyString());
    }

    @Test
    void getUserById_returnsNullWhenUserIdIsNull() {
        User result = userServiceCache.getUserById(null);

        assertNull(result);
        verify(mockUserCache, never()).getValue(anyString());
    }

    @Test
    void getUserById_returnsNullWhenUserNotFoundInCache() {
        String userId = "USER123";

        when(mockUserCache.getValue(userId)).thenReturn(Optional.empty());

        User result = userServiceCache.getUserById(userId);

        assertNull(result);
        verify(mockUserCache).getValue(userId);
    }
}