package com.inttra.mercury.visibility.inbound.networkservices.integrationprofile;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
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
class IntegrationProfileClientTest {

    @Mock
    NetworkServicesUserClient userClient;

    IntegrationProfileClient ipClient;

    ServiceDefinition serviceDefinition;

    @BeforeEach
    public void setUp() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("integrationprofile");
        serviceDefinition.setUri("url");
        ipClient = new IntegrationProfileClient(serviceDefinition, userClient);
    }

    @Test
    void testGetIntegrationProfile() {
        assertThrows(ValidationException.class, () -> ipClient.getIntegrationProfile(null, "CA2000",
                IntegrationProfileClient.IP_STATUS.Active, "123"));
        assertThrows(ValidationException.class, () -> ipClient.getIntegrationProfile("CA2000", null,
                IntegrationProfileClient.IP_STATUS.Active, "123"));
        assertThrows(ValidationException.class, () -> ipClient.getIntegrationProfile("CA2000", "CA2000",
                null, "123"));

        IntegrationProfileClient.QueryResponse queryResponse = null;
        List<IntegrationProfile> integrationProfiles = null;
        IntegrationProfile ip = IntegrationProfile.builder().integrationProfileId(1).name("name").build();
        doReturn(Optional.ofNullable(queryResponse)).when(userClient).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
        assertNull(ipClient.getIntegrationProfile("CA2000", "CA2000", IntegrationProfileClient.IP_STATUS.Active, "123"));

        queryResponse = new IntegrationProfileClient.QueryResponse();
        queryResponse.setIntegrationProfiles(null);
        doReturn(Optional.ofNullable(queryResponse)).when(userClient).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
        assertNull(ipClient.getIntegrationProfile("CA2000", "CA2000", IntegrationProfileClient.IP_STATUS.Active, "123"));

        queryResponse.setIntegrationProfiles(Collections.emptyList());
        doReturn(Optional.ofNullable(queryResponse)).when(userClient).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
        assertNull(ipClient.getIntegrationProfile("CA2000", "CA2000", IntegrationProfileClient.IP_STATUS.Active, "123"));

        integrationProfiles = Collections.singletonList(ip);
        queryResponse.setIntegrationProfiles(integrationProfiles);
        doReturn(Optional.ofNullable(queryResponse)).when(userClient).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
        assertThat(ipClient.getIntegrationProfile("CA2000", "CA2000",
                IntegrationProfileClient.IP_STATUS.Active, "123")).isNotNull().isSameAs(ip);
        verify(userClient, times(4)).get(eq("url"), any(MultivaluedMap.class), eq("123"), any(GenericType.class));
    }

    @Test
    void testCreateIntegrationProfile() {
        IntegrationProfile ip = IntegrationProfile.builder().integrationProfileId(1).name("name").build();
        doReturn(ip).when(userClient).post(anyString(), any(IntegrationProfile.class), anyString(), eq(IntegrationProfile.class));
        assertThat(ipClient.createIntegrationProfile(ip, "token")).isNotNull().isSameAs(ip);
        verify(userClient).post(anyString(), any(IntegrationProfile.class), anyString(), eq(IntegrationProfile.class));
    }
}