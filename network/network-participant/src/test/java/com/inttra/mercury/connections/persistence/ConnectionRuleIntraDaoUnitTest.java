package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.persistence.mapper.ConnectionRuleInttraMapper;
import com.inttra.mercury.connections.persistence.model.inttra.InttraData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionRuleIntraDaoUnitTest {

    @Mock
    private ConnectionRuleInttraMapper inttraMapper;

    private ConnectionRuleInttraDao uut;

    @BeforeEach
    void setUp() {
        uut = new ConnectionRuleInttraDao(inttraMapper);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_withMapper_createsInstance() {
        assertDoesNotThrow(() -> {
            ConnectionRuleInttraDao dao = new ConnectionRuleInttraDao(inttraMapper);
            assertNotNull(dao);
        });
    }

    @Test
    void getConnectionRuleStatusValue_withValidId_returnsValue() {
        Integer carrierInttraCompanyId = 100;
        String expectedValue = "ACTIVE";
        when(inttraMapper.getConnectionRuleStatusValue(carrierInttraCompanyId)).thenReturn(expectedValue);

        String result = uut.getConnectionRuleStatusValue(carrierInttraCompanyId);

        assertEquals(expectedValue, result);
        verify(inttraMapper, times(1)).getConnectionRuleStatusValue(carrierInttraCompanyId);
    }

    @Test
    void getConnectionRuleStatusValue_withNullId_returnsResult() {
        when(inttraMapper.getConnectionRuleStatusValue(null)).thenReturn(null);

        String result = assertDoesNotThrow(() -> uut.getConnectionRuleStatusValue(null));

        verify(inttraMapper, times(1)).getConnectionRuleStatusValue(null);
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1, 100, 999 })
    void getConnectionRuleStatusValue_intBranch(int carrierInttraCompanyId) {
        String mockValue = "STATUS_" + carrierInttraCompanyId;
        when(inttraMapper.getConnectionRuleStatusValue(carrierInttraCompanyId)).thenReturn(mockValue);

        assertDoesNotThrow(() -> {
            String result = uut.getConnectionRuleStatusValue(carrierInttraCompanyId);
            assertEquals(mockValue, result);
        });

        verify(inttraMapper, times(1)).getConnectionRuleStatusValue(carrierInttraCompanyId);
    }

    @Test
    void getConnectionRulesExcludedCountryCodes_withValidId_returnsCountryCodes() {
        Integer carrierInttraCompanyId = 200;
        List<String> expectedCodes = Arrays.asList("US", "CA", "MX");
        when(inttraMapper.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId))
                .thenReturn(expectedCodes);

        List<String> result = uut.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);

        assertEquals(expectedCodes, result);
        assertEquals(3, result.size());
        verify(inttraMapper, times(1)).getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);
    }

    @Test
    void getConnectionRulesExcludedCountryCodes_withEmptyResult_returnsEmptyList() {
        Integer carrierInttraCompanyId = 300;
        when(inttraMapper.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId))
                .thenReturn(Collections.emptyList());

        List<String> result = uut.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(inttraMapper, times(1)).getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);
    }

    @Test
    void getConnectionRulesExcludedCountryCodes_withNullId_returnsResult() {
        when(inttraMapper.getConnectionRulesExcludedCountryCodes(null)).thenReturn(null);

        List<String> result = assertDoesNotThrow(() -> uut.getConnectionRulesExcludedCountryCodes(null));

        verify(inttraMapper, times(1)).getConnectionRulesExcludedCountryCodes(null);
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1, 100, 999 })
    void getConnectionRulesExcludedCountryCodes_intBranch(int carrierInttraCompanyId) {
        List<String> mockCodes = Arrays.asList("CODE1", "CODE2");
        when(inttraMapper.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId))
                .thenReturn(mockCodes);

        assertDoesNotThrow(() -> {
            List<String> result = uut.getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);
            assertEquals(mockCodes, result);
        });

        verify(inttraMapper, times(1)).getConnectionRulesExcludedCountryCodes(carrierInttraCompanyId);
    }

    @Test
    void getConnectionRules_withValidId_returnsConnectionRules() {
        Integer carrierInttraCompanyId = 400;
        ConnectionRule rule1 = ConnectionRule.builder().ruleId("1").build();
        ConnectionRule rule2 = ConnectionRule.builder().ruleId("2").build();
        List<ConnectionRule> expectedRules = Arrays.asList(rule1, rule2);
        when(inttraMapper.getConnectionRules(carrierInttraCompanyId)).thenReturn(expectedRules);

        List<ConnectionRule> result = uut.getConnectionRules(carrierInttraCompanyId);

        assertEquals(expectedRules, result);
        assertEquals(2, result.size());
        verify(inttraMapper, times(1)).getConnectionRules(carrierInttraCompanyId);
    }

    @Test
    void getConnectionRules_withEmptyResult_returnsEmptyList() {
        Integer carrierInttraCompanyId = 500;
        when(inttraMapper.getConnectionRules(carrierInttraCompanyId))
                .thenReturn(Collections.emptyList());

        List<ConnectionRule> result = uut.getConnectionRules(carrierInttraCompanyId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(inttraMapper, times(1)).getConnectionRules(carrierInttraCompanyId);
    }

    @Test
    void getConnectionRules_withNullId_returnsResult() {
        when(inttraMapper.getConnectionRules(null)).thenReturn(null);

        List<ConnectionRule> result = assertDoesNotThrow(() -> uut.getConnectionRules(null));

        verify(inttraMapper, times(1)).getConnectionRules(null);
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1, 100, 999 })
    void getConnectionRules_intBranch(int carrierInttraCompanyId) {
        List<ConnectionRule> mockRules = Arrays.asList(
                ConnectionRule.builder().ruleId("1").build(),
                ConnectionRule.builder().ruleId("2").build()
        );
        when(inttraMapper.getConnectionRules(carrierInttraCompanyId)).thenReturn(mockRules);

        assertDoesNotThrow(() -> {
            List<ConnectionRule> result = uut.getConnectionRules(carrierInttraCompanyId);
            assertEquals(mockRules, result);
        });

        verify(inttraMapper, times(1)).getConnectionRules(carrierInttraCompanyId);
    }

    @Test
    void getConnectionRuleStaticDataList_withValidId_returnsDataList() {
        int ruleId = 123;
        InttraData data1 = InttraData.builder().build();
        InttraData data2 = InttraData.builder().build();
        List<InttraData> expectedData = Arrays.asList(data1, data2);
        when(inttraMapper.getInttraStaticDataList(ruleId)).thenReturn(expectedData);

        List<InttraData> result = uut.getConnectionRuleStaticDataList(ruleId);

        assertEquals(expectedData, result);
        assertEquals(2, result.size());
        verify(inttraMapper, times(1)).getInttraStaticDataList(ruleId);
    }

    @Test
    void getConnectionRuleStaticDataList_withEmptyResult_returnsEmptyList() {
        int ruleId = 456;
        when(inttraMapper.getInttraStaticDataList(ruleId)).thenReturn(Collections.emptyList());

        List<InttraData> result = uut.getConnectionRuleStaticDataList(ruleId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(inttraMapper, times(1)).getInttraStaticDataList(ruleId);
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1, 100, 999 })
    void getConnectionRuleStaticDataList_intBranch(int ruleId) {
        List<InttraData> mockData = Arrays.asList(
                InttraData.builder().build(),
                InttraData.builder().build()
        );
        when(inttraMapper.getInttraStaticDataList(ruleId)).thenReturn(mockData);

        assertDoesNotThrow(() -> {
            List<InttraData> result = uut.getConnectionRuleStaticDataList(ruleId);
            assertEquals(mockData, result);
        });

        verify(inttraMapper, times(1)).getInttraStaticDataList(ruleId);
    }

    @Test
    void getConnectionRuleStaticDataList_withNullResult_returnsNull() {
        int ruleId = 789;
        when(inttraMapper.getInttraStaticDataList(ruleId)).thenReturn(null);

        List<InttraData> result = uut.getConnectionRuleStaticDataList(ruleId);

        assertNull(result);
        verify(inttraMapper, times(1)).getInttraStaticDataList(ruleId);
    }

    @Test
    void allMethods_withMapperReturningNull_handleGracefully() {
        when(inttraMapper.getConnectionRuleStatusValue(any())).thenReturn(null);
        when(inttraMapper.getConnectionRulesExcludedCountryCodes(any())).thenReturn(null);
        when(inttraMapper.getConnectionRules(any())).thenReturn(null);
        when(inttraMapper.getInttraStaticDataList(anyInt())).thenReturn(null);

        assertDoesNotThrow(() -> {
            uut.getConnectionRuleStatusValue(100);
            uut.getConnectionRulesExcludedCountryCodes(100);
            uut.getConnectionRules(100);
            uut.getConnectionRuleStaticDataList(100);
        });

        verify(inttraMapper, times(1)).getConnectionRuleStatusValue(100);
        verify(inttraMapper, times(1)).getConnectionRulesExcludedCountryCodes(100);
        verify(inttraMapper, times(1)).getConnectionRules(100);
        verify(inttraMapper, times(1)).getInttraStaticDataList(100);
    }

    @Test
    void multipleSequentialCalls_workCorrectly() {
        Integer companyId = 100;
        int ruleId = 50;
        
        when(inttraMapper.getConnectionRuleStatusValue(companyId)).thenReturn("STATUS");
        when(inttraMapper.getConnectionRulesExcludedCountryCodes(companyId))
                .thenReturn(Arrays.asList("US"));
        when(inttraMapper.getConnectionRules(companyId))
                .thenReturn(Arrays.asList(ConnectionRule.builder().ruleId("50").build()));
        when(inttraMapper.getInttraStaticDataList(ruleId))
                .thenReturn(Arrays.asList(InttraData.builder().id("1").build()));

        assertDoesNotThrow(() -> {
            String status = uut.getConnectionRuleStatusValue(companyId);
            List<String> codes = uut.getConnectionRulesExcludedCountryCodes(companyId);
            List<ConnectionRule> rules = uut.getConnectionRules(companyId);
            List<InttraData> data = uut.getConnectionRuleStaticDataList(ruleId);

            assertNotNull(status);
            assertNotNull(codes);
            assertNotNull(rules);
            assertNotNull(data);
        });

        verify(inttraMapper, times(1)).getConnectionRuleStatusValue(companyId);
        verify(inttraMapper, times(1)).getConnectionRulesExcludedCountryCodes(companyId);
        verify(inttraMapper, times(1)).getConnectionRules(companyId);
        verify(inttraMapper, times(1)).getInttraStaticDataList(ruleId);
    }
}
