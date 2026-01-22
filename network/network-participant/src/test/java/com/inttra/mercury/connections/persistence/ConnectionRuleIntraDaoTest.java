package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.connections.persistence.mapper.ConnectionRuleInttraMapper;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.persistence.model.inttra.InttraData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionRuleIntraDaoTest {

    @Mock
    private ConnectionRuleInttraMapper inttraMapper;

    @InjectMocks
    private ConnectionRuleInttraDao connectionRuleInttraDao;

    @Test
    void testGetConnectionRuleStatusValue() {
        Integer carrierInttraCompanyId = 100;
        String expectedStatus = "ACTIVE";

        when(inttraMapper.getConnectionRuleStatusValue(carrierInttraCompanyId)).thenReturn(expectedStatus);

        String result = connectionRuleInttraDao.getConnectionRuleStatusValue(carrierInttraCompanyId);

        assertEquals(expectedStatus, result);
        verify(inttraMapper, times(1)).getConnectionRuleStatusValue(carrierInttraCompanyId);
    }

    @Test
    void testGetConnectionRuleStatusValue_null() {
        Integer carrierInttraCompanyId = 100;

        when(inttraMapper.getConnectionRuleStatusValue(carrierInttraCompanyId)).thenReturn(null);

        String result = connectionRuleInttraDao.getConnectionRuleStatusValue(carrierInttraCompanyId);

        assertNull(result);
        verify(inttraMapper, times(1)).getConnectionRuleStatusValue(carrierInttraCompanyId);
    }

    @Test
    void testGetConnectionRulesExcludedCountryCodes() {
        Integer carrierInttraCompanyId = 100;
        List<String> expectedCountries = Arrays.asList("US", "CA", "MX");

        when(inttraMapper.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId)).thenReturn(expectedCountries);

        List<String> result = connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);

        assertEquals(expectedCountries, result);
        assertEquals(3, result.size());
        verify(inttraMapper, times(1)).getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);
    }

    @Test
    void testGetConnectionRulesExcludedCountryCodes_empty() {
        Integer carrierInttraCompanyId = 100;
        List<String> emptyList = Arrays.asList();

        when(inttraMapper.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId)).thenReturn(emptyList);

        List<String> result = connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);

        assertTrue(result.isEmpty());
        verify(inttraMapper, times(1)).getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);
    }

    @Test
    void testGetConnectionRules() {
        Integer carrierInttraCompanyId = 100;
        ConnectionRule rule1 = ConnectionRule.builder().ruleId("rule1").build();
        ConnectionRule rule2 = ConnectionRule.builder().ruleId("rule2").build();
        List<ConnectionRule> expectedRules = Arrays.asList(rule1, rule2);

        when(inttraMapper.getConnectionRules(carrierInttraCompanyId)).thenReturn(expectedRules);

        List<ConnectionRule> result = connectionRuleInttraDao.getConnectionRules(carrierInttraCompanyId);

        assertEquals(expectedRules, result);
        assertEquals(2, result.size());
        verify(inttraMapper, times(1)).getConnectionRules(carrierInttraCompanyId);
    }

    @Test
    void testGetConnectionRules_empty() {
        Integer carrierInttraCompanyId = 100;
        List<ConnectionRule> emptyList = Arrays.asList();

        when(inttraMapper.getConnectionRules(carrierInttraCompanyId)).thenReturn(emptyList);

        List<ConnectionRule> result = connectionRuleInttraDao.getConnectionRules(carrierInttraCompanyId);

        assertTrue(result.isEmpty());
        verify(inttraMapper, times(1)).getConnectionRules(carrierInttraCompanyId);
    }

    @Test
    void testGetConnectionRuleStaticDataList() {
        int ruleId = 1;
        InttraData data1 = new InttraData();
        InttraData data2 = new InttraData();
        List<InttraData> expectedData = Arrays.asList(data1, data2);

        when(inttraMapper.getInttraStaticDataList(ruleId)).thenReturn(expectedData);

        List<InttraData> result = connectionRuleInttraDao.getConnectionRuleStaticDataList(ruleId);

        assertEquals(expectedData, result);
        assertEquals(2, result.size());
        verify(inttraMapper, times(1)).getInttraStaticDataList(ruleId);
    }

    @Test
    void testGetConnectionRuleStaticDataList_empty() {
        int ruleId = 1;
        List<InttraData> emptyList = Arrays.asList();

        when(inttraMapper.getInttraStaticDataList(ruleId)).thenReturn(emptyList);

        List<InttraData> result = connectionRuleInttraDao.getConnectionRuleStaticDataList(ruleId);

        assertTrue(result.isEmpty());
        verify(inttraMapper, times(1)).getInttraStaticDataList(ruleId);
    }
}
