package com.inttra.mercury.rates.spot.clients.maersk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.rates.common.ExternalClient;
import com.inttra.mercury.rates.common.ExternalRequest;
import com.inttra.mercury.rates.config.ExternalServiceDefinition;
import com.inttra.mercury.rates.networkservices.containertype.ContainerTypeClient;
import com.inttra.mercury.rates.networkservices.containertype.model.ContainerType;
import com.inttra.mercury.rates.spot.model.maersk.Container;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;

@ExtendWith(MockitoExtension.class)
class MaerskContainerClientTest {

    @Mock
    private ExternalServiceDefinition containerDefinition;

    @Mock
    private ExternalClient externalClient;

    @Mock
    private ExternalRequest<List<Container>> externalRequest;

    @Mock
    private ContainerTypeClient inttraContainerClient;

    @Captor
    private ArgumentCaptor<Integer> timeoutCaptor;

    private Map<String, String> validHeaders;

    @BeforeEach
    void setUp() {
        validHeaders = new HashMap<>();
        validHeaders.put("Consumer-Key", "test-key");
        validHeaders.put("Authorization", "Bearer token123");

        lenient().when(containerDefinition.getHeaders()).thenReturn(validHeaders);
        lenient().when(containerDefinition.getUri()).thenReturn("https://api.maersk.com/containers");
        lenient().when(containerDefinition.getMethod()).thenReturn("GET");
        lenient().when(containerDefinition.getConnectTimeout()).thenReturn(5000);
        lenient().when(containerDefinition.getReadTimeout()).thenReturn(10000);
        lenient().when(containerDefinition.getRetries()).thenReturn(3);
        lenient().when(externalClient.<List<Container>>createRequest("GET")).thenReturn(externalRequest);
    }

    @Test
    void constructor_shouldInitializeSuccessfully_whenHeadersAreValid() throws Exception {
        // Given
        List<Container> mockContainers = createMockContainers();
        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);

