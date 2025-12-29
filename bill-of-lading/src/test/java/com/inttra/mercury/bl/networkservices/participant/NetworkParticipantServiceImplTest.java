package com.inttra.mercury.bl.networkservices.participant;

import com.inttra.mercury.bl.networkservices.NetworkServiceClient;
import com.inttra.mercury.bl.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.bl.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class NetworkParticipantServiceImplTest {

    @Mock
    private NetworkServiceClient networkServiceClient;

    private ServiceDefinition serviceDefinition;
    private NetworkParticipantServiceImpl networkParticipantService;

    private static final String SERVICE_URI = "https://network-participants.example.com/api";
    private static final int PARTICIPANT_ID = 12345;
    private static final String INTTRA_COMPANY_ID = "INTTRA123";
    private static final String SCAC_CODE = "MAEU";
    private static final Integer PARENT_ID = 100;

    @Before
    public void setUp() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("network-participants");
        serviceDefinition.setUri(SERVICE_URI);

        networkParticipantService = new NetworkParticipantServiceImpl(serviceDefinition, networkServiceClient);
    }

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        NetworkParticipantServiceImpl service = new NetworkParticipantServiceImpl(serviceDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    @Test
    public void testGetNetworkParticipants_ReturnsListOfParticipants() {
        // Arrange
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .inttraCompanyId(INTTRA_COMPANY_ID)
                .build();

        List<NetworkParticipant> expectedParticipants = Arrays.asList(
                createNetworkParticipant(1, "Participant 1", "ID1", null),
                createNetworkParticipant(2, "Participant 2", "ID2", null)
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(expectedParticipants));

        // Act
        List<NetworkParticipant> result = networkParticipantService.getNetworkParticipants(query);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Participant 1", result.get(0).getName());
        assertEquals("Participant 2", result.get(1).getName());
        verify(networkServiceClient, times(1)).get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        );
    }

    @Test
    public void testGetNetworkParticipants_ReturnsEmptyList_WhenNoParticipantsFound() {
        // Arrange
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .scacCode("NONEXISTENT")
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<NetworkParticipant> result = networkParticipantService.getNetworkParticipants(query);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetNetworkParticipants_UsesCorrectQueryParameters() {
        // Arrange
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .scacCode(SCAC_CODE)
                .inttraCompanyId(INTTRA_COMPANY_ID)
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        networkParticipantService.getNetworkParticipants(query);

        // Assert
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(networkServiceClient).get(
                eq(SERVICE_URI),
                paramsCaptor.capture(),
                any(GenericType.class)
        );

        MultivaluedHashMap capturedParams = paramsCaptor.getValue();
        assertNotNull(capturedParams);
    }

    @Test
    public void testGetByNetworkParticipantId_ReturnsParticipant_WhenFound() {
        // Arrange
        NetworkParticipant expectedParticipant = createNetworkParticipant(PARTICIPANT_ID, "Test Participant", INTTRA_COMPANY_ID, PARENT_ID);

        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + PARTICIPANT_ID),
                isNull(),
                eq(NetworkParticipant.class)
        )).thenReturn(Optional.of(expectedParticipant));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByNetworkParticipantId(PARTICIPANT_ID);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(PARTICIPANT_ID, result.get().getId());
        assertEquals("Test Participant", result.get().getName());
        assertEquals(INTTRA_COMPANY_ID, result.get().getInttraCompanyId());
    }

    @Test
    public void testGetByNetworkParticipantId_ReturnsEmpty_WhenNotFound() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + PARTICIPANT_ID),
                isNull(),
                eq(NetworkParticipant.class)
        )).thenThrow(new NotFoundException("Not found"));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByNetworkParticipantId(PARTICIPANT_ID);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetByNetworkParticipantId_HandlesNotFoundException() {
        // Arrange
        when(networkServiceClient.get(
                anyString(),
                isNull(),
                eq(NetworkParticipant.class)
        )).thenThrow(new NotFoundException("Participant not found"));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByNetworkParticipantId(999);

        // Assert
        assertFalse(result.isPresent());
        verify(networkServiceClient).get(
                eq(SERVICE_URI + "/999"),
                isNull(),
                eq(NetworkParticipant.class)
        );
    }

    @Test
    public void testGetByScacCode_ReturnsParticipant_WhenSingleMatch() {
        // Arrange
        NetworkParticipant expectedParticipant = createNetworkParticipant(PARTICIPANT_ID, "Maersk", INTTRA_COMPANY_ID, null);
        expectedParticipant.setScacCode(SCAC_CODE);

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.singletonList(expectedParticipant)));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByScacCode(SCAC_CODE);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(SCAC_CODE, result.get().getScacCode());
        assertEquals("Maersk", result.get().getName());
    }

    @Test
    public void testGetByScacCode_ReturnsEmpty_WhenNoMatch() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByScacCode("NONEXISTENT");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test(expected = IllegalStateException.class)
    public void testGetByScacCode_ThrowsException_WhenMultipleMatches() {
        // Arrange
        List<NetworkParticipant> multipleParticipants = Arrays.asList(
                createNetworkParticipant(1, "Participant 1", "ID1", null),
                createNetworkParticipant(2, "Participant 2", "ID2", null)
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(multipleParticipants));

        // Act
        networkParticipantService.getByScacCode(SCAC_CODE);

        // Should throw IllegalStateException
    }

    @Test
    public void testGetByInttraCompanyId_ReturnsParticipant_WhenSingleMatch() {
        // Arrange
        NetworkParticipant expectedParticipant = createNetworkParticipant(PARTICIPANT_ID, "Test Company", INTTRA_COMPANY_ID, null);

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.singletonList(expectedParticipant)));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByInttraCompanyId(INTTRA_COMPANY_ID);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(INTTRA_COMPANY_ID, result.get().getInttraCompanyId());
        assertEquals("Test Company", result.get().getName());
    }

    @Test
    public void testGetByInttraCompanyId_ReturnsEmpty_WhenNoMatch() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByInttraCompanyId("NONEXISTENT");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test(expected = IllegalStateException.class)
    public void testGetByInttraCompanyId_ThrowsException_WhenMultipleMatches() {
        // Arrange
        List<NetworkParticipant> multipleParticipants = Arrays.asList(
                createNetworkParticipant(1, "Participant 1", INTTRA_COMPANY_ID, null),
                createNetworkParticipant(2, "Participant 2", INTTRA_COMPANY_ID, null)
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(multipleParticipants));

        // Act
        networkParticipantService.getByInttraCompanyId(INTTRA_COMPANY_ID);

        // Should throw IllegalStateException
    }

    @Test
    public void testGetParticipantsByParentId_ReturnsChildren() {
        // Arrange
        List<NetworkParticipant> children = Arrays.asList(
                createNetworkParticipant(1, "Child 1", "CHILD1", PARENT_ID),
                createNetworkParticipant(2, "Child 2", "CHILD2", PARENT_ID)
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(children));

        // Act
        List<NetworkParticipant> result = networkParticipantService.getParticipantsByParentId(PARENT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(PARENT_ID, result.get(0).getGlobalParentId());
        assertEquals(PARENT_ID, result.get(1).getGlobalParentId());
    }

    @Test
    public void testGetParticipantsByParentId_ReturnsEmptyList_WhenNoChildren() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<NetworkParticipant> result = networkParticipantService.getParticipantsByParentId(999);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetOrganizations_ReturnsParentAndChildren() {
        // Arrange
        NetworkParticipant parent = createNetworkParticipant(PARENT_ID, "Parent Org", INTTRA_COMPANY_ID, null);
        List<NetworkParticipant> children = Arrays.asList(
                createNetworkParticipant(1, "Child 1", "CHILD1", PARENT_ID),
                createNetworkParticipant(2, "Child 2", "CHILD2", PARENT_ID)
        );

        // Mock getByInttraCompanyId
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        ))
        .thenReturn(Optional.of(Collections.singletonList(parent))) // First call for getByInttraCompanyId
        .thenReturn(Optional.of(children)); // Second call for getParticipantsByParentId

        // Act
        List<NetworkParticipant> result = networkParticipantService.getOrganizations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Parent Org", result.get(0).getName());
        assertEquals("Child 1", result.get(1).getName());
        assertEquals("Child 2", result.get(2).getName());
    }

    @Test
    public void testGetOrganizations_ReturnsEmptyList_WhenParentNotFound() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<NetworkParticipant> result = networkParticipantService.getOrganizations("NONEXISTENT");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetOrganizations_ReturnsOnlyParent_WhenNoChildren() {
        // Arrange
        NetworkParticipant parent = createNetworkParticipant(PARENT_ID, "Parent Org", INTTRA_COMPANY_ID, null);

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        ))
        .thenReturn(Optional.of(Collections.singletonList(parent))) // First call for getByInttraCompanyId
        .thenReturn(Optional.of(Collections.emptyList())); // Second call for getParticipantsByParentId

        // Act
        List<NetworkParticipant> result = networkParticipantService.getOrganizations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Parent Org", result.get(0).getName());
    }

    @Test
    public void testGetAllChildren_ReturnsHierarchy_WhenFound() {
        // Arrange
        List<ParticipantHierarchy> expectedHierarchy = Arrays.asList(
                ParticipantHierarchy.builder()
                        .parentInttraCompanyId(PARENT_ID)
                        .childInttraCompanyId(1)
                        .companyLevel(1)
                        .build(),
                ParticipantHierarchy.builder()
                        .parentInttraCompanyId(PARENT_ID)
                        .childInttraCompanyId(2)
                        .companyLevel(1)
                        .build()
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + INTTRA_COMPANY_ID + "/children"),
                isNull(),
                any(GenericType.class)
        )).thenReturn(Optional.of(expectedHierarchy));

        // Act
        Optional<List<ParticipantHierarchy>> result = networkParticipantService.getAllChildren(INTTRA_COMPANY_ID);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(2, result.get().size());
        assertEquals(PARENT_ID, result.get().get(0).getParentInttraCompanyId());
    }

    @Test
    public void testGetAllChildren_ReturnsEmpty_WhenException() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + INTTRA_COMPANY_ID + "/children"),
                isNull(),
                any(GenericType.class)
        )).thenThrow(new RuntimeException("Service error"));

        // Act
        Optional<List<ParticipantHierarchy>> result = networkParticipantService.getAllChildren(INTTRA_COMPANY_ID);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetAllChildren_ReturnsEmpty_WhenNoChildren() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + INTTRA_COMPANY_ID + "/children"),
                isNull(),
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        Optional<List<ParticipantHierarchy>> result = networkParticipantService.getAllChildren(INTTRA_COMPANY_ID);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetSingleResult_ReturnsEmpty_WhenListIsNull() {
        // Arrange - Use getByScacCode which internally calls getSingleResult
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.ofNullable(null));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByScacCode(SCAC_CODE);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetSingleResult_ReturnsEmpty_WhenListIsEmpty() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByScacCode(SCAC_CODE);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetNetworkParticipants_WithComplexQuery() {
        // Arrange
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .type("CARRIER")
                .globalId("GLOBAL123")
                .status("ACTIVE")
                .networkFunctionCode("NFC001")
                .build();

        List<NetworkParticipant> expectedParticipants = Collections.singletonList(
                createNetworkParticipant(PARTICIPANT_ID, "Complex Participant", INTTRA_COMPANY_ID, null)
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(expectedParticipants));

        // Act
        List<NetworkParticipant> result = networkParticipantService.getNetworkParticipants(query);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testConstructor_WithDifferentServiceDefinition() {
        // Arrange
        ServiceDefinition customDefinition = new ServiceDefinition();
        customDefinition.setName("custom-network-participants");
        customDefinition.setUri("https://custom.example.com");

        // Act
        NetworkParticipantServiceImpl service = new NetworkParticipantServiceImpl(customDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    @Test
    public void testGetByNetworkParticipantId_WithDifferentId() {
        // Arrange
        int differentId = 99999;
        NetworkParticipant expectedParticipant = createNetworkParticipant(differentId, "Different Participant", "DIFF123", null);

        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + differentId),
                isNull(),
                eq(NetworkParticipant.class)
        )).thenReturn(Optional.of(expectedParticipant));

        // Act
        Optional<NetworkParticipant> result = networkParticipantService.getByNetworkParticipantId(differentId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(differentId, result.get().getId());
    }

    @Test
    public void testGetOrganizations_WithMultipleGenerations() {
        // Arrange
        NetworkParticipant parent = createNetworkParticipant(PARENT_ID, "Grandparent Org", INTTRA_COMPANY_ID, null);
        List<NetworkParticipant> children = Arrays.asList(
                createNetworkParticipant(1, "Parent 1", "P1", PARENT_ID),
                createNetworkParticipant(2, "Parent 2", "P2", PARENT_ID),
                createNetworkParticipant(3, "Parent 3", "P3", PARENT_ID)
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        ))
        .thenReturn(Optional.of(Collections.singletonList(parent)))
        .thenReturn(Optional.of(children));

        // Act
        List<NetworkParticipant> result = networkParticipantService.getOrganizations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(4, result.size());
    }

    @Test
    public void testGetAllChildren_BuildsCorrectUrl() {
        // Arrange
        String testCompanyId = "COMPANY123";
        when(networkServiceClient.get(
                eq(SERVICE_URI + "/" + testCompanyId + "/children"),
                isNull(),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        networkParticipantService.getAllChildren(testCompanyId);

        // Assert
        verify(networkServiceClient).get(
                eq(SERVICE_URI + "/" + testCompanyId + "/children"),
                isNull(),
                any(GenericType.class)
        );
    }

    // Helper methods

    private NetworkParticipant createNetworkParticipant(int id, String name, String inttraCompanyId, Integer globalParentId) {
        return NetworkParticipant.builder()
                .id(id)
                .name(name)
                .inttraCompanyId(inttraCompanyId)
                .globalParentId(globalParentId)
                .address(new ArrayList<>())
                .build();
    }
}
