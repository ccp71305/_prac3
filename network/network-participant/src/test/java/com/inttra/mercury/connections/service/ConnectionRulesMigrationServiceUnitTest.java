package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.model.connectionrules.CustomFields;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldRequiredType;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRulesStatus;
import com.inttra.mercury.connections.model.connectionrules.ParticipantCustomFields;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.connections.persistence.ConnectionRuleInttraDao;
import com.inttra.mercury.connections.persistence.model.inttra.InttraConnectionRuleAttributeType;
import com.inttra.mercury.connections.persistence.model.inttra.InttraData;
import com.inttra.mercury.geography.model.CountryBasics;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ConnectionRulesMigrationService - Unit Tests")
class ConnectionRulesMigrationServiceUnitTest {

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private GeographyService geographyService;

    @Mock
    private ConnectionRuleInttraDao connectionRuleInttraDao;

    @Mock
    private ConnectionRulesService connectionRulesService;

    private ConnectionRulesMigrationService service;

    private InttraPrincipal testPrincipal;
    private NetworkParticipant testCarrier;

    @BeforeEach
    void setUp() {
        service = new ConnectionRulesMigrationService(
                networkParticipantService,
                geographyService,
                connectionRuleInttraDao,
                connectionRulesService
        );

        testPrincipal = createTestPrincipal();
        testCarrier = createTestCarrier();
    }

    @Test
    @DisplayName("migrateConnectionRules - successful migration - should return true")
    void migrateConnectionRules_successfulMigration_shouldReturnTrue() {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(networkParticipantService, times(1)).getNetworkParticipantById(networkParticipantId);
        verify(connectionRulesService, times(1)).refreshParticipantCustomFields(any(), any(), anyList());
    }

