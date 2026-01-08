package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UtilsUnitTest {

    @Test
    void testValidateLoggedInUserForLegacyOperations_validUser() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setLegacyId(100);

        assertDoesNotThrow(() -> Utils.validateLoggedInUserForLegacyOperations(principal));
    }

    @Test
    void testValidateLoggedInUserForLegacyOperations_nullLegacyId() {
        InttraPrincipal principal = new InttraPrincipal();

        assertThrows(ForbiddenException.class, () ->
                Utils.validateLoggedInUserForLegacyOperations(principal)
        );
    }

    @Test
    void testValidateLoggedInUserForLegacyOperations_zeroLegacyId() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setLegacyId(0);

        assertThrows(ForbiddenException.class, () ->
                Utils.validateLoggedInUserForLegacyOperations(principal)
        );
    }

    @Test
    void testHasCarrierApprovalRoles_withApprovalRole() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("COMPANY_USER_ADMIN"));

        boolean result = Utils.hasCarrierApprovalRoles(principal);

        assertTrue(result);
    }

    @Test
    void testHasCarrierApprovalRoles_withoutApprovalRole() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("SOME_OTHER_ROLE"));

        boolean result = Utils.hasCarrierApprovalRoles(principal);

        assertFalse(result);
    }

    @Test
    void testHasCarrierApprovalRoles_withLegacyRole() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of());
        principal.setLegacyRoles(java.util.Set.of("3034"));

        boolean result = Utils.hasCarrierApprovalRoles(principal);

        assertTrue(result);
    }

    @Test
    void testValidateAndGetNetworkParticipantAsCustomer_validParticipant() {
        NetworkParticipant participant = createCustomerParticipant();

        NetworkParticipant result = assertDoesNotThrow(() ->
                Utils.validateAndGetNetworkParticipantAsCustomer(() -> Optional.of(participant))
        );

        assertNotNull(result);
        assertEquals(1, result.getId());
    }

    @Test
    void testValidateAndGetNetworkParticipantAsCustomer_notFound() {
        assertThrows(NotFoundException.class, () ->
                Utils.validateAndGetNetworkParticipantAsCustomer(Optional::empty)
        );
    }

    @Test
    void testValidateNetworkParticipantAsCustomer_notCustomer() {
        NetworkParticipant participant = createCarrierParticipant();

        assertThrows(IllegalArgumentException.class, () ->
                Utils.validateNetworkParticipantAsCustomer(participant)
        );
    }

    @Test
    void testValidateAndGetNetworkParticipantAsCarrier_validCarrier() {
        NetworkParticipant participant = createCarrierParticipant();

        NetworkParticipant result = assertDoesNotThrow(() ->
                Utils.validateAndGetNetworkParticipantAsCarrier(() -> Optional.of(participant))
        );

        assertNotNull(result);
        assertEquals(2, result.getId());
    }

    @Test
    void testValidateNetworkParticipantAsCarrier_notCarrier() {
        NetworkParticipant participant = createCustomerParticipant();

        assertThrows(IllegalArgumentException.class, () ->
                Utils.validateNetworkParticipantAsCarrier(participant)
        );
    }

    @Test
    void testValidateLoggedInUserAsINTTRAAdmin_validAdmin() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);

        assertDoesNotThrow(() -> Utils.validateLoggedInUserAsINTTRAAdmin(principal));
    }

    @Test
    void testValidateLoggedInUserAsINTTRAAdmin_notAdmin() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("USER"));

        assertThrows(jakarta.ws.rs.WebApplicationException.class, () ->
                Utils.validateLoggedInUserAsINTTRAAdmin(principal)
        );
    }

    @Test
    void testAddSharedAliasDataFieldToConnectionRequest_newField() {
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new java.util.ArrayList<>())
                .build();

        Utils.addSharedAliasDataFieldToConnectionRequest(request, "TestAlias");

        assertNotNull(request.getFields());
        assertEquals(1, request.getFields().size());
    }

    @Test
    void testAddSharedAliasDataFieldToConnectionRequest_existingFields() {
        DataField existing = DataField.builder()
                .fieldType(DataFieldType.Static)
                .build();
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new java.util.ArrayList<>(List.of(existing)))
                .build();

        Utils.addSharedAliasDataFieldToConnectionRequest(request, "NewAlias");

        assertEquals(2, request.getFields().size());
    }

    @Test
    void testAddCompanyAliasDataFieldToConnectionRequest() {
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new java.util.ArrayList<>())
                .build();

        Utils.addCompanyAliasDataFieldToConnectionRequest(request, "CompanyAlias");

        assertNotNull(request.getFields());
        assertEquals(1, request.getFields().size());
    }

    @Test
    void testAddCarrierCommentsDataFieldToConnectionRequest_withComment() {
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new java.util.ArrayList<>())
                .build();

        Utils.addCarrierCommentsDataFieldToConnectionRequest(request, "Test Comment");

        assertNotNull(request.getFields());
        assertEquals(1, request.getFields().size());
    }

    @Test
    void testAddCarrierCommentsDataFieldToConnectionRequest_nullComment() {
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new java.util.ArrayList<>())
                .build();

        Utils.addCarrierCommentsDataFieldToConnectionRequest(request, null);

        assertNotNull(request.getFields());
        assertEquals(1, request.getFields().size());
    }

    @Test
    void testAddCarrierCommentsDataFieldToConnectionRequest_emptyComment() {
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new java.util.ArrayList<>())
                .build();

        Utils.addCarrierCommentsDataFieldToConnectionRequest(request, "");

        assertNotNull(request.getFields());
        assertEquals(1, request.getFields().size());
    }

    @Test
    void testValidateLoggedInUserAsInttraAdminOrCustomerAdmin_inttraAdmin() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId(100)
                .networkFunction(List.of(NetworkFunction.builder()
                        .functionCode(NetworkFunctionCodeType.Shipper)
                        .active(true)
                        .build()))
                .build();

        NetworkParticipant result = assertDoesNotThrow(() ->
                Utils.validateLoggedInUserAsInttraAdminOrCustomerAdmin(principal, () -> Optional.of(participant))
        );

        assertNotNull(result);
    }

    @Test
    void testValidateLoggedInUserAsInttraAdminOrCustomerAdmin_customerAdmin() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("COMPANY_USER_ADMIN"));
        principal.setCompanyId(100);
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId(100)
                .build();

        NetworkParticipant result = assertDoesNotThrow(() ->
                Utils.validateLoggedInUserAsInttraAdminOrCustomerAdmin(principal, () -> Optional.of(participant))
        );

        assertNotNull(result);
    }

    // Helper methods to create test participants
    private NetworkParticipant createCustomerParticipant() {
        NetworkFunction customerFunction = NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.Shipper)
                .active(true)
                .build();
        
        return NetworkParticipant.builder()
                .id(1)
                .networkFunction(List.of(customerFunction))
                .build();
    }

    private NetworkParticipant createCarrierParticipant() {
        NetworkFunction carrierFunction = NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.Carrier_VO)
                .active(true)
                .build();
        
        return NetworkParticipant.builder()
                .id(2)
                .networkFunction(List.of(carrierFunction))
                .build();
    }
}
