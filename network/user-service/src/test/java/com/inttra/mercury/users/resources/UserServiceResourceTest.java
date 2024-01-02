package com.inttra.mercury.users.resources;

import com.google.common.base.Strings;
import com.inttra.mercury.users.service.UserService;
import jakarta.ws.rs.NotFoundException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.BadRequestException;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserServiceResourceTest {

    private UserService userService;
    private UserServiceResource userServiceResource;

    @Before
    public void setUp() throws Exception {
        userService = mock(UserService.class);
        userServiceResource = new UserServiceResource(userService);
    }

    @Test
    public void getInttraCompanyIdForUserLogin() {
        when(userService.getInttraCompanyIdForUserLogin(anyString())).thenReturn("1000");
        String result = userServiceResource.getInttraCompanyIdForLogin("test");
        Assert.assertFalse(Strings.isNullOrEmpty(result));
        Assert.assertEquals(result, "1000");
    }

    @Test(expected = NotFoundException.class)
    public void getInttraCompanyIdForUserLogin_NotFound() {
        when(userService.getInttraCompanyIdForUserLogin(anyString())).thenReturn("");
        String result = userServiceResource.getInttraCompanyIdForLogin("test");
    }

    @Test(expected = BadRequestException.class)
    public void getInttraCompanyIdForUserLogin_InvalidInput() {
        String result = userServiceResource.getInttraCompanyIdForLogin("");
    }
}
