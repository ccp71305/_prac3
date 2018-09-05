package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.Format;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.FormatList;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class FormatClientTest {
    @Mocked
    NetworkServiceClient networkServiceClient;

    private ServiceDiscoveryConfig formatConfig = new ServiceDiscoveryConfig();
    private FormatClient formatClient;
    private FormatList formatList;
    private List<Format> formats;

    @Before
    public void setUp() {
        formatConfig.setType("format");
        formatConfig.setId("0");
        formatConfig.setOwner("inttra");
        formatConfig.setMethod("GET");
        formatConfig.setProtocol("https");
        formatConfig.setDomain("api-alpha.inttra.com");
        formatConfig.setBaseUri("/network/message/format");
        formatConfig.setAuthorizationRequired(true);
        formatClient = new FormatClient(networkServiceClient, formatConfig);

        formatList = new FormatList();
        formats = new ArrayList<>();
        Format format = new Format();
        format.setId(1);
        format.setFormat("osInbound");
        format.setDirectionCode("inbound");
        format.setActive(true);
        formats.add(format);
        formatList.setFormats(formats);
    }

    /**
     * verify URL is set correctly
     */
    @Test
    public void validUrl() {
        String expectedUrl = "https://api-alpha.inttra.com/network/message/format";
        String actualUrl = Deencapsulation.getField(formatClient, "url");
        assertEquals(expectedUrl, actualUrl);
    }


    @Test
    public void getAllFormats() {
        String expectedUrl = "https://api-alpha.inttra.com/network/message/format";
        new Expectations() {{
            networkServiceClient.get(expectedUrl, null, FormatList.class);
            result = formatList;
        }};
        List<Format> returnedList = formatClient.getAllFormats();
        assertEquals(formats, returnedList);
    }

    @Test
    public void getInboundOceanScheduleFormats() {
        String expectedUrl = "https://api-alpha.inttra.com/network/message/format";
        Format format = new Format();
        format.setId(2);
        format.setFormat("type 2");
        format.setDirectionCode("inbound");
        format.setContextCode("publishSchedule");
        format.setActive(true);
        formats.add(format);

        format = new Format();
        format.setId(3);
        format.setFormat("type 3");
        format.setDirectionCode("inbound");
        format.setContextCode("publishSchedule");
        format.setActive(true);
        formats.add(format);

        format = new Format();
        format.setId(4);
        format.setFormat("type 4");
        format.setDirectionCode("outbound");
        format.setContextCode("publishSchedule");
        format.setActive(true);
        formats.add(format);

        format = new Format();
        format.setId(5);
        format.setFormat("type 5");
        format.setDirectionCode("outbound");
        format.setContextCode("publishSchedule");
        format.setActive(false);
        formats.add(format);
        formatList.setFormats(formats);

        new Expectations() {{
            networkServiceClient.get(expectedUrl, null, FormatList.class);
            result = formatList;
        }};
        List<Format> returnedList = formatClient.getInboundOceanScheduleFormats();
        assertEquals(2, returnedList.size());
    }

}