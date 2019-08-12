package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.SNSConfig;
import com.inttra.mercury.oceanschedules.model.CutoffOffset;
import com.inttra.mercury.oceanschedules.util.sns.SNSClient;
import com.inttra.mercury.oceanschedules.util.sns.model.MetaData;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;


@RunWith(JMockit.class)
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
     * Test startLoader - valid
     */
    @Test
    public void testValidStartLoader() {
        String scac = "SCAC1";
        String expectedResult = "Successfully submitted message to SNS";
        MetaData metaData = Deencapsulation.invoke(osProcessService,
                "createMetaDataByScac",
                new Class[]{String.class},
                scac);
        List<Map> result = osProcessService.startLoader(metaData);
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    /**
     * Test startLoader - Invalid Scac Code
     */
    @Test
    public void testInvalidScacStartLoader() {
        String expectedResult = Deencapsulation.getField(osProcessService, "INVALID_SCAC_FAILURE");
        String scac = "SCAC";
        MetaData metaData = Deencapsulation.invoke(osProcessService,
                "createMetaDataByScac",
                new Class[]{String.class},
                scac);
        List<Map> result = osProcessService.startLoader(metaData);
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    /**
     * Test startLoader - Null Scac Code
     */
    @Test
    public void testNullScacStartLoader() {
        String expectedResult = Deencapsulation.getField(osProcessService, "EMPTY_SCAC_FAILURE");
        String scac = "SCAC";
        MetaData metaData = Deencapsulation.invoke(osProcessService,
                "createMetaDataByScac",
                new Class[]{String.class},
                scac);
        metaData.getProjections().put("scac", null);
        List<Map> result = osProcessService.startLoader(metaData);
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }


    /**
     * Test validating list of scac codes
     */
    @Test
    public void testVvalidateOrGetScacCodeList() {
        Map<String, Boolean> scacCodeStatus = Deencapsulation.invoke(osProcessService,
                "validateOrGetScacCodeList",
                new Class[]{List.class},
                new ArrayList<>(scacsSet2));
        AtomicInteger trueCnt = new AtomicInteger(0);
        AtomicInteger falseCnt = new AtomicInteger(0);
        scacCodeStatus.entrySet().forEach( entry -> {
            if (entry.getValue()) {
                trueCnt.incrementAndGet();
            } else {
                falseCnt.incrementAndGet();
            }
        });
        assertEquals(2, trueCnt.get());
        assertEquals(1, falseCnt.get());
    }

    /**
     * Test validate individual scac code
     */
    @Test
    public void testScacCodeIsValid() {
        boolean result = Deencapsulation.invoke(osProcessService,
                "scacCodeIsValid",
                new Class[]{String.class, Set.class},
                "SCAC1", new HashSet<>(scacsSet1));
        assertTrue(result);

        result = Deencapsulation.invoke(osProcessService,
                "scacCodeIsValid",
                new Class[]{String.class, Set.class},
                "SCAC4", new HashSet<>(scacsSet1));
        assertFalse(result);
    }

    /**
     * Test build meta data
     */
    @Test
    public void testBuildMetaData() {
        String scac = "SCAC";
        String uuid = "AAAA";
        new MockUp<UUID>() {
            @Mock
            public String toString() {
                return uuid;
            }
        };
        MetaData metaData = Deencapsulation.invoke(osProcessService,
                "createMetaDataByScac",
                new Class[]{String.class},
                scac);
        assertEquals(uuid, metaData.getWorkflowId());
        assertEquals(scac, metaData.getProjections().get("scac"));
    }

    /**
     * Test startStagingProcess - successful submission
     */
    @Test
    public void testValidStartStagingProcess() throws Exception {
        String scac = "SCAC";
        String topic = "ARN";
        Deencapsulation.invoke(osProcessService,
                "sendSnsMessageByScac",
                new Class[]{String.class, String.class},
                scac, topic);


        new Verifications() {{
            snsClient.sendMessage(anyString, anyString);
        }};
    }

    /**
     * Test startStagingProcess - SNS failed submission
     */
    @Test(expected = RuntimeException.class)
    public void testFailedSnsStartStagingProcess() throws IOException {
        new MockUp<SNSClient>() {
            @Mock
            void sendMessage(String target, String content) {
                throw new RuntimeException("Mocked error");
            }
        };
        String scac = "SCAC";
        String topic = "ARN";
        Deencapsulation.invoke(osProcessService,
                "sendSnsMessageByScac",
                new Class[]{String.class, String.class},
                scac, topic);

    }

    /**
     * Test startStagingProcess - Object Mapper failed
     */
    @Test(expected = IOException.class)
    public void testFailedMapperStartStagingProcess() throws IOException {
        new MockUp<ObjectMapper>() {
            @Mock
            String writeValueAsString(Object obj) throws IOException {
                throw new IOException("Mocked error");
            }
        };
        String scac = "SCAC";
        String topic = "ARN";
        Deencapsulation.invoke(osProcessService,
                "sendSnsMessageByScac",
                new Class[]{String.class, String.class},
                scac, topic);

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