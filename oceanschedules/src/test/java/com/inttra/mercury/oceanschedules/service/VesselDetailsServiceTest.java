package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.domain.VesselDetails;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;

public class VesselDetailsServiceTest {

    /**
     * Vessel Details Service should always return one object
     * If request has a value for IMO, then that value will be set in the response
     * If request doesn;t have a value for IMO, then the response will have only null values
     */
    private VesselDetailsService vesselDetailsService;


    @Before
    public void setUp() throws Exception {
        vesselDetailsService = new VesselDetailsService();
    }

    /**
     * No IMO in request, 1 object returned, imo is null in response
     */
    @Test
    public void getVesselDetailsNoIMO() throws Exception {
        String imo = null;
        List<VesselDetails> result = vesselDetailsService.getVesselDetails(imo);
        assert (result.size() == 1);
        assert (result.get(0).getImo()==null);
    }

    /**
     * IMO in request, 1 object returned, all values will be null
     */
    @Test
    public void getVesselDetailsWithIMO() throws Exception {
        String imo = "SAMPLE";
        List<VesselDetails> result = vesselDetailsService.getVesselDetails(imo);
        assert (result.size() == 1);
        assert (result.get(0).getImo().equals(imo));
    }
}