package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.shippinginstruction.model.networkparticipant.NetworkParticipant;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.Optional;

import static org.junit.Assert.assertNotNull;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class NetworkServiceTest {

    @Mock
    private ServiceClient client;

    private NetworkService networkService;
    @Mock
    private ServiceDefinition serviceDefinition;

    @Before
    public void setUp() {
        networkService = new NetworkService(serviceDefinition,client);
    }

    @Test
    public void getNetworkParticipant() {
        Optional<NetworkParticipant> networkParticipant = networkService.getNetworkParticipant("ABC");
        assertNotNull(networkParticipant);
    }
}
