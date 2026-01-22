package com.inttra.mercury.connections.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.connectionrules.*;
import com.inttra.mercury.connections.service.ConnectionRulesMigrationService;
import com.inttra.mercury.connections.service.ConnectionRulesService;
import com.inttra.mercury.geography.model.CountryBasics;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
class ConnectionRulesResourceUnitTest {

    @Mock
    private ConnectionRulesService rulesService;

    @Mock
    private ConnectionRulesMigrationService migrationService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    private ConnectionRulesResource resource;

    @BeforeEach
    void setUp() {
        resource = new ConnectionRulesResource(rulesService, migrationService);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
    }

    @Test
    void testGetExcludedCountries_success() {
        ParticipantExcludedCountries expected = ParticipantExcludedCountries.builder()
                .networkParticipantId(100)
                .excludedCountries(Collections.emptyList())
                .build();
        
        when(rulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(expected);

        ParticipantExcludedCountries result = assertDoesNotThrow(() ->
                resource.getExcludedCountries(securityContext, 100)
        );

        assertNotNull(result);
        assertEquals(100, result.getNetworkParticipantId());
        verify(rulesService).getParticipantExcludedCountries(eq(principal), eq(100), anyList());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 50, 999})
    void testGetExcludedCountries_withDifferentParticipantIds(int participantId) {
        when(rulesService.getParticipantExcludedCountries(any(), anyInt(), anyList()))
                .thenReturn(ParticipantExcludedCountries.builder().build());

        assertDoesNotThrow(() -> resource.getExcludedCountries(securityContext, participantId));

        verify(rulesService).getParticipantExcludedCountries(eq(principal), eq(participantId), anyList());
    }

    @Test
    void testRefreshExcludedCountries_success() {
        ParticipantExcludedCountries input = ParticipantExcludedCountries.builder()
                .networkParticipantId(200)
                .excludedCountries(Arrays.asList(1, 2))
                .build();
        
        when(rulesService.refreshParticipantExcludedCountries(any(), any(), anyList()))
                .thenReturn(input);

        ParticipantExcludedCountries result = assertDoesNotThrow(() ->
                resource.refreshExcludedCountries(securityContext, input)
        );

        assertNotNull(result);
        assertEquals(200, result.getNetworkParticipantId());
        verify(rulesService).refreshParticipantExcludedCountries(eq(principal), eq(input), anyList());
    }

    @Test
    void testGetParticipantCustomFields_success() {
        ParticipantCustomFields expected = ParticipantCustomFields.builder()
                .networkParticipantId(300)
                .customFields(null)
                .build();
        
        when(rulesService.getParticipantCustomFields(any(), anyInt(), anyList()))
                .thenReturn(expected);

        ParticipantCustomFields result = assertDoesNotThrow(() ->
                resource.getParticipantCustomFields(securityContext, 300)
        );

        assertNotNull(result);
        assertEquals(300, result.getNetworkParticipantId());
        verify(rulesService).getParticipantCustomFields(eq(principal), eq(300), anyList());
    }

    @Test
    void testRefreshParticipantCustomFields_success() {
        ParticipantCustomFields input = ParticipantCustomFields.builder()
                .networkParticipantId(400)
                .customFields(null)
                .build();
        
        when(rulesService.refreshParticipantCustomFields(any(), any(), anyList()))
                .thenReturn(input);

        ParticipantCustomFields result = assertDoesNotThrow(() ->
                resource.refreshParticipantCustomFields(securityContext, input)
        );

        assertNotNull(result);
        assertEquals(400, result.getNetworkParticipantId());
        verify(rulesService).refreshParticipantCustomFields(eq(principal), eq(input), anyList());
    }

    @Test
    void testGetParticipantLOADetails_success() {
        ParticipantLOA expected = ParticipantLOA.builder()
                .networkParticipantId(500)
                .loaRequired(true)
                .build();
        
        when(rulesService.getParticipantLOA(any(), anyInt())).thenReturn(expected);

        ParticipantLOA result = assertDoesNotThrow(() ->
                resource.getParticipantLOADetails(securityContext, 500)
        );

        assertNotNull(result);
        assertEquals(500, result.getNetworkParticipantId());
        assertTrue(result.isLoaRequired());
        verify(rulesService).getParticipantLOA(eq(principal), eq(500));
    }

    @ParameterizedTest
    @ValueSource(strings = {"true", "false", "TRUE", "FALSE"})
    void testSetParticipantLOADetails_withDifferentStatuses(String status) {
        boolean expectedStatus = Boolean.valueOf(status);
        ParticipantLOA expected = ParticipantLOA.builder()
                .networkParticipantId(600)
                .loaRequired(expectedStatus)
                .build();
        
        when(rulesService.setParticipantLOA(any(), any(), anyList())).thenReturn(expected);

        ParticipantLOA result = assertDoesNotThrow(() ->
                resource.setParticipantLOADetails(securityContext, 600, status)
        );

        assertNotNull(result);
        assertEquals(expectedStatus, result.isLoaRequired());
        verify(rulesService).setParticipantLOA(eq(principal), any(ParticipantLOA.class), anyList());
    }

