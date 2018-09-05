package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.Status;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfile;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileList;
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
public class IntegrationProfileClientTest {

    @Mocked
    NetworkServiceClient networkServiceClient;

    private ServiceDiscoveryConfig integrationProfileConfig = new ServiceDiscoveryConfig();
    private IntegrationProfileClient integrationProfileClient;
    private IntegrationProfileList integrationProfileList;
    private List<IntegrationProfile> integrationProfiles;

    @Before
    public void setUp() {
        integrationProfileConfig.setType("integration-profile");
        integrationProfileConfig.setId("0");
        integrationProfileConfig.setOwner("inttra");
        integrationProfileConfig.setMethod("GET");
        integrationProfileConfig.setProtocol("https");
        integrationProfileConfig.setDomain("api-alpha.inttra.com");
        integrationProfileConfig.setBaseUri("/network/participant/integrationProfile");
        integrationProfileConfig.setAuthorizationRequired(true);
        integrationProfileClient = new IntegrationProfileClient(networkServiceClient, integrationProfileConfig);

        integrationProfileList = new IntegrationProfileList();
        integrationProfiles = new ArrayList<>();
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(1);
        integrationProfile.setName("name");
        integrationProfiles.add(integrationProfile);
        integrationProfileList.setIntegrationProfiles(integrationProfiles);
    }

    /**
     * verify URL is set correctly
     */
    @Test
    public void validUrl() {
        String expectedUrl = "https://api-alpha.inttra.com/network/participant/integrationProfile";
        String actualUrl = Deencapsulation.getField(integrationProfileClient, "url");
        assertEquals(expectedUrl, actualUrl);
    }


    @Test
    public void getAllIntegrationProfiles() {
        String expectedUrl = "https://api-alpha.inttra.com/network/participant/integrationProfile";
        new Expectations() {{
            networkServiceClient.get(expectedUrl, null, IntegrationProfileList.class);
            result = integrationProfileList;
        }};
        List<IntegrationProfile> returnedList = integrationProfileClient.getAllIntegrationProfiles();
        assertEquals(integrationProfiles, returnedList);
    }

    @Test
    public void getIntegrationProfileFilteredByIntegrationProfileFormatId() {
        String expectedUrl = "https://api-alpha.inttra.com/network/participant/integrationProfile";
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(2);
        integrationProfile.setName("name2");
        integrationProfile.setStatus(Status.Active);
        integrationProfiles.add(integrationProfile);

        integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(3);
        integrationProfile.setName("name3");
        integrationProfile.setStatus(Status.Active);
        integrationProfiles.add(integrationProfile);

        integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(4);
        integrationProfile.setName("name4");
        integrationProfile.setStatus(Status.Inactive);
        integrationProfiles.add(integrationProfile);
        integrationProfileList.setIntegrationProfiles(integrationProfiles);

        new Expectations() {{
            networkServiceClient.get(expectedUrl, null, IntegrationProfileList.class);
            result = integrationProfileList;
        }};
        Set<Integer> integrationProfileIds = new HashSet<>(Arrays.asList(1, 2, 3, 4));
        List<IntegrationProfile> returnedList = integrationProfileClient.getIntegrationProfileFilteredByIntegrationProfileId(integrationProfileIds);
        assertEquals(2, returnedList.size());
    }
}