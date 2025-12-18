package com.inttra.mercury.common.networkservices.integrationprofile;

import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.Status;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IntegrationProfileServiceImplTest {

    @Mock
    private NetworkServiceClient client;

    @Mock
    private ServiceDefinition serviceDefinition;

    private IntegrationProfileServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new IntegrationProfileServiceImpl(serviceDefinition, client);
    }

    @Test
    void testConstructor() {
        assertNotNull(service);
    }

    @Test
    void testGetIntegrationProfile_WithAllParams() {
        String uri = "http://integration-profile-service/api";
        String mtfId = "MTF123";
        String ediId = "EDI456";
        Status status = Status.Active;

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId(mtfId)
                .ediId(ediId)
                .status(status)
                .build();

        IntegrationProfileList expectedResult = new IntegrationProfileList();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.of(expectedResult));

        Optional<IntegrationProfileList> result = service.getIntegrationProfile(params);

        assertTrue(result.isPresent());
        assertSame(expectedResult, result.get());

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq(uri), paramsCaptor.capture(), eq(IntegrationProfileList.class));

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(mtfId, capturedParams.getFirst("mftId"));
        assertEquals(ediId, capturedParams.getFirst("ediId"));
        assertEquals(status, capturedParams.getFirst("status"));
    }

    @Test
    void testGetIntegrationProfile_WithMtfIdOnly() {
        String uri = "http://integration-profile-service/api";
        String mtfId = "MTF123";
        Status status = Status.Active;

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId(mtfId)
                .ediId(null)
                .status(status)
                .build();

        IntegrationProfileList expectedResult = new IntegrationProfileList();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.of(expectedResult));

        Optional<IntegrationProfileList> result = service.getIntegrationProfile(params);

        assertTrue(result.isPresent());

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq(uri), paramsCaptor.capture(), eq(IntegrationProfileList.class));

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(mtfId, capturedParams.getFirst("mftId"));
        assertNull(capturedParams.getFirst("ediId"));
        assertEquals(status, capturedParams.getFirst("status"));
    }

    @Test
    void testGetIntegrationProfile_WithEdiIdOnly() {
        String uri = "http://integration-profile-service/api";
        String ediId = "EDI456";
        Status status = Status.Inactive;

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId(null)
                .ediId(ediId)
                .status(status)
                .build();

        IntegrationProfileList expectedResult = new IntegrationProfileList();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.of(expectedResult));

        Optional<IntegrationProfileList> result = service.getIntegrationProfile(params);

        assertTrue(result.isPresent());

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq(uri), paramsCaptor.capture(), eq(IntegrationProfileList.class));

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertNull(capturedParams.getFirst("mftId"));
        assertEquals(ediId, capturedParams.getFirst("ediId"));
        assertEquals(status, capturedParams.getFirst("status"));
    }

    @Test
    void testGetIntegrationProfile_WithStatusOnly() {
        String uri = "http://integration-profile-service/api";
        Status status = Status.Active;

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId(null)
                .ediId(null)
                .status(status)
                .build();

        IntegrationProfileList expectedResult = new IntegrationProfileList();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.of(expectedResult));

        Optional<IntegrationProfileList> result = service.getIntegrationProfile(params);

        assertTrue(result.isPresent());

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq(uri), paramsCaptor.capture(), eq(IntegrationProfileList.class));

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertNull(capturedParams.getFirst("mftId"));
        assertNull(capturedParams.getFirst("ediId"));
        assertEquals(status, capturedParams.getFirst("status"));
    }

    @Test
    void testGetIntegrationProfile_NotFound() {
        String uri = "http://integration-profile-service/api";

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId("NOTFOUND")
                .status(Status.Active)
                .build();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.empty());

        Optional<IntegrationProfileList> result = service.getIntegrationProfile(params);

        assertFalse(result.isPresent());
        verify(client).get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class));
    }

    @Test
    void testGetIntegrationProfile_VerifiesParamKeyIsMftId() {
        // Note: The code has "mftId" but the getter is getMtfId() - this tests the actual behavior
        String uri = "http://integration-profile-service/api";
        String mtfId = "MTF999";

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId(mtfId)
                .status(Status.Active)
                .build();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.empty());

        service.getIntegrationProfile(params);

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq(uri), paramsCaptor.capture(), eq(IntegrationProfileList.class));

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        // Verify the key is "mftId" not "mtfId"
        assertEquals(mtfId, capturedParams.getFirst("mftId"));
        assertNull(capturedParams.getFirst("mtfId")); // Should not exist with this spelling
    }

    @Test
    void testGetIntegrationProfile_WithInactiveStatus() {
        String uri = "http://integration-profile-service/api";

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId("MTF123")
                .ediId("EDI456")
                .status(Status.Inactive)
                .build();

        IntegrationProfileList expectedResult = new IntegrationProfileList();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.of(expectedResult));

        Optional<IntegrationProfileList> result = service.getIntegrationProfile(params);

        assertTrue(result.isPresent());

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq(uri), paramsCaptor.capture(), eq(IntegrationProfileList.class));

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(Status.Inactive, capturedParams.getFirst("status"));
    }

    @Test
    void testGetIntegrationProfile_VerifiesServiceDefinitionUri() {
        String expectedUri = "http://custom-uri/integration-profiles";

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .status(Status.Active)
                .build();

        when(serviceDefinition.getUri()).thenReturn(expectedUri);
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.empty());

        service.getIntegrationProfile(params);

        verify(serviceDefinition).getUri();
        verify(client).get(eq(expectedUri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class));
    }

    @Test
    void testGetIntegrationProfile_MultipleCalls() {
        String uri = "http://integration-profile-service/api";

        IntegrationProfileRequestParams params1 = IntegrationProfileRequestParams.builder()
                .mtfId("MTF1")
                .status(Status.Active)
                .build();

        IntegrationProfileRequestParams params2 = IntegrationProfileRequestParams.builder()
                .ediId("EDI2")
                .status(Status.Inactive)
                .build();

        IntegrationProfileList result1 = new IntegrationProfileList();
        IntegrationProfileList result2 = new IntegrationProfileList();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.of(result1))
                .thenReturn(Optional.of(result2));

        Optional<IntegrationProfileList> firstCall = service.getIntegrationProfile(params1);
        Optional<IntegrationProfileList> secondCall = service.getIntegrationProfile(params2);

        assertTrue(firstCall.isPresent());
        assertTrue(secondCall.isPresent());
        assertSame(result1, firstCall.get());
        assertSame(result2, secondCall.get());

        verify(client, times(2)).get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class));
    }

    @Test
    void testGetIntegrationProfile_VerifiesPutSingleCalls() {
        String uri = "http://integration-profile-service/api";

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId("MTF123")
                .ediId("EDI456")
                .status(Status.Active)
                .build();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.empty());

        service.getIntegrationProfile(params);

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq(uri), paramsCaptor.capture(), eq(IntegrationProfileList.class));

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        // Verify exactly 3 parameters are added
        assertEquals(3, capturedParams.size());
        assertTrue(capturedParams.containsKey("mftId"));
        assertTrue(capturedParams.containsKey("ediId"));
        assertTrue(capturedParams.containsKey("status"));
    }

    @Test
    void testGetIntegrationProfile_WithNullParams_OnlyStatusAdded() {
        String uri = "http://integration-profile-service/api";

        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId(null)
                .ediId(null)
                .status(Status.Active)
                .build();

        when(serviceDefinition.getUri()).thenReturn(uri);
        when(client.get(eq(uri), any(MultivaluedHashMap.class), eq(IntegrationProfileList.class)))
                .thenReturn(Optional.empty());

        service.getIntegrationProfile(params);

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq(uri), paramsCaptor.capture(), eq(IntegrationProfileList.class));

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        // Only status should be added when mtfId and ediId are null
        assertEquals(1, capturedParams.size());
        assertFalse(capturedParams.containsKey("mftId"));
        assertFalse(capturedParams.containsKey("ediId"));
        assertTrue(capturedParams.containsKey("status"));
    }
}

