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
        
    }

    /**
     * Test of getVesselName method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetVesselName() {
        System.out.println("getVesselName");
        
    }

    /**
     * Test of getVoyageNumber method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetVoyageNumber() {
        System.out.println("getVoyageNumber");
        
    }

    /**
     * Test of getImoNumber method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetImoNumber() {
        System.out.println("getImoNumber");
        
    }

    /**
     * Test of getOriginUnloc method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginUnloc() {
        System.out.println("getOriginUnloc");
        
    }

    /**
     * Test of getOriginCountry method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginCountry() {
        System.out.println("getOriginCountry");
        
    }

    /**
     * Test of getOriginCityName method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginCityName() {
        System.out.println("getOriginCityName");
        
    }

    /**
     * Test of getOriginSubdivision method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginSubdivision() {
        System.out.println("getOriginSubdivision");
       
    }

    /**
     * Test of getOriginTerminal method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginTerminal() {
        System.out.println("getOriginTerminal");
        
    }

    /**
     * Test of getDestinationUnloc method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationUnloc() {
        System.out.println("getDestinationUnloc");
        
    }

    /**
     * Test of getDestinationCountry method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationCountry() {
        System.out.println("getDestinationCountry");
        
    }

    /**
     * Test of getDestinationSubdivision method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationSubdivision() {
        System.out.println("getDestinationSubdivision");
        
    }

    /**
     * Test of getDestinationCityName method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationCityName() {
        System.out.println("getDestinationCityName");
        
    }

    /**
     * Test of getDestinationTerminal method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationTerminal() {
        System.out.println("getDestinationTerminal");
        
    }

    /**
     * Test of getOriginDepartureDate method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetOriginDepartureDate() {
        System.out.println("getOriginDepartureDate");
        
    }

    /**
     * Test of getDestinationArrivalDate method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetDestinationArrivalDate() {
        System.out.println("getDestinationArrivalDate");
        
    }

    /**
     * Test of getTerminalCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetTerminalCutoff() {
        System.out.println("getTerminalCutoff");
       
    }

    /**
     * Test of getBkCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetBkCutoff() {
        System.out.println("getBkCutoff");
        
    }

    /**
     * Test of getSiCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetSiCutoff() {
        System.out.println("getSiCutoff");
        
    }

    /**
     * Test of getHazBkCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetHazBkCutoff() {
        System.out.println("getHazBkCutoff");
        
    }

    /**
     * Test of getVgmCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetVgmCutoff() {
        System.out.println("getVgmCutoff");
        
    }

    /**
     * Test of getReeferCutoff method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetReeferCutoff() {
        System.out.println("getReeferCutoff");
        
    }

    /**
     * Test of getTotalDuration method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetTotalDuration() {
        System.out.println("getTotalDuration");
        
    }

    /**
     * Test of getTransportLegs method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetTransportLegs() {
        System.out.println("getTransportLegs");
        
    }

    /**
     * Test of getTransportLegTranslator method, of class DefaultScheduleTranslator.
     * success
     */
    @Test
    public void testGetTransportLegTranslator() {
        System.out.println("getTransportLegTranslator");
        
    }
    
}
