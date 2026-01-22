package com.inttra.mercury.connections.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.PTUI.CarrierSettingsResponse;
import com.inttra.mercury.connections.model.PTUI.CustomerConnectionManageResponse;
import com.inttra.mercury.connections.model.PTUI.DuplicateRequestException;
import com.inttra.mercury.connections.model.PTUI.PTUIConnection;
import com.inttra.mercury.connections.model.PTUI.ServiceResponse;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.service.ConnectionInvitationService;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import com.inttra.mercury.connections.service.ConnectionService;
import com.inttra.mercury.connections.service.ConnectionsAuditTrailService;
import com.inttra.mercury.connections.service.InvitationValidationService;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConnectionsResourceUnitTest {

    @Mock
    private ConnectionSearchService connectionSearchService;

    @Mock
    private ConnectionInvitationService connectionInvitationService;

    @Mock
    private InvitationValidationService invitationValidationService;

    @Mock
    private ConnectionService connectionService;

    @Mock
    private ConnectionsAuditTrailService connAuditTrailService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    private ConnectionsResource resource;

    @BeforeEach
    void setUp() {
        resource = new ConnectionsResource(
                connectionSearchService,
                connectionInvitationService,
                invitationValidationService,
                connectionService,
                connAuditTrailService
        );
    }

    @Test
    void testSearchConnections_success() throws Exception {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(123);
        
        Connection connection = new Connection();
        List<Connection> expectedConnections = Arrays.asList(connection);
        when(connectionSearchService.search(any(), any(), any(), anyInt(), anyBoolean(), anyBoolean()))
                .thenReturn(expectedConnections);

        List<Connection> result = assertDoesNotThrow(() ->
                resource.searchConnections(securityContext, ConnectionType.CUSTOMER, "ShippingInstruction", "testName", true, false)
        );

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(connectionSearchService).search(eq(ConnectionType.CUSTOMER), any(ModuleType.class), eq("testName"), eq(123), eq(true), eq(false));
    }

    @Test
    void testSearchConnections_nullPrincipal_throwsNotFoundException() {
        when(securityContext.getUserPrincipal()).thenReturn(null);

        assertThrows(NotFoundException.class, () ->
                resource.searchConnections(securityContext, ConnectionType.CUSTOMER, "ShippingInstruction", null, false, false)
        );
    }

    @Test
    void testSearchConnections_nullCompanyId_throwsNotFoundException() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(null);

        assertThrows(NotFoundException.class, () ->
                resource.searchConnections(securityContext, ConnectionType.CUSTOMER, "ShippingInstruction", null, false, false)
        );
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void testSearchConnections_withIncludeSourceGlobal(boolean includeSourceGlobal) throws Exception {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(456);
        when(connectionSearchService.search(any(), any(), isNull(), anyInt(), eq(includeSourceGlobal), anyBoolean()))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() ->
                resource.searchConnections(securityContext, ConnectionType.CARRIER, "ShippingInstruction", null, includeSourceGlobal, false)
        );

        verify(connectionSearchService).search(any(), any(), isNull(), anyInt(), eq(includeSourceGlobal), anyBoolean());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void testSearchConnections_withOnlyGlobalCompanies(boolean onlyGlobal) throws Exception {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(789);
        when(connectionSearchService.search(any(), any(), isNull(), anyInt(), anyBoolean(), eq(onlyGlobal)))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() ->
                resource.searchConnections(securityContext, ConnectionType.CUSTOMER, "ShippingInstruction", null, false, onlyGlobal)
        );

        verify(connectionSearchService).search(any(), any(), isNull(), anyInt(), anyBoolean(), eq(onlyGlobal));
    }

    @Test
    void testVerifyConnection_success() {
        Set<Integer> idsToVerify = new HashSet<>(Arrays.asList(1, 2, 3));
        Map<Integer, Boolean> expectedResult = new HashMap<>();
        expectedResult.put(1, true);
        expectedResult.put(2, false);
        expectedResult.put(3, true);

        when(connectionSearchService.verifyConnectionBetweenParticipants(anyInt(), anyInt(), any(), any(), anySet()))
                .thenReturn(expectedResult);

        Map<Integer, Boolean> result = assertDoesNotThrow(() ->
                resource.verifyConnection(100, 200, ConnectionType.CUSTOMER, "ShippingInstruction", idsToVerify)
        );

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(connectionSearchService).verifyConnectionBetweenParticipants(eq(100), eq(200), eq(ConnectionType.CUSTOMER), any(ModuleType.class), eq(idsToVerify));
    }

    @Test
    void testVerifyConnection_withNullGlobalParticipantId() {
        Set<Integer> idsToVerify = Collections.singleton(1);
        when(connectionSearchService.verifyConnectionBetweenParticipants(isNull(), anyInt(), any(), any(), anySet()))
                .thenReturn(Collections.emptyMap());

        assertDoesNotThrow(() ->
                resource.verifyConnection(null, 200, ConnectionType.CARRIER, "ShippingInstruction", idsToVerify)
        );

        verify(connectionSearchService).verifyConnectionBetweenParticipants(isNull(), eq(200), any(), any(), anySet());
    }

    @Test
    void testConnect_success() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        ParticipantConnection participantConnection = ParticipantConnection.builder()
                .sourceNetworkParticipantId(1)
                .targetNetworkParticipantId(2)
                .build();
        Connection connection = new Connection();
        when(connectionInvitationService.connect(any(), any())).thenReturn(Optional.of(connection));

        Optional<Connection> result = assertDoesNotThrow(() ->
                resource.connect(securityContext, participantConnection)
        );

        assertTrue(result.isPresent());
        verify(connectionInvitationService).connect(eq(principal), eq(participantConnection));
    }

    @Test
    void testConnect_participantNotFound_throwsNotFoundException() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        ParticipantConnection participantConnection = ParticipantConnection.builder().build();
        when(connectionInvitationService.connect(any(), any()))
                .thenThrow(new ParticipantNotFoundException(1));

        assertThrows(NotFoundException.class, () ->
                resource.connect(securityContext, participantConnection)
        );
    }

    @Test
    void testDeleteConnection_success() {
        ParticipantConnection participantConnection = ParticipantConnection.builder()
                .sourceNetworkParticipantId(1)
                .targetNetworkParticipantId(2)
                .build();

        assertDoesNotThrow(() -> resource.deleteConnection(participantConnection));

        verify(connectionInvitationService).delete(eq(participantConnection));
    }

    @Test
    void testDeleteConnection_participantNotFound_throwsNotFoundException() {
        ParticipantConnection participantConnection = ParticipantConnection.builder().build();
        doThrow(new ParticipantNotFoundException(1))
                .when(connectionInvitationService).delete(any());

        assertThrows(NotFoundException.class, () ->
                resource.deleteConnection(participantConnection)
        );
    }

    @Test
    void testBulkApproveConnections_success() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        BulkConnectionRequest bulkRequest = BulkConnectionRequest.builder()
                .connections(Collections.emptyList())
                .build();

        ServiceResponse result = assertDoesNotThrow(() ->
                resource.bulkApproveConnections(securityContext, bulkRequest)
        );

        assertNotNull(result);
        assertNotNull(result.getContent());
        com.inttra.mercury.connections.model.PTUI.Payload payload = (com.inttra.mercury.connections.model.PTUI.Payload) result.getContent();
        assertNotNull(payload.getCarrierSettingsResponse());
        assertEquals("Success", payload.getCarrierSettingsResponse().getOperationSuccessFlag());
        verify(connectionService).bulkApproveConnections(eq(principal), eq(bulkRequest));
    }

    @Test
    void testBulkApproveConnections_duplicateRequest() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        BulkConnectionRequest bulkRequest = BulkConnectionRequest.builder()
                .connections(Collections.emptyList())
                .build();
        
        com.inttra.mercury.connections.model.CustomerConnection dupConnection = com.inttra.mercury.connections.model.CustomerConnection.builder()
                .companyAlias("TestAlias")
                .build();
        
        doThrow(new DuplicateRequestException("Duplicate found"))
                .when(connectionService).bulkApproveConnections(any(), any());
        when(connectionService.getDuplicateConnectionsFromRequest(any()))
                .thenReturn(Collections.singletonList(dupConnection));

        ServiceResponse result = assertDoesNotThrow(() ->
                resource.bulkApproveConnections(securityContext, bulkRequest)
        );

        assertNotNull(result);
        com.inttra.mercury.connections.model.PTUI.Payload payload = (com.inttra.mercury.connections.model.PTUI.Payload) result.getContent();
        assertNotNull(payload.getCarrierSettingsResponse());
        assertEquals("Duplicate", payload.getCarrierSettingsResponse().getOperationSuccessFlag());
        assertNotNull(payload.getCarrierSettingsResponse().getDuplicateAliases());
        assertEquals(1, payload.getCarrierSettingsResponse().getDuplicateAliases().size());
    }

    @Test
    void testBulkApproveConnections_generalException() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        BulkConnectionRequest bulkRequest = BulkConnectionRequest.builder().build();
        
        doThrow(new RuntimeException("Service error"))
                .when(connectionService).bulkApproveConnections(any(), any());

        ServiceResponse result = assertDoesNotThrow(() ->
                resource.bulkApproveConnections(securityContext, bulkRequest)
        );

        assertNotNull(result);
        com.inttra.mercury.connections.model.PTUI.Payload payload = (com.inttra.mercury.connections.model.PTUI.Payload) result.getContent();
        assertNotNull(payload.getCarrierSettingsResponse());
        assertEquals("Failed", payload.getCarrierSettingsResponse().getOperationSuccessFlag());
        assertNotNull(payload.getCarrierSettingsResponse().getErrorList());
        assertFalse(payload.getCarrierSettingsResponse().getErrorList().isEmpty());
    }

    @Test
    void testBulkDeclineConnections_success() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        BulkConnectionRequest bulkRequest = BulkConnectionRequest.builder()
                .connections(Collections.emptyList())
                .build();

        ServiceResponse result = assertDoesNotThrow(() ->
                resource.bulkDeclineConnections(securityContext, bulkRequest)
        );

        assertNotNull(result);
        assertNotNull(result.getContent());
        com.inttra.mercury.connections.model.PTUI.Payload payload = (com.inttra.mercury.connections.model.PTUI.Payload) result.getContent();
        assertNotNull(payload.getCarrierSettingsResponse());
        assertEquals("Success", payload.getCarrierSettingsResponse().getOperationSuccessFlag());
        verify(connectionService).bulkDeclineConnections(eq(principal), eq(bulkRequest));
    }

    @Test
    void testBulkDeclineConnections_exception() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        BulkConnectionRequest bulkRequest = BulkConnectionRequest.builder().build();
        
        doThrow(new RuntimeException("Decline error"))
                .when(connectionService).bulkDeclineConnections(any(), any());

        ServiceResponse result = assertDoesNotThrow(() ->
                resource.bulkDeclineConnections(securityContext, bulkRequest)
        );

        assertNotNull(result);
        com.inttra.mercury.connections.model.PTUI.Payload payload = (com.inttra.mercury.connections.model.PTUI.Payload) result.getContent();
        assertNotNull(payload.getCarrierSettingsResponse());
        assertEquals("Failed", payload.getCarrierSettingsResponse().getOperationSuccessFlag());
        assertNotNull(payload.getCarrierSettingsResponse().getErrorList());
    }

    @Test
    void testManageConnection_success() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        ConnectionRequest connectionRequest = ConnectionRequest.builder()
                .carrierId("100")
                .partnerCompanyId("200")
                .build();

        ServiceResponse result = assertDoesNotThrow(() ->
                resource.manageConnection(securityContext, connectionRequest)
        );

        assertNotNull(result);
        assertNotNull(result.getContent());
        com.inttra.mercury.connections.model.PTUI.Payload payload = (com.inttra.mercury.connections.model.PTUI.Payload) result.getContent();
        assertNotNull(payload.getCustomerConnectionManageResponse());
        assertEquals("Success", payload.getCustomerConnectionManageResponse().getOperationStatus());
        verify(connectionService).manageCustomerConnection(eq(principal), eq(connectionRequest));
    }

    @Test
    void testManageConnection_exception() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        ConnectionRequest connectionRequest = ConnectionRequest.builder().build();
        
        doThrow(new RuntimeException("Management error"))
                .when(connectionService).manageCustomerConnection(any(), any());

        ServiceResponse result = assertDoesNotThrow(() ->
                resource.manageConnection(securityContext, connectionRequest)
        );

        assertNotNull(result);
        com.inttra.mercury.connections.model.PTUI.Payload payload = (com.inttra.mercury.connections.model.PTUI.Payload) result.getContent();
        assertNotNull(payload.getCustomerConnectionManageResponse());
        assertEquals("Failed", payload.getCustomerConnectionManageResponse().getOperationStatus());
        assertNotNull(payload.getCustomerConnectionManageResponse().getErrorMessage());
    }

    @Test
    void testGetConnectionsAuditTrail_success() {
        ConnectionsAuditTrail auditTrail = ConnectionsAuditTrail.builder()
                .auditTrailId("audit123")
                .build();
        List<ConnectionsAuditTrail> expectedTrails = Arrays.asList(auditTrail);
        
        when(connAuditTrailService.getConnectionsAuditTrail(anyString(), any()))
                .thenReturn(expectedTrails);

        List<ConnectionsAuditTrail> result = assertDoesNotThrow(() ->
                resource.getConnectionsAuditTrail(securityContext, "audit123", "ConnectionRulesUpdates")
        );

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(connAuditTrailService).getConnectionsAuditTrail(eq("audit123"), any(Feature.class));
    }

    @Test
    void testGetConnectionsAuditTrail_multipleFeatures() {
        when(connAuditTrailService.getConnectionsAuditTrail(anyString(), any()))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() ->
                resource.getConnectionsAuditTrail(securityContext, "audit456", "LOAUpdates")
        );

        verify(connAuditTrailService).getConnectionsAuditTrail(eq("audit456"), any(Feature.class));
    }

    @Test
    void testGetConnectionsAuditTrail_emptyResults() {
        when(connAuditTrailService.getConnectionsAuditTrail(anyString(), any()))
                .thenReturn(Collections.emptyList());

        List<ConnectionsAuditTrail> result = assertDoesNotThrow(() ->
                resource.getConnectionsAuditTrail(securityContext, "audit789", "CarrierConnectionUpdates")
        );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
