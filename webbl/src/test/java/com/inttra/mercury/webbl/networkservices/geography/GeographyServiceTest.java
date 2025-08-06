package com.inttra.mercury.webbl.networkservices.geography;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.webbl.model.geography.Geography;
import com.inttra.mercury.webbl.networkservices.NetworkServiceClient;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class GeographyServiceTest {
    @Mock
    NetworkServiceClient client;
    @Mock
    ServiceDefinition serviceDefinition;

    GeographyService geographyService;

    @Test
    public void testGetByLocationCode() {
        geographyService = new GeographyService(serviceDefinition, client);
        doReturn("url").when(serviceDefinition).getUri();
        Geography geography = Geography.builder().countryCode("US").countryName("USA").locationName("test").build();
        doReturn(Optional.of(List.of(geography))).when(client).get(anyString(), eq(null), any(GenericType.class));
        Optional<Geography> result = geographyService.getByLocationCode("USNYC");
        assertThat(result).isPresent().contains(geography);
        verify(client, times(1)).get(anyString(), eq(null), any(GenericType.class));
    }
}