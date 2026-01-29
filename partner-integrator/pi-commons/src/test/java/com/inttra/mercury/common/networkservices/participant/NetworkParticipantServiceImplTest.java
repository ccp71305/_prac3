package com.inttra.mercury.common.networkservices.participant;

import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NetworkParticipantServiceImplTest {

    @Mock
    NetworkServiceClient client;

    NetworkParticipantServiceImpl service;

    @BeforeEach
    public void setUp(){
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("NetworkParticipantService");
        serviceDefinition.setUri("http://localhost:8080/participant/ ");
        service = new NetworkParticipantServiceImpl(serviceDefinition, client);
    }

    @Test
    void getNetworkParticipants() {
        List<NetworkParticipant> participants = Collections.singletonList(NetworkParticipant.builder().id(123).build());
        doReturn(Optional.of(participants)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThat(service.getNetworkParticipants(NetworkParticipantQuery.builder().scacCode("C20").build())).isNotNull().isNotEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));

        doReturn(Optional.empty()).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThat(service.getNetworkParticipants(NetworkParticipantQuery.builder().scacCode("C20").build())).isNotNull().isEmpty();
        verify(client, times(2)).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getByInttraCompanyId() {
        List<NetworkParticipant> participants = Collections.singletonList(NetworkParticipant.builder().id(123).build());
        doReturn(Optional.of(participants)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThat(service.getByInttraCompanyId("802435")).isNotNull().isNotEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getByScacCode() {
        List<NetworkParticipant> participants = new ArrayList<>(Collections.singletonList(NetworkParticipant.builder().id(123).build()));
        doReturn(Optional.of(participants)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThat(service.getByScacCode("CA20")).isNotNull().isNotEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));

        participants.clear();
        participants.add(NetworkParticipant.builder().id(123).build());
        participants.add(NetworkParticipant.builder().id(456).build());
        doReturn(Optional.of(participants)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThrows(IllegalStateException.class, () -> service.getByScacCode("CA20"));
    }

    @Test
    void getParticipantsByParentId_WithValidParentId_ShouldReturnChildren() {
        // Arrange
        Integer parentId = 100;
        List<NetworkParticipant> childParticipants = new ArrayList<>();
        childParticipants.add(NetworkParticipant.builder().id(101).build());
        childParticipants.add(NetworkParticipant.builder().id(102).build());
        
        doReturn(Optional.of(childParticipants)).when(client).get(
                anyString(), 
                any(MultivaluedHashMap.class), 
                eq(new GenericType<List<NetworkParticipant>>() {}));

        // Act
        List<NetworkParticipant> result = service.getParticipantsByParentId(parentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(101);
        assertThat(result.get(1).getId()).isEqualTo(102);
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getParticipantsByParentId_WithNoChildren_ShouldReturnEmptyList() {
        // Arrange
        Integer parentId = 200;
        doReturn(Optional.empty()).when(client).get(
                anyString(), 
                any(MultivaluedHashMap.class), 
                eq(new GenericType<List<NetworkParticipant>>() {}));

        // Act
        List<NetworkParticipant> result = service.getParticipantsByParentId(parentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getParticipantsByParentId_WithNullParentId_ShouldCallService() {
        // Arrange
        doReturn(Optional.empty()).when(client).get(
                anyString(), 
                any(MultivaluedHashMap.class), 
                eq(new GenericType<List<NetworkParticipant>>() {}));

        // Act
        List<NetworkParticipant> result = service.getParticipantsByParentId(null);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getOrganizations_WithValidInttraId_ShouldReturnOrgAndChildren() {
        // Arrange
        String inttraId = "12345";
        NetworkParticipant parentOrg = NetworkParticipant.builder().id(100).inttraCompanyId(inttraId).build();
        NetworkParticipant child1 = NetworkParticipant.builder().id(101).build();
        NetworkParticipant child2 = NetworkParticipant.builder().id(102).build();
        
        // Mock getByInttraCompanyId (first call)
        doReturn(Optional.of(Collections.singletonList(parentOrg)))
                .doReturn(Optional.of(List.of(child1, child2))) // Mock getParticipantsByParentId (second call)
                .when(client).get(
                        anyString(), 
                        any(MultivaluedHashMap.class), 
                        eq(new GenericType<List<NetworkParticipant>>() {}));

        // Act
        List<NetworkParticipant> result = service.getOrganizations(inttraId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getId()).isEqualTo(100); // Parent
        assertThat(result.get(1).getId()).isEqualTo(101); // Child 1
        assertThat(result.get(2).getId()).isEqualTo(102); // Child 2
        verify(client, times(2)).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getOrganizations_WithOrgButNoChildren_ShouldReturnOrgOnly() {
        // Arrange
        String inttraId = "54321";
        NetworkParticipant parentOrg = NetworkParticipant.builder().id(200).inttraCompanyId(inttraId).build();
        
        // Mock getByInttraCompanyId (first call) - returns parent
        // Mock getParticipantsByParentId (second call) - returns empty
        doReturn(Optional.of(Collections.singletonList(parentOrg)))
                .doReturn(Optional.empty())
                .when(client).get(
                        anyString(), 
                        any(MultivaluedHashMap.class), 
                        eq(new GenericType<List<NetworkParticipant>>() {}));

        // Act
        List<NetworkParticipant> result = service.getOrganizations(inttraId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(200);
        verify(client, times(2)).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getOrganizations_WithNonExistentInttraId_ShouldReturnEmptyList() {
        // Arrange
        String inttraId = "99999";
        
        // Mock getByInttraCompanyId returns empty
        doReturn(Optional.empty()).when(client).get(
                anyString(), 
                any(MultivaluedHashMap.class), 
                eq(new GenericType<List<NetworkParticipant>>() {}));

        // Act
        List<NetworkParticipant> result = service.getOrganizations(inttraId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getOrganizations_WithNullInttraId_ShouldReturnEmptyList() {
        // Arrange
        doReturn(Optional.empty()).when(client).get(
                anyString(), 
                any(MultivaluedHashMap.class), 
                eq(new GenericType<List<NetworkParticipant>>() {}));

        // Act
        List<NetworkParticipant> result = service.getOrganizations(null);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getOrganizations_WithMultipleChildren_ShouldReturnAllOrganizations() {
        // Arrange
        String inttraId = "67890";
        NetworkParticipant parentOrg = NetworkParticipant.builder().id(300).inttraCompanyId(inttraId).build();
        NetworkParticipant child1 = NetworkParticipant.builder().id(301).build();
        NetworkParticipant child2 = NetworkParticipant.builder().id(302).build();
        NetworkParticipant child3 = NetworkParticipant.builder().id(303).build();
        
        // Mock getByInttraCompanyId (first call)
        doReturn(Optional.of(Collections.singletonList(parentOrg)))
                .doReturn(Optional.of(List.of(child1, child2, child3))) // Mock getParticipantsByParentId (second call)
                .when(client).get(
                        anyString(), 
                        any(MultivaluedHashMap.class), 
                        eq(new GenericType<List<NetworkParticipant>>() {}));

        // Act
        List<NetworkParticipant> result = service.getOrganizations(inttraId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(4);
        assertThat(result.get(0).getId()).isEqualTo(300); // Parent
        assertThat(result.get(1).getId()).isEqualTo(301); // Child 1
        assertThat(result.get(2).getId()).isEqualTo(302); // Child 2
        assertThat(result.get(3).getId()).isEqualTo(303); // Child 3
        verify(client, times(2)).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }
}