package com.inttra.mercury.shipment.controller;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response;
import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the UnrecognizedPropertyExceptionMapper class
 *
 */
@RunWith(JMockit.class)
public class UnrecognizedPropertyExceptionMapperTest {

    public UnrecognizedPropertyExceptionMapperTest() {
    }

    /**
     * Test of toResponse method, of class UnrecognizedPropertyExceptionMapper.
     *
     * @param httpServletRequest mock object
     * @param exception mock object
     */
    @Test
    public void testToResponse(@Mocked HttpServletRequest httpServletRequest,
            @Mocked UnrecognizedPropertyException exception) {
        System.out.println("testToResponse");
        UnrecognizedPropertyExceptionMapper instance = new UnrecognizedPropertyExceptionMapper();
        Deencapsulation.setField(instance, "httpServletRequest", httpServletRequest);
        Response response = instance.toResponse(exception);
        Assert.assertTrue(response.getStatus() == 400);
    }

}
