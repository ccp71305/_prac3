package com.inttra.mercury.oceanschedules.translator;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * test class for DefaultScheduleTranslator
 * 
 */
public class DefaultScheduleTranslatorTest {
    
    private ScheduleTranslatorMockUp scheduleTranslatorMockUp;
    private DefaultScheduleTranslator defaultScheduleTranslator;
    private ObjectMapper objectMapper;
    
    public DefaultScheduleTranslatorTest() {
    }
    
    @Before
    public void setUp() {
        defaultScheduleTranslator = new DefaultScheduleTranslator();
        scheduleTranslatorMockUp = new ScheduleTranslatorMockUp();
        scheduleTranslatorMockUp.getObjectMapper();
    }
    
    /**
     * Test of getScac method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetScac() {
        System.out.println("getScac");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.getElasticPayloadHitJsonFilePath()), Map.class);
            String scac = defaultScheduleTranslator.getScac(elasticScheduleHit);
            Assert.assertEquals("Expected scac code with populated carrier id = 12", "12", scac);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getCarrierName method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetCarrierName() {
        System.out.println("getCarrierName");
        System.out.println("getScac");
        try {
            Map elasticScheduleHit = objectMapper.readValue(new File(scheduleTranslatorMockUp.getElasticPayloadHitJsonFilePath()), Map.class);
            String carrierName = defaultScheduleTranslator.getCarrierName(elasticScheduleHit);
            Assert.assertEquals("Expected carrier name = ANL CONTAINER LINE", "ANL CONTAINER LINE", carrierName);
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }

    /**
     * Test of getServiceName method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetServiceName() {
        System.out.println("getServiceName");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getServiceName(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getVesselName method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetVesselName() {
        System.out.println("getVesselName");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getVesselName(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getVoyageNumber method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetVoyageNumber() {
        System.out.println("getVoyageNumber");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getVoyageNumber(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getImoNumber method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetImoNumber() {
        System.out.println("getImoNumber");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getImoNumber(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOriginUnloc method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginUnloc() {
        System.out.println("getOriginUnloc");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getOriginUnloc(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOriginCountry method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginCountry() {
        System.out.println("getOriginCountry");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getOriginCountry(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOriginCityName method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginCityName() {
        System.out.println("getOriginCityName");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getOriginCityName(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOriginSubdivision method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginSubdivision() {
        System.out.println("getOriginSubdivision");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getOriginSubdivision(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOriginTerminal method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginTerminal() {
        System.out.println("getOriginTerminal");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getOriginTerminal(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDestinationUnloc method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationUnloc() {
        System.out.println("getDestinationUnloc");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getDestinationUnloc(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDestinationCountry method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationCountry() {
        System.out.println("getDestinationCountry");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getDestinationCountry(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDestinationSubdivision method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationSubdivision() {
        System.out.println("getDestinationSubdivision");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getDestinationSubdivision(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDestinationCityName method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationCityName() {
        System.out.println("getDestinationCityName");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getDestinationCityName(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDestinationTerminal method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationTerminal() {
        System.out.println("getDestinationTerminal");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        String expResult = "";
        String result = instance.getDestinationTerminal(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOriginDepartureDate method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginDepartureDate() {
        System.out.println("getOriginDepartureDate");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        ZonedDateTime expResult = null;
        ZonedDateTime result = instance.getOriginDepartureDate(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDestinationArrivalDate method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationArrivalDate() {
        System.out.println("getDestinationArrivalDate");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        ZonedDateTime expResult = null;
        ZonedDateTime result = instance.getDestinationArrivalDate(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTerminalCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetTerminalCutoff() {
        System.out.println("getTerminalCutoff");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        ZonedDateTime expResult = null;
        ZonedDateTime result = instance.getTerminalCutoff(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getBkCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetBkCutoff() {
        System.out.println("getBkCutoff");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        ZonedDateTime expResult = null;
        ZonedDateTime result = instance.getBkCutoff(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getSiCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetSiCutoff() {
        System.out.println("getSiCutoff");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        ZonedDateTime expResult = null;
        ZonedDateTime result = instance.getSiCutoff(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getHazBkCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetHazBkCutoff() {
        System.out.println("getHazBkCutoff");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        ZonedDateTime expResult = null;
        ZonedDateTime result = instance.getHazBkCutoff(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getVgmCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetVgmCutoff() {
        System.out.println("getVgmCutoff");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        ZonedDateTime expResult = null;
        ZonedDateTime result = instance.getVgmCutoff(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getReeferCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetReeferCutoff() {
        System.out.println("getReeferCutoff");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        ZonedDateTime expResult = null;
        ZonedDateTime result = instance.getReeferCutoff(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTotalDuration method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetTotalDuration() {
        System.out.println("getTotalDuration");
        Map scheduleDataHit = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        int expResult = 0;
        int result = instance.getTotalDuration(scheduleDataHit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTransportLegs method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetTransportLegs() {
        System.out.println("getTransportLegs");
        Map object = null;
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        List<Map> expResult = null;
        List<Map> result = instance.getTransportLegs(object);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTransportLegTranslator method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetTransportLegTranslator() {
        System.out.println("getTransportLegTranslator");
        DefaultScheduleTranslator instance = new DefaultScheduleTranslator();
        TransportLegTranslator expResult = null;
        TransportLegTranslator result = instance.getTransportLegTranslator();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
