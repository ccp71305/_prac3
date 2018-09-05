package com.inttra.mercury.shipment.controller;

import com.inttra.mercury.shipment.exception.ShipmentRequestException;
import com.inttra.mercury.shipment.exception.ShipmentRequestException.SHIPMENT_REQ_EX;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response;
import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the RequestExceptionMapper class
 *
 */
@RunWith(JMockit.class)
public class RequestExceptionMapperTest {

    public RequestExceptionMapperTest() {
    }

    /**
     * Test of toResponse method, of class RequestExceptionMapper.
     *
     * @param httpServletRequest mock request
     */
    @Test
    public void testToResponse(@Mocked HttpServletRequest httpServletRequest) {
        System.out.println("testToResponse");
        ShipmentRequestException exception = new ShipmentRequestException(SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST);
        RequestExceptionMapper instance = new RequestExceptionMapper();
        Deencapsulation.setField(instance, "httpServletRequest", httpServletRequest);
        Response response = instance.toResponse(exception);
        Assert.assertTrue(response.getStatus() == 400);
    }

}