    @Test
    void testGetParticipantConnectionRulesStatus_success() {
        ParticipantConnectionRulesStatus expected = ParticipantConnectionRulesStatus.builder()
                .networkParticipantId(700)
                .status(true)
                .statusDefined(true)
                .build();
        
        when(rulesService.getParticipantConnectionRulesStatus(any(), anyInt(), anyList()))
                .thenReturn(expected);

        ParticipantConnectionRulesStatus result = assertDoesNotThrow(() ->
                resource.getParticipantConnectionRulesStatus(securityContext, 700)
        );

        assertNotNull(result);
        assertEquals(700, result.getNetworkParticipantId());
        assertTrue(result.isStatus());
        verify(rulesService).getParticipantConnectionRulesStatus(eq(principal), eq(700), anyList());
    }

    @ParameterizedTest
    @ValueSource(strings = {"true", "false", "TRUE", "FALSE"})
    void testSetParticipantConnectionRulesStatus_withDifferentStatuses(String status) {
        boolean expectedStatus = Boolean.valueOf(status);
        ParticipantConnectionRulesStatus expected = ParticipantConnectionRulesStatus.builder()
                .networkParticipantId(800)
                .status(expectedStatus)
                .statusDefined(true)
                .build();
        
        when(rulesService.setParticipantConnectionRulesStatus(any(), any(), anyList()))
                .thenReturn(expected);

        ParticipantConnectionRulesStatus result = assertDoesNotThrow(() ->
                resource.setParticipantConnectionRulesStatus(securityContext, 800, status)
        );

        assertNotNull(result);
        assertEquals(expectedStatus, result.isStatus());
        verify(rulesService).setParticipantConnectionRulesStatus(eq(principal), any(ParticipantConnectionRulesStatus.class), anyList());
    }

    @Test
    void testGetParticipantMasterDataFields_success() {
        List<DataField> expectedFields = Arrays.asList(
                DataField.builder().build(),
                DataField.builder().build()
        );
        
        when(rulesService.getParticipantMasterDataFields(any(), anyInt(), anyList()))
                .thenReturn(expectedFields);

        List<DataField> result = assertDoesNotThrow(() ->
                resource.getParticipantMasterDataFields(securityContext, 900)
        );

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(rulesService).getParticipantMasterDataFields(eq(principal), eq(900), anyList());
    }

    @Test
    void testGetCountries_success() {
        List<CountryBasics> expectedCountries = Arrays.asList(
                CountryBasics.builder().build(),
                CountryBasics.builder().build()
        );
        
        when(rulesService.getCountries(any(), anyInt(), anyString(), anyList()))
                .thenReturn(expectedCountries);

        List<CountryBasics> result = assertDoesNotThrow(() ->
                resource.getCountries(securityContext, 1000, "rule123")
        );

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(rulesService).getCountries(eq(principal), eq(1000), eq("rule123"), anyList());
    }

    @Test
    void testGetCountries_nullRuleId() {
        when(rulesService.getCountries(any(), anyInt(), isNull(), anyList()))
                .thenReturn(Collections.emptyList());

        List<CountryBasics> result = assertDoesNotThrow(() ->
                resource.getCountries(securityContext, 1100, null)
        );

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(rulesService).getCountries(eq(principal), eq(1100), isNull(), anyList());
    }

    @Test
    void testGetParticipantConnectionRules_success() {
        List<ConnectionRule> rules = Arrays.asList(
                ConnectionRule.builder().build(),
                ConnectionRule.builder().build()
        );
        
        when(rulesService.getParticipantConnectionRules(any(), anyInt(), anyString(), anyBoolean(), anyList()))
                .thenReturn(rules);

        ParticipantConnectionRules result = assertDoesNotThrow(() ->
                resource.getParticipantConnectionRules(securityContext, 1200, "ruleName")
        );

        assertNotNull(result);
        assertEquals(2, result.getTotalCount());
        assertEquals(2, result.getRules().size());
        verify(rulesService).getParticipantConnectionRules(eq(principal), eq(1200), eq("ruleName"), eq(true), anyList());
    }

    @Test
    void testGetParticipantConnectionRules_nullRuleName() {
        when(rulesService.getParticipantConnectionRules(any(), anyInt(), isNull(), anyBoolean(), anyList()))
                .thenReturn(Collections.emptyList());

        ParticipantConnectionRules result = assertDoesNotThrow(() ->
                resource.getParticipantConnectionRules(securityContext, 1300, null)
        );

        assertNotNull(result);
        assertEquals(0, result.getTotalCount());
        verify(rulesService).getParticipantConnectionRules(eq(principal), eq(1300), isNull(), eq(true), anyList());
    }

    @Test
    void testGetConnectionRule_success() {
        ConnectionRule expected = ConnectionRule.builder()
                .ruleId("rule456")
                .build();
        
        when(rulesService.getConnectionRuleById(any(), anyInt(), anyString(), anyList()))
                .thenReturn(expected);

        ConnectionRule result = assertDoesNotThrow(() ->
                resource.getConnectionRule(securityContext, 1400, "rule456")
        );

        assertNotNull(result);
        assertEquals("rule456", result.getRuleId());
        verify(rulesService).getConnectionRuleById(eq(principal), eq(1400), eq("rule456"), anyList());
    }

