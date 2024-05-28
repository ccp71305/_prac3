package com.inttra.mercury.visibility.common.networkservices.integrationprofile;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.GenericType;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class IntegrationProfileServiceImplTest {
    @Mocked
    private NetworkServiceClient client;

    private ServiceDefinition serviceDefinition;
    private IntegrationProfileServiceImpl integrationProfileService;

    @Before
    public void setup() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("ip");
        serviceDefinition.setName("ip");
        integrationProfileService = new IntegrationProfileServiceImpl(serviceDefinition, client);
    }

    @Test
    public void getById() {
        String ipId = "123";
        String url = serviceDefinition.getUri() + "/" + ipId;
        IntegrationProfile ip = new IntegrationProfile();
        Optional<IntegrationProfile> optIp = Optional.of(ip);
        new Expectations() {{
            client.get(url, null, IntegrationProfile.class);
            result = optIp;
        }};
        assertEquals(ip, integrationProfileService.getIntegrationProfile(ipId));
    }

    @Test
    public void getNullById() {
        String ipfId = null;
        assertNull(integrationProfileService.getIntegrationProfile(ipfId));
    }

    @Test
    public void getAllIp() {
        List<IntegrationProfile> ips = List.of(new IntegrationProfile());
        Optional<List<IntegrationProfile>> optIps = Optional.of(ips);
        new Expectations() {{
            client.get(anyString, null, (GenericType) any);
            result = optIps;
        }};
        assertEquals(ips, integrationProfileService.getIntegrationProfiles());
    }

}