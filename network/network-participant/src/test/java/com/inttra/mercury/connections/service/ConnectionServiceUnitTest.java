package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.model.PTUI.ServiceResponse;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConnectionServiceUnitTest {

    @Mock
    private ConnectionMercuryService connectionMercuryService;

    @Mock
    private ConnectionInttraService connectionInttraService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private CarrierConnectionService carrierConnectionService;

    private ConnectionService service;

    @BeforeEach
    void setUp() {
        service = new ConnectionService(
                connectionMercuryService,
                connectionInttraService,
                networkParticipantService,
                carrierConnectionService
        );
    }

    @Test
    void testGetPTUIServiceResponseForDuplicates_noDuplicates() {
        BulkConnectionRequest request = new BulkConnectionRequest();
        request.setConnections(Collections.emptyList());

        ServiceResponse response = assertDoesNotThrow(() ->
                service.getPTUIServiceResponseForDuplicates(request)
        );

        assertNotNull(response);
    }

    @Test
    void testGetDuplicateConnectionsFromRequest_emptyRequest() {
        BulkConnectionRequest request = new BulkConnectionRequest();
        request.setConnections(Collections.emptyList());

        List<CustomerConnection> duplicates = assertDoesNotThrow(() ->
                service.getDuplicateConnectionsFromRequest(request)
        );

        assertNotNull(duplicates);
    }
}
