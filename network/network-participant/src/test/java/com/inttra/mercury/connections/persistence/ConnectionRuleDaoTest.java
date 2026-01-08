package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.persistence.mapper.ConnectionRuleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionRuleDaoTest {

    @Mock
    private ConnectionRuleMapper connectionRuleMapper;

    @InjectMocks
    private ConnectionRuleDao connectionRuleDao;

    @Test
    void testFind_withAllParameters() {
        int networkParticipantId = 100;
        String ruleName = "TestRule";
        Boolean status = true;

        ConnectionRule rule1 = ConnectionRule.builder()
                .ruleId("rule-1")
                .ruleName("TestRule")
                .active(true)
                .build();
        ConnectionRule rule2 = ConnectionRule.builder()
                .ruleId("rule-2")
                .ruleName("OtherRule")
                .active(false)
                .build();

        when(connectionRuleMapper.getParticipantConnectionRule(networkParticipantId))
                .thenReturn(Arrays.asList(rule1, rule2));

        List<ConnectionRule> result = connectionRuleDao.find(networkParticipantId, ruleName, status);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TestRule", result.get(0).getRuleName());
        assertTrue(result.get(0).isActive());
        verify(connectionRuleMapper, times(1)).getParticipantConnectionRule(networkParticipantId);
    }

    @Test
    void testFind_withRuleNameOnly() {
        int networkParticipantId = 100;
        String ruleName = "TestRule";

        ConnectionRule rule1 = ConnectionRule.builder()
                .ruleId("rule-1")
                .ruleName("TestRule")
                .active(true)
                .build();
        ConnectionRule rule2 = ConnectionRule.builder()
                .ruleId("rule-2")
                .ruleName("testrule")
                .active(false)
                .build();

        when(connectionRuleMapper.getParticipantConnectionRule(networkParticipantId))
                .thenReturn(Arrays.asList(rule1, rule2));

        List<ConnectionRule> result = connectionRuleDao.find(networkParticipantId, ruleName, null);

        assertNotNull(result);
        assertEquals(2, result.size()); // Case insensitive match
        verify(connectionRuleMapper, times(1)).getParticipantConnectionRule(networkParticipantId);
    }

    @Test
    void testFind_withStatusOnly() {
        int networkParticipantId = 100;
        Boolean status = true;

        ConnectionRule rule1 = ConnectionRule.builder()
                .ruleId("rule-1")
                .ruleName("Rule1")
                .active(true)
                .build();
        ConnectionRule rule2 = ConnectionRule.builder()
                .ruleId("rule-2")
                .ruleName("Rule2")
                .active(false)
                .build();

        when(connectionRuleMapper.getParticipantConnectionRule(networkParticipantId))
                .thenReturn(Arrays.asList(rule1, rule2));

        List<ConnectionRule> result = connectionRuleDao.find(networkParticipantId, null, status);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isActive());
        verify(connectionRuleMapper, times(1)).getParticipantConnectionRule(networkParticipantId);
    }

    @Test
    void testFind_participantIdOnly() {
        int networkParticipantId = 100;
        List<ConnectionRule> expectedRules = Arrays.asList(
                ConnectionRule.builder().ruleId("rule-1").build(),
                ConnectionRule.builder().ruleId("rule-2").build()
        );

        when(connectionRuleMapper.getParticipantConnectionRule(networkParticipantId))
                .thenReturn(expectedRules);

        List<ConnectionRule> result = connectionRuleDao.find(networkParticipantId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedRules, result);
        verify(connectionRuleMapper, times(1)).getParticipantConnectionRule(networkParticipantId);
    }

    @Test
    void testFindByRuleId_found() {
        String ruleId = "rule-123";
        ConnectionRule expectedRule = ConnectionRule.builder()
                .ruleId(ruleId)
                .ruleName("Test Rule")
                .build();

        when(connectionRuleMapper.getConnectionRuleById(ruleId)).thenReturn(expectedRule);

        Optional<ConnectionRule> result = connectionRuleDao.findByRuleId(ruleId);

        assertTrue(result.isPresent());
        assertEquals(ruleId, result.get().getRuleId());
        verify(connectionRuleMapper, times(1)).getConnectionRuleById(ruleId);
    }

    @Test
    void testFindByRuleId_notFound() {
        String ruleId = "rule-123";

        when(connectionRuleMapper.getConnectionRuleById(ruleId)).thenReturn(null);

        Optional<ConnectionRule> result = connectionRuleDao.findByRuleId(ruleId);

        assertFalse(result.isPresent());
        verify(connectionRuleMapper, times(1)).getConnectionRuleById(ruleId);
    }

    @Test
    void testAdd_withFieldsAndCountries() {
        ConnectionRule connectionRule = ConnectionRule.builder()
                .ruleName("New Rule")
                .fields(Arrays.asList(DataField.builder().build()))
                .countriesWhereRulesApplied(Arrays.asList(ConnectionRuleCountry.builder().build()))
                .build();

        ConnectionRule savedRule = ConnectionRule.builder()
                .ruleId("generated-uuid")
                .ruleName("New Rule")
                .build();

        when(connectionRuleMapper.getConnectionRuleById(anyString())).thenReturn(savedRule);

        ConnectionRule result = connectionRuleDao.add(connectionRule);

        assertNotNull(result);
        assertNotNull(result.getRuleId());
        verify(connectionRuleMapper, times(1)).insertConnectionRule(any(ConnectionRule.class));
        verify(connectionRuleMapper, times(1)).insertConnectionRuleDataFields(any(ConnectionRule.class));
        verify(connectionRuleMapper, times(1)).insertConnectionRuleCountries(any(ConnectionRule.class));
        verify(connectionRuleMapper, times(1)).getConnectionRuleById(anyString());
    }

    @Test
    void testAdd_withoutFieldsAndCountries() {
        ConnectionRule connectionRule = ConnectionRule.builder()
                .ruleName("New Rule")
                .build();

        ConnectionRule savedRule = ConnectionRule.builder()
                .ruleId("generated-uuid")
                .ruleName("New Rule")
                .build();

        when(connectionRuleMapper.getConnectionRuleById(anyString())).thenReturn(savedRule);

        ConnectionRule result = connectionRuleDao.add(connectionRule);

        assertNotNull(result);
        verify(connectionRuleMapper, times(1)).insertConnectionRule(any(ConnectionRule.class));
        verify(connectionRuleMapper, never()).insertConnectionRuleDataFields(any());
        verify(connectionRuleMapper, never()).insertConnectionRuleCountries(any());
    }

    @Test
    void testUpdate() {
        String ruleId = "rule-123";
        ConnectionRule connectionRule = ConnectionRule.builder()
                .ruleId(ruleId)
                .ruleName("Updated Rule")
                .fields(Arrays.asList(DataField.builder().build()))
                .countriesWhereRulesApplied(Arrays.asList(ConnectionRuleCountry.builder().build()))
                .build();

        ConnectionRule updatedRule = ConnectionRule.builder()
                .ruleId(ruleId)
                .ruleName("Updated Rule")
                .build();

        when(connectionRuleMapper.getConnectionRuleById(ruleId)).thenReturn(updatedRule);

        ConnectionRule result = connectionRuleDao.update(connectionRule);

        assertNotNull(result);
        assertEquals(ruleId, result.getRuleId());
        verify(connectionRuleMapper, times(1)).updateConnectionRule(connectionRule);
        verify(connectionRuleMapper, times(1)).deleteConnectionRuleCountry(ruleId);
        verify(connectionRuleMapper, times(1)).deleteConnectionRuleDataField(ruleId);
        verify(connectionRuleMapper, times(1)).insertConnectionRuleCountries(connectionRule);
        verify(connectionRuleMapper, times(1)).insertConnectionRuleDataFields(connectionRule);
        verify(connectionRuleMapper, times(1)).getConnectionRuleById(ruleId);
    }

    @Test
    void testGetConnectionRuleCountriesForParticipant() {
        int networkParticipantId = 100;
        List<ConnectionRuleCountry> expectedCountries = Arrays.asList(
                ConnectionRuleCountry.builder().code("US").build(),
                ConnectionRuleCountry.builder().code("CA").build()
        );

        when(connectionRuleMapper.getConnectionRuleCountriesForParticipant(networkParticipantId))
                .thenReturn(expectedCountries);

        List<ConnectionRuleCountry> result = connectionRuleDao.getConnectionRuleCountriesForParticipant(networkParticipantId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedCountries, result);
        verify(connectionRuleMapper, times(1)).getConnectionRuleCountriesForParticipant(networkParticipantId);
    }

    @Test
    void testDeleteCustomFieldFromConnectionRule() {
        String connectionRuleId = "rule-123";
        Integer customFieldId = 456;

        connectionRuleDao.deleteCustomFieldFromConnectionRule(connectionRuleId, customFieldId);

        verify(connectionRuleMapper, times(1)).deleteCustomFieldFromConnectionRule(connectionRuleId, customFieldId);
    }

    @Test
    void testDeleteConnectionRule() {
        String connectionRuleId = "rule-123";

        connectionRuleDao.deleteConnectionRule(connectionRuleId);

        verify(connectionRuleMapper, times(1)).deleteDataFieldsForConnectionRule(connectionRuleId);
        verify(connectionRuleMapper, times(1)).deleteRuleCountryForConnectionRule(connectionRuleId);
        verify(connectionRuleMapper, times(1)).deleteConnectionRule(connectionRuleId);
    }
}
