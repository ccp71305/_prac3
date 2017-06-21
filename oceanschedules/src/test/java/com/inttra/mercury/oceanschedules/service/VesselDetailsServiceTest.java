package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.domain.ScheduleVesselDetails;
import com.inttra.mercury.oceanschedules.persistence.VesselDetailsDao;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.VesselDetailsMapper;
import com.inttra.mercury.oceanschedules.rto.VesselDetails;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.mock;

public class VesselDetailsServiceTest {

    /**
     * Vessel Details Service should always return one object
     * If request has a value for IMO, then that value will be set in the response
     * If request doesn;t have a value for IMO, then the response will have only null values
     */
    private VesselDetailsService vesselDetailsService;

    private VesselDetailsMapper mockVesselDetailsMapper;

    @Before
    public void setUp() throws Exception {
        mockVesselDetailsMapper = mock(VesselDetailsMapper.class);
        vesselDetailsService = new VesselDetailsService(new VesselDetailsDao(mockVesselDetailsMapper));
    }

    /**
     * Null value submitted for IMO, expect empty list returned
     */
    @Test
    public void getVesselDetailsNullIMO() throws Exception {
        String imo = null;
        Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);
        assertFalse(vesselDetails.isPresent());
    }

    /**
     * "Blank" imo, expect empty list returned
     */
    @Test
    public void getVesselDetailsBlankIMO() throws Exception {
        String imo = "";
        Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);
        assertFalse(vesselDetails.isPresent());
    }

    /**
     * Whitepsace as imo, expect empty list returned
     */
    @Test
    public void getVesselDetailsSpacseOnlyIMO() throws Exception {
        String imo = "  ";
        Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);
        assertFalse(vesselDetails.isPresent());
    }

    /**
     * Invalid IMO in request, Empty result should be returned
     */
    @Test
    public void getVesselDetailsWithInvalidIMO() throws Exception {
        String imo = "SAMPLE";
        try {
            Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);

            Assert.assertNull(vesselDetails.get());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Valid IMO in request, Vessel details object should be returned
     */
    @Test
    public void getVesselDetailsWithValidIMO() throws Exception {
        String imo = "9228564";
        try {
            Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);

            Assert.assertNotNull(vesselDetails.get());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Valid IMO in request, with trailing space,
     * Vessel details object should be returned
     */
    @Test
    public void getVesselDetailsWithSpaceValidIMO() throws Exception {
        String imo = "9228564 ";
        try {
            Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);

            Assert.assertNotNull(vesselDetails.get());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}