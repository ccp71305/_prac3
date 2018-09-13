package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.SNSConfig;
import com.inttra.mercury.oceanschedules.util.sns.SNSClient;
import com.inttra.mercury.oceanschedules.util.sns.model.MetaData;
import mockit.Deencapsulation;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;


@RunWith(JMockit.class)
public class OSProcessServiceTest {

    private static final String STAGING_TOPIC = "stagingArn";
    private static final String LOADER_TOPIC = "loaderArn";
    private static final String OUTBOUND_TOPIC = "outboundArn";

    private static final Set<String> scacsSet1 = new HashSet<>(Arrays.asList("SCAC1", "SCAC2"));
    private static final Set<String> scacsSet2 = new HashSet<>(Arrays.asList("SCAC1", "SCAC2", "SCAC3"));

    private OSProcessService osProcessService;

    @Mocked
    private SNSClient snsClient;

    @Mocked
    private CarrierService carrierService;

    @Before
    public void setUp() {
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
     * Test loading of ediDataScacCodes on object instantiation
     */
    @Test
    public void testInitLoadEdiDataScacCodes() {
        Set<String> scacCodes = Deencapsulation.getField(osProcessService, "ediDataScacCodes");
        assertEquals(scacsSet1, scacCodes);
    }

    /**
     * Test loading of ediDataScacCodes after elapsed time has been reached
     */
    @Test
    public void testAfterElapsedTimeLoadEdiDataScacCodes() {
        ZonedDateTime mockedTime = ZonedDateTime.of(2018, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime now = mockedTime.plusMinutes(15).plusNanos(1);
        new MockUp<ZonedDateTime>() {
            @Mock
            ZonedDateTime now() {
                return now;
            }
        };
        new MockUp<CarrierService>() {
            @Mock
            Set<String> getCarrierScacCodesByEdiData() {
                return scacsSet2;
            }
        };
        Deencapsulation.setField(osProcessService, "ediDataUpdateTime", mockedTime);
        Deencapsulation.invoke(osProcessService, "loadEdiDataScacCodes");

        Set<String> scacCodes = Deencapsulation.getField(osProcessService, "ediDataScacCodes");
        assertEquals(scacsSet2, scacCodes);
    }

    /**
     * Test loading of ediDataScacCodes before elapsed time has been reached
     */
    @Test
    public void testBeforeElapsedTimeLoadEdiDataScacCodes() {
        ZonedDateTime mockedTime = ZonedDateTime.of(2018, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime now = mockedTime.plusMinutes(14);
        new MockUp<ZonedDateTime>() {
            @Mock
            ZonedDateTime now() {
                return now;
            }
        };
        new MockUp<CarrierService>() {
            @Mock
            Set<String> getCarrierScacCodesByEdiData() {
                return scacsSet2;
            }
        };
        Deencapsulation.setField(osProcessService, "ediDataUpdateTime", mockedTime);
        Deencapsulation.invoke(osProcessService, "loadEdiDataScacCodes");

        Set<String> scacCodes = Deencapsulation.getField(osProcessService, "ediDataScacCodes");
        assertEquals(scacsSet1, scacCodes);
    }

    /**
     * Test startStating - valid
     */
    @Test
    public void testValidStartStaging() {
        List<Map> result = osProcessService.startStaging(new ArrayList<>(scacsSet1));
        assertEquals(2, result.size());
        assertEquals("Successfully submitted message to SNS", result.get(0).values().stream().findFirst().get());
    }

    /**
     * Test startStating - failed
     */
    @Test
    public void testFailedStartStaging() {
        new MockUp<SNSClient>() {
            @Mock
            void sendMessage(String target, String content) {
                throw new RuntimeException("Mocked error");
            }
        };
        List<Map> result = osProcessService.startStaging(new ArrayList<>(scacsSet1));
        assertEquals(2, result.size());
        assertEquals("Failed submission to SNS", result.get(0).values().stream().findFirst().get());
    }



    /**
     * Test startLoader - valid
     */
    @Test
    public void testValidStartLoader() {
        String scac = "SCAC1";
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
        List<Map> result = osProcessService.startLoader(metaData);
        assertEquals(1, result.size());
        assertEquals("Successfully submitted message to SNS", result.get(0).values().stream().findFirst().get());
    }

    /**
     * Test startLoader - Invalid Scac Code
     */
    @Test
    public void testInalidScacStartLoader() {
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
        List<Map> result = osProcessService.startLoader(metaData);
        assertEquals(1, result.size());
        assertEquals("SCAC code is missing or invalid", result.get(0).values().stream().findFirst().get());
    }

    /**
     * Test startLoader - Null Scac Code
     */
    @Test
    public void testNullScacStartLoader() {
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
        metaData.getProjections().put("scac",null);
        List<Map> result = osProcessService.startLoader(metaData);
        assertEquals(1, result.size());
        assertEquals("SCAC code is missing or invalid", result.get(0).values().stream().findFirst().get());
    }


    /**
     * Test validating list of scac codes
     */
    @Test
    public void testValidateOrGetScacCodes() {
        List<String> scacCodes = Deencapsulation.invoke(osProcessService,
                "validateOrGetScacCodes",
                new Class[]{List.class},
                new ArrayList<>(scacsSet2));
        assertEquals(2, scacCodes.size());
    }

    /**
     * Test validate individual scac code
     */
    @Test
    public void testScacCodeIsValid() {
        boolean result = Deencapsulation.invoke(osProcessService,
                "scacCodeIsValid",
                new Class[]{String.class},
                "SCAC1");
        assertTrue(result);

        result = Deencapsulation.invoke(osProcessService,
                "scacCodeIsValid",
                new Class[]{String.class},
                "SCAC4");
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

    }}