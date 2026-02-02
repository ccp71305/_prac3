package com.inttra.mercury.integrationprofileformat.service;

import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatInttraDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SubscriptionIPFInttraService - Comprehensive Unit Tests")
class SubscriptionIPFInttraServiceUnitTest {

    @Mock
    private IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao;

    @InjectMocks
    private SubscriptionIPFInttraService service;

    private NetworkParticipant testParticipant;
    private SubscriptionIPF testSubscriptionIPF;

    @BeforeEach
    void setUp() {
        testParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1000)
                .globalParentId(100)
                .build();

        testSubscriptionIPF = SubscriptionIPF.builder()
                .integrationProfileFormatId(1)
                .integrationProfileId(10)
                .formatId(20)
                .build();
    }

    // =========================
    // getIntegrationProfileFormatsByCompany tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with single result - should set properties and return list")
    void getIntegrationProfileFormatsByCompany_withSingleResult_shouldSetPropertiesAndReturnList() {
        int module = 1;
        List<SubscriptionIPF> daoResults = Arrays.asList(testSubscriptionIPF);
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(1000, module))
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(testParticipant, module);

        assertNotNull(result);
        assertEquals(1, result.size());
        
        SubscriptionIPF ipf = result.get(0);
        assertEquals(100, ipf.getNetworkParticipantId());
        assertTrue(ipf.isActive());
        assertTrue(ipf.isParent());
        
        verify(integrationProfileFormatInttraDao).getIntegrationProfileFormatsByCompany(1000, module);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with multiple results - should set properties for all")
    void getIntegrationProfileFormatsByCompany_withMultipleResults_shouldSetPropertiesForAll() {
        int module = 2;
        
        SubscriptionIPF ipf1 = SubscriptionIPF.builder()
                .integrationProfileFormatId(1)
                .integrationProfileId(10)
                .formatId(20)
                .build();
        
        SubscriptionIPF ipf2 = SubscriptionIPF.builder()
                .integrationProfileFormatId(2)
                .integrationProfileId(11)
                .formatId(21)
                .build();
        
        SubscriptionIPF ipf3 = SubscriptionIPF.builder()
                .integrationProfileFormatId(3)
                .integrationProfileId(12)
                .formatId(22)
                .build();
        
        List<SubscriptionIPF> daoResults = Arrays.asList(ipf1, ipf2, ipf3);
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(1000, module))
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(testParticipant, module);

        assertNotNull(result);
        assertEquals(3, result.size());
        
        for (SubscriptionIPF ipf : result) {
            assertEquals(100, ipf.getNetworkParticipantId());
            assertTrue(ipf.isActive());
            assertTrue(ipf.isParent());
        }
        
        verify(integrationProfileFormatInttraDao).getIntegrationProfileFormatsByCompany(1000, module);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with empty result - should return empty list")
    void getIntegrationProfileFormatsByCompany_withEmptyResult_shouldReturnEmptyList() {
        int module = 3;
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(1000, module))
                .thenReturn(Collections.emptyList());

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(testParticipant, module);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(integrationProfileFormatInttraDao).getIntegrationProfileFormatsByCompany(1000, module);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - participant is parent - should set isParent to true")
    void getIntegrationProfileFormatsByCompany_participantIsParent_shouldSetIsParentToTrue() {
        int module = 1;
        NetworkParticipant parentParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1000)
                .globalParentId(100)  // Same as id, so it's a parent
                .build();
        
        List<SubscriptionIPF> daoResults = Arrays.asList(testSubscriptionIPF);
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(1000, module))
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(parentParticipant, module);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isParent());
        
        verify(integrationProfileFormatInttraDao).getIntegrationProfileFormatsByCompany(1000, module);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - participant is not parent - should set isParent to false")
    void getIntegrationProfileFormatsByCompany_participantIsNotParent_shouldSetIsParentToFalse() {
        int module = 1;
        NetworkParticipant childParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(2000)
                .globalParentId(100)  // Different from id, so it's not a parent
                .build();
        
        List<SubscriptionIPF> daoResults = Arrays.asList(testSubscriptionIPF);
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(2000, module))
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(childParticipant, module);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertFalse(result.get(0).isParent());
        
        verify(integrationProfileFormatInttraDao).getIntegrationProfileFormatsByCompany(2000, module);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - participant has null globalParentId - should set isParent to false")
    void getIntegrationProfileFormatsByCompany_participantHasNullGlobalParentId_shouldSetIsParentToFalse() {
        int module = 1;
        NetworkParticipant participantWithNullParent = NetworkParticipant.builder()
                .id(300)
                .inttraCompanyId(3000)
                .globalParentId(null)  // Null parent
                .build();
        
        List<SubscriptionIPF> daoResults = Arrays.asList(testSubscriptionIPF);
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(3000, module))
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(participantWithNullParent, module);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertFalse(result.get(0).isParent());
        
        verify(integrationProfileFormatInttraDao).getIntegrationProfileFormatsByCompany(3000, module);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with different module values - should pass correct module")
    void getIntegrationProfileFormatsByCompany_withDifferentModuleValues_shouldPassCorrectModule() {
        int module = 5;
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(1000, module))
                .thenReturn(Collections.emptyList());

        service.getIntegrationProfileFormatsByCompany(testParticipant, module);

        verify(integrationProfileFormatInttraDao).getIntegrationProfileFormatsByCompany(1000, module);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - should always set active to true")
    void getIntegrationProfileFormatsByCompany_shouldAlwaysSetActiveToTrue() {
        int module = 1;
        List<SubscriptionIPF> daoResults = Arrays.asList(testSubscriptionIPF);
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(1000, module))
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(testParticipant, module);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isActive());
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - should preserve original IPF properties")
    void getIntegrationProfileFormatsByCompany_shouldPreserveOriginalIPFProperties() {
        int module = 1;
        
        SubscriptionIPF originalIPF = SubscriptionIPF.builder()
                .integrationProfileFormatId(999)
                .integrationProfileId(888)
                .formatId(777)
                .build();
        
        List<SubscriptionIPF> daoResults = Arrays.asList(originalIPF);
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(1000, module))
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(testParticipant, module);

        assertNotNull(result);
        assertEquals(1, result.size());
        
        SubscriptionIPF ipf = result.get(0);
        assertEquals(999, ipf.getIntegrationProfileFormatId());
        assertEquals(888, ipf.getIntegrationProfileId());
        assertEquals(777, ipf.getFormatId());
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with zero module - should work correctly")
    void getIntegrationProfileFormatsByCompany_withZeroModule_shouldWorkCorrectly() {
        int module = 0;
        List<SubscriptionIPF> daoResults = Arrays.asList(testSubscriptionIPF);
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(1000, module))
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(testParticipant, module);

        assertNotNull(result);
        assertEquals(1, result.size());
        
        verify(integrationProfileFormatInttraDao).getIntegrationProfileFormatsByCompany(1000, module);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsByCompany - with negative module - should work correctly")
    void getIntegrationProfileFormatsByCompany_withNegativeModule_shouldWorkCorrectly() {
        int module = -1;
        List<SubscriptionIPF> daoResults = Arrays.asList(testSubscriptionIPF);
        
        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(1000, module))
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsByCompany(testParticipant, module);

        assertNotNull(result);
        assertEquals(1, result.size());
        
        verify(integrationProfileFormatInttraDao).getIntegrationProfileFormatsByCompany(1000, module);
    }

    // =========================
    // getAllShippingInstructionIntegrationProfileFormats tests
    // =========================

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - should return all formats from DAO")
    void getAllShippingInstructionIntegrationProfileFormats_shouldReturnAllFormatsFromDao() {
        List<SubscriptionIPF> daoResults = Arrays.asList(testSubscriptionIPF);
        
        when(integrationProfileFormatInttraDao.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getAllShippingInstructionIntegrationProfileFormats();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testSubscriptionIPF, result.get(0));
        
        verify(integrationProfileFormatInttraDao).getAllShippingInstructionIntegrationProfileFormats();
    }

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - with multiple results - should return all")
    void getAllShippingInstructionIntegrationProfileFormats_withMultipleResults_shouldReturnAll() {
        SubscriptionIPF ipf1 = SubscriptionIPF.builder()
                .integrationProfileFormatId(1)
                .build();
        
        SubscriptionIPF ipf2 = SubscriptionIPF.builder()
                .integrationProfileFormatId(2)
                .build();
        
        SubscriptionIPF ipf3 = SubscriptionIPF.builder()
                .integrationProfileFormatId(3)
                .build();
        
        List<SubscriptionIPF> daoResults = Arrays.asList(ipf1, ipf2, ipf3);
        
        when(integrationProfileFormatInttraDao.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getAllShippingInstructionIntegrationProfileFormats();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(ipf1, result.get(0));
        assertEquals(ipf2, result.get(1));
        assertEquals(ipf3, result.get(2));
        
        verify(integrationProfileFormatInttraDao).getAllShippingInstructionIntegrationProfileFormats();
    }

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - with empty result - should return empty list")
    void getAllShippingInstructionIntegrationProfileFormats_withEmptyResult_shouldReturnEmptyList() {
        when(integrationProfileFormatInttraDao.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(Collections.emptyList());

        List<SubscriptionIPF> result = service.getAllShippingInstructionIntegrationProfileFormats();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(integrationProfileFormatInttraDao).getAllShippingInstructionIntegrationProfileFormats();
    }

    @Test
    @DisplayName("getAllShippingInstructionIntegrationProfileFormats - should not modify results")
    void getAllShippingInstructionIntegrationProfileFormats_shouldNotModifyResults() {
        SubscriptionIPF originalIPF = SubscriptionIPF.builder()
                .integrationProfileFormatId(123)
                .integrationProfileId(456)
                .formatId(789)
                .networkParticipantId(999)
                .active(false)
                .isParent(false)
                .build();
        
        List<SubscriptionIPF> daoResults = Arrays.asList(originalIPF);
        
        when(integrationProfileFormatInttraDao.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(daoResults);

        List<SubscriptionIPF> result = service.getAllShippingInstructionIntegrationProfileFormats();

        assertNotNull(result);
        assertEquals(1, result.size());
        
        SubscriptionIPF ipf = result.get(0);
        assertEquals(123, ipf.getIntegrationProfileFormatId());
        assertEquals(456, ipf.getIntegrationProfileId());
        assertEquals(789, ipf.getFormatId());
        assertEquals(999, ipf.getNetworkParticipantId());
        assertFalse(ipf.isActive());
        assertFalse(ipf.isParent());
    }
}