    @Test
    @DisplayName("migrateConnectionRules - with override true - should migrate all")
    void migrateConnectionRules_withOverrideTrue_shouldMigrateAll() {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(true));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Arrays.asList(1, 2)));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Arrays.asList("US", "CA"));
        when(geographyService.getCountryByCode(anyString()))
                .thenReturn(Optional.of(createCountryBasics("US", 1)));
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Arrays.asList(createConnectionRule()));
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(connectionRulesService, times(1)).setParticipantConnectionRulesStatus(any(), any(), anyList());
        verify(connectionRulesService, times(1)).refreshParticipantExcludedCountries(any(), any(), anyList());
    }

    @Test
    @DisplayName("migrateConnectionRules - with override false and existing data - should skip migration")
    void migrateConnectionRules_withOverrideFalseAndExistingData_shouldSkipMigration() {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(true));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Arrays.asList(1, 2)));
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Arrays.asList(createConnectionRule()));

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, false);

        // Then
        assertTrue(result);
        verify(connectionRulesService, never()).setParticipantConnectionRulesStatus(any(), any(), anyList());
        verify(connectionRulesService, never()).refreshParticipantExcludedCountries(any(), any(), anyList());
    }

    @Test
    @DisplayName("migrateConnectionRules - participant not found - should return false")
    void migrateConnectionRules_participantNotFound_shouldReturnFalse() {
        // Given
        int networkParticipantId = 999;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.empty());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("migrateConnectionRules - exception during migration - should return false")
    void migrateConnectionRules_exceptionDuringMigration_shouldReturnFalse() {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenThrow(new RuntimeException("Database error"));

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertFalse(result);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("migrateConnectionRules - parameterized override flag")
    void migrateConnectionRules_parameterizedOverride(boolean override) {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, override);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("migrateConnectionRules - with null status value - should skip status migration")
    void migrateConnectionRules_withNullStatusValue_shouldSkipStatusMigration() {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn(null);
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(connectionRulesService, never()).setParticipantConnectionRulesStatus(any(), any(), anyList());
    }

    @Test
    @DisplayName("migrateConnectionRules - with empty status value - should skip status migration")
    void migrateConnectionRules_withEmptyStatusValue_shouldSkipStatusMigration() {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(connectionRulesService, never()).setParticipantConnectionRulesStatus(any(), any(), anyList());
    }

    @Test
    @DisplayName("migrateConnectionRules - with excluded countries - should migrate countries")
    void migrateConnectionRules_withExcludedCountries_shouldMigrateCountries() {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Arrays.asList("US", "CA", "GB"));
        when(geographyService.getCountryByCode("US"))
                .thenReturn(Optional.of(createCountryBasics("US", 1)));
        when(geographyService.getCountryByCode("CA"))
                .thenReturn(Optional.of(createCountryBasics("CA", 2)));
        when(geographyService.getCountryByCode("GB"))
                .thenReturn(Optional.of(createCountryBasics("GB", 3)));
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(connectionRulesService, times(1)).refreshParticipantExcludedCountries(any(), any(), anyList());
    }

    @Test
    @DisplayName("migrateConnectionRules - with invalid country codes - should filter out")
    void migrateConnectionRules_withInvalidCountryCodes_shouldFilterOut() {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Arrays.asList("US", "", null, "INVALID"));
        when(geographyService.getCountryByCode("US"))
                .thenReturn(Optional.of(createCountryBasics("US", 1)));
        when(geographyService.getCountryByCode("INVALID"))
                .thenReturn(Optional.empty());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(geographyService, times(1)).getCountryByCode("US");
        verify(geographyService, never()).getCountryByCode("");
    }

    @Test
    @DisplayName("migrateConnectionRules - with existing connection rules - should delete and recreate")
    void migrateConnectionRules_withExistingConnectionRules_shouldDeleteAndRecreate() {
        // Given
        int networkParticipantId = 100;
        ConnectionRule existingRule = createConnectionRule();
        ConnectionRule newRule = createConnectionRule();
        
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Arrays.asList(existingRule));
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Arrays.asList(newRule));
        when(connectionRuleInttraDao.getConnectionRuleStaticDataList(anyInt()))
                .thenReturn(createInttraDataList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(connectionRulesService, times(1)).deleteConnectionRule(any(), anyInt(), anyString(), anyList());
        verify(connectionRulesService, times(1)).upsertConnectionRule(any(), anyInt(), any(), anyList());
    }

    @Test
    @DisplayName("migrateConnectionRules - with connection rule countries - should update countries")
    void migrateConnectionRules_withConnectionRuleCountries_shouldUpdateCountries() {
        // Given
        int networkParticipantId = 100;
        ConnectionRule ruleWithCountries = createConnectionRuleWithCountries();
        
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Arrays.asList(ruleWithCountries));
        when(connectionRuleInttraDao.getConnectionRuleStaticDataList(anyInt()))
                .thenReturn(createInttraDataList());
        when(geographyService.getCountryByCode("US"))
                .thenReturn(Optional.of(createCountryBasics("US", 1)));

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(geographyService, times(1)).getCountryByCode("US");
    }

    @Test
    @DisplayName("migrateConnectionRules - clear custom fields - should always execute")
    void migrateConnectionRules_clearCustomFields_shouldAlwaysExecute() {
        // Given
        int networkParticipantId = 100;
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(connectionRulesService, times(1)).refreshParticipantCustomFields(
                eq(testPrincipal),
                any(ParticipantCustomFields.class),
                eq(Collections.emptyList())
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100, 999, -1})
    @DisplayName("migrateConnectionRules - parameterized network participant ids")
    void migrateConnectionRules_parameterizedNetworkParticipantIds(int networkParticipantId) {
        // Given
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("migrateConnectionRules - with data fields - should set required types")
    void migrateConnectionRules_withDataFields_shouldSetRequiredTypes() {
        // Given
        int networkParticipantId = 100;
        ConnectionRule rule = createConnectionRule();
        
        when(networkParticipantService.getNetworkParticipantById(networkParticipantId))
                .thenReturn(Optional.of(testCarrier));
        when(connectionRulesService.getParticipantConnectionRulesStatus(anyInt()))
                .thenReturn(createConnectionRulesStatus(false));
        when(connectionRuleInttraDao.getConnectionRuleStatusValue(anyInt()))
                .thenReturn("true");
        when(connectionRulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(createParticipantExcludedCountries(Collections.emptyList()));
        when(connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRulesService.findConnectionRulesByNetworkParticipantId(anyInt()))
                .thenReturn(Collections.emptyList());
        when(connectionRuleInttraDao.getConnectionRules(anyInt()))
                .thenReturn(Arrays.asList(rule));
        when(connectionRuleInttraDao.getConnectionRuleStaticDataList(anyInt()))
                .thenReturn(createInttraDataListWithRequiredFields());

        // When
        boolean result = service.migrateConnectionRules(testPrincipal, networkParticipantId, true);

        // Then
        assertTrue(result);
        verify(connectionRuleInttraDao, times(1)).getConnectionRuleStaticDataList(anyInt());
    }

    // Helper methods
    private InttraPrincipal createTestPrincipal() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setRoles(java.util.Set.of("NETWORK_ADMIN"));
        principal.setCompanyId(1000);
        return principal;
    }

    private NetworkParticipant createTestCarrier() {
        NetworkParticipant carrier = new NetworkParticipant();
        carrier.setId(100);
        carrier.setInttraCompanyId(500);
        return carrier;
    }

    private ParticipantConnectionRulesStatus createConnectionRulesStatus(boolean statusDefined) {
        return ParticipantConnectionRulesStatus.builder()
                .networkParticipantId(100)
                .status(true)
                .statusDefined(statusDefined)
                .build();
    }

    private ParticipantExcludedCountries createParticipantExcludedCountries(List<Integer> excludedCountries) {
        return ParticipantExcludedCountries.builder()
                .networkParticipantId(100)
                .excludedCountries(excludedCountries)
                .build();
    }

    private CountryBasics createCountryBasics(String code, int id) {
        CountryBasics country = new CountryBasics();
        country.setId(id);
        country.setIsoAlpha2Code(code);
        country.setName(code + " Country");
        return country;
    }

    private ConnectionRule createConnectionRule() {
        return ConnectionRule.builder()
                .ruleId("1")
                .networkParticipantId(100)
                .sendNotificationForNewRequests(false)
                .fields(new ArrayList<>())
                .countriesWhereRulesApplied(new ArrayList<>())
                .build();
    }

    private ConnectionRule createConnectionRuleWithCountries() {
        ConnectionRuleCountry country = ConnectionRuleCountry.builder()
                .code("US")
                .name("United States")
                .id(1)
                .build();
        
        return ConnectionRule.builder()
                .ruleId("1")
                .networkParticipantId(100)
                .sendNotificationForNewRequests(false)
                .fields(new ArrayList<>())
                .countriesWhereRulesApplied(Arrays.asList(country))
                .build();
    }

    private List<InttraData> createInttraDataList() {
        List<InttraData> dataList = new ArrayList<>();
        
        InttraData data1 = new InttraData();
        data1.setId("1");
        data1.setValue("R");
        dataList.add(data1);
        
        InttraData notificationData = new InttraData();
        notificationData.setId(String.valueOf(InttraConnectionRuleAttributeType.CARRIER_NOTIFICATION.getAttribute_type_id()));
        notificationData.setValue("true");
        dataList.add(notificationData);
        
        return dataList;
    }

    private List<InttraData> createInttraDataListWithRequiredFields() {
        List<InttraData> dataList = new ArrayList<>();
        
        InttraData bookingNumber = new InttraData();
        bookingNumber.setId(String.valueOf(InttraConnectionRuleAttributeType.BOOKING_NUMBER.getAttribute_type_id()));
        bookingNumber.setValue("R");
        dataList.add(bookingNumber);
        
        InttraData blNumber = new InttraData();
        blNumber.setId(String.valueOf(InttraConnectionRuleAttributeType.B_L_NUMBER.getAttribute_type_id()));
        blNumber.setValue("O");
        dataList.add(blNumber);
        
        return dataList;
    }
}
