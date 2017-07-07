/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.inttra.mercury.oceanschedules.controller;

import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 * @author rmr001
 */
@RunWith(JMockit.class)
public class AccessControlAllowablesTest {
    
    public AccessControlAllowablesTest() {
    }
    
    @Before
    public void setUp() {
    }
    
    /**
     * Test of values method, of class AccessControlAllowables.
     * success expected values present
     */
    @Test
    public void testValues() {
        System.out.println("values");
        AccessControlAllowables[] expResult = { 
            AccessControlAllowables.PREFLIGHT_REQUEST_METHOD,
            AccessControlAllowables.ALLOW_ORIGIN,
            AccessControlAllowables.ALLOW_HEADERS,
            AccessControlAllowables.ALLOW_HEADERS_VALUE,
            AccessControlAllowables.ALLOW_CREDENTIALS,
            AccessControlAllowables.ALLOW_CREDENTIALS_VALUE,
            AccessControlAllowables.ALLOW_METHODS,
            AccessControlAllowables.ALLOW_METHODS_VALUE
        };
        AccessControlAllowables[] result = AccessControlAllowables.values();
        Assert.assertArrayEquals("Expected array values do not match result ", expResult, result);
    }
}
