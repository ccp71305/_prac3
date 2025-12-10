package com.inttra.mercury.oceanschedules.client.networkservices;

import com.inttra.mercury.oceanschedules.client.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class NetworkServiceClientTest {
    @Mock
    private Client client;

    @Mock
    private AuthClient authClient;

    private NetworkServiceClient networkServiceClient;

    @BeforeEach
    public void setUp() throws Exception {
        networkServiceClient = new NetworkServiceClient(client, authClient);
    }

    @Test
    public void prepareRequest() {
    }

    @Test
    public void handleRequestAndResponse() {
    }
}