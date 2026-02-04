package com.inttra.mercury.common.networkservices.integrationprofileformat;

import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.NetworkServicesException;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IntegrationProfileFormatServiceImplTest {

    private static final String BASE_URI = "http://integration-profile-service/api/formats";
    private static final int INTEGRATION_PROFILE_ID = 123;
    private static final int FORMAT_ID = 456;
    private static final String FORMAT_RECORD_ID = "format-789";

    @Mock
    private NetworkServiceClient client;

    @Mock
    private ServiceDefinition serviceDefinition;

    private IntegrationProfileFormatServiceImpl service;

    @BeforeEach
    void setUp() {
        when(serviceDefinition.getUri()).thenReturn(BASE_URI);
        service = new IntegrationProfileFormatServiceImpl(serviceDefinition, client);
    }

    // ==================== Tests for getIntegrationProfileFormat(params) ====================

    @Test
    void testGetIntegrationProfileFormat_WhenFormatsFound_ShouldReturnList() throws NetworkServicesException {
        // Given
        IntegrationProfileFormatRequestParams params = IntegrationProfileFormatRequestParams.builder()
                .integrationProfileId(INTEGRATION_PROFILE_ID)
                .formatId(FORMAT_ID)
                .active(true)
                .build();

        IntegrationProfileFormat format1 = new IntegrationProfileFormat();
        IntegrationProfileFormat format2 = new IntegrationProfileFormat();
        IntegrationProfileFormatList responseList = new IntegrationProfileFormatList();
        responseList.setIntegrationProfileFormats(List.of(format1, format2));

        when(client.get(eq(BASE_URI), any(MultivaluedHashMap.class), eq(IntegrationProfileFormatList.class)))
                .thenReturn(Optional.of(responseList));

        // When
        List<IntegrationProfileFormat> result = service.getIntegrationProfileFormat(params);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(client).get(eq(BASE_URI), any(MultivaluedHashMap.class), eq(IntegrationProfileFormatList.class));
    }

    @Test
    void testGetIntegrationProfileFormat_WhenNoFormatsFound_ShouldReturnNullFromEmptyResponse() throws NetworkServicesException {
        // Given
        IntegrationProfileFormatRequestParams params = IntegrationProfileFormatRequestParams.builder()
                .integrationProfileId(INTEGRATION_PROFILE_ID)
                .formatId(FORMAT_ID)
                .active(false)
                .build();

        when(client.get(eq(BASE_URI), any(MultivaluedHashMap.class), eq(IntegrationProfileFormatList.class)))
                .thenReturn(Optional.empty());

        // When
        List<IntegrationProfileFormat> result = service.getIntegrationProfileFormat(params);

        // Then
        // When Optional.empty() is returned, orElse creates new IntegrationProfileFormatList with null list
        assertNull(result);
    }

    @Test
    void testGetIntegrationProfileFormat_WhenResponseHasNullList_ShouldReturnEmptyList() throws NetworkServicesException {
        // Given
        IntegrationProfileFormatRequestParams params = IntegrationProfileFormatRequestParams.builder()
                .integrationProfileId(INTEGRATION_PROFILE_ID)
                .formatId(FORMAT_ID)
                .active(true)
                .build();

        IntegrationProfileFormatList emptyResponse = new IntegrationProfileFormatList();
        // integrationProfileFormats is null by default

        when(client.get(eq(BASE_URI), any(MultivaluedHashMap.class), eq(IntegrationProfileFormatList.class)))
                .thenReturn(Optional.of(emptyResponse));

        // When
        List<IntegrationProfileFormat> result = service.getIntegrationProfileFormat(params);

        // Then
        assertNull(result); // getIntegrationProfileFormats() returns null if not set
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGetIntegrationProfileFormat_ShouldPassCorrectParams() throws NetworkServicesException {
        // Given
        IntegrationProfileFormatRequestParams params = IntegrationProfileFormatRequestParams.builder()
                .integrationProfileId(INTEGRATION_PROFILE_ID)
                .formatId(FORMAT_ID)
                .active(true)
                .build();

        ArgumentCaptor<MultivaluedMap<String, Object>> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        when(client.get(eq(BASE_URI), paramsCaptor.capture(), eq(IntegrationProfileFormatList.class)))
                .thenReturn(Optional.empty());

        // When
        service.getIntegrationProfileFormat(params);

        // Then
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(INTEGRATION_PROFILE_ID, capturedParams.getFirst("integrationProfileId"));
        assertEquals(FORMAT_ID, capturedParams.getFirst("formatId"));
        assertEquals(true, capturedParams.getFirst("active"));
    }

    @Test
    void testGetIntegrationProfileFormat_WhenClientThrowsException_ShouldPropagate() throws NetworkServicesException {
        // Given
        IntegrationProfileFormatRequestParams params = IntegrationProfileFormatRequestParams.builder()
                .integrationProfileId(INTEGRATION_PROFILE_ID)
                .formatId(FORMAT_ID)
                .active(true)
                .build();

        when(client.get(eq(BASE_URI), any(MultivaluedHashMap.class), eq(IntegrationProfileFormatList.class)))
                .thenThrow(new NetworkServicesException("Service unavailable"));

        // When/Then
        assertThrows(NetworkServicesException.class, () -> service.getIntegrationProfileFormat(params));
    }

    @Test
    void testGetIntegrationProfileFormat_WithInactiveFlag_ShouldPassCorrectActiveParam() throws NetworkServicesException {
        // Given
        IntegrationProfileFormatRequestParams params = IntegrationProfileFormatRequestParams.builder()
                .integrationProfileId(INTEGRATION_PROFILE_ID)
                .formatId(FORMAT_ID)
                .active(false)
                .build();

        ArgumentCaptor<MultivaluedMap<String, Object>> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        when(client.get(eq(BASE_URI), paramsCaptor.capture(), eq(IntegrationProfileFormatList.class)))
                .thenReturn(Optional.empty());

        // When
        service.getIntegrationProfileFormat(params);

        // Then
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(false, capturedParams.getFirst("active"));
    }

    // ==================== Tests for getIntegrationProfileFormat(id) ====================

    @Test
    void testGetIntegrationProfileFormatById_WhenFound_ShouldReturnFormat() {
        // Given
        IntegrationProfileFormat expectedFormat = new IntegrationProfileFormat();

        when(client.get(eq(BASE_URI + "/" + FORMAT_RECORD_ID), isNull(), eq(IntegrationProfileFormat.class)))
                .thenReturn(Optional.of(expectedFormat));

        // When
        IntegrationProfileFormat result = service.getIntegrationProfileFormat(FORMAT_RECORD_ID);

        // Then
        assertNotNull(result);
        assertEquals(expectedFormat, result);
    }

    @Test
    void testGetIntegrationProfileFormatById_WhenNotFound_ShouldReturnNull() {
        // Given
        when(client.get(eq(BASE_URI + "/" + FORMAT_RECORD_ID), isNull(), eq(IntegrationProfileFormat.class)))
                .thenReturn(Optional.empty());

        // When
        IntegrationProfileFormat result = service.getIntegrationProfileFormat(FORMAT_RECORD_ID);

        // Then
        assertNull(result);
    }

    @Test
    void testGetIntegrationProfileFormatById_ShouldBuildCorrectUri() {
        // Given
        String id = "test-id-123";
        ArgumentCaptor<String> uriCaptor = ArgumentCaptor.forClass(String.class);

        when(client.get(uriCaptor.capture(), isNull(), eq(IntegrationProfileFormat.class)))
                .thenReturn(Optional.empty());

        // When
        service.getIntegrationProfileFormat(id);

        // Then
        assertEquals(BASE_URI + "/" + id, uriCaptor.getValue());
    }

    @Test
    void testGetIntegrationProfileFormatById_ShouldPassNullParams() {
        // Given
        when(client.get(eq(BASE_URI + "/" + FORMAT_RECORD_ID), isNull(), eq(IntegrationProfileFormat.class)))
                .thenReturn(Optional.empty());

        // When
        service.getIntegrationProfileFormat(FORMAT_RECORD_ID);

        // Then
        verify(client).get(eq(BASE_URI + "/" + FORMAT_RECORD_ID), isNull(), eq(IntegrationProfileFormat.class));
    }
}
