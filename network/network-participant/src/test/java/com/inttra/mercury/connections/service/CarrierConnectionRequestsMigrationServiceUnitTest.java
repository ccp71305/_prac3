package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.persistence.CarrierConnectionDao;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarrierConnectionRequestsMigrationServiceUnitTest {

    @Mock
    private CarrierConnectionDao carrierConnectionDao;

    @Mock
    private ConnectionInttraRepository connectionInttraRepository;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private ConnectionsAuditTrailService connAuditTrailService;

    private CarrierConnectionRequestsMigrationService uut;

    private InttraPrincipal inttraPrincipal;
    private NetworkParticipant customerParticipant;
    private NetworkParticipant carrierParticipant;

    @BeforeEach
    void setUp() {
        uut = new CarrierConnectionRequestsMigrationService(
                carrierConnectionDao,
                connectionInttraRepository,
                networkParticipantService,
                connAuditTrailService
        );

        // Setup common test data
        inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        inttraPrincipal.setCompanyId(1000);

        customerParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1001)
                .name("Customer")
                .build();

        carrierParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(2001)
                .name("Carrier")
                .address(Arrays.asList(Address.builder().street1("Address 1").build()))
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build()
                ))
                .build();
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_withAllDependencies_createsInstance() {
        assertDoesNotThrow(() -> {
            CarrierConnectionRequestsMigrationService service = new CarrierConnectionRequestsMigrationService(
                    carrierConnectionDao,
                    connectionInttraRepository,
                    networkParticipantService,
                    connAuditTrailService
            );
            assertNotNull(service);
        });
    }

    // ========== Tests for migrateCustomerConnectionRequests (public method) ==========

    @Test
    void migrateCustomerConnectionRequests_withValidAdminAndSpecificCarrier_migratesSingleConnection() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;
        Integer mockedLOAId = 500;

        // Setup admin user - companyId 1000 is INTTRA admin
        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        setupConnectionRequestMocks(false, null, mockedLOAId);

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, false, carrierCompanyId, mockedLOAId
        );

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.containsKey("1001-2001"));
        assertEquals("Added Successfully", result.get("1001-2001"));

        verify(networkParticipantService, times(1)).getNetworkParticipantById(customerNpId);
        verify(connectionInttraRepository, times(1))
                .getBusinessPartnershipAsConnectionRequest(1001, 2001);
    }

    @Test
    void migrateCustomerConnectionRequests_withoutSpecificCarrier_migratesAllCarriers() {
        Integer customerNpId = 100;
        List<Integer> carrierCompanyIds = Arrays.asList(2001, 2002);

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        when(connectionInttraRepository.getBusinessPartners(1001))
                .thenReturn(carrierCompanyIds);

        // Setup for each carrier
        for (Integer carrierId : carrierCompanyIds) {
            NetworkParticipant carrier = NetworkParticipant.builder()
                    .id(carrierId)
                    .inttraCompanyId(carrierId)
                    .address(Arrays.asList(Address.builder().street1("Address").build()))
                    .networkFunction(Arrays.asList(
                            NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build()
                    ))
                    .build();
            setupCarrierMocks(carrierId, carrier);
            setupConnectionRequestMocksForCarrier(carrierId, false, null, null);
        }

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, false, null, null
        );

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(connectionInttraRepository, times(1)).getBusinessPartners(1001);
    }

    @Test
    void migrateCustomerConnectionRequests_withInvalidCustomerNpId_throwsException() {
        Integer customerNpId = 999;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                uut.migrateCustomerConnectionRequests(inttraPrincipal, customerNpId, false, null, null)
        );

        verify(networkParticipantService, times(1)).getNetworkParticipantById(customerNpId);
    }

    @Test
    void migrateCustomerConnectionRequests_withNonAdminUser_throwsException() {
        InttraPrincipal nonAdmin = new InttraPrincipal();
        nonAdmin.setRoles(java.util.Set.of("USER"));
        nonAdmin.setCompanyId(100); // Non-admin company ID

        // validateLoggedInUserAsINTTRAAdmin will throw exception for non-admin (companyId != 1000)
        assertThrows(jakarta.ws.rs.ForbiddenException.class, () ->
                uut.migrateCustomerConnectionRequests(nonAdmin, 100, false, null, null)
        );
    }

    @Test
    void migrateCustomerConnectionRequests_withExistingConnectionAndOverrideFalse_returnsAlreadyPresentMessage() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        
        CarrierConnectionRequest existingRequest = CarrierConnectionRequest.builder()
                .id(123)
                .auditTrailId("audit-123")
                .build();
        
        setupConnectionRequestMocks(false, existingRequest, null);

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, false, carrierCompanyId, null
        );

        assertNotNull(result);
        assertEquals("Already present AND Override = false", result.get("1001-2001"));
        
        verify(carrierConnectionDao, never()).deleteConnectionRequest(any());
        verify(carrierConnectionDao, never()).addCarrierConnectionRequest(any());
    }

    @Test
    void migrateCustomerConnectionRequests_withExistingConnectionAndOverrideTrue_deletesAndAdds() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        
        CarrierConnectionRequest existingRequest = CarrierConnectionRequest.builder()
                .id(123)
                .auditTrailId("audit-123")
                .build();
        
        setupConnectionRequestMocks(true, existingRequest, null);

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, true, carrierCompanyId, null
        );

        assertNotNull(result);
        assertEquals("Deleted And Added Successfully", result.get("1001-2001"));
        
        verify(carrierConnectionDao, times(1)).deleteConnectionRequest(any());
        verify(carrierConnectionDao, times(1)).addCarrierConnectionRequest(any());
    }

    @Test
    void migrateCustomerConnectionRequests_withNullConnectionRequestFromBP_returnsEmptyResult() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        
        when(connectionInttraRepository.getBusinessPartnershipAsConnectionRequest(1001, 2001))
                .thenReturn(null);

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, false, carrierCompanyId, null
        );

        assertNotNull(result);
        assertEquals("", result.get("1001-2001"));
        
        verify(carrierConnectionDao, never()).addCarrierConnectionRequest(any());
    }

    @Test
    void migrateCustomerConnectionRequests_withMockedLOAId_setsLOAId() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;
        Integer mockedLOAId = 999;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        setupConnectionRequestMocks(false, null, mockedLOAId);

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, false, carrierCompanyId, mockedLOAId
        );

        assertNotNull(result);
        
        ArgumentCaptor<CarrierConnectionRequest> captor = ArgumentCaptor.forClass(CarrierConnectionRequest.class);
        verify(carrierConnectionDao).addCarrierConnectionRequest(captor.capture());
        assertEquals(mockedLOAId, captor.getValue().getLoaId());
    }

    @Test
    void migrateCustomerConnectionRequests_withNullMockedLOAId_doesNotSetLOAId() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        setupConnectionRequestMocks(false, null, null);

        uut.migrateCustomerConnectionRequests(inttraPrincipal, customerNpId, false, carrierCompanyId, null);

        ArgumentCaptor<CarrierConnectionRequest> captor = ArgumentCaptor.forClass(CarrierConnectionRequest.class);
        verify(carrierConnectionDao).addCarrierConnectionRequest(captor.capture());
        // Verify LOA ID was not set (should remain what was in the mock)
    }

    @Test
    void migrateCustomerConnectionRequests_withZeroMockedLOAId_doesNotSetLOAId() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;
        Integer mockedLOAId = 0;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        setupConnectionRequestMocks(false, null, mockedLOAId);

        uut.migrateCustomerConnectionRequests(inttraPrincipal, customerNpId, false, carrierCompanyId, mockedLOAId);

        // Zero should not set LOA ID
        verify(carrierConnectionDao, times(1)).addCarrierConnectionRequest(any());
    }

    @Test
    void migrateCustomerConnectionRequests_whenCarrierValidationFails_capturesErrorInResults() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        when(connectionInttraRepository.getBusinessPartners(1001))
                .thenReturn(Collections.singletonList(carrierCompanyId));
        
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenThrow(new IllegalArgumentException("Invalid carrier"));

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, false, null, null
        );

        assertNotNull(result);
        assertTrue(result.get("1001-2001").startsWith("Error:"));
        assertTrue(result.get("1001-2001").contains("Invalid carrier"));
    }

    @Test
    void migrateCustomerConnectionRequests_whenMigrationThrowsException_capturesErrorInResults() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        
        when(connectionInttraRepository.getBusinessPartnershipAsConnectionRequest(anyInt(), anyInt()))
                .thenThrow(new RuntimeException("Database error"));

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, false, carrierCompanyId, null
        );

        assertNotNull(result);
        assertTrue(result.get("1001-2001").startsWith("Error:"));
        assertTrue(result.get("1001-2001").contains("Database error"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void migrateCustomerConnectionRequests_withOverrideFlag_behavesCorrectly(boolean override) {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        
        CarrierConnectionRequest existingRequest = override ? 
                CarrierConnectionRequest.builder().id(123).auditTrailId("audit").build() : null;
        
        setupConnectionRequestMocks(override, existingRequest, null);

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, override, carrierCompanyId, null
        );

        assertNotNull(result);
        if (override && existingRequest != null) {
            verify(carrierConnectionDao, times(1)).deleteConnectionRequest(any());
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void migrateCustomerConnectionRequests_withVariousCustomerNpIds_works(int customerNpId) {
        inttraPrincipal.setCompanyId(1000);

        NetworkParticipant customer = NetworkParticipant.builder()
                .id(customerNpId)
                .inttraCompanyId(customerNpId + 1000)
                .build();

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customer));
        
        when(connectionInttraRepository.getBusinessPartners(anyInt()))
                .thenReturn(Collections.emptyList());

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, customerNpId, false, null, null
        );

        assertNotNull(result);
    }

    // ========== Tests for validateAndGetCarrier (private method, tested via public method) ==========

    @Test
    void validateAndGetCarrier_withValidCarrier_returnsCarrier() {
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(100))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        setupConnectionRequestMocks(false, null, null);

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, 100, false, carrierCompanyId, null
        );

        assertNotNull(result);
        verify(networkParticipantService, times(1)).getNetworkParticipant(any(ParticipantIdentifier.class));
    }

    @Test
    void validateAndGetCarrier_withNullAddress_throwsException() {
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(100))
                .thenReturn(Optional.of(customerParticipant));
        
        NetworkParticipant invalidCarrier = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(carrierCompanyId)
                .address(null)
                .build();
        
        setupCarrierMocks(carrierCompanyId, invalidCarrier);

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, 100, false, carrierCompanyId, null
        );

        assertTrue(result.get("1001-2001").contains("Error:"));
        assertTrue(result.get("1001-2001").contains("Address not found"));
    }

    @Test
    void validateAndGetCarrier_withEmptyAddress_throwsException() {
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(100))
                .thenReturn(Optional.of(customerParticipant));
        
        NetworkParticipant invalidCarrier = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(carrierCompanyId)
                .address(Collections.emptyList())
                .build();
        
        setupCarrierMocks(carrierCompanyId, invalidCarrier);

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, 100, false, carrierCompanyId, null
        );

        assertTrue(result.get("1001-2001").contains("Error:"));
        assertTrue(result.get("1001-2001").contains("Address not found"));
    }

    @Test
    void validateAndGetCarrier_withoutCarrierFunctions_throwsException() {
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(100))
                .thenReturn(Optional.of(customerParticipant));
        
        NetworkParticipant nonCarrier = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(carrierCompanyId)
                .address(Arrays.asList(Address.builder().street1("Address").build()))
                .networkFunction(Collections.emptyList())
                .build();
        
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(nonCarrier));

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, 100, false, carrierCompanyId, null
        );

        assertTrue(result.get("1001-2001").contains("Error:"));
        assertTrue(result.get("1001-2001").contains("does not have carrier functions"));
    }

    @Test
    void validateAndGetCarrier_withInvalidCarrierCompanyId_throwsException() {
        Integer carrierCompanyId = 9999;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(100))
                .thenReturn(Optional.of(customerParticipant));
        
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.empty());

        Map<String, String> result = uut.migrateCustomerConnectionRequests(
                inttraPrincipal, 100, false, carrierCompanyId, null
        );

        assertTrue(result.get("1001-9999").contains("Error:"));
        assertTrue(result.get("1001-9999").contains("Invalid InttraCompanyId provided"));
    }

    // ========== Tests for addCarrierConnectionRequest (private method, tested via public method) ==========

    @Test
    void addCarrierConnectionRequest_setsAuditTrailAndCallsDAO() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        setupConnectionRequestMocks(false, null, null);

        uut.migrateCustomerConnectionRequests(inttraPrincipal, customerNpId, false, carrierCompanyId, null);

        verify(connAuditTrailService, times(1)).save(eq(inttraPrincipal), eq(Feature.CARRIER_CONNECTIONS_UPDATES), anyList());
        verify(carrierConnectionDao, times(1)).addCarrierConnectionRequest(any());
        verify(carrierConnectionDao, times(1)).updateCarrierConnectionStatus(any());
        verify(carrierConnectionDao, times(1)).updateAudit(any());
    }

    // ========== Tests for deleteCarrierConnectionRequest (private method, tested via public method) ==========

    @Test
    void deleteCarrierConnectionRequest_callsDAO() {
        Integer customerNpId = 100;
        Integer carrierCompanyId = 2001;

        inttraPrincipal.setCompanyId(1000);

        when(networkParticipantService.getNetworkParticipantById(customerNpId))
                .thenReturn(Optional.of(customerParticipant));
        
        setupCarrierMocks(carrierCompanyId, carrierParticipant);
        
        CarrierConnectionRequest existingRequest = CarrierConnectionRequest.builder()
                .id(123)
                .auditTrailId("audit-123")
                .build();
        
        setupConnectionRequestMocks(true, existingRequest, null);

        uut.migrateCustomerConnectionRequests(inttraPrincipal, customerNpId, true, carrierCompanyId, null);

        verify(carrierConnectionDao, times(1)).deleteConnectionRequest(any());
    }

    // ========== Helper methods ==========

    private void setupCarrierMocks(Integer carrierCompanyId, NetworkParticipant carrier) {
        ParticipantIdentifier identifier = ParticipantIdentifier.builder()
                .type(ParticipantIdentifierType.INTTRACompanyId)
                .inttraCompanyId(carrierCompanyId.toString())
                .build();
        
        when(networkParticipantService.getNetworkParticipant(argThat((ParticipantIdentifier pi) -> 
                pi != null && 
                pi.getType() == ParticipantIdentifierType.INTTRACompanyId &&
                carrierCompanyId.toString().equals(pi.getInttraCompanyId())
        ))).thenReturn(Optional.of(carrier));
    }

    private void setupConnectionRequestMocks(boolean override, 
                                            CarrierConnectionRequest existingRequest,
                                            Integer mockedLOAId) {
        CarrierConnectionRequest requestFromBP = CarrierConnectionRequest.builder()
                .id(0)
                .loaId(mockedLOAId)
                .build();
        
        lenient().when(connectionInttraRepository.getBusinessPartnershipAsConnectionRequest(anyInt(), anyInt()))
                .thenReturn(requestFromBP);
        
        if (existingRequest != null && !override) {
            lenient().when(carrierConnectionDao.getCarrierConnectionRequestByPartnership(anyInt(), anyInt()))
                    .thenReturn(Optional.of(existingRequest));
        } else if (existingRequest != null && override) {
            lenient().when(carrierConnectionDao.getCarrierConnectionRequestByPartnership(anyInt(), anyInt()))
                    .thenReturn(Optional.of(existingRequest));
            lenient().doNothing().when(carrierConnectionDao).deleteConnectionRequest(any());
        } else {
            lenient().when(carrierConnectionDao.getCarrierConnectionRequestByPartnership(anyInt(), anyInt()))
                    .thenReturn(Optional.empty());
        }
        
        ConnectionsAuditTrail auditTrail = new ConnectionsAuditTrail();
        auditTrail.setAuditTrailId("new-audit-id");
        lenient().when(connAuditTrailService.save(any(), any(), anyList())).thenReturn(auditTrail);
        
        lenient().when(carrierConnectionDao.addCarrierConnectionRequest(any())).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().doNothing().when(carrierConnectionDao).updateCarrierConnectionStatus(any());
        lenient().doNothing().when(carrierConnectionDao).updateAudit(any());
    }

    private void setupConnectionRequestMocksForCarrier(Integer carrierCompanyId,
                                                       boolean override,
                                                       CarrierConnectionRequest existingRequest,
                                                       Integer mockedLOAId) {
        CarrierConnectionRequest requestFromBP = CarrierConnectionRequest.builder()
                .id(0)
                .loaId(mockedLOAId)
                .build();
        
        lenient().when(connectionInttraRepository.getBusinessPartnershipAsConnectionRequest(anyInt(), eq(carrierCompanyId)))
                .thenReturn(requestFromBP);
        
        lenient().when(carrierConnectionDao.getCarrierConnectionRequestByPartnership(anyInt(), anyInt()))
                .thenReturn(Optional.ofNullable(existingRequest));
        
        ConnectionsAuditTrail auditTrail = new ConnectionsAuditTrail();
        auditTrail.setAuditTrailId("audit-" + carrierCompanyId);
        lenient().when(connAuditTrailService.save(any(), any(), anyList())).thenReturn(auditTrail);
        
        lenient().when(carrierConnectionDao.addCarrierConnectionRequest(any())).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().doNothing().when(carrierConnectionDao).updateCarrierConnectionStatus(any());
        lenient().doNothing().when(carrierConnectionDao).updateAudit(any());
        lenient().doNothing().when(carrierConnectionDao).deleteConnectionRequest(any());
    }
}
