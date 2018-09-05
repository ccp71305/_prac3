package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;

import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormatList;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class IntegrationProfileFormatClientTest {
    @Mocked
    NetworkServiceClient networkServiceClient;

    private ServiceDiscoveryConfig integrationProfileFormatConfig = new ServiceDiscoveryConfig();
    private IntegrationProfileFormatClient integrationProfileFormatClient;
    private IntegrationProfileFormatList integrationProfileFormatList;
    private List<IntegrationProfileFormat> integrationProfileFormats;

    @Before
    public void setUp() {
        integrationProfileFormatConfig.setType("integration-profile-format");
        integrationProfileFormatConfig.setId("0");
        integrationProfileFormatConfig.setOwner("inttra");
        integrationProfileFormatConfig.setMethod("GET");
        integrationProfileFormatConfig.setProtocol("https");
        integrationProfileFormatConfig.setDomain("api-alpha.inttra.com");
        integrationProfileFormatConfig.setBaseUri("/network/participant/integrationProfile/format");
        integrationProfileFormatConfig.setAuthorizationRequired(true);
        integrationProfileFormatClient = new IntegrationProfileFormatClient(networkServiceClient, integrationProfileFormatConfig);

        integrationProfileFormatList = new IntegrationProfileFormatList();
        integrationProfileFormats = new ArrayList<>();
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(1);
        integrationProfileFormat.setIntegrationProfileFormatId(1);
        integrationProfileFormat.setFormatId(1);
        integrationProfileFormat.setTransformer("transformer");
        integrationProfileFormat.setActive(true);
        integrationProfileFormats.add(integrationProfileFormat);
        integrationProfileFormatList.setIntegrationProfileFormats(integrationProfileFormats);
    }

    /**
     * verify URL is set correctly
     */
    @Test
    public void validUrl() {
        String expectedUrl = "https://api-alpha.inttra.com/network/participant/integrationProfile/format";
        String actualUrl = Deencapsulation.getField(integrationProfileFormatClient, "url");
        assertEquals(expectedUrl, actualUrl);
    }


    @Test
    public void getAllIntegrationProfileFormats() {
        String expectedUrl = "https://api-alpha.inttra.com/network/participant/integrationProfile/format";
        new Expectations() {{
            networkServiceClient.get(expectedUrl, null, IntegrationProfileFormatList.class);
            result = integrationProfileFormatList;
        }};
        List<IntegrationProfileFormat> returnedList = integrationProfileFormatClient.getAllIntegrationProfileFormats();
        assertEquals(integrationProfileFormats, returnedList);
    }

    @Test
    public void getIntegrationProfileFormatsByFormatId() {
        String expectedUrl = "https://api-alpha.inttra.com/network/participant/integrationProfile/format";
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(2);
        integrationProfileFormat.setIntegrationProfileFormatId(2);
        integrationProfileFormat.setFormatId(2);
        integrationProfileFormat.setTransformer("transformer2");
        integrationProfileFormat.setActive(true);
        integrationProfileFormats.add(integrationProfileFormat);

        integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(3);
        integrationProfileFormat.setIntegrationProfileFormatId(3);
        integrationProfileFormat.setFormatId(3);
        integrationProfileFormat.setTransformer("transformer3");
        integrationProfileFormat.setActive(true);
        integrationProfileFormats.add(integrationProfileFormat);

        integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(4);
        integrationProfileFormat.setIntegrationProfileFormatId(4);
        integrationProfileFormat.setFormatId(4);
        integrationProfileFormat.setTransformer("transformer4");
        integrationProfileFormat.setActive(false);
        integrationProfileFormats.add(integrationProfileFormat);
        integrationProfileFormatList.setIntegrationProfileFormats(integrationProfileFormats);

        new Expectations() {{
            networkServiceClient.get(expectedUrl, null, IntegrationProfileFormatList.class);
            result = integrationProfileFormatList;
        }};
        Set<Integer> formatIds = new HashSet<>(Arrays.asList(2, 3, 4));
        List<IntegrationProfileFormat> returnedList = integrationProfileFormatClient.getIntegrationProfileFormatsByFormatId(formatIds);
        assertEquals(2, returnedList.size());
    }
}