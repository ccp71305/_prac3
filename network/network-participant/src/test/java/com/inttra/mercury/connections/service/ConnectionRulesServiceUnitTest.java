package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.model.connectionrules.CustomField;
import com.inttra.mercury.connections.model.connectionrules.CustomFields;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldRequiredType;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRulesStatus;
import com.inttra.mercury.connections.model.connectionrules.ParticipantCustomFields;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.connections.model.connectionrules.ParticipantLOA;
import com.inttra.mercury.connections.persistence.ConnectionRuleDao;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryBasics;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttributeType;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CommonConstants;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ConnectionRulesService - Unit Tests")
class ConnectionRulesServiceUnitTest {

    @Mock
    private NetworkParticipantService nParticipantService;

    @Mock
    private GeographyService geographyService;

    @Mock
    private ConnectionsAuditTrailService connAuditTrailService;

    @Mock
    private ConnectionRuleDao connRulesDao;

    @InjectMocks
    private ConnectionRulesService service;

    private InttraPrincipal inttraAdminPrincipal;
    private InttraPrincipal carrierAdminPrincipal;
    private NetworkParticipant carrierNp;
    private ConnectionRule testConnectionRule;
    private ConnectionsAuditTrail testAuditTrail;

    @BeforeEach
    void setUp() {
        inttraAdminPrincipal = User.builder()
                .roles(Collections.singleton("NETWORK_ADMIN"))
                .companyId(CommonConstants.INTTRA_COMPANY_ID_INTEGER)
                .networkParticipantId(999)
                .firstName("inttra-admin")
                .build();

        carrierAdminPrincipal = User.builder()
                .roles(Collections.singleton("COMPANY_USER_ADMIN"))
                .companyId(2000)
                .networkParticipantId(2)
                .firstName("carrier-admin")
                .build();

        carrierNp = NetworkParticipant.builder()
                .id(2)
                .inttraCompanyId(2000)
                .status("active")
                .address(Arrays.asList(Address.builder().country("United States").build()))
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).active(true).build()
                ))
                .build();

        testConnectionRule = ConnectionRule.builder()
                .ruleId("RULE-123")
                .networkParticipantId(2)
                .ruleName("Test Rule")
                .active(true)
                .auditTrailId("audit-123")
                .sendNotificationForNewRequests(false)
                .notificationEmailAddresses(Collections.emptyList())
                .fields(DataField.getDefaultDataFieldsForSelection())
                .countriesWhereRulesApplied(Collections.emptyList())
                .build();

        testAuditTrail = ConnectionsAuditTrail.builder()
                .auditTrailId(UUID.randomUUID().toString())
                .build();

        // Common mocks
        lenient().when(nParticipantService.getNetworkParticipantById(2)).thenReturn(Optional.of(carrierNp));
        lenient().when(connAuditTrailService.save(any(InttraPrincipal.class), any(Feature.class), anyList()))
                .thenReturn(testAuditTrail);
        lenient().when(connAuditTrailService.save(anyString(), any(InttraPrincipal.class), any(Feature.class), anyList()))
                .thenReturn(testAuditTrail);
        lenient().doNothing().when(connAuditTrailService).delete(any(ConnectionsAuditTrail.class));
    }

    @Test
    @DisplayName("getParticipantConnectionRules - with valid carrier - should return rules")
    void getParticipantConnectionRules_withValidCarrier_shouldReturnRules() {
        List<ConnectionRule> expectedRules = Arrays.asList(testConnectionRule);
        when(connRulesDao.find(eq(2), eq(null), eq(null))).thenReturn(expectedRules);

        List<ConnectionRule> result = service.getParticipantConnectionRules(inttraAdminPrincipal, 2, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Rule", result.get(0).getRuleName());
        verify(connRulesDao).find(2, null, null);
    }

    @Test
    @DisplayName("getParticipantConnectionRules - with non-carrier participant - should throw ForbiddenException")
    void getParticipantConnectionRules_withNonCarrier_shouldThrowForbiddenException() {
        NetworkParticipant nonCarrierNp = NetworkParticipant.builder()
                .id(3)
                .inttraCompanyId(3000)
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Shipper).active(true).build()
                ))
                .build();
        when(nParticipantService.getNetworkParticipantById(3)).thenReturn(Optional.of(nonCarrierNp));

        assertThrows(ForbiddenException.class, () ->
                service.getParticipantConnectionRules(inttraAdminPrincipal, 3, null, null, null)
        );
    }

    @Test
    @DisplayName("getConnectionRuleById - with valid ID - should return rule")
    void getConnectionRuleById_withValidId_shouldReturnRule() {
        when(connRulesDao.findByRuleId("RULE-123")).thenReturn(Optional.of(testConnectionRule));

        ConnectionRule result = service.getConnectionRuleById(inttraAdminPrincipal, 2, "RULE-123", null);

        assertNotNull(result);
        assertEquals("RULE-123", result.getRuleId());
        assertEquals("Test Rule", result.getRuleName());
    }

    @Test
    @DisplayName("getConnectionRuleById - with mismatched networkParticipantId - should throw ForbiddenException")
    void getConnectionRuleById_withMismatchedNetworkParticipantId_shouldThrowForbiddenException() {
        ConnectionRule ruleForDifferentParticipant = ConnectionRule.builder()
                .ruleId("RULE-123")
                .networkParticipantId(999)
                .ruleName("Test Rule")
                .build();
        when(connRulesDao.findByRuleId("RULE-123")).thenReturn(Optional.of(ruleForDifferentParticipant));

        assertThrows(ForbiddenException.class, () ->
                service.getConnectionRuleById(inttraAdminPrincipal, 2, "RULE-123", null)
        );
    }

    @Test
    @DisplayName("getConnectionRuleById - with invalid ID - should throw NotFoundException")
    void getConnectionRuleById_withInvalidId_shouldThrowNotFoundException() {
        when(connRulesDao.findByRuleId("INVALID")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                service.getConnectionRuleById(inttraAdminPrincipal, 2, "INVALID", null)
        );
    }

    @Test
    @DisplayName("updateConnectionRuleStatus - should update status when different")
    void updateConnectionRuleStatus_shouldUpdateStatusWhenDifferent() {
        testConnectionRule.setActive(false);
        when(connRulesDao.findByRuleId("RULE-123")).thenReturn(Optional.of(testConnectionRule));
        when(connRulesDao.update(any(ConnectionRule.class))).thenReturn(testConnectionRule);

        service.updateConnectionRuleStatus(inttraAdminPrincipal, 2, "RULE-123", true, null);

        verify(connRulesDao).update(any(ConnectionRule.class));
    }

    @Test
    @DisplayName("updateConnectionRuleStatus - should not update when status is same")
    void updateConnectionRuleStatus_shouldNotUpdateWhenStatusIsSame() {
        when(connRulesDao.findByRuleId("RULE-123")).thenReturn(Optional.of(testConnectionRule));

        service.updateConnectionRuleStatus(inttraAdminPrincipal, 2, "RULE-123", true, null);

        verify(connRulesDao, never()).update(any(ConnectionRule.class));
    }

    @Test
    @DisplayName("upsertConnectionRule - create new rule - should add rule")
    void upsertConnectionRule_createNewRule_shouldAddRule() {
        ConnectionRule newRule = ConnectionRule.builder()
                .networkParticipantId(2)
                .ruleName("New Rule")
                .sendNotificationForNewRequests(false)
                .fields(DataField.getDefaultDataFieldsForSelection())
                .countriesWhereRulesApplied(Collections.emptyList())
                .build();

        when(connRulesDao.find(2)).thenReturn(Collections.emptyList());
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())))
                .thenReturn(Collections.emptyList());
        when(connRulesDao.add(any(ConnectionRule.class))).thenReturn(newRule);

        ConnectionRule result = service.upsertConnectionRule(inttraAdminPrincipal, 2, newRule, null);

        assertNotNull(result);
        verify(connRulesDao).add(any(ConnectionRule.class));
    }

    @Test
    @DisplayName("upsertConnectionRule - update existing rule - should update rule")
    void upsertConnectionRule_updateExistingRule_shouldUpdateRule() {
        ConnectionRule updatedRule = ConnectionRule.builder()
                .ruleId("RULE-123")
                .networkParticipantId(2)
                .ruleName("Updated Rule")
                .auditTrailId("audit-123")
                .sendNotificationForNewRequests(false)
                .fields(DataField.getDefaultDataFieldsForSelection())
                .countriesWhereRulesApplied(Collections.emptyList())
                .build();

        when(connRulesDao.findByRuleId("RULE-123")).thenReturn(Optional.of(testConnectionRule));
        when(connRulesDao.find(2)).thenReturn(Arrays.asList(testConnectionRule));
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())))
                .thenReturn(Collections.emptyList());
        when(connRulesDao.update(any(ConnectionRule.class))).thenReturn(updatedRule);

        ConnectionRule result = service.upsertConnectionRule(inttraAdminPrincipal, 2, updatedRule, null);

        assertNotNull(result);
        verify(connRulesDao).update(any(ConnectionRule.class));
    }

    @Test
    @DisplayName("upsertConnectionRule - with mismatched networkParticipantId - should throw IllegalArgumentException")
    void upsertConnectionRule_withMismatchedNetworkParticipantId_shouldThrowIllegalArgumentException() {
        ConnectionRule invalidRule = ConnectionRule.builder()
                .networkParticipantId(999)
                .ruleName("Invalid Rule")
                .build();

        assertThrows(IllegalArgumentException.class, () ->
                service.upsertConnectionRule(inttraAdminPrincipal, 2, invalidRule, null)
        );
    }

    @Test
    @DisplayName("upsertConnectionRule - with duplicate rule name - should throw IllegalArgumentException")
    void upsertConnectionRule_withDuplicateRuleName_shouldThrowIllegalArgumentException() {
        ConnectionRule existingRule = ConnectionRule.builder()
                .ruleId("RULE-456")
                .networkParticipantId(2)
                .ruleName("Existing Rule")
                .build();

        ConnectionRule newRuleWithSameName = ConnectionRule.builder()
                .networkParticipantId(2)
                .ruleName("Existing Rule")
                .sendNotificationForNewRequests(false)
                .fields(DataField.getDefaultDataFieldsForSelection())
                .build();

        when(connRulesDao.find(2)).thenReturn(Arrays.asList(existingRule));

        assertThrows(IllegalArgumentException.class, () ->
                service.upsertConnectionRule(inttraAdminPrincipal, 2, newRuleWithSameName, null)
        );
    }

    @Test
    @DisplayName("upsertConnectionRule - with invalid custom fields count - should throw IllegalArgumentException")
    void upsertConnectionRule_withInvalidCustomFieldsCount_shouldThrowIllegalArgumentException() {
        ConnectionRule ruleWithInvalidCustomFields = ConnectionRule.builder()
                .networkParticipantId(2)
                .ruleName("Test Rule")
                .sendNotificationForNewRequests(false)
                .fields(Arrays.asList(
                        DataField.builder().customFieldId(1).fieldName("Field1").fieldType(DataFieldType.Custom).build()
                ))
                .build();

        when(connRulesDao.find(2)).thenReturn(Collections.emptyList());
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())))
                .thenReturn(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () ->
                service.upsertConnectionRule(inttraAdminPrincipal, 2, ruleWithInvalidCustomFields, null)
        );
    }

    @Test
    @DisplayName("upsertConnectionRule - with invalid static fields count - should throw IllegalArgumentException")
    void upsertConnectionRule_withInvalidStaticFieldsCount_shouldThrowIllegalArgumentException() {
        ConnectionRule ruleWithInvalidStaticFields = ConnectionRule.builder()
                .networkParticipantId(2)
                .ruleName("Test Rule")
                .sendNotificationForNewRequests(false)
                .fields(Arrays.asList(
                        DataField.builder().fieldName("Field1").fieldType(DataFieldType.Static).build()
                ))
                .build();

        when(connRulesDao.find(2)).thenReturn(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () ->
                service.upsertConnectionRule(inttraAdminPrincipal, 2, ruleWithInvalidStaticFields, null)
        );
    }

    @Test
    @DisplayName("upsertConnectionRule - with notification enabled but no email - should throw IllegalArgumentException")
    void upsertConnectionRule_withNotificationEnabledButNoEmail_shouldThrowIllegalArgumentException() {
        ConnectionRule ruleWithNotificationButNoEmail = ConnectionRule.builder()
                .networkParticipantId(2)
                .ruleName("Test Rule")
                .sendNotificationForNewRequests(true)
                .notificationEmailAddresses(Collections.emptyList())
                .fields(DataField.getDefaultDataFieldsForSelection())
                .build();

        when(connRulesDao.find(2)).thenReturn(Collections.emptyList());
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())))
                .thenReturn(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () ->
                service.upsertConnectionRule(inttraAdminPrincipal, 2, ruleWithNotificationButNoEmail, null)
        );
    }

    @Test
    @DisplayName("upsertConnectionRule - with invalid email address - should throw IllegalArgumentException")
    void upsertConnectionRule_withInvalidEmailAddress_shouldThrowIllegalArgumentException() {
        ConnectionRule ruleWithInvalidEmail = ConnectionRule.builder()
                .networkParticipantId(2)
                .ruleName("Test Rule")
                .sendNotificationForNewRequests(true)
                .notificationEmailAddresses(Arrays.asList("invalid-email"))
                .fields(DataField.getDefaultDataFieldsForSelection())
                .build();

        when(connRulesDao.find(2)).thenReturn(Collections.emptyList());
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())))
                .thenReturn(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () ->
                service.upsertConnectionRule(inttraAdminPrincipal, 2, ruleWithInvalidEmail, null)
        );
    }

    @Test
    @DisplayName("deleteConnectionRule - with valid ID - should delete rule")
    void deleteConnectionRule_withValidId_shouldDeleteRule() {
        when(connRulesDao.findByRuleId("RULE-123")).thenReturn(Optional.of(testConnectionRule));
        doNothing().when(connRulesDao).deleteConnectionRule("RULE-123");

        service.deleteConnectionRule(inttraAdminPrincipal, 2, "RULE-123", null);

        verify(connRulesDao).deleteConnectionRule("RULE-123");
    }

    @Test
    @DisplayName("deleteConnectionRules - with multiple IDs - should delete all rules")
    void deleteConnectionRules_withMultipleIds_shouldDeleteAllRules() {
        List<String> ruleIds = Arrays.asList("RULE-123", "RULE-456");
        
        when(connRulesDao.findByRuleId("RULE-123")).thenReturn(Optional.of(testConnectionRule));
        ConnectionRule rule2 = ConnectionRule.builder()
                .ruleId("RULE-456")
                .networkParticipantId(2)
                .ruleName("Rule 2")
                .build();
        when(connRulesDao.findByRuleId("RULE-456")).thenReturn(Optional.of(rule2));
        doNothing().when(connRulesDao).deleteConnectionRule(anyString());

        service.deleteConnectionRules(inttraAdminPrincipal, 2, ruleIds, null);

        verify(connRulesDao, times(2)).deleteConnectionRule(anyString());
    }

    @Test
    @DisplayName("getParticipantExcludedCountries - with valid carrier - should return excluded countries")
    void getParticipantExcludedCountries_withValidCarrier_shouldReturnExcludedCountries() {
        List<NetworkParticipantAttribute> attributes = Arrays.asList(
                createExcludedCountryAttribute(2, "840"),
                createExcludedCountryAttribute(2, "124")
        );
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey())))
                .thenReturn(attributes);

        ParticipantExcludedCountries result = service.getParticipantExcludedCountries(inttraAdminPrincipal, 2, null);

        assertNotNull(result);
        assertEquals(2, result.getNetworkParticipantId());
        assertEquals(2, result.getExcludedCountries().size());
        assertTrue(result.getExcludedCountries().contains(840));
        assertTrue(result.getExcludedCountries().contains(124));
    }

    @Test
    @DisplayName("getParticipantCustomFields - with valid carrier - should return custom fields")
    void getParticipantCustomFields_withValidCarrier_shouldReturnCustomFields() {
        List<NetworkParticipantAttribute> attributes = Arrays.asList(
                createCustomFieldAttribute(2, 1, "F01|Custom Field 1"),
                createCustomFieldAttribute(2, 2, "F02|Custom Field 2")
        );
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())))
                .thenReturn(attributes);

        ParticipantCustomFields result = service.getParticipantCustomFields(inttraAdminPrincipal, 2, null);

        assertNotNull(result);
        assertEquals(2, result.getNetworkParticipantId());
        assertNotNull(result.getCustomFields());
    }

    @Test
    @DisplayName("refreshParticipantExcludedCountries - should add and remove countries")
    void refreshParticipantExcludedCountries_shouldAddAndRemoveCountries() {
        List<NetworkParticipantAttribute> existingAttributes = Arrays.asList(
                createExcludedCountryAttribute(2, "840")
        );
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey())))
                .thenReturn(existingAttributes, Collections.emptyList());

        Country usa = Country.builder().id(840).standardName("United States").build();
        Country canada = Country.builder().id(124).standardName("Canada").build();
        when(geographyService.getCountry(any(Country.class))).thenReturn(usa, canada);

        ParticipantExcludedCountries newExcludedCountries = ParticipantExcludedCountries.builder()
                .networkParticipantId(2)
                .excludedCountries(Arrays.asList(124))
                .build();

        when(connRulesDao.find(2)).thenReturn(Collections.emptyList());
        doNothing().when(nParticipantService).deleteParticipantAttributes(anyList());
        when(nParticipantService.addParticipantAttribute(any(NetworkParticipantAttribute.class)))
                .thenReturn(createExcludedCountryAttribute(2, "124"));

        ParticipantExcludedCountries result = service.refreshParticipantExcludedCountries(inttraAdminPrincipal, newExcludedCountries, null);

        assertNotNull(result);
        verify(nParticipantService).deleteParticipantAttributes(anyList());
        verify(nParticipantService).addParticipantAttribute(any(NetworkParticipantAttribute.class));
    }

    @Test
    @DisplayName("refreshParticipantExcludedCountries - with invalid country ID - should throw NotFoundException")
    void refreshParticipantExcludedCountries_withInvalidCountryId_shouldThrowNotFoundException() {
        when(geographyService.getCountry(any(Country.class))).thenReturn(null);

        ParticipantExcludedCountries invalidCountries = ParticipantExcludedCountries.builder()
                .networkParticipantId(2)
                .excludedCountries(Arrays.asList(99999))
                .build();

        assertThrows(NotFoundException.class, () ->
                service.refreshParticipantExcludedCountries(inttraAdminPrincipal, invalidCountries, null)
        );
    }

    @Test
    @DisplayName("refreshParticipantExcludedCountries - with null country ID - should throw BadRequestException")
    void refreshParticipantExcludedCountries_withNullCountryId_shouldThrowBadRequestException() {
        ParticipantExcludedCountries invalidCountries = ParticipantExcludedCountries.builder()
                .networkParticipantId(2)
                .excludedCountries(Arrays.asList((Integer) null))
                .build();

        assertThrows(BadRequestException.class, () ->
                service.refreshParticipantExcludedCountries(inttraAdminPrincipal, invalidCountries, null)
        );
    }

    @Test
    @DisplayName("refreshParticipantCustomFields - should add, update, and delete custom fields")
    void refreshParticipantCustomFields_shouldAddUpdateAndDeleteCustomFields() {
        NetworkParticipantAttribute existingAttr = createCustomFieldAttribute(2, 1, "F01|Old Field");
        List<NetworkParticipantAttribute> existingAttributes = Arrays.asList(existingAttr);
        
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())))
                .thenReturn(existingAttributes, Collections.emptyList());

        NetworkParticipantAttribute updatedAttr = createCustomFieldAttribute(2, 1, "F01|Updated Field");
        NetworkParticipantAttribute newAttr = createCustomFieldAttribute(2, 0, "F02|New Field");

        CustomFields customFields = CustomFields.builder()
                .field01(CustomField.builder().displayName("Updated Field").build())
                .field02(CustomField.builder().displayName("New Field").build())
                .build();

        ParticipantCustomFields newCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(2)
                .customFields(customFields)
                .build();

        when(nParticipantService.addParticipantAttribute(any(NetworkParticipantAttribute.class)))
                .thenReturn(newAttr);
        when(nParticipantService.updateParticipantAttribute(any(NetworkParticipantAttribute.class)))
                .thenReturn(updatedAttr);
        when(connRulesDao.find(eq(2), eq(null), eq(true))).thenReturn(Collections.emptyList());
        doNothing().when(nParticipantService).deleteParticipantAttribute(any(InttraPrincipal.class), anyInt());

        ParticipantCustomFields result = service.refreshParticipantCustomFields(inttraAdminPrincipal, newCustomFields, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("getParticipantLOA - with defined LOA - should return LOA details")
    void getParticipantLOA_withDefinedLOA_shouldReturnLOADetails() {
        NetworkParticipantAttribute loaAttr = createAttribute(2, NetworkParticipantAttributeType.RequiresLOA.getDbKey(), "true", 1);
        NetworkParticipantAttribute auditAttr = createAttribute(2, NetworkParticipantAttributeType.RequiresLOAAuditId.getDbKey(), "audit-123", 2);

        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.RequiresLOA.getDbKey())))
                .thenReturn(Arrays.asList(loaAttr));
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.RequiresLOAAuditId.getDbKey())))
                .thenReturn(Arrays.asList(auditAttr));

        ParticipantLOA result = service.getParticipantLOA(inttraAdminPrincipal, 2);

        assertNotNull(result);
        assertEquals(2, result.getNetworkParticipantId());
        assertTrue(result.isLoaRequirementsDefined());
    }

    @Test
    @DisplayName("setParticipantLOA - add new LOA - should add LOA")
    void setParticipantLOA_addNewLOA_shouldAddLOA() {
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.RequiresLOA.getDbKey())))
                .thenReturn(Collections.emptyList());

        ParticipantLOA newLOA = ParticipantLOA.builder()
                .networkParticipantId(2)
                .loaRequired(true)
                .build();

        NetworkParticipantAttribute addedAttr = createAttribute(2, NetworkParticipantAttributeType.RequiresLOA.getDbKey(), "true", 1);
        NetworkParticipantAttribute auditAttr = createAttribute(2, NetworkParticipantAttributeType.RequiresLOAAuditId.getDbKey(), testAuditTrail.getAuditTrailId(), 2);

        when(nParticipantService.addParticipantAttribute(any(InttraPrincipal.class), any(NetworkParticipantAttribute.class)))
                .thenReturn(addedAttr, auditAttr);

        ParticipantLOA result = service.setParticipantLOA(inttraAdminPrincipal, newLOA, null);

        assertNotNull(result);
        verify(nParticipantService, times(2)).addParticipantAttribute(any(InttraPrincipal.class), any(NetworkParticipantAttribute.class));
    }

    @Test
    @DisplayName("setParticipantLOA - update existing LOA - should update LOA")
    void setParticipantLOA_updateExistingLOA_shouldUpdateLOA() {
        NetworkParticipantAttribute existingAttr = createAttribute(2, NetworkParticipantAttributeType.RequiresLOA.getDbKey(), "false", 1);
        NetworkParticipantAttribute auditAttr = createAttribute(2, NetworkParticipantAttributeType.RequiresLOAAuditId.getDbKey(), "old-audit-123", 2);

        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.RequiresLOA.getDbKey())))
                .thenReturn(Arrays.asList(existingAttr));
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.RequiresLOAAuditId.getDbKey())))
                .thenReturn(Arrays.asList(auditAttr));

        ParticipantLOA updatedLOA = ParticipantLOA.builder()
                .networkParticipantId(2)
                .loaRequired(true)
                .participantAttributeId(1)
                .build();

        NetworkParticipantAttribute updatedAttr = createAttribute(2, NetworkParticipantAttributeType.RequiresLOA.getDbKey(), "true", 1);
        when(nParticipantService.updateParticipantAttribute(any(InttraPrincipal.class), any(NetworkParticipantAttribute.class)))
                .thenReturn(updatedAttr);

        ParticipantLOA result = service.setParticipantLOA(inttraAdminPrincipal, updatedLOA, null);

        assertNotNull(result);
        verify(nParticipantService).updateParticipantAttribute(any(InttraPrincipal.class), any(NetworkParticipantAttribute.class));
    }

    @Test
    @DisplayName("getCountries - without ruleId - should return available countries")
    void getCountries_withoutRuleId_shouldReturnAvailableCountries() {
        List<CountryBasics> allCountries = Arrays.asList(
                CountryBasics.builder().id(840).name("United States").build(),
                CountryBasics.builder().id(124).name("Canada").build(),
                CountryBasics.builder().id(826).name("United Kingdom").build()
        );
        when(geographyService.getAllCountryBasics()).thenReturn(allCountries);
        when(connRulesDao.getConnectionRuleCountriesForParticipant(2)).thenReturn(Collections.emptyList());
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey())))
                .thenReturn(Collections.emptyList());

        List<CountryBasics> result = service.getCountries(inttraAdminPrincipal, 2, null, null);

        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("getCountries - with ruleId - should include rule countries as selected")
    void getCountries_withRuleId_shouldIncludeRuleCountriesAsSelected() {
        List<CountryBasics> allCountries = Arrays.asList(
                CountryBasics.builder().id(840).name("United States").build(),
                CountryBasics.builder().id(124).name("Canada").build()
        );
        when(geographyService.getAllCountryBasics()).thenReturn(allCountries);

        ConnectionRuleCountry ruleCountry = ConnectionRuleCountry.builder()
                .id(840)
                .name("United States")
                .build();
        ConnectionRule ruleWithCountries = ConnectionRule.builder()
                .ruleId("RULE-123")
                .countriesWhereRulesApplied(Arrays.asList(ruleCountry))
                .build();

        when(connRulesDao.findByRuleId("RULE-123")).thenReturn(Optional.of(ruleWithCountries));
        when(connRulesDao.getConnectionRuleCountriesForParticipant(2)).thenReturn(Collections.emptyList());
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey())))
                .thenReturn(Collections.emptyList());

        List<CountryBasics> result = service.getCountries(inttraAdminPrincipal, 2, "RULE-123", null);

        assertNotNull(result);
        // When ruleId is provided, the method adds the rule's countries back to the list
        // So: 2 available countries + 1 rule country = 3 total (840 appears twice, once from base and once from rule)
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("getConnectionRuleForPartnerShip - with matching rule - should return rule")
    void getConnectionRuleForPartnerShip_withMatchingRule_shouldReturnRule() {
        CompanyInfo customerInfo = CompanyInfo.builder()
                .networkParticipantId(1)
                .countryName("United States")
                .build();

        NetworkParticipantAttribute statusAttr = createAttribute(2, NetworkParticipantAttributeType.EnableConnectionRules.getDbKey(), "true", 1);
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.EnableConnectionRules.getDbKey())))
                .thenReturn(Arrays.asList(statusAttr));

        ConnectionRuleCountry usCountry = ConnectionRuleCountry.builder()
                .id(840)
                .name("United States")
                .build();
        ConnectionRule matchingRule = ConnectionRule.builder()
                .ruleId("RULE-123")
                .networkParticipantId(2)
                .active(true)
                .countriesWhereRulesApplied(Arrays.asList(usCountry))
                .build();

        when(connRulesDao.find(eq(2), eq(null), eq(true))).thenReturn(Arrays.asList(matchingRule));

        Optional<ConnectionRule> result = service.getConnectionRuleForPartnerShip(customerInfo, 2);

        assertTrue(result.isPresent());
        assertEquals("RULE-123", result.get().getRuleId());
    }

    @Test
    @DisplayName("getConnectionRuleForPartnerShip - with rules disabled - should return empty")
    void getConnectionRuleForPartnerShip_withRulesDisabled_shouldReturnEmpty() {
        CompanyInfo customerInfo = CompanyInfo.builder()
                .networkParticipantId(1)
                .countryName("United States")
                .build();

        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.EnableConnectionRules.getDbKey())))
                .thenReturn(Collections.emptyList());

        Optional<ConnectionRule> result = service.getConnectionRuleForPartnerShip(customerInfo, 2);

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("getParticipantConnectionRulesStatus - with status defined - should return status")
    void getParticipantConnectionRulesStatus_withStatusDefined_shouldReturnStatus() {
        NetworkParticipantAttribute statusAttr = createAttribute(2, NetworkParticipantAttributeType.EnableConnectionRules.getDbKey(), "true", 1);
        NetworkParticipantAttribute auditAttr = createAttribute(2, NetworkParticipantAttributeType.EnableConnectionRulesAuditId.getDbKey(), "audit-123", 2);

        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.EnableConnectionRules.getDbKey())))
                .thenReturn(Arrays.asList(statusAttr));
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.EnableConnectionRulesAuditId.getDbKey())))
                .thenReturn(Arrays.asList(auditAttr));

        ParticipantConnectionRulesStatus result = service.getParticipantConnectionRulesStatus(inttraAdminPrincipal, 2, null);

        assertNotNull(result);
        assertEquals(2, result.getNetworkParticipantId());
        assertTrue(result.isStatusDefined());
    }

    @Test
    @DisplayName("setParticipantConnectionRulesStatus - add new status - should add status")
    void setParticipantConnectionRulesStatus_addNewStatus_shouldAddStatus() {
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.EnableConnectionRules.getDbKey())))
                .thenReturn(Collections.emptyList());

        ParticipantConnectionRulesStatus newStatus = ParticipantConnectionRulesStatus.builder()
                .networkParticipantId(2)
                .status(true)
                .build();

        NetworkParticipantAttribute addedAttr = createAttribute(2, NetworkParticipantAttributeType.EnableConnectionRules.getDbKey(), "true", 1);
        NetworkParticipantAttribute auditAttr = createAttribute(2, NetworkParticipantAttributeType.EnableConnectionRulesAuditId.getDbKey(), testAuditTrail.getAuditTrailId(), 2);

        when(nParticipantService.addParticipantAttribute(any(InttraPrincipal.class), any(NetworkParticipantAttribute.class)))
                .thenReturn(addedAttr, auditAttr);

        ParticipantConnectionRulesStatus result = service.setParticipantConnectionRulesStatus(inttraAdminPrincipal, newStatus, null);

        assertNotNull(result);
        verify(nParticipantService, times(2)).addParticipantAttribute(any(InttraPrincipal.class), any(NetworkParticipantAttribute.class));
    }

    @Test
    @DisplayName("setParticipantConnectionRulesStatus - update existing status - should update status")
    void setParticipantConnectionRulesStatus_updateExistingStatus_shouldUpdateStatus() {
        NetworkParticipantAttribute existingAttr = createAttribute(2, NetworkParticipantAttributeType.EnableConnectionRules.getDbKey(), "false", 1);
        NetworkParticipantAttribute auditAttr = createAttribute(2, NetworkParticipantAttributeType.EnableConnectionRulesAuditId.getDbKey(), "old-audit-123", 2);

        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.EnableConnectionRules.getDbKey())))
                .thenReturn(Arrays.asList(existingAttr));
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.EnableConnectionRulesAuditId.getDbKey())))
                .thenReturn(Arrays.asList(auditAttr));

        ParticipantConnectionRulesStatus updatedStatus = ParticipantConnectionRulesStatus.builder()
                .networkParticipantId(2)
                .status(true)
                .participantAttributeId(1)
                .build();

        NetworkParticipantAttribute updatedAttr = createAttribute(2, NetworkParticipantAttributeType.EnableConnectionRules.getDbKey(), "true", 1);
        when(nParticipantService.updateParticipantAttribute(any(InttraPrincipal.class), any(NetworkParticipantAttribute.class)))
                .thenReturn(updatedAttr);

        ParticipantConnectionRulesStatus result = service.setParticipantConnectionRulesStatus(inttraAdminPrincipal, updatedStatus, null);

        assertNotNull(result);
        verify(nParticipantService).updateParticipantAttribute(any(InttraPrincipal.class), any(NetworkParticipantAttribute.class));
    }

    @Test
    @DisplayName("getParticipantMasterDataFields - should return combined static and custom fields")
    void getParticipantMasterDataFields_shouldReturnCombinedStaticAndCustomFields() {
        List<NetworkParticipantAttribute> customFieldAttributes = Arrays.asList(
                createCustomFieldAttribute(2, 1, "F01|Custom Field 1")
        );
        when(nParticipantService.getParticipantAttributes(eq(2), eq(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())))
                .thenReturn(customFieldAttributes);

        List<DataField> result = service.getParticipantMasterDataFields(inttraAdminPrincipal, 2, null);

        assertNotNull(result);
        assertTrue(result.size() > DataField.getDefaultDataFieldsForSelection().size());
    }

    @Test
    @DisplayName("findConnectionRules - should delegate to DAO")
    void findConnectionRules_shouldDelegateToDAO() {
        List<ConnectionRule> expectedRules = Arrays.asList(testConnectionRule);
        when(connRulesDao.find(eq(2), eq("Test"), eq(true))).thenReturn(expectedRules);

        List<ConnectionRule> result = service.findConnectionRules(2, "Test", true);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(connRulesDao).find(2, "Test", true);
    }

    @Test
    @DisplayName("getConnectionRuleById - with valid ID - should return rule from interface method")
    void getConnectionRuleById_withValidId_shouldReturnRuleFromInterfaceMethod() {
        when(connRulesDao.findByRuleId("RULE-123")).thenReturn(Optional.of(testConnectionRule));

        Optional<ConnectionRule> result = service.getConnectionRuleById("RULE-123");

        assertTrue(result.isPresent());
        assertEquals("RULE-123", result.get().getRuleId());
    }

    // Helper methods
    private NetworkParticipantAttribute createExcludedCountryAttribute(int networkParticipantId, String countryId) {
        return NetworkParticipantAttribute.builder()
                .networkParticipantId(networkParticipantId)
                .name(NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey())
                .value(countryId)
                .active(true)
                .build();
    }

    private NetworkParticipantAttribute createCustomFieldAttribute(int networkParticipantId, int id, String value) {
        return NetworkParticipantAttribute.builder()
                .id(id)
                .networkParticipantId(networkParticipantId)
                .name(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())
                .value(value)
                .active(true)
                .build();
    }

    private NetworkParticipantAttribute createAttribute(int networkParticipantId, String name, String value, int id) {
        return NetworkParticipantAttribute.builder()
                .id(id)
                .networkParticipantId(networkParticipantId)
                .name(name)
                .value(value)
                .active(true)
                .build();
    }
}