    @Test
    void testUpsertConnectionRule_success() {
        ConnectionRule input = ConnectionRule.builder()
                .ruleId("rule789")
                .ruleName("Test Rule")
                .build();
        
        when(rulesService.upsertConnectionRule(any(), anyInt(), any(), anyList()))
                .thenReturn(input);

        ConnectionRule result = assertDoesNotThrow(() ->
                resource.upsertConnectionRule(securityContext, 1500, input)
        );

        assertNotNull(result);
        assertEquals("rule789", result.getRuleId());
        verify(rulesService).upsertConnectionRule(eq(principal), eq(1500), eq(input), anyList());
    }

    @Test
    void testDeleteConnectionRule_success() {
        assertDoesNotThrow(() ->
                resource.deleteConnectionRule(securityContext, 1600, "ruleToDelete")
        );

        verify(rulesService).deleteConnectionRule(eq(principal), eq(1600), eq("ruleToDelete"), anyList());
    }

    @Test
    void testDeleteConnectionRules_success() {
        List<String> ruleIds = Arrays.asList("rule1", "rule2", "rule3");

        assertDoesNotThrow(() ->
                resource.deleteConnectionRules(securityContext, 1700, ruleIds)
        );

        verify(rulesService).deleteConnectionRules(eq(principal), eq(1700), eq(ruleIds), anyList());
    }

    @Test
    void testDeleteConnectionRules_emptyList() {
        // This would typically be caught by validation
        List<String> ruleIds = Collections.emptyList();

        assertDoesNotThrow(() ->
                resource.deleteConnectionRules(securityContext, 1800, ruleIds)
        );

        verify(rulesService).deleteConnectionRules(eq(principal), eq(1800), eq(ruleIds), anyList());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void testUpdateRuleStatus_withDifferentStatuses(boolean status) {
        assertDoesNotThrow(() ->
                resource.updateRuleStatus(securityContext, 1900, "ruleUpdate", status)
        );

        verify(rulesService).updateConnectionRuleStatus(eq(principal), eq(1900), eq("ruleUpdate"), eq(status), anyList());
    }

    @Test
    void testUpdateRuleStatus_nullStatus_defaultsToFalse() {
        assertDoesNotThrow(() ->
                resource.updateRuleStatus(securityContext, 2000, "ruleUpdate", null)
        );

        verify(rulesService).updateConnectionRuleStatus(eq(principal), eq(2000), eq("ruleUpdate"), eq(false), anyList());
    }

    @Test
    void testMigrateConnectionRules_success() {
        List<Integer> participantIds = Arrays.asList(100, 200, 300);
        
        when(migrationService.migrateConnectionRules(any(), anyInt(), anyBoolean()))
                .thenReturn(true);

        Map<Integer, Boolean> result = assertDoesNotThrow(() ->
                resource.migrateConnectionRules(securityContext, participantIds, true)
        );

        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.get(100));
        assertTrue(result.get(200));
        assertTrue(result.get(300));
        verify(migrationService, times(3)).migrateConnectionRules(eq(principal), anyInt(), eq(true));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void testMigrateConnectionRules_withOverrideFlag(boolean override) {
        List<Integer> participantIds = Collections.singletonList(100);
        
        when(migrationService.migrateConnectionRules(any(), anyInt(), anyBoolean()))
                .thenReturn(true);

        assertDoesNotThrow(() ->
                resource.migrateConnectionRules(securityContext, participantIds, override)
        );

        verify(migrationService).migrateConnectionRules(eq(principal), eq(100), eq(override));
    }

    @Test
    void testMigrateConnectionRules_withDuplicates_processesDistinct() {
        List<Integer> participantIds = Arrays.asList(100, 100, 200, 200, 100);
        
        when(migrationService.migrateConnectionRules(any(), anyInt(), anyBoolean()))
                .thenReturn(true);

        Map<Integer, Boolean> result = assertDoesNotThrow(() ->
                resource.migrateConnectionRules(securityContext, participantIds, false)
        );

        assertNotNull(result);
        assertEquals(2, result.size()); // Only distinct values
        verify(migrationService, times(2)).migrateConnectionRules(eq(principal), anyInt(), eq(false));
    }

    @Test
    void testMigrateConnectionRules_withNullValues_filtersNulls() {
        List<Integer> participantIds = new ArrayList<>();
        participantIds.add(100);
        participantIds.add(null);
        participantIds.add(200);
        participantIds.add(null);
        
        when(migrationService.migrateConnectionRules(any(), anyInt(), anyBoolean()))
                .thenReturn(true);

        Map<Integer, Boolean> result = assertDoesNotThrow(() ->
                resource.migrateConnectionRules(securityContext, participantIds, false)
        );

        assertNotNull(result);
        assertEquals(2, result.size()); // Only non-null values
        assertTrue(result.containsKey(100));
        assertTrue(result.containsKey(200));
        assertFalse(result.containsKey(null));
    }
}
