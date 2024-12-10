package com.inttra.mercury.visibility.inbound.networkservices.integrationprofileformat;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.inbound.networkservices.NetworkServicesUserClient;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class IntegrationProfileFormatClientTest {

    @Mock
    NetworkServicesUserClient userClient;

    IntegrationProfileFormatClient ipfClient;

    ServiceDefinition serviceDefinition;


    @BeforeEach
    public void setUp() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("integrationprofile");
        serviceDefinition.setUri("url");
        ipfClient = new IntegrationProfileFormatClient(serviceDefinition, userClient);
    }

    @Test
    void getIntegrationProfileFormat() {
        assertThrows(ValidationException.class, () -> ipfClient.getIntegrationProfileFormat(null, 1,
                true, "123"));
        assertThrows(ValidationException.class, () -> ipfClient.getIntegrationProfileFormat(1, null,
                true, "123"));
        assertThrows(ValidationException.class, () -> ipfClient.getIntegrationProfileFormat(1, 2,
                null, "123"));

        IntegrationProfileFormatClient.QueryResponse queryResponse = null;
        List<IntegrationProfileFormat> integrationProfileFormats = null;
        IntegrationProfileFormat ip = IntegrationProfileFormat.builder().integrationProfileFormatId(1).format("name").build();
        doReturn(Optional.ofNullable(queryResponse)).when(userClient).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
        assertNull(ipfClient.getIntegrationProfileFormat(1, 1, true, "123"));

        queryResponse = new IntegrationProfileFormatClient.QueryResponse();
        queryResponse.setIntegrationProfileFormats(null);
        doReturn(Optional.ofNullable(queryResponse)).when(userClient).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
        assertNull(ipfClient.getIntegrationProfileFormat(1, 1, true, "123"));

        queryResponse.setIntegrationProfileFormats(Collections.emptyList());
        doReturn(Optional.ofNullable(queryResponse)).when(userClient).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
        assertNull(ipfClient.getIntegrationProfileFormat(1, 1, true, "123"));

        integrationProfileFormats = Collections.singletonList(ip);
        queryResponse.setIntegrationProfileFormats(integrationProfileFormats);
        doReturn(Optional.ofNullable(queryResponse)).when(userClient).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
        assertThat(ipfClient.getIntegrationProfileFormat(1, 1, true, "123")).isNotNull().isSameAs(ip);
        verify(userClient, times(4)).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
    }

    @Test
    void createIntegrationProfileFormat() {
        IntegrationProfileFormat ip = IntegrationProfileFormat.builder().integrationProfileId(1).format("name").build();
        doReturn(ip).when(userClient).post(anyString(), any(IntegrationProfileFormat.class), anyString(), eq(IntegrationProfileFormat.class));
        assertThat(ipfClient.createIntegrationProfileFormat(ip, "token")).isNotNull().isSameAs(ip);
        verify(userClient).post(anyString(), any(IntegrationProfileFormat.class), anyString(), eq(IntegrationProfileFormat.class));
    }
}