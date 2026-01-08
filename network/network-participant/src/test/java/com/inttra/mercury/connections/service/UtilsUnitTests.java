package com.inttra.mercury.connections.service;

import com.fasterxml.jackson.databind.ObjectWriter;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Utils - Unit Tests")
class UtilsUnitTests {

    @Test
    @DisplayName("validateLoggedInUser - with NETWORK_ADMIN role - should not throw")
    void validateLoggedInUser_withNetworkAdminRole_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        NetworkParticipant participant = createParticipantWithCompanyId(100);
        
        // When & Then
        assertDoesNotThrow(() -> Utils.validateLoggedInUser(principal, participant, null));
    }

    @Test
    @DisplayName("validateLoggedInUser - with COMPANY_USER_ADMIN role matching company - should not throw")
    void validateLoggedInUser_withCompanyUserAdminRole_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("COMPANY_USER_ADMIN"));
        principal.setCompanyId(100);
        
        NetworkParticipant participant = createParticipantWithCompanyId(100);
        
        // When & Then
        assertDoesNotThrow(() -> Utils.validateLoggedInUser(principal, participant, null));
    }

    @Test
    @DisplayName("validateLoggedInUser - with additional allowed roles - should not throw")
    void validateLoggedInUser_withAdditionalAllowedRoles_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("CUSTOM_ROLE"));
        principal.setCompanyId(100);
        
        NetworkParticipant participant = createParticipantWithCompanyId(100);
        List<String> additionalRoles = List.of("CUSTOM_ROLE");
        
        // When & Then
        assertDoesNotThrow(() -> Utils.validateLoggedInUser(principal, participant, additionalRoles));
    }

    @Test
    @DisplayName("validateLoggedInUser - with null additional roles - should not throw")
    void validateLoggedInUser_withNullAdditionalRoles_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        NetworkParticipant participant = createParticipantWithCompanyId(100);
        
        // When & Then
        assertDoesNotThrow(() -> Utils.validateLoggedInUser(principal, participant, null));
    }

    @Test
    @DisplayName("validateLoggedInUserAsAdmin - with supplier - should return participant")
    void validateLoggedInUserAsAdmin_withSupplier_shouldReturnParticipant() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        NetworkParticipant participant = createParticipantWithCompanyId(100);
        
        // When
        NetworkParticipant result = assertDoesNotThrow(() ->
                Utils.validateLoggedInUserAsAdmin(principal, () -> Optional.of(participant))
        );
        
        // Then
        assertNotNull(result);
        assertEquals(participant.getId(), result.getId());
    }

    @Test
    @DisplayName("validateLoggedInUserAsAdmin - with supplier - participant not found - should throw")
    void validateLoggedInUserAsAdmin_withSupplier_participantNotFound_shouldThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        // When & Then
        assertThrows(NotFoundException.class, () ->
                Utils.validateLoggedInUserAsAdmin(principal, Optional::empty)
        );
    }

    @Test
    @DisplayName("validateLoggedInUserAsAdmin - with NetworkParticipant - should not throw")
    void validateLoggedInUserAsAdmin_withNetworkParticipant_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        NetworkParticipant participant = createParticipantWithCompanyId(100);
        
        // When & Then
        assertDoesNotThrow(() -> Utils.validateLoggedInUserAsAdmin(principal, participant));
    }

    @Test
    @DisplayName("validateLoggedInUserAsAdmin - with company list - should not throw")
    void validateLoggedInUserAsAdmin_withCompanyList_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        List<Integer> companyIds = List.of(100, 200);
        
        // When & Then
        assertDoesNotThrow(() -> Utils.validateLoggedInUserAsAdmin(principal, companyIds));
    }

    @Test
    @DisplayName("validateLoggedInUserAsAdmin - with empty company list - should not throw")
    void validateLoggedInUserAsAdmin_withEmptyCompanyList_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        List<Integer> companyIds = Collections.emptyList();
        
        // When & Then
        assertDoesNotThrow(() -> Utils.validateLoggedInUserAsAdmin(principal, companyIds));
    }

    @Test
    @DisplayName("validateLoggedInUserAsAdmin - with null company id in list - should not throw")
    void validateLoggedInUserAsAdmin_withNullCompanyIdInList_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        List<Integer> companyIds = new ArrayList<>();
        companyIds.add(null);
        companyIds.add(100);
        
        // When & Then
        assertDoesNotThrow(() -> Utils.validateLoggedInUserAsAdmin(principal, companyIds));
    }

    @Test
    @DisplayName("validateUserHasCarrierViewRolesForCompany - with NETWORK_ADMIN - should not throw")
    void validateUserHasCarrierViewRolesForCompany_withNetworkAdmin_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        NetworkParticipant carrier = createCarrierParticipant();
        
        // When & Then
        assertDoesNotThrow(() ->
                Utils.validateUserHasCarrierViewRolesForCompany(principal, () -> Optional.of(carrier))
        );
    }

    @Test
    @DisplayName("validateUserHasCarrierViewRolesForCompany - with COMPANY_USER_ADMIN - should not throw")
    void validateUserHasCarrierViewRolesForCompany_withCompanyUserAdmin_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("COMPANY_USER_ADMIN"));
        principal.setCompanyId(100);
        
        NetworkParticipant carrier = createCarrierParticipantWithCompanyId(100);
        
        // When & Then
        assertDoesNotThrow(() ->
                Utils.validateUserHasCarrierViewRolesForCompany(principal, () -> Optional.of(carrier))
        );
    }

    @Test
    @DisplayName("validateUserHasCarrierViewRolesForCompany - participant not found - should throw")
    void validateUserHasCarrierViewRolesForCompany_participantNotFound_shouldThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        // When & Then
        assertThrows(NotFoundException.class, () ->
                Utils.validateUserHasCarrierViewRolesForCompany(principal, Optional::empty)
        );
    }

    @Test
    @DisplayName("validateLoggedInUserForAccess - INTTRA admin - should not throw")
    void validateLoggedInUserForAccess_inttraAdmin_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        
        // When & Then
        assertDoesNotThrow(() ->
                Utils.validateLoggedInUserForAccess(principal, 100, Collections::emptyList)
        );
    }

    @Test
    @DisplayName("validateLoggedInUserForAccess - same network participant - should not throw")
    void validateLoggedInUserForAccess_sameNetworkParticipant_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("USER"));
        principal.setCompanyId(100);
        principal.setNetworkParticipantId(100);
        
        // When & Then
        assertDoesNotThrow(() ->
                Utils.validateLoggedInUserForAccess(principal, 100, Collections::emptyList)
        );
    }

    @Test
    @DisplayName("validateLoggedInUserForAccess - parent company access - should not throw")
    void validateLoggedInUserForAccess_parentCompanyAccess_shouldNotThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("USER"));
        principal.setCompanyId(100);
        principal.setNetworkParticipantId(100);
        
        List<Integer> childIds = List.of(200, 300);
        
        // When & Then
        assertDoesNotThrow(() ->
                Utils.validateLoggedInUserForAccess(principal, 200, () -> childIds)
        );
    }

    @Test
    @DisplayName("validateLoggedInUserForAccess - unauthorized access - should throw")
    void validateLoggedInUserForAccess_unauthorizedAccess_shouldThrow() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("USER"));
        principal.setCompanyId(100);
        principal.setNetworkParticipantId(100);
        
        // When & Then
        assertThrows(ForbiddenException.class, () ->
                Utils.validateLoggedInUserForAccess(principal, 999, Collections::emptyList)
        );
    }

    @Test
    @DisplayName("addSharedAliasDataFieldToConnectionRequest - with valid alias - should add field")
    void addSharedAliasDataFieldToConnectionRequest_withValidAlias_shouldAddField() {
        // Given
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>())
                .build();
        String alias = "SharedAlias";
        
        // When
        Utils.addSharedAliasDataFieldToConnectionRequest(request, alias);
        
        // Then
        assertNotNull(request.getFields());
        assertEquals(1, request.getFields().size());
        assertEquals("SharedAlias", request.getFields().get(0).getFieldValue());
    }

    @Test
    @DisplayName("addSharedAliasDataFieldToConnectionRequest - with null alias - should not add field")
    void addSharedAliasDataFieldToConnectionRequest_withNullAlias_shouldNotAddField() {
        // Given
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>())
                .build();
        
        // When
        Utils.addSharedAliasDataFieldToConnectionRequest(request, null);
        
        // Then
        assertEquals(0, request.getFields().size());
    }

    @Test
    @DisplayName("addSharedAliasDataFieldToConnectionRequest - with empty alias - should not add field")
    void addSharedAliasDataFieldToConnectionRequest_withEmptyAlias_shouldNotAddField() {
        // Given
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>())
                .build();
        
        // When
        Utils.addSharedAliasDataFieldToConnectionRequest(request, "");
        
        // Then
        assertEquals(0, request.getFields().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "ValidAlias"})
    @DisplayName("addSharedAliasDataFieldToConnectionRequest - parameterized string values")
    void addSharedAliasDataFieldToConnectionRequest_parameterizedStrings(String alias) {
        // Given
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>())
                .build();
        
        // When & Then
        assertDoesNotThrow(() -> Utils.addSharedAliasDataFieldToConnectionRequest(request, alias));
    }

    @Test
    @DisplayName("addCompanyAliasDataFieldToConnectionRequest - with valid alias - should add field")
    void addCompanyAliasDataFieldToConnectionRequest_withValidAlias_shouldAddField() {
        // Given
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>())
                .build();
        String alias = "CompanyAlias";
        
        // When
        Utils.addCompanyAliasDataFieldToConnectionRequest(request, alias);
        
        // Then
        assertNotNull(request.getFields());
        assertEquals(1, request.getFields().size());
        assertEquals("CompanyAlias", request.getFields().get(0).getFieldValue());
    }

    @Test
    @DisplayName("addCompanyAliasDataFieldToConnectionRequest - with null alias - should not add field")
    void addCompanyAliasDataFieldToConnectionRequest_withNullAlias_shouldNotAddField() {
        // Given
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>())
                .build();
        
        // When
        Utils.addCompanyAliasDataFieldToConnectionRequest(request, null);
        
        // Then
        assertEquals(0, request.getFields().size());
    }

    @Test
    @DisplayName("addCompanyAliasDataFieldToConnectionRequest - with empty alias - should not add field")
    void addCompanyAliasDataFieldToConnectionRequest_withEmptyAlias_shouldNotAddField() {
        // Given
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>())
                .build();
        
        // When
        Utils.addCompanyAliasDataFieldToConnectionRequest(request, "");
        
        // Then
        assertEquals(0, request.getFields().size());
    }

    @Test
    @DisplayName("addCarrierCommentsDataFieldToConnectionRequest - with valid comment - should add field")
    void addCarrierCommentsDataFieldToConnectionRequest_withValidComment_shouldAddField() {
        // Given
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>())
                .build();
        
        // When
        Utils.addCarrierCommentsDataFieldToConnectionRequest(request, "Test Comment");
        
        // Then
        assertEquals(1, request.getFields().size());
        assertEquals("Test Comment", request.getFields().get(0).getFieldValue());
    }

    @Test
    @DisplayName("addCarrierCommentsDataFieldToConnectionRequest - replace existing field - should replace")
    void addCarrierCommentsDataFieldToConnectionRequest_replaceExistingField_shouldReplace() {
        // Given
        DataField existingField = DataField.builder()
                .fieldName("carrierComments")
                .fieldValue("Old Comment")
                .fieldType(DataFieldType.Static)
                .build();
        
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>(List.of(existingField)))
                .build();
        
        // When
        Utils.addCarrierCommentsDataFieldToConnectionRequest(request, "New Comment");
        
        // Then
        assertEquals(1, request.getFields().size());
        assertEquals("New Comment", request.getFields().get(0).getFieldValue());
    }

    @Test
    @DisplayName("addSharedAliasDataFieldToConnectionRequest - replace existing field - should replace")
    void addSharedAliasDataFieldToConnectionRequest_replaceExistingField_shouldReplace() {
        // Given
        DataField existingField = DataField.builder()
                .fieldName("sharedAlias")
                .fieldValue("Old Alias")
                .fieldType(DataFieldType.Static)
                .build();
        
        CarrierConnectionRequest request = CarrierConnectionRequest.builder()
                .fields(new ArrayList<>(List.of(existingField)))
                .build();
        
        // When
        Utils.addSharedAliasDataFieldToConnectionRequest(request, "New Alias");
        
        // Then
        assertEquals(1, request.getFields().size());
        assertEquals("New Alias", request.getFields().get(0).getFieldValue());
    }

    @Test
    @DisplayName("getCsvObjectWriter - with header - should return writer")
    void getCsvObjectWriter_withHeader_shouldReturnWriter() {
        // Given
        List<String> customColumns = List.of("customCol1", "customCol2");
        
        // When
        ObjectWriter writer = assertDoesNotThrow(() ->
                Utils.getCsvObjectWriter(TestDto.class, true, customColumns)
        );
        
        // Then
        assertNotNull(writer);
    }

    @Test
    @DisplayName("getCsvObjectWriter - without header - should return writer")
    void getCsvObjectWriter_withoutHeader_shouldReturnWriter() {
        // Given
        List<String> customColumns = List.of("customCol1");
        
        // When
        ObjectWriter writer = assertDoesNotThrow(() ->
                Utils.getCsvObjectWriter(TestDto.class, false, customColumns)
        );
        
        // Then
        assertNotNull(writer);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("getCsvObjectWriter - parameterized boolean for header")
    void getCsvObjectWriter_parameterizedBoolean(boolean withHeader) {
        // Given
        List<String> customColumns = Collections.emptyList();
        
        // When & Then
        assertDoesNotThrow(() -> Utils.getCsvObjectWriter(TestDto.class, withHeader, customColumns));
    }

    @Test
    @DisplayName("getCsvObjectWriter - with empty custom columns - should return writer")
    void getCsvObjectWriter_withEmptyCustomColumns_shouldReturnWriter() {
        // Given
        List<String> customColumns = Collections.emptyList();
        
        // When
        ObjectWriter writer = assertDoesNotThrow(() ->
                Utils.getCsvObjectWriter(TestDto.class, true, customColumns)
        );
        
        // Then
        assertNotNull(writer);
    }

    @Test
    @DisplayName("hasCarrierApprovalRoles - with multiple roles - should return true")
    void hasCarrierApprovalRoles_withMultipleRoles_shouldReturnTrue() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("COMPANY_USER_ADMIN", "OTHER_ROLE"));
        
        // When
        boolean result = Utils.hasCarrierApprovalRoles(principal);
        
        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("hasCarrierApprovalRoles - with no roles - should return false")
    void hasCarrierApprovalRoles_withNoRoles_shouldReturnFalse() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of());
        principal.setLegacyRoles(java.util.Set.of());
        
        // When
        boolean result = Utils.hasCarrierApprovalRoles(principal);
        
        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("Constants validation - contact email regex")
    void constantsValidation_contactEmailRegex() {
        // When & Then
        assertNotNull(Utils.CONTACT_EMAIL_FORMAT_REG_EX);
        assertEquals("^(.+)@(.+)(\\..+)$", Utils.CONTACT_EMAIL_FORMAT_REG_EX);
    }

    @Test
    @DisplayName("Constants validation - contact number regex")
    void constantsValidation_contactNumberRegex() {
        // When & Then
        assertNotNull(Utils.CONTACT_NUMBER_VALIDATION);
        assertEquals("^(\\+){0,1}([0-9]){1,15}$", Utils.CONTACT_NUMBER_VALIDATION);
    }

    @Test
    @DisplayName("Constants validation - country codes")
    void constantsValidation_countryCodes() {
        // When & Then
        assertEquals("IN", Utils.INDIA_COUNTRY_CODE);
        assertEquals("BR", Utils.BRAZIL_COUNTRY_CODE);
    }

    @Test
    @DisplayName("Constants validation - status lists")
    void constantsValidation_statusLists() {
        // When & Then
        assertNotNull(Utils.STATUSES_ALLOWED_FOR_APPROVAL);
        assertNotNull(Utils.STATUSES_ALLOWED_FOR_DECLINE);
        assertNotNull(Utils.STATUSES_ALLOWED_FOR_PENDING_ADD_INFO);
        assertNotNull(Utils.STATUSES_ALLOWED_FOR_DE_MAP);
        assertFalse(Utils.STATUSES_ALLOWED_FOR_APPROVAL.isEmpty());
    }

    // Helper methods
    private NetworkParticipant createParticipantWithCompanyId(Integer companyId) {
        return NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId(companyId)
                .networkFunction(List.of(NetworkFunction.builder()
                        .functionCode(NetworkFunctionCodeType.Shipper)
                        .active(true)
                        .build()))
                .build();
    }

    private NetworkParticipant createCarrierParticipant() {
        return NetworkParticipant.builder()
                .id(2)
                .inttraCompanyId(100)
                .networkFunction(List.of(NetworkFunction.builder()
                        .functionCode(NetworkFunctionCodeType.Carrier_VO)
                        .active(true)
                        .build()))
                .build();
    }

    private NetworkParticipant createCarrierParticipantWithCompanyId(Integer companyId) {
        return NetworkParticipant.builder()
                .id(2)
                .inttraCompanyId(companyId)
                .networkFunction(List.of(NetworkFunction.builder()
                        .functionCode(NetworkFunctionCodeType.Carrier_VO)
                        .active(true)
                        .build()))
                .build();
    }

    // Test DTO for CSV writer tests
    static class TestDto {
        private String field1;
        private String field2;

        public String getField1() {
            return field1;
        }

        public void setField1(String field1) {
            this.field1 = field1;
        }

        public String getField2() {
            return field2;
        }

        public void setField2(String field2) {
            this.field2 = field2;
        }
    }
}
