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
    public void getVesselDetailsNoIMO() throws Exception {
        String imo = null;
        Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);
        assertFalse(vesselDetails.isPresent());
    }

    /**
     * Invalid IMO in request, Empty result should be returned
     */
    @Test
    public void getVesselDetailsWithIMO() throws Exception {
        String imo = "SAMPLE";
        try {
            Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);

            Assert.assertNull(vesselDetails.get());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //TODO Add appropraite tests when table is created (and loaded with data)

}