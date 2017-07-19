package com.inttra.mercury.oceanschedules.translator;

import java.time.ZonedDateTime;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for HamburgSudTransportLegTranslator
 * 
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
    @Test
    public void testGetSequence() {
        System.out.println("getSequence");
        Integer sequence = hamburgSudTransportLegTranslator.getSequence(null);
        Assert.assertEquals("Expected null result ", null, sequence);
    }

    /**
     * Test of getTransportId method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransportId() {
        System.out.println("getTransportId");
        String transportId = hamburgSudTransportLegTranslator.getTransportId(null);
        Assert.assertEquals("Expected null result ", null, transportId);
    }

    /**
     * Test of getServiceName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetServiceName() {
        System.out.println("getServiceName");
        String serviceName = hamburgSudTransportLegTranslator.getServiceName(null);
        Assert.assertEquals("Expected null result ", null, serviceName);
    }

    /**
     * Test of getTransportType method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransportType() {
        System.out.println("getTransportType");
        String transportType = hamburgSudTransportLegTranslator.getTransportType(null);
        Assert.assertEquals("Expected null result ", null, transportType);
    }

    /**
     * Test of getTranportName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransportName() {
        System.out.println("getTranportName");
        String transportName = hamburgSudTransportLegTranslator.getTransportName(null);
        Assert.assertEquals("Expected null result ", null, transportName);
    }

    /**
     * Test of getConveyanceNumber method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetConveyanceNumber() {
        System.out.println("getConveyanceNumber");
        String conveyanceNumber = hamburgSudTransportLegTranslator.getConveyanceNumber(null);
        Assert.assertEquals("Expected null result ", null, conveyanceNumber);
    }

    /**
     * Test of getDepartureUnloc method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureUnloc() {
        System.out.println("getDepartureUnloc");
        String departureUnloc = hamburgSudTransportLegTranslator.getDepartureUnloc(null);
        Assert.assertEquals("Expected null result ", null, departureUnloc);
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
    @Test
    public void testGetDepartureDate() {
        System.out.println("getDepartureDate");
        ZonedDateTime departureDate = hamburgSudTransportLegTranslator.getDepartureDate(null);
        Assert.assertEquals("Expected null result ", null, departureDate);
    }

    /**
     * Test of getArrivalUnloc method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalUnloc() {
        System.out.println("getArrivalUnloc");
        String arrivalUnloc = hamburgSudTransportLegTranslator.getArrivalUnloc(null);
        Assert.assertEquals("Expected null result ", null, arrivalUnloc);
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
    @Test
    public void testGetArrivalDate() {
        System.out.println("getArrivalDate");
        ZonedDateTime arrivalDate = hamburgSudTransportLegTranslator.getArrivalDate(null);
        Assert.assertEquals("Expected null result ", null, arrivalDate);
    }

    /**
     * Test of getTransshipmentIndicator method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransshipmentIndicator() {
        System.out.println("getTransshipmentIndicator");
        String transshipmentIndicator = hamburgSudTransportLegTranslator.getTransshipmentIndicator(null);
        Assert.assertEquals("Expected null result ", null, transshipmentIndicator);
    }

    /**
     * Test of getTransitDuration method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransitDuration() {
        System.out.println("getTransitDuration");
        Integer transitDuration = hamburgSudTransportLegTranslator.getTransitDuration(null);
        Assert.assertEquals("Expected null result ", null, transitDuration);
    }
    
}
