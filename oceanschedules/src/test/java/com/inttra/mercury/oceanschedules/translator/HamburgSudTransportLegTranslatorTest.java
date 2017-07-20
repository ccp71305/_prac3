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
        Assert.assertNull("Expected null result ", sequence);
    }

    /**
     * Test of getTransportId method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransportId() {
        System.out.println("getTransportId");
        String transportId = hamburgSudTransportLegTranslator.getTransportId(null);
        Assert.assertNull("Expected null result ", transportId);
    }

    /**
     * Test of getServiceName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetServiceName() {
        System.out.println("getServiceName");
        String serviceName = hamburgSudTransportLegTranslator.getServiceName(null);
        Assert.assertNull("Expected null result ", serviceName);
    }

    /**
     * Test of getTransportType method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransportType() {
        System.out.println("getTransportType");
        String transportType = hamburgSudTransportLegTranslator.getTransportType(null);
        Assert.assertNull("Expected null result ", transportType);
    }

    /**
     * Test of getTranportName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransportName() {
        System.out.println("getTranportName");
        String transportName = hamburgSudTransportLegTranslator.getTransportName(null);
        Assert.assertNull("Expected null result ", transportName);
    }

    /**
     * Test of getConveyanceNumber method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetConveyanceNumber() {
        System.out.println("getConveyanceNumber");
        String conveyanceNumber = hamburgSudTransportLegTranslator.getConveyanceNumber(null);
        Assert.assertNull("Expected null result ", conveyanceNumber);
    }

    /**
     * Test of getDepartureUnloc method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureUnloc() {
        System.out.println("getDepartureUnloc");
        String departureUnloc = hamburgSudTransportLegTranslator.getDepartureUnloc(null);
        Assert.assertNull("Expected null result ", departureUnloc);
    }

    /**
     * Test of getDepartureCityName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCityName() {
        System.out.println("getDepartureCityName");
        String departureCityName = hamburgSudTransportLegTranslator.getDepartureCityName(null);
        Assert.assertNull("Expected null result ", departureCityName);
    }

    /**
     * Test of getDepartureCountry method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureCountry() {
        System.out.println("getDepartureCountry");
        String departureCountry = hamburgSudTransportLegTranslator.getDepartureCountry(null);
        Assert.assertNull("Expected null result ", departureCountry);
    }

    /**
     * Test of getDepartureSubdivision method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureSubdivision() {
        System.out.println("getDepartureSubdivision");
        String departureSubdivision = hamburgSudTransportLegTranslator.getDepartureSubdivision(null);
        Assert.assertNull("Expected null result ", departureSubdivision);
    }

    /**
     * Test of getDepartureTerminal method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureTerminal() {
        System.out.println("getDepartureTerminal");
        String departureTerminal = hamburgSudTransportLegTranslator.getDepartureTerminal(null);
        Assert.assertNull("Expected null result ", departureTerminal);
    }

    /**
     * Test of getDepartureDate method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetDepartureDate() {
        System.out.println("getDepartureDate");
        ZonedDateTime departureDate = hamburgSudTransportLegTranslator.getDepartureDate(null);
        Assert.assertNull("Expected null result ", departureDate);
    }

    /**
     * Test of getArrivalUnloc method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalUnloc() {
        System.out.println("getArrivalUnloc");
        String arrivalUnloc = hamburgSudTransportLegTranslator.getArrivalUnloc(null);
        Assert.assertNull("Expected null result ", arrivalUnloc);
    }

    /**
     * Test of getArrivalCityName method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCityName() {
        System.out.println("getArrivalCityName");
        String arrivalCityName = hamburgSudTransportLegTranslator.getArrivalCityName(null);
        Assert.assertNull("Expected null result ", arrivalCityName);
    }

    /**
     * Test of getArrivalCountry method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalCountry() {
        System.out.println("getArrivalCountry");
        String arrivalCountry = hamburgSudTransportLegTranslator.getArrivalCountry(null);
        Assert.assertNull("Expected null result ", arrivalCountry);
    }

    /**
     * Test of getArrivalSubdivision method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalSubdivision() {
        System.out.println("getArrivalSubdivision");
        String arrivalSubdivision = hamburgSudTransportLegTranslator.getArrivalSubdivision(null);
        Assert.assertNull("Expected null result ", arrivalSubdivision);
    }

    /**
     * Test of getArrivalTerminal method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalTerminal() {
        System.out.println("getArrivalTerminal");
        String arrivalTerminal = hamburgSudTransportLegTranslator.getArrivalTerminal(null);
        Assert.assertNull("Expected null result ", arrivalTerminal);
    }

    /**
     * Test of getArrivalDate method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetArrivalDate() {
        System.out.println("getArrivalDate");
        ZonedDateTime arrivalDate = hamburgSudTransportLegTranslator.getArrivalDate(null);
        Assert.assertNull("Expected null result ", arrivalDate);
    }

    /**
     * Test of getTransshipmentIndicator method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransshipmentIndicator() {
        System.out.println("getTransshipmentIndicator");
        String transshipmentIndicator = hamburgSudTransportLegTranslator.getTransshipmentIndicator(null);
        Assert.assertNull("Expected null result ", transshipmentIndicator);
    }

    /**
     * Test of getTransitDuration method, of class HamburgSudTransportLegTranslator.
     */
    @Test
    public void testGetTransitDuration() {
        System.out.println("getTransitDuration");
        Integer transitDuration = hamburgSudTransportLegTranslator.getTransitDuration(null);
        Assert.assertNull("Expected null result ", transitDuration);
    }
    
}
