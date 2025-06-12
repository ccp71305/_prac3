package com.inttra.mercury.booking.networkservices.integrationprofileformat;

import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.NetworkServicesException;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IntegrationProfileFormatServiceImplTest {

    private NetworkServiceClient mockClient;
    private ServiceDefinition mockServiceDefinition;
    private IntegrationProfileFormatServiceImpl service;

    @BeforeEach
    void setUp() {
        mockClient = mock(NetworkServiceClient.class);
        mockServiceDefinition = mock(ServiceDefinition.class);
        when(mockServiceDefinition.getUri()).thenReturn("http://mock-service");
        service = new IntegrationProfileFormatServiceImpl(mockServiceDefinition, mockClient);
    }

    @Test
    void getIntegrationProfileFormat_returnsFormatsWhenFound() throws NetworkServicesException {
        IntegrationProfileFormatRequestParams params =  IntegrationProfileFormatRequestParams.builder().integrationProfileId(123)
                .format("XML")
                .envelopeVersion("1.0")
                .active(true)
                .build();

        IntegrationProfileFormatList mockResponse = new IntegrationProfileFormatList();
        IntegrationProfileFormat format = new IntegrationProfileFormat();
        mockResponse.setIntegrationProfileFormats(List.of(format));

        when(mockClient.get(eq("http://mock-service"), any(MultivaluedHashMap.class), eq(IntegrationProfileFormatList.class)))
                .thenReturn(Optional.of(mockResponse));

        List<IntegrationProfileFormat> result = service.getIntegrationProfileFormat(params);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(format, result.get(0));
        verify(mockClient).get(eq("http://mock-service"), any(MultivaluedHashMap.class), eq(IntegrationProfileFormatList.class));
    }

    @Test
    void getIntegrationProfileFormat_throwsExceptionOnClientError() throws NetworkServicesException {
        IntegrationProfileFormatRequestParams params = IntegrationProfileFormatRequestParams.builder().integrationProfileId(123)
                .format("XML")
                .envelopeVersion("1.0")
                .active(true)
                .build();

        when(mockClient.get(eq("http://mock-service"), any(MultivaluedHashMap.class), eq(IntegrationProfileFormatList.class)))
                .thenThrow(new NetworkServicesException("Client error"));

        assertThrows(NetworkServicesException.class, () -> service.getIntegrationProfileFormat(params));
        verify(mockClient).get(eq("http://mock-service"), any(MultivaluedHashMap.class), eq(IntegrationProfileFormatList.class));
    }

    @Test
    void getIntegrationProfileFormatById_returnsFormatWhenFound() {
        String id = "123";
        IntegrationProfileFormat format = new IntegrationProfileFormat();

        when(mockClient.get(eq("http://mock-service/123"), isNull(), eq(IntegrationProfileFormat.class)))
                .thenReturn(Optional.of(format));

        IntegrationProfileFormat result = service.getIntegrationProfileFormat(id);

        assertNotNull(result);
        assertEquals(format, result);
        verify(mockClient).get(eq("http://mock-service/123"), isNull(), eq(IntegrationProfileFormat.class));
    }

    @Test
    void getIntegrationProfileFormatById_returnsNullWhenNotFound() {
        String id = "123";

        when(mockClient.get(eq("http://mock-service/123"), isNull(), eq(IntegrationProfileFormat.class)))
                .thenReturn(Optional.empty());

        IntegrationProfileFormat result = service.getIntegrationProfileFormat(id);

        assertNull(result);
        verify(mockClient).get(eq("http://mock-service/123"), isNull(), eq(IntegrationProfileFormat.class));
    }
}