package com.inttra.mercury.rates.networkservices.participant;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.networkservices.NetworkClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NetworkParticipantClientTest {

    @Mock
    private ServiceDefinition participantServiceDefinition;

    @Mock
    private NetworkClient networkClient;

    @Captor
    private ArgumentCaptor<MultivaluedHashMap<String, Object>> paramsCaptor;

    @Captor
    private ArgumentCaptor<String> urlCaptor;

    private NetworkParticipantClient networkParticipantClient;

    @BeforeEach
    void setUp() {
        lenient().when(participantServiceDefinition.getUri()).thenReturn("http://participant-service/api");
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkClient);
    }

    @Test
    void constructor_shouldInitializeSuccessfully() {
        // When
        NetworkParticipantClient client = new NetworkParticipantClient(participantServiceDefinition, networkClient);

        // Then
        assertThat(client).isNotNull();
    }

    @Test
    void getAllScacCodes_shouldReturnAllScacCodes_whenCarriersExist() {
        // Given
        NetworkParticipant carrier1 = createNetworkParticipant(1, "Carrier VO 1", "MSCU");
        NetworkParticipant carrier2 = createNetworkParticipant(2, "Carrier VO 2", "MAEU");
        NetworkParticipant carrier3 = createNetworkParticipant(3, "Carrier NVO 1", "CMDU");
        NetworkParticipant carrier4 = createNetworkParticipant(4, "Carrier NVO 2", "COSU");

        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Arrays.asList(carrier1, carrier2))  // First call for VO
                .thenReturn(Arrays.asList(carrier3, carrier4)); // Second call for NVO

        // When
        Set<String> scacCodes = networkParticipantClient.getAllScacCodes();

        // Then
        assertThat(scacCodes).containsExactlyInAnyOrder("MSCU", "MAEU", "CMDU", "COSU");
        verify(networkClient, times(2)).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getAllScacCodes_shouldFilterNullScacCodes() {
        // Given
        NetworkParticipant carrier1 = createNetworkParticipant(1, "Carrier 1", "MSCU");
        NetworkParticipant carrier2 = createNetworkParticipant(2, "Carrier 2", null);
        NetworkParticipant carrier3 = createNetworkParticipant(3, "Carrier 3", "MAEU");

        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Arrays.asList(carrier1, carrier2))
                .thenReturn(Arrays.asList(carrier3));

        // When
        Set<String> scacCodes = networkParticipantClient.getAllScacCodes();

        // Then
        assertThat(scacCodes).containsExactlyInAnyOrder("MSCU", "MAEU");
    }

    @Test
    void getAllScacCodes_shouldReturnEmptySet_whenNoCarriersFound() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Collections.emptyList())
                .thenReturn(Collections.emptyList());

        // When
        Set<String> scacCodes = networkParticipantClient.getAllScacCodes();

        // Then
        assertThat(scacCodes).isEmpty();
    }

    @Test
    void getAllScacCodes_shouldHandleDuplicateScacCodes() {
        // Given
        NetworkParticipant carrier1 = createNetworkParticipant(1, "Carrier 1", "MSCU");
        NetworkParticipant carrier2 = createNetworkParticipant(2, "Carrier 2", "MSCU");

        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Arrays.asList(carrier1))
                .thenReturn(Arrays.asList(carrier2));

        // When
        Set<String> scacCodes = networkParticipantClient.getAllScacCodes();

        // Then
        assertThat(scacCodes).containsExactly("MSCU");
    }

    @Test
    void getByScacCode_shouldReturnParticipant_whenScacCodeExists() {
        // Given
        NetworkParticipant participant = createNetworkParticipant(1, "Maersk", "MAEU");
        when(networkClient.get(anyString(), paramsCaptor.capture(), any(GenericType.class)))
                .thenReturn(Arrays.asList(participant));

        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode("MAEU");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getScacCode()).isEqualTo("MAEU");
        assertThat(result.getName()).isEqualTo("Maersk");

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertThat(capturedParams.getFirst("scacCode")).isEqualTo("MAEU");
    }

    @Test
    void getByScacCode_shouldConvertToUpperCase() {
        // Given
        NetworkParticipant participant = createNetworkParticipant(1, "Maersk", "MAEU");
        when(networkClient.get(anyString(), paramsCaptor.capture(), any(GenericType.class)))
                .thenReturn(Arrays.asList(participant));

        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode("maeu");

        // Then
        assertThat(result).isNotNull();
        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertThat(capturedParams.getFirst("scacCode")).isEqualTo("MAEU");
    }

    @Test
    void getByScacCode_shouldReturnNull_whenScacCodeIsNull() {
        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode(null);

        // Then
        assertThat(result).isNull();
        verify(networkClient, never()).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getByScacCode_shouldReturnNull_whenScacCodeIsEmpty() {
        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode("");

        // Then
        assertThat(result).isNull();
        verify(networkClient, never()).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getByScacCode_shouldReturnNull_whenScacCodeIsBlank() {
        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode("   ");

        // Then
        assertThat(result).isNull();
        verify(networkClient, never()).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getByScacCode_shouldReturnNull_whenNetworkClientReturnsNull() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(null);

        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode("MAEU");

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getByScacCode_shouldReturnNull_whenNetworkClientReturnsEmptyList() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Collections.emptyList());

        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode("MAEU");

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getByScacCode_shouldReturnNull_whenListContainsNullElement() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Arrays.asList((NetworkParticipant) null));

        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode("MAEU");

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getByScacCode_shouldUseCaching_whenCalledMultipleTimes() {
        // Given
        NetworkParticipant participant = createNetworkParticipant(1, "Maersk", "MAEU");
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Arrays.asList(participant));

        // When
        NetworkParticipant result1 = networkParticipantClient.getByScacCode("MAEU");
        NetworkParticipant result2 = networkParticipantClient.getByScacCode("MAEU");

        // Then
        assertThat(result1).isNotNull();
        assertThat(result2).isNotNull();
        verify(networkClient, times(1)).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void isScacCodeValid_shouldReturnTrue_whenScacCodeExists() {
        // Given
        NetworkParticipant participant = createNetworkParticipant(1, "Maersk", "MAEU");
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Arrays.asList(participant));

        // When
        boolean result = networkParticipantClient.isScacCodeValid("MAEU");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void isScacCodeValid_shouldReturnFalse_whenScacCodeDoesNotExist() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = networkParticipantClient.isScacCodeValid("INVALID");

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void isScacCodeValid_shouldReturnFalse_whenScacCodeIsNull() {
        // When
        boolean result = networkParticipantClient.isScacCodeValid(null);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void getByInttraCompanyId_shouldReturnParticipant_whenCompanyIdExists() {
        // Given
        NetworkParticipant participant = createNetworkParticipant(1, "Maersk", "MAEU");
        participant.setInttraCompanyId(12345);

        when(networkClient.get(anyString(), paramsCaptor.capture(), any(GenericType.class)))
                .thenReturn(Arrays.asList(participant));

        // When
        NetworkParticipant result = networkParticipantClient.getByInttraCompanyId(12345);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getInttraCompanyId()).isEqualTo(12345);

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertThat(capturedParams.getFirst("inttraCompanyId")).isEqualTo("12345");
    }

    @Test
    void getByInttraCompanyId_shouldReturnNull_whenCompanyIdIsNull() {
        // When
        NetworkParticipant result = networkParticipantClient.getByInttraCompanyId(null);

        // Then
        assertThat(result).isNull();
        verify(networkClient, never()).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getByInttraCompanyId_shouldReturnNull_whenNetworkClientReturnsNull() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(null);

        // When
        NetworkParticipant result = networkParticipantClient.getByInttraCompanyId(12345);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getByInttraCompanyId_shouldReturnNull_whenNetworkClientReturnsEmptyList() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Collections.emptyList());

        // When
        NetworkParticipant result = networkParticipantClient.getByInttraCompanyId(12345);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getByInttraCompanyId_shouldReturnNull_whenListContainsNullElement() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Arrays.asList((NetworkParticipant) null));

        // When
        NetworkParticipant result = networkParticipantClient.getByInttraCompanyId(12345);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getById_shouldReturnParticipant_whenIdExists() {
        // Given
        NetworkParticipant participant = createNetworkParticipant(123, "Maersk", "MAEU");

        when(networkClient.get(urlCaptor.capture(), isNull(), any(GenericType.class)))
                .thenReturn(participant);

        // When
        NetworkParticipant result = networkParticipantClient.getById(123);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(123);
        assertThat(urlCaptor.getValue()).isEqualTo("http://participant-service/api/123");
    }

    @Test
    void getById_shouldReturnNull_whenIdIsNull() {
        // When
        NetworkParticipant result = networkParticipantClient.getById(null);

        // Then
        assertThat(result).isNull();
        verify(networkClient, never()).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getById_shouldReturnNull_whenNetworkClientReturnsNull() {
        // Given
        when(networkClient.get(anyString(), isNull(), any(GenericType.class)))
                .thenReturn(null);

        // When
        NetworkParticipant result = networkParticipantClient.getById(123);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getById_shouldUseCaching_whenCalledMultipleTimes() {
        // Given
        NetworkParticipant participant = createNetworkParticipant(123, "Maersk", "MAEU");

        when(networkClient.get(anyString(), isNull(), any(GenericType.class)))
                .thenReturn(participant);

        // When
        NetworkParticipant result1 = networkParticipantClient.getById(123);
        NetworkParticipant result2 = networkParticipantClient.getById(123);

        // Then
        assertThat(result1).isNotNull();
        assertThat(result2).isNotNull();
        verify(networkClient, times(1)).get(anyString(), isNull(), any(GenericType.class));
    }

    @Test
    void getById_shouldConstructCorrectUrl_whenIdProvided() {
        // Given
        NetworkParticipant participant = createNetworkParticipant(456, "MSC", "MSCU");

        when(networkClient.get(urlCaptor.capture(), isNull(), any(GenericType.class)))
                .thenReturn(participant);

        // When
        networkParticipantClient.getById(456);

        // Then
        assertThat(urlCaptor.getValue()).isEqualTo("http://participant-service/api/456");
    }

    @Test
    void getById_shouldHandleUrlWithTrailingSlash() {
        // Given
        when(participantServiceDefinition.getUri()).thenReturn("http://participant-service/api/");
        NetworkParticipantClient client = new NetworkParticipantClient(participantServiceDefinition, networkClient);
        
        NetworkParticipant participant = createNetworkParticipant(789, "CMA CGM", "CMDU");

        when(networkClient.get(urlCaptor.capture(), isNull(), any(GenericType.class)))
                .thenReturn(participant);

        // When
        client.getById(789);

        // Then
        assertThat(urlCaptor.getValue()).isEqualTo("http://participant-service/api/789");
    }

    @Test
    void cacheLoader_shouldReturnEmptyList_whenNetworkClientReturnsNull() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(null);

        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode("INVALID");

        // Then
        assertThat(result).isNull();
    }

    @Test
    void cacheLoader_shouldReturnEmptyList_whenNetworkClientReturnsEmptyList() {
        // Given
        when(networkClient.get(anyString(), any(), any(GenericType.class)))
                .thenReturn(Collections.emptyList());

        // When
        NetworkParticipant result = networkParticipantClient.getByScacCode("INVALID");

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getAllScacCodes_shouldCallNetworkClientWithCorrectQueries() {
        // Given
        NetworkParticipant carrier1 = createNetworkParticipant(1, "Carrier VO", "MSCU");
        NetworkParticipant carrier2 = createNetworkParticipant(2, "Carrier NVO", "CMDU");

        when(networkClient.get(eq("http://participant-service/api"), paramsCaptor.capture(), any(GenericType.class)))
                .thenReturn(Arrays.asList(carrier1))
                .thenReturn(Arrays.asList(carrier2));

        // When
        networkParticipantClient.getAllScacCodes();

        // Then
        List<MultivaluedHashMap<String, Object>> allParams = paramsCaptor.getAllValues();
        assertThat(allParams).hasSize(2);
        
        // First call should be for Carrier_VO
        assertThat(allParams.get(0).getFirst("networkFunctionCode")).isEqualTo("Carrier_VO");
        
        // Second call should be for Carrier_NVO
        assertThat(allParams.get(1).getFirst("networkFunctionCode")).isEqualTo("Carrier_NVO");
    }

    // Helper method
    private NetworkParticipant createNetworkParticipant(int id, String name, String scacCode) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(id);
        participant.setName(name);
        participant.setScacCode(scacCode);
        participant.setRegistered(true);
        participant.setStatus("ACTIVE");
        return participant;
    }
}
