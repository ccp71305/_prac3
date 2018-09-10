package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.S3Config;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.sns.SNSClient;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;


@RunWith(JMockit.class)
public class OSProcessServiceTest {

    private static final String bucket = "bucket";
    private static final List<String> paths = Arrays.asList("staging/", "current/");
    private static final Set<String> scacsSet1 = new HashSet<>(Arrays.asList("SCAC1", "SCAC2"));
    private static final Set<String> scacsSet2 = new HashSet<>(Arrays.asList("SCAC1", "SCAC2", "SCAC3"));

    private OSProcessService osProcessService;

    @Mocked
    private SNSClient snsClient;

    @Mocked
    private CarrierService carrierService;

    @Mocked
    private OceanSchedulesConfig oceanSchedulesConfig;

    @Before
    public void setUp() {
        new MockUp<CarrierService>() {
            @Mock
            Set<String> getCarrierScacCodesByEdiData() {
                return scacsSet1;
            }
        };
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
}