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
import java.util.List;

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
    public void getIntegrationProfileFormatList() {
        String expectedUrl = "https://api-alpha.inttra.com/network/participant/integrationProfile/format";
        new Expectations() {{
            networkServiceClient.get(expectedUrl, null, IntegrationProfileFormatList.class);
            result = integrationProfileFormatList;
        }};
        List<IntegrationProfileFormat> returnedList = integrationProfileFormatClient.getIntegrationProfileFormatList();
        assertEquals(integrationProfileFormats, returnedList);
    }
}