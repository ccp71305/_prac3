package com.inttra.mercury.user.resources;

import com.google.common.base.Strings;
import com.inttra.mercury.user.model.ValidateResponse;
import com.inttra.mercury.user.service.UserService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

public class UserResourceTest {

    private UserService userService;
    private UserResource userResource;

    @Before
    public void setUp() throws Exception {
        userService = mock(UserService.class);
        userResource = new UserResource(userService);
    }

    @Test
    public void getInttraCompanyIdForUserLogin() {
        when(userService.getInttraCompanyIdForUserLogin(anyString())).thenReturn("1000");
        String result = userResource.getInttraCompanyIdForLogin("test");
        Assert.assertFalse(Strings.isNullOrEmpty(result));
        Assert.assertEquals(result, "1000");
    }

    @Test(expected = NotFoundException.class)
    public void getInttraCompanyIdForUserLogin_NotFound() {
        when(userService.getInttraCompanyIdForUserLogin(anyString())).thenReturn("");
        String result = userResource.getInttraCompanyIdForLogin("test");
    }

    @Test(expected = BadRequestException.class)
    public void getInttraCompanyIdForUserLogin_InvalidInput() {
        String result = userResource.getInttraCompanyIdForLogin("");
    }

    @Test
    public void validateEmailAddress() {

        String existingEmailAddress = "test@existing.com";
        String newEmailAddress = "test@new.com";
        String emailWithBlacklistedDomain = "test@10minutemail.com";

        when(userService.validateUserEmailAddress(existingEmailAddress)).thenReturn(true);
        when(userService.validateUserEmailAddress(newEmailAddress)).thenReturn(true);
        when(userService.validateUserEmailAddress(emailWithBlacklistedDomain)).thenReturn(false);

        when(userService.emailAddressExists(existingEmailAddress)).thenReturn(true);
        when(userService.emailAddressExists(newEmailAddress)).thenReturn(false);

        ValidateResponse validateResponse = userResource.validateEmailAddress(existingEmailAddress);
        Assert.assertEquals("EmailAddress", validateResponse.getPropertyToValidate());
        Assert.assertEquals(false, validateResponse.getIsValid());
        verify(userService, times(1)).validateUserEmailAddress(existingEmailAddress);
        verify(userService, times(1)).emailAddressExists(existingEmailAddress);
        verifyNoMoreInteractions(userService);

        validateResponse = userResource.validateEmailAddress(newEmailAddress);
        Assert.assertEquals("EmailAddress", validateResponse.getPropertyToValidate());
        Assert.assertEquals(true, validateResponse.getIsValid());
        verify(userService, times(1)).validateUserEmailAddress(eq(newEmailAddress));
        verify(userService, times(1)).emailAddressExists(newEmailAddress);
        verifyNoMoreInteractions(userService);

        validateResponse = userResource.validateEmailAddress(emailWithBlacklistedDomain);
        Assert.assertEquals("EmailAddress", validateResponse.getPropertyToValidate());
        Assert.assertEquals(false, validateResponse.getIsValid());
        verify(userService, times(1)).validateUserEmailAddress(eq(emailWithBlacklistedDomain));
        verifyNoMoreInteractions(userService);

    }
}
