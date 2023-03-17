package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.SNSConfig;
import com.inttra.mercury.oceanschedules.model.CutoffOffset;
import com.inttra.mercury.oceanschedules.util.sns.SNSClient;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


public class OSProcessServiceTest {

    private static final String STAGING_TOPIC = "stagingArn";
    private static final String LOADER_TOPIC = "loaderArn";
    private static final String OUTBOUND_TOPIC = "outboundArn";
    private static final String uuid = "UUID";

    private static final Set<String> scacsSet1 = new HashSet<>(Arrays.asList("SCAC1", "SCAC2"));
    private static final Set<String> scacsSet2 = new HashSet<>(Arrays.asList("SCAC1", "SCAC2", "SCAC3"));

    private OSProcessService osProcessService;

    @Mocked
    private SNSClient snsClient;

    @Mocked
    private CarrierService carrierService;

    @Before
    public void setUp() {
        new MockUp<UUID>() {
            @Mock
            public String toString() {
                return uuid;
            }
        };
        new MockUp<CarrierService>() {
            @Mock
            Set<String> getCarrierScacCodesByEdiData() {
                return scacsSet1;
            }
        };
        new MockUp<SNSClient>() {
            @Mock
            void sendMessage(String target, String content) {
                return;
            }
        };
        SNSConfig snsConfig = new SNSConfig();
        snsConfig.setOceanSchedulesStagingArn(STAGING_TOPIC);
        snsConfig.setOceanSchedulesLoaderArn(LOADER_TOPIC);
        snsConfig.setOceanSchedulesOutboundArn(OUTBOUND_TOPIC);
        OceanSchedulesConfig oceanSchedulesConfig = new OceanSchedulesConfig();
        oceanSchedulesConfig.setSNSConfig(snsConfig);
        osProcessService = new OSProcessService(carrierService, snsClient, oceanSchedulesConfig);
    }

    /**
     * Test startStating - valid
     */
    @Test
    public void testValidStartStaging() {
        String expectedResult = "Successfully submitted message to SNS";
        List<Map> result = osProcessService.startStaging(new ArrayList<>(scacsSet1));
        assertEquals(2, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    /**
     * Test startStating - failed
     */
    @Test
    public void testFailedStartStaging() {
        String expectedResult = "Failed submission to SNS";
        new MockUp<SNSClient>() {
            @Mock
            void sendMessage(String target, String content) {
                throw new RuntimeException("Mocked error");
            }
        };
        List<Map> result = osProcessService.startStaging(new ArrayList<>(scacsSet1));
        assertEquals(2, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }






    /**
     * Test purgeData - Valid processing
     */
    @Test
    public void testPurgeData() {
        String scac = "SCAC";
        Map<String, String> s3Result = new HashMap<>();
        s3Result.put("s3", "passed");
        Map<String, String> esResult = new HashMap<>();
        esResult.put("es", "passed");
        Map<String, String> result = new HashMap<>();
        result.putAll(s3Result);
        result.putAll(esResult);
        List<Map> expectedResults = Arrays.asList(result);

        new Expectations() {{
            carrierService.purgeS3Data(scac);
            result = s3Result;

            carrierService.purgeElasticSearchData(scac);
            result = esResult;
        }};
        List<Map> actualResults = osProcessService.purgeData(scac);
        assertEquals(expectedResults, actualResults);

    }

}