package com.inttra.mercury.shipment.controller;

import com.inttra.mercury.exception.MercurySecurityException;
import com.inttra.mercury.exception.MercurySecurityException.MER_SEC_EX;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response;
import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the SecurityExceptionMapper class
 *
 */
@RunWith(JMockit.class)
public class SecurityExceptionMapperTest {

    public SecurityExceptionMapperTest() {
    }

    /**
     * Test of toResponse method, of class SecurityExceptionMapper.
     * unauthorized
     *
     * @param httpServletRequest mock object
     */
    @Test
    public void testToResponseUnauthorized(@Mocked HttpServletRequest httpServletRequest) {
        System.out.println("testToResponseUnauthorized");
        MercurySecurityException exception = new MercurySecurityException(MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED);
        SecurityExceptionMapper instance = new SecurityExceptionMapper();
        Deencapsulation.setField(instance, "httpServletRequest", httpServletRequest);
        Response response = instance.toResponse(exception);
        Assert.assertTrue(response.getStatus() == 401);
    }

    /**
     * Test of toResponse method, of class SecurityExceptionMapper.
     * forbidden
     *
     * @param httpServletRequest mock object
     */
    @Test
    public void testToResponseForbidden(@Mocked HttpServletRequest httpServletRequest) {
        System.out.println("testToResponseForbidden");
        MercurySecurityException exception = new MercurySecurityException(MER_SEC_EX.MERCURY_RESOURCE_FORBIDDEN);
        SecurityExceptionMapper instance = new SecurityExceptionMapper();
        Deencapsulation.setField(instance, "httpServletRequest", httpServletRequest);
        Response response = instance.toResponse(exception);
        Assert.assertTrue(response.getStatus() == 403);
    }

}
