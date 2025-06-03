package com.inttra.mercury.webbl.networkservices.integrationprofileformat;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.webbl.model.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.webbl.networkservices.NetworkServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IntegrationProfileFormatServiceTest {

    private ServiceDefinition serviceDefinition;
    private NetworkServiceClient client;
    private IntegrationProfileFormatService service;

    @BeforeEach
    void setUp() {
        serviceDefinition = mock(ServiceDefinition.class);
        client = mock(NetworkServiceClient.class);
        when(serviceDefinition.getUri()).thenReturn("http://service");
        service = new IntegrationProfileFormatService(serviceDefinition, client);
    }

    @Test
    void getIntegrationProfileFormat_returnsFormat_whenPresent() {
        IntegrationProfileFormat ipf = mock(IntegrationProfileFormat.class);
        when(client.get("http://service/123", null, IntegrationProfileFormat.class))
                .thenReturn(Optional.of(ipf));

        IntegrationProfileFormat result = service.getIntegrationProfileFormat("123");

        assertThat(result).isSameAs(ipf);
        verify(client).get("http://service/123", null, IntegrationProfileFormat.class);
    }

    @Test
    void getIntegrationProfileFormat_returnsNull_whenNotPresent() {
        when(client.get("http://service/456", null, IntegrationProfileFormat.class))
                .thenReturn(Optional.empty());

        IntegrationProfileFormat result = service.getIntegrationProfileFormat("456");

        assertThat(result).isNull();
        verify(client).get("http://service/456", null, IntegrationProfileFormat.class);
    }

    @Test
    void getIntegrationProfileFormat_usesCorrectUri() {
        when(client.get(anyString(), any(), eq(IntegrationProfileFormat.class)))
                .thenReturn(Optional.empty());

        service.getIntegrationProfileFormat("789");

        verify(client).get("http://service/789", null, IntegrationProfileFormat.class);
    }
}