package com.inttra.mercury.visibility.common.networkservices.integrationprofile;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;


import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class IntegrationProfileServiceImplTest {
    @Mock
    private static NetworkServiceClient client;
    private  ServiceDefinition serviceDefinition;
    private  IntegrationProfileServiceImpl integrationProfileService;

    @BeforeEach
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
        when(client.get(url, null, IntegrationProfile.class)).thenReturn(optIp);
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
        when(client.get(anyString(), any(), (GenericType) any())).thenReturn(optIps);
        assertEquals(ips, integrationProfileService.getIntegrationProfiles());
    }
}