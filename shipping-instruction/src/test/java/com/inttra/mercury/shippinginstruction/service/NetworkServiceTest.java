package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.shippinginstruction.model.networkparticipant.NetworkParticipant;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
