package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.model.VesselDetails;
import com.inttra.mercury.oceanschedules.persistence.vesselDetails.ScheduleVesselDetailsDao;
import com.inttra.mercury.oceanschedules.persistence.vesselDetails.ScheduleVesselDetailsMapper;
import com.inttra.mercury.oceanschedules.persistence.vesselDetails.model.ScheduleVesselDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class VesselDetailsServiceTest {

    /**
     * Vessel Details Service should always return one object
     * If request has a value for IMO, then that value will be set in the response
     * If request doesn't have a value for IMO, then the response will have only null values
     */
    private VesselDetailsService vesselDetailsService;

    @Mock
    private ScheduleVesselDetailsMapper mockVesselDetailsMapper;

    @BeforeEach
    public void setUp() {
        vesselDetailsService = new VesselDetailsService(new ScheduleVesselDetailsDao(mockVesselDetailsMapper));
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
     * Whitespace as imo, expect empty list returned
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
         Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);
         assertFalse(vesselDetails.isPresent());
    }

    /**
     * Valid IMO in request, Vessel details object should be returned
     */
    @Test
    public void getVesselDetailsWithValidIMO() throws Exception {
        String imo = "9228564";
        // CASE : make sure data exists
        when(mockVesselDetailsMapper.select("9228564"))
                .thenReturn(ScheduleVesselDetails.builder()
                        .vesselName("Lobivia")
                        .imoNumber("9228564")
                        .operator("MSK")
                        .callSign("FCT82790VQ")
                        .flagName("Liberia")
                        .yearBuilt("2001")
                        .groupBeneficialOwner("2078")
                        .teuCount(23652)
                        .grossTonnage(23652)
                        .length(188.000f)
                        .breadth(30.00f)
                        .registeredOwner("MSK")
                        .build()
                );
        Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);
        assertTrue(vesselDetails.isPresent());
    }

    /**
     * Valid IMO in request, with trailing space,
     * Vessel details object should be returned
     */
    @Test
    public void getVesselDetailsWithTrailSpaceValidIMO() throws Exception {
        // CASE : make sure data exists
        when(mockVesselDetailsMapper.select("9228563"))
                .thenReturn(ScheduleVesselDetails.builder()
                        .vesselName("Lobivia")
                        .imoNumber("9228564")
                        .operator("MSK")
                        .callSign("FCT82790VQ")
                        .flagName("Liberia")
                        .yearBuilt("2001")
                        .groupBeneficialOwner("2078")
                        .teuCount(23652)
                        .grossTonnage(23652)
                        .length(188.000f)
                        .breadth(30.00f)
                        .registeredOwner("MSK")
                        .build()
                );
        String imo = "9228563 ";
        Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);

        assertTrue(vesselDetails.isPresent());
    }

    /**
     * Valid IMO in request, with leading space,
     * Vessel details object should be returned
     */
    @Test
    public void getVesselDetailsWithLeadSpaceValidIMO() throws Exception {
        // CASE : make sure data exists
        when(mockVesselDetailsMapper.select("9228562"))
                .thenReturn(ScheduleVesselDetails.builder()
                        .vesselName("Lobivia")
                        .imoNumber("9228564")
                        .operator("MSK")
                        .callSign("FCT82790VQ")
                        .flagName("Liberia")
                        .yearBuilt("2001")
                        .groupBeneficialOwner("2078")
                        .teuCount(23652)
                        .grossTonnage(23652)
                        .length(188.000f)
                        .breadth(30.00f)
                        .registeredOwner("MSK")
                        .build()
                );
        String imo = " 9228562";
        Optional<VesselDetails> vesselDetails = vesselDetailsService.getVesselDetails(imo);
        assertTrue(vesselDetails.isPresent());
    }
}