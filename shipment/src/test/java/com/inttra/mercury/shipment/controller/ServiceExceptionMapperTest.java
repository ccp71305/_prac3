/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.inttra.mercury.shipment.controller;

import com.inttra.mercury.shipment.exception.ShipmentServiceException;
import com.inttra.mercury.shipment.exception.ShipmentServiceException.SHIPMENT_SVC_EX;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response;
import mockit.Deencapsulation;
import mockit.Mocked;
import org.junit.Assert;
import org.junit.Test;

/**
 * Test class for the ServiceExceptionMapper class
 *
 */
public class ServiceExceptionMapperTest {

    public ServiceExceptionMapperTest() {
    }

    /**
     * Test of toResponse method, of class ServiceExceptionMapper.
     *
     * @param httpServletRequest mock object
     */
    @Test
    public void testToResponse(@Mocked HttpServletRequest httpServletRequest) {
        System.out.println("testToResponse");
        ShipmentServiceException exception = new ShipmentServiceException(SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION);
        ServiceExceptionMapper instance = new ServiceExceptionMapper();
        Deencapsulation.setField(instance, "httpServletRequest", httpServletRequest);
        Response response = instance.toResponse(exception);
        Assert.assertTrue(response.getStatus() == 500);
    }

}