        // Then
        assertThat(client).isNotNull();
        verify(externalClient).setConnectionTimeout(5000);
        verify(externalClient).setReadTimeout(10000);
        verify(externalClient).createRequest("GET");
    }

    @Test
    void constructor_shouldThrowException_whenHeadersAreNull() {
        // Given
        when(containerDefinition.getHeaders()).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructor_shouldThrowException_whenHeadersAreEmpty() {
        // Given
        when(containerDefinition.getHeaders()).thenReturn(Collections.emptyMap());

        // When & Then
        assertThatThrownBy(() -> new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Maersk Container API Token is not Configured");
    }

    @Test
    void constructor_shouldThrowException_whenHeaderKeyIsBlank() {
        // Given
        Map<String, String> invalidHeaders = new HashMap<>();
        invalidHeaders.put("", "value");
        when(containerDefinition.getHeaders()).thenReturn(invalidHeaders);

        // When & Then
        assertThatThrownBy(() -> new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Maersk Container API Token is not Configured");
    }

    @Test
    void constructor_shouldThrowException_whenHeaderKeyIsWhitespace() {
        // Given
        Map<String, String> invalidHeaders = new HashMap<>();
        invalidHeaders.put("   ", "value");
        when(containerDefinition.getHeaders()).thenReturn(invalidHeaders);

        // When & Then
        assertThatThrownBy(() -> new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Maersk Container API Token is not Configured");
    }

    @Test
    void constructor_shouldThrowException_whenHeaderValueIsBlank() {
        // Given
        Map<String, String> invalidHeaders = new HashMap<>();
        invalidHeaders.put("Consumer-Key", "");
        when(containerDefinition.getHeaders()).thenReturn(invalidHeaders);

        // When & Then
        assertThatThrownBy(() -> new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Maersk Container API Token is not Configured");
    }

    @Test
    void constructor_shouldThrowException_whenHeaderValueIsWhitespace() {
        // Given
        Map<String, String> invalidHeaders = new HashMap<>();
        invalidHeaders.put("Consumer-Key", "   ");
        when(containerDefinition.getHeaders()).thenReturn(invalidHeaders);

        // When & Then
        assertThatThrownBy(() -> new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Maersk Container API Token is not Configured");
    }

    @Test
    void constructor_shouldPreloadContainers_whenInitialized() throws Exception {
        // Given
        List<Container> mockContainers = createMockContainers();
        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);

        // Then - verify that getContainers was called during construction (preload)
        verify(externalRequest, times(1)).apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class));
    }

    @Test
    void getContainers_shouldReturnContainersFromCache_whenCalledMultipleTimes() throws Exception {
        // Given
        List<Container> mockContainers = createMockContainers();
        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);

        // When
        List<Container> result1 = client.getContainers();
        List<Container> result2 = client.getContainers();

        // Then - should only call external service once due to caching
        assertThat(result1).hasSize(2);
        assertThat(result2).hasSize(2);
        verify(externalRequest, times(1)).apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class));
    }

    @Test
    void getContainers_shouldCallExternalServiceWithCorrectParameters() throws Exception {
        // Given
        List<Container> mockContainers = createMockContainers();
        ArgumentCaptor<String> uriCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MultivaluedMap> headersCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        ArgumentCaptor<Integer> retriesCaptor = ArgumentCaptor.forClass(Integer.class);

        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);

        // Then
        verify(externalRequest).apply(
                uriCaptor.capture(),
                isNull(),
                headersCaptor.capture(),
                retriesCaptor.capture(),
                any(GenericType.class)
        );

        assertThat(uriCaptor.getValue()).isEqualTo("https://api.maersk.com/containers");
        assertThat(headersCaptor.getValue()).containsKeys("Consumer-Key", "Authorization");
        assertThat(retriesCaptor.getValue()).isEqualTo(3);
    }

    @Test
    void getContainers_shouldUseDefaultList_whenExternalServiceReturnsNull() throws Exception {
        // Given
        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(null);

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);
        List<Container> result = client.getContainers();

        // Then - should return default list from JSON resource
        assertThat(result).isNotNull();
        assertThat(result).isNotEmpty();
    }

    @Test
    void getContainers_shouldUseDefaultList_whenExternalServiceReturnsEmptyList() throws Exception {
        // Given
        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(Collections.emptyList());

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);
        List<Container> result = client.getContainers();

        // Then - should return default list from JSON resource
        assertThat(result).isNotNull();
        assertThat(result).isNotEmpty();
    }

    @Test
    void getContainers_shouldEnrichContainersWithGroupCode_whenInttraClientReturnsGroupCode() throws Exception {
        // Given
        List<Container> mockContainers = createMockContainers();
        
        ContainerType containerType1 = new ContainerType();
        containerType1.setGroupCode("GRP1");
        
        ContainerType containerType2 = new ContainerType();
        containerType2.setGroupCode("GRP2");

        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType("22R1")).thenReturn(Optional.of(containerType1));
        when(inttraContainerClient.getContainerGroupType("42G1")).thenReturn(Optional.of(containerType2));

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);
        List<Container> result = client.getContainers();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getGroupCode()).isEqualTo("GRP1");
        assertThat(result.get(1).getGroupCode()).isEqualTo("GRP2");
    }

    @Test
    void getContainers_shouldNotEnrichContainersWithGroupCode_whenInttraClientReturnsEmpty() throws Exception {
        // Given
        List<Container> mockContainers = createMockContainers();

        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);
        List<Container> result = client.getContainers();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getGroupCode()).isNull();
        assertThat(result.get(1).getGroupCode()).isNull();
    }

    @Test
    void getContainers_shouldCallInttraClientForEachContainer() throws Exception {
        // Given
        List<Container> mockContainers = createMockContainers();

        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);

        // Then
        verify(inttraContainerClient).getContainerGroupType("22R1");
        verify(inttraContainerClient).getContainerGroupType("42G1");
    }

    @Test
    void constructor_shouldSetTimeouts_whenDefinitionProvided() throws Exception {
        // Given
        List<Container> mockContainers = createMockContainers();
        when(containerDefinition.getConnectTimeout()).thenReturn(3000);
        when(containerDefinition.getReadTimeout()).thenReturn(8000);
        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);

        // Then
        verify(externalClient).setConnectionTimeout(3000);
        verify(externalClient).setReadTimeout(8000);
    }

    @Test
    void areHeadersValid_shouldReturnFalse_whenHeadersContainNullValue() {
        // Given
        Map<String, String> headersWithNull = new HashMap<>();
        headersWithNull.put("Consumer-Key", null);
        when(containerDefinition.getHeaders()).thenReturn(headersWithNull);

        // When & Then
        assertThatThrownBy(() -> new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Maersk Container API Token is not Configured");
    }

    @Test
    void constructor_shouldCreateMultivaluedMapFromHeaders() throws Exception {
        // Given
        List<Container> mockContainers = createMockContainers();
        Map<String, String> headers = new HashMap<>();
        headers.put("Key1", "Value1");
        headers.put("Key2", "Value2");
        
        when(containerDefinition.getHeaders()).thenReturn(headers);
        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        ArgumentCaptor<MultivaluedMap> headersCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);

        // Then
        verify(externalRequest).apply(
                anyString(),
                isNull(),
                headersCaptor.capture(),
                anyInt(),
                any(GenericType.class)
        );
        
        MultivaluedMap<String, Object> capturedHeaders = headersCaptor.getValue();
        assertThat(capturedHeaders).containsKeys("Key1", "Key2");
    }

    @Test
    void getContainers_shouldHandleMultipleHeaderValues() throws Exception {
        // Given - simulating headers with multiple values per key is tricky with Map<String,String>
        // but the method should handle MultivaluedMap internally
        List<Container> mockContainers = createMockContainers();
        when(externalRequest.apply(anyString(), any(), any(MultivaluedMap.class), anyInt(), any(GenericType.class)))
                .thenReturn(mockContainers);
        when(inttraContainerClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        // When
        MaerskContainerClient client = new MaerskContainerClient(containerDefinition, externalClient, inttraContainerClient);
        List<Container> result = client.getContainers();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
    }

    // Helper methods
    private List<Container> createMockContainers() {
        Container container1 = new Container();
        container1.setSize("20");
        container1.setHeight("8 6");
        container1.setType("REEF");
        container1.setIso("22R1");
        container1.setName("20NOR");
        container1.setLabel("20' Reefer Standard");
        container1.setOperational(false);

        Container container2 = new Container();
        container2.setSize("40");
        container2.setHeight("8 6");
        container2.setType("DRY");
        container2.setIso("42G1");
        container2.setName("40DRY");
        container2.setLabel("40' Dry Standard");
        container2.setOperational(true);

        return Arrays.asList(container1, container2);
    }
}
