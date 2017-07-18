/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.inttra.mercury.oceanschedules.translator;

import org.junit.Before;
import org.junit.Test;

/**
 *
 * @author rmr001
 */
public class HamburgSudTransportLegTranslatorTest {
    
    private HamburgSudTransportLegTranslatorMockUp hamburgSudTransportLegTranslatorMockUp;
    private HamburgSudTransportLegTranslator hamburgSudTransportLegTranslator;
    
    public HamburgSudTransportLegTranslatorTest() {
    }
    
    @Before
    public void setUp() {
        hamburgSudTransportLegTranslator = new HamburgSudTransportLegTranslator();
        hamburgSudTransportLegTranslatorMockUp = new HamburgSudTransportLegTranslatorMockUp();
    }
    
    /**
     * Test of getSequence method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetSequence() throws UnsupportedOperationException {
        System.out.println("getSequence");
        hamburgSudTransportLegTranslator.getSequence(null);
    }

    /**
     * Test of getTransportId method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetTransportId() throws UnsupportedOperationException {
        System.out.println("getTransportId");
        hamburgSudTransportLegTranslator.getTransportId(null);
    }

    /**
     * Test of getServiceName method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetServiceName() throws UnsupportedOperationException {
        System.out.println("getServiceName");
        hamburgSudTransportLegTranslator.getServiceName(null);
    }

    /**
     * Test of getTransportType method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetTransportType() throws UnsupportedOperationException {
        System.out.println("getTransportType");
        hamburgSudTransportLegTranslator.getTransportType(null);
    }

    /**
     * Test of getTranportName method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetTransportName() throws UnsupportedOperationException {
        System.out.println("getTranportName");
        hamburgSudTransportLegTranslator.getTransportName(null);
    }

    /**
     * Test of getConveyanceNumber method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetConveyanceNumber() throws UnsupportedOperationException {
        System.out.println("getConveyanceNumber");
        hamburgSudTransportLegTranslator.getConveyanceNumber(null);
    }

    /**
     * Test of getDepartureUnloc method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDepartureUnloc() throws UnsupportedOperationException {
        System.out.println("getDepartureUnloc");
        hamburgSudTransportLegTranslator.getDepartureUnloc(null);
    }

    /**
     * Test of getDepartureCityName method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDepartureCityName() throws UnsupportedOperationException {
        System.out.println("getDepartureCityName");
        hamburgSudTransportLegTranslator.getDepartureCityName(null);
    }

    /**
     * Test of getDepartureCountry method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDepartureCountry() throws UnsupportedOperationException {
        System.out.println("getDepartureCountry");
        hamburgSudTransportLegTranslator.getDepartureCountry(null);
    }

    /**
     * Test of getDepartureSubdivision method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDepartureSubdivision() throws UnsupportedOperationException {
        System.out.println("getDepartureSubdivision");
        hamburgSudTransportLegTranslator.getDepartureSubdivision(null);
    }

    /**
     * Test of getDepartureTerminal method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDepartureTerminal() throws UnsupportedOperationException {
        System.out.println("getDepartureTerminal");
        hamburgSudTransportLegTranslator.getDepartureTerminal(null);
    }

    /**
     * Test of getDepartureDate method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetDepartureDate() throws UnsupportedOperationException {
        System.out.println("getDepartureDate");
        hamburgSudTransportLegTranslator.getDepartureDate(null);
    }

    /**
     * Test of getArrivalUnloc method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetArrivalUnloc() throws UnsupportedOperationException {
        System.out.println("getArrivalUnloc");
        hamburgSudTransportLegTranslator.getArrivalUnloc(null);
    }

    /**
     * Test of getArrivalCityName method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetArrivalCityName() throws UnsupportedOperationException {
        System.out.println("getArrivalCityName");
        hamburgSudTransportLegTranslator.getArrivalCityName(null);
    }

    /**
     * Test of getArrivalCountry method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetArrivalCountry() throws UnsupportedOperationException {
        System.out.println("getArrivalCountry");
        hamburgSudTransportLegTranslator.getArrivalCountry(null);
    }

    /**
     * Test of getArrivalSubdivision method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetArrivalSubdivision() throws UnsupportedOperationException {
        System.out.println("getArrivalSubdivision");
        hamburgSudTransportLegTranslator.getArrivalSubdivision(null);
    }

    /**
     * Test of getArrivalTerminal method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetArrivalTerminal() throws UnsupportedOperationException {
        System.out.println("getArrivalTerminal");
        hamburgSudTransportLegTranslator.getArrivalTerminal(null);
    }

    /**
     * Test of getArrivalDate method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetArrivalDate() throws UnsupportedOperationException {
        System.out.println("getArrivalDate");
        hamburgSudTransportLegTranslator.getArrivalDate(null);
    }

    /**
     * Test of getTransshipmentIndicator method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetTransshipmentIndicator() throws UnsupportedOperationException {
        System.out.println("getTransshipmentIndicator");
        hamburgSudTransportLegTranslator.getTransshipmentIndicator(null);
    }

    /**
     * Test of getTransitDuration method, of class HamburgSudTransportLegTranslator.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetTransitDuration() throws UnsupportedOperationException {
        System.out.println("getTransitDuration");
        hamburgSudTransportLegTranslator.getTransitDuration(null);
    }
    
}
