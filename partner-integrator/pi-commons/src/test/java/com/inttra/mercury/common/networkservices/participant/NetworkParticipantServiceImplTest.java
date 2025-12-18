package com.inttra.mercury.common.networkservices.participant;

import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class NetworkParticipantServiceImplTest {

    @Mock
    private NetworkServiceClient networkServiceClient;

    @Mock
    private ServiceDefinition serviceDefinition;

    private NetworkParticipantServiceImpl networkParticipantService;

    private static final String SERVICE_URI = "http://localhost:8080/network-participants";

    @BeforeEach
    public void setUp() {
        when(serviceDefinition.getUri()).thenReturn(SERVICE_URI);
        networkParticipantService = new NetworkParticipantServiceImpl(serviceDefinition, networkServiceClient);
    }

    @Test
    public void testGetNetworkParticipants_Success() {
        // Arrange
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .scacCode("MAEU")
                .build();

        NetworkParticipant participant1 = NetworkParticipant.builder()
                .id(1)
                .name("Maersk")
                .scacCode("MAEU")
                .build();

        NetworkParticipant participant2 = NetworkParticipant.builder()
                .id(2)
                .name("Maersk Line")
                .scacCode("MAEU")
                .build();

        List<NetworkParticipant> expectedParticipants = Arrays.asList(participant1, participant2);

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(expectedParticipants));

        // Act
        List<NetworkParticipant> result = networkParticipantService.getNetworkParticipants(query);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedParticipants);
        verify(networkServiceClient).get(eq(SERVICE_URI), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    public void testGetNetworkParticipants_EmptyResult() {
        // Arrange
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .scacCode("XXXX")
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<NetworkParticipant> result = networkParticipantService.getNetworkParticipants(query);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetByNetworkParticipantId_Success() {
        // Arrange
        int participantId = 123;
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(participantId)
                .name("Test Company")
                .inttraCompanyId("COMP123")
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + participantId),
                eq(null),
                eq(NetworkParticipant.class)
        )).thenReturn(Optional.of(participant));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByNetworkParticipantId(participantId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(participant);
        assertThat(result.get().getId()).isEqualTo(participantId);
    }

    @Test
    public void testGetByNetworkParticipantId_NotFound() {
        // Arrange
        int participantId = 999;

        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + participantId),
                eq(null),
                eq(NetworkParticipant.class)
        )).thenThrow(new NotFoundException("Participant not found"));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByNetworkParticipantId(participantId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetByScacCode_Success() {
        // Arrange
        String scacCode = "MAEU";
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(1)
                .name("Maersk")
                .scacCode(scacCode)
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.singletonList(participant)));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByScacCode(scacCode);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getScacCode()).isEqualTo(scacCode);

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(networkServiceClient).get(eq(SERVICE_URI), paramsCaptor.capture(), any(GenericType.class));
    }

    @Test
    public void testGetByScacCode_NotFound() {
        // Arrange
        String scacCode = "XXXX";

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByScacCode(scacCode);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetByScacCode_MultipleResults() {
        // Arrange
        String scacCode = "MAEU";
        NetworkParticipant participant1 = NetworkParticipant.builder()
                .id(1)
                .name("Maersk 1")
                .scacCode(scacCode)
                .build();

        NetworkParticipant participant2 = NetworkParticipant.builder()
                .id(2)
                .name("Maersk 2")
                .scacCode(scacCode)
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Arrays.asList(participant1, participant2)));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> networkParticipantService.getByScacCode(scacCode));
    }

    @Test
    public void testGetByInttraCompanyId_Success() {
        // Arrange
        String inttraCompanyId = "COMP123";
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(1)
                .name("Test Company")
                .inttraCompanyId(inttraCompanyId)
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.singletonList(participant)));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByInttraCompanyId(inttraCompanyId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getInttraCompanyId()).isEqualTo(inttraCompanyId);
    }

    @Test
    public void testGetByInttraCompanyId_NotFound() {
        // Arrange
        String inttraCompanyId = "COMP999";

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByInttraCompanyId(inttraCompanyId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetByInttraCompanyId_MultipleResults() {
        // Arrange
        String inttraCompanyId = "COMP123";
        NetworkParticipant participant1 = NetworkParticipant.builder()
                .id(1)
                .name("Company 1")
                .inttraCompanyId(inttraCompanyId)
                .build();

        NetworkParticipant participant2 = NetworkParticipant.builder()
                .id(2)
                .name("Company 2")
                .inttraCompanyId(inttraCompanyId)
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Arrays.asList(participant1, participant2)));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> networkParticipantService.getByInttraCompanyId(inttraCompanyId));
    }

    @Test
    public void testGetParticipantsByParentId_Success() {
        // Arrange
        Integer parentId = 100;
        NetworkParticipant child1 = NetworkParticipant.builder()
                .id(1)
                .name("Child 1")
                .globalParentId(parentId)
                .build();

        NetworkParticipant child2 = NetworkParticipant.builder()
                .id(2)
                .name("Child 2")
                .globalParentId(parentId)
                .build();

        List<NetworkParticipant> expectedChildren = Arrays.asList(child1, child2);

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(expectedChildren));

        // Act
        List<NetworkParticipant> result = networkParticipantService.getParticipantsByParentId(parentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedChildren);
    }

    @Test
    public void testGetParticipantsByParentId_NoChildren() {
        // Arrange
        Integer parentId = 100;

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<NetworkParticipant> result = networkParticipantService.getParticipantsByParentId(parentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetOrganizations_WithChildren() {
        // Arrange
        String inttraId = "COMP123";
        NetworkParticipant parent = NetworkParticipant.builder()
                .id(100)
                .name("Parent Company")
                .inttraCompanyId(inttraId)
                .build();

        NetworkParticipant child1 = NetworkParticipant.builder()
                .id(1)
                .name("Child 1")
                .globalParentId(100)
                .build();

        NetworkParticipant child2 = NetworkParticipant.builder()
                .id(2)
                .name("Child 2")
                .globalParentId(100)
                .build();

        List<NetworkParticipant> children = Arrays.asList(child1, child2);

        // Mock getByInttraCompanyId
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.singletonList(parent)))
          .thenReturn(Optional.of(children));

        // Act
        List<NetworkParticipant> result = networkParticipantService.getOrganizations(inttraId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(3);
        assertThat(result.get(0)).isEqualTo(parent);
        assertThat(result.get(1)).isEqualTo(child1);
        assertThat(result.get(2)).isEqualTo(child2);
    }

    @Test
    public void testGetOrganizations_WithoutChildren() {
        // Arrange
        String inttraId = "COMP456";
        NetworkParticipant parent = NetworkParticipant.builder()
                .id(200)
                .name("Standalone Company")
                .inttraCompanyId(inttraId)
                .build();

        // Mock getByInttraCompanyId to return parent
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.singletonList(parent)))
          .thenReturn(Optional.empty());

        // Act
        List<NetworkParticipant> result = networkParticipantService.getOrganizations(inttraId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(parent);
    }

    @Test
    public void testGetOrganizations_ParentNotFound() {
        // Arrange
        String inttraId = "COMP999";

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        List<NetworkParticipant> result = networkParticipantService.getOrganizations(inttraId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetSingleResult_NullList() {
        // Arrange
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .scacCode("TEST")
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.ofNullable(null));

        // Act
        List<NetworkParticipant> result = networkParticipantService.getNetworkParticipants(query);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetByNetworkParticipantId_EmptyOptional() {
        // Arrange
        int participantId = 123;

        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + participantId),
                eq(null),
                eq(NetworkParticipant.class)
        )).thenReturn(Optional.empty());

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByNetworkParticipantId(participantId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetByScacCode_NullList() {
        // Arrange
        String scacCode = "MAEU";

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.ofNullable(null));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByScacCode(scacCode);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetByInttraCompanyId_NullList() {
        // Arrange
        String inttraCompanyId = "COMP123";

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.ofNullable(null));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByInttraCompanyId(inttraCompanyId);

        // Assert
        assertThat(result).isEmpty();
    }
}

