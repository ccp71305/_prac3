package com.inttra.mercury.networkparticipant.persistence;

import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.SubModule;
import com.inttra.mercury.networkparticipant.model.SubModuleEntitlement;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsReadOnlyMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("EntitlementsDao - Unit Tests")
class EntitlementsDaoUnitTest {

    @Mock
    private NetworkParticipantEntitlementsMapper mapper;

    @Mock
    private NetworkParticipantEntitlementsReadOnlyMapper readOnlyMapper;

    @InjectMocks
    private EntitlementsDao entitlementsDao;

    private Entitlement testEntitlement;
    private SubModule testSubModule;
    private SubModuleEntitlement testSubModuleEntitlement;
    private List<Entitlement> entitlementList;
    private List<SubModule> subModuleList;
    private List<SubModuleEntitlement> subModuleEntitlementList;

    @BeforeEach
    void setUp() {
        // Setup test data
        testEntitlement = Entitlement.builder()
                .networkParticipantId(100)
                .module(ModuleType.Booking)
                .effectiveStartDateUtc(new Date())
                .effectiveEndDateUtc(new Date())
                .build();

        testSubModule = SubModule.builder()
                .id(1)
                .module(ModuleType.Booking)
                .subModule("TestSubModule")
                .description("Test Description")
                .active(true)
                .lastModifiedDate(new Date())
                .lastModifiedBy("testUser")
                .build();

        testSubModuleEntitlement = SubModuleEntitlement.builder()
                .id(1)
                .networkParticipantId(100)
                .submoduleId(1)
                .subModule("TestSubModule")
                .lastModifiedDate(new Date())
                .lastModifiedBy("testUser")
                .build();

        entitlementList = Arrays.asList(testEntitlement);
        subModuleList = Arrays.asList(testSubModule);
        subModuleEntitlementList = Arrays.asList(testSubModuleEntitlement);
    }

    @Test
    @DisplayName("addEntitlement - with valid entitlement - should call mapper")
    void addEntitlement_withValidEntitlement_shouldCallMapper() {
        assertDoesNotThrow(() -> entitlementsDao.addEntitlement(testEntitlement));

        verify(mapper, times(1)).addEntitlement(eq(testEntitlement));
    }

    @Test
    @DisplayName("addEntitlement - with null entitlement - should not throw")
    void addEntitlement_withNullEntitlement_shouldNotThrow() {
        assertDoesNotThrow(() -> entitlementsDao.addEntitlement(null));

        verify(mapper, times(1)).addEntitlement(null);
    }

    @Test
    @DisplayName("getEntitlements - with valid networkParticipantId - should return list")
    void getEntitlements_withValidNetworkParticipantId_shouldReturnList() {
        when(mapper.getEntitlements(anyInt())).thenReturn(entitlementList);

        List<Entitlement> result = entitlementsDao.getEntitlements(100);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testEntitlement, result.get(0));
        verify(mapper, times(1)).getEntitlements(eq(100));
    }

    @Test
    @DisplayName("getEntitlements - with negative networkParticipantId - should return empty list")
    void getEntitlements_withNegativeNetworkParticipantId_shouldReturnEmptyList() {
        when(mapper.getEntitlements(anyInt())).thenReturn(Collections.emptyList());

        List<Entitlement> result = entitlementsDao.getEntitlements(-1);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getEntitlements(eq(-1));
    }

    @Test
    @DisplayName("getEntitlements - with zero networkParticipantId - should return empty list")
    void getEntitlements_withZeroNetworkParticipantId_shouldReturnEmptyList() {
        when(mapper.getEntitlements(anyInt())).thenReturn(Collections.emptyList());

        List<Entitlement> result = entitlementsDao.getEntitlements(0);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getEntitlements(eq(0));
    }

    @Test
    @DisplayName("getEntitlementsByGlobalId - with valid globalId - should return list")
    void getEntitlementsByGlobalId_withValidGlobalId_shouldReturnList() {
        when(mapper.getEntitlementsByGlobalId(any(Integer.class))).thenReturn(entitlementList);

        List<Entitlement> result = entitlementsDao.getEntitlementsByGlobalId(500);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testEntitlement, result.get(0));
        verify(mapper, times(1)).getEntitlementsByGlobalId(eq(500));
    }

    @Test
    @DisplayName("getEntitlementsByGlobalId - with null globalId - should not throw")
    void getEntitlementsByGlobalId_withNullGlobalId_shouldNotThrow() {
        when(mapper.getEntitlementsByGlobalId(null)).thenReturn(Collections.emptyList());

        List<Entitlement> result = entitlementsDao.getEntitlementsByGlobalId(null);

        assertNotNull(result);
        verify(mapper, times(1)).getEntitlementsByGlobalId(null);
    }

    @Test
    @DisplayName("getAllEntitlements - should return all entitlements")
    void getAllEntitlements_shouldReturnAllEntitlements() {
        when(mapper.getAllEntitlements()).thenReturn(entitlementList);

        List<Entitlement> result = entitlementsDao.getAllEntitlements();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getAllEntitlements();
    }

    @Test
    @DisplayName("getAllEntitlements - with empty database - should return empty list")
    void getAllEntitlements_withEmptyDatabase_shouldReturnEmptyList() {
        when(mapper.getAllEntitlements()).thenReturn(Collections.emptyList());

        List<Entitlement> result = entitlementsDao.getAllEntitlements();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getAllEntitlements();
    }

    @Test
    @DisplayName("getFtpEntitlements - should return FTP entitlements")
    void getFtpEntitlements_shouldReturnFtpEntitlements() {
        when(mapper.getFtpEntitlements()).thenReturn(entitlementList);

        List<Entitlement> result = entitlementsDao.getFtpEntitlements();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getFtpEntitlements();
    }

    @Test
    @DisplayName("getFtpEntitlements - with no FTP entitlements - should return empty list")
    void getFtpEntitlements_withNoFtpEntitlements_shouldReturnEmptyList() {
        when(mapper.getFtpEntitlements()).thenReturn(Collections.emptyList());

        List<Entitlement> result = entitlementsDao.getFtpEntitlements();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getFtpEntitlements();
    }

    @Test
    @DisplayName("getAllSubmodules - should return all submodules")
    void getAllSubmodules_shouldReturnAllSubmodules() {
        when(mapper.getAllSubmodules()).thenReturn(subModuleList);

        List<SubModule> result = entitlementsDao.getAllSubmodules();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testSubModule, result.get(0));
        verify(mapper, times(1)).getAllSubmodules();
    }

    @Test
    @DisplayName("getAllSubmodules - with empty database - should return empty list")
    void getAllSubmodules_withEmptyDatabase_shouldReturnEmptyList() {
        when(mapper.getAllSubmodules()).thenReturn(Collections.emptyList());

        List<SubModule> result = entitlementsDao.getAllSubmodules();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getAllSubmodules();
    }

    @Test
    @DisplayName("insertSubModuleEntitlement - with valid subModuleEntitlement - should call mapper")
    void insertSubModuleEntitlement_withValidSubModuleEntitlement_shouldCallMapper() {
        assertDoesNotThrow(() -> entitlementsDao.insertSubModuleEntitlement(testSubModuleEntitlement));

        verify(mapper, times(1)).insertSubModuleEntitlement(eq(testSubModuleEntitlement));
    }

    @Test
    @DisplayName("insertSubModuleEntitlement - with null subModuleEntitlement - should not throw")
    void insertSubModuleEntitlement_withNullSubModuleEntitlement_shouldNotThrow() {
        assertDoesNotThrow(() -> entitlementsDao.insertSubModuleEntitlement(null));

        verify(mapper, times(1)).insertSubModuleEntitlement(null);
    }

    @Test
    @DisplayName("deleteSubModuleEntitlement - with valid id - should call mapper")
    void deleteSubModuleEntitlement_withValidId_shouldCallMapper() {
        assertDoesNotThrow(() -> entitlementsDao.deleteSubModuleEntitlement(1));

        verify(mapper, times(1)).deleteSubmoduleEntitlement(eq(1));
    }

    @Test
    @DisplayName("deleteSubModuleEntitlement - with zero id - should call mapper")
    void deleteSubModuleEntitlement_withZeroId_shouldCallMapper() {
        assertDoesNotThrow(() -> entitlementsDao.deleteSubModuleEntitlement(0));

        verify(mapper, times(1)).deleteSubmoduleEntitlement(eq(0));
    }

    @Test
    @DisplayName("deleteSubModuleEntitlement - with negative id - should call mapper")
    void deleteSubModuleEntitlement_withNegativeId_shouldCallMapper() {
        assertDoesNotThrow(() -> entitlementsDao.deleteSubModuleEntitlement(-1));

        verify(mapper, times(1)).deleteSubmoduleEntitlement(eq(-1));
    }

    @Test
    @DisplayName("getSubModuleEntitlements (3 params) - with fromParent true - should delegate to 4 param method")
    void getSubModuleEntitlements_threeParams_withFromParentTrue_shouldDelegateToFourParamMethod() {
        when(mapper.getSubModuleEntitlementsFromParent(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, ModuleType.Booking, true);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getSubModuleEntitlementsFromParent(eq(100), eq("Booking"));
    }

    @Test
    @DisplayName("getSubModuleEntitlements (3 params) - with fromParent false - should delegate to 4 param method")
    void getSubModuleEntitlements_threeParams_withFromParentFalse_shouldDelegateToFourParamMethod() {
        when(mapper.getSubModuleEntitlements(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, ModuleType.Booking, false);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getSubModuleEntitlements(eq(100), eq("Booking"));
    }

    @Test
    @DisplayName("getSubModuleEntitlementsForGlobalId - with valid parameters - should return list")
    void getSubModuleEntitlementsForGlobalId_withValidParameters_shouldReturnList() {
        when(mapper.getSubModuleEntitlementsForGlobalId(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlementsForGlobalId(100, ModuleType.Booking);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testSubModuleEntitlement, result.get(0));
        verify(mapper, times(1)).getSubModuleEntitlementsForGlobalId(eq(100), eq("Booking"));
    }

    @ParameterizedTest
    @EnumSource(ModuleType.class)
    @DisplayName("getSubModuleEntitlementsForGlobalId - parameterized module types")
    void getSubModuleEntitlementsForGlobalId_parameterizedModuleTypes(ModuleType moduleType) {
        when(mapper.getSubModuleEntitlementsForGlobalId(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlementsForGlobalId(100, moduleType);

        assertNotNull(result);
        verify(mapper, times(1)).getSubModuleEntitlementsForGlobalId(eq(100), eq(moduleType.name()));
    }

    @Test
    @DisplayName("getSubModuleEntitlements (4 params) - readConsistent true fromParent true - should call mapper")
    void getSubModuleEntitlements_fourParams_readConsistentTrueFromParentTrue_shouldCallMapper() {
        when(mapper.getSubModuleEntitlementsFromParent(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, ModuleType.Booking, true, true);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getSubModuleEntitlementsFromParent(eq(100), eq("Booking"));
    }

    @Test
    @DisplayName("getSubModuleEntitlements (4 params) - readConsistent true fromParent false - should call mapper")
    void getSubModuleEntitlements_fourParams_readConsistentTrueFromParentFalse_shouldCallMapper() {
        when(mapper.getSubModuleEntitlements(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, ModuleType.Booking, false, true);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getSubModuleEntitlements(eq(100), eq("Booking"));
    }

    @Test
    @DisplayName("getSubModuleEntitlements (4 params) - readConsistent false fromParent true - should call readOnlyMapper")
    void getSubModuleEntitlements_fourParams_readConsistentFalseFromParentTrue_shouldCallReadOnlyMapper() {
        when(readOnlyMapper.getSubModuleEntitlementsFromParent(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, ModuleType.Booking, true, false);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(readOnlyMapper, times(1)).getSubModuleEntitlementsFromParent(eq(100), eq("Booking"));
    }

    @Test
    @DisplayName("getSubModuleEntitlements (4 params) - readConsistent false fromParent false - should call readOnlyMapper")
    void getSubModuleEntitlements_fourParams_readConsistentFalseFromParentFalse_shouldCallReadOnlyMapper() {
        when(readOnlyMapper.getSubModuleEntitlements(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, ModuleType.Booking, false, false);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(readOnlyMapper, times(1)).getSubModuleEntitlements(eq(100), eq("Booking"));
    }

    @ParameterizedTest
    @EnumSource(ModuleType.class)
    @DisplayName("getSubModuleEntitlements (4 params) - all module types with readConsistent true")
    void getSubModuleEntitlements_fourParams_allModuleTypesReadConsistentTrue(ModuleType moduleType) {
        when(mapper.getSubModuleEntitlements(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, moduleType, false, true);

        assertNotNull(result);
        verify(mapper, times(1)).getSubModuleEntitlements(eq(100), eq(moduleType.name()));
    }

    @ParameterizedTest
    @EnumSource(ModuleType.class)
    @DisplayName("getSubModuleEntitlements (4 params) - all module types with readConsistent false")
    void getSubModuleEntitlements_fourParams_allModuleTypesReadConsistentFalse(ModuleType moduleType) {
        when(readOnlyMapper.getSubModuleEntitlements(anyInt(), anyString())).thenReturn(subModuleEntitlementList);

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, moduleType, false, false);

        assertNotNull(result);
        verify(readOnlyMapper, times(1)).getSubModuleEntitlements(eq(100), eq(moduleType.name()));
    }

    @Test
    @DisplayName("getSubModuleEntitlements (4 params) - with empty result - should return empty list")
    void getSubModuleEntitlements_fourParams_withEmptyResult_shouldReturnEmptyList() {
        when(mapper.getSubModuleEntitlements(anyInt(), anyString())).thenReturn(Collections.emptyList());

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, ModuleType.Booking, false, true);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getSubModuleEntitlements(eq(100), eq("Booking"));
    }

    @Test
    @DisplayName("getSubModuleEntitlementById - with valid id - should return subModuleEntitlement")
    void getSubModuleEntitlementById_withValidId_shouldReturnSubModuleEntitlement() {
        when(mapper.getSubModuleEntitlementById(anyInt())).thenReturn(testSubModuleEntitlement);

        SubModuleEntitlement result = entitlementsDao.getSubModuleEntitlementById(1);

        assertNotNull(result);
        assertEquals(testSubModuleEntitlement, result);
        verify(mapper, times(1)).getSubModuleEntitlementById(eq(1));
    }

    @Test
    @DisplayName("getSubModuleEntitlementById - with non-existing id - should return null")
    void getSubModuleEntitlementById_withNonExistingId_shouldReturnNull() {
        when(mapper.getSubModuleEntitlementById(anyInt())).thenReturn(null);

        SubModuleEntitlement result = entitlementsDao.getSubModuleEntitlementById(999);

        assertEquals(null, result);
        verify(mapper, times(1)).getSubModuleEntitlementById(eq(999));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 1, 100, 999})
    @DisplayName("getSubModuleEntitlementById - parameterized id values")
    void getSubModuleEntitlementById_parameterizedIdValues(int id) {
        when(mapper.getSubModuleEntitlementById(anyInt())).thenReturn(testSubModuleEntitlement);

        assertDoesNotThrow(() -> {
            SubModuleEntitlement result = entitlementsDao.getSubModuleEntitlementById(id);
        });

        verify(mapper, times(1)).getSubModuleEntitlementById(eq(id));
    }

    @Test
    @DisplayName("getSubmodules - with valid moduleType - should return list")
    void getSubmodules_withValidModuleType_shouldReturnList() {
        when(readOnlyMapper.getSubmodules(anyString())).thenReturn(subModuleList);

        List<SubModule> result = entitlementsDao.getSubmodules(ModuleType.Booking);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testSubModule, result.get(0));
        verify(readOnlyMapper, times(1)).getSubmodules(eq("Booking"));
    }

    @ParameterizedTest
    @EnumSource(ModuleType.class)
    @DisplayName("getSubmodules - parameterized module types")
    void getSubmodules_parameterizedModuleTypes(ModuleType moduleType) {
        when(readOnlyMapper.getSubmodules(anyString())).thenReturn(subModuleList);

        List<SubModule> result = entitlementsDao.getSubmodules(moduleType);

        assertNotNull(result);
        verify(readOnlyMapper, times(1)).getSubmodules(eq(moduleType.name()));
    }

    @Test
    @DisplayName("getSubmodules - with no submodules - should return empty list")
    void getSubmodules_withNoSubmodules_shouldReturnEmptyList() {
        when(readOnlyMapper.getSubmodules(anyString())).thenReturn(Collections.emptyList());

        List<SubModule> result = entitlementsDao.getSubmodules(ModuleType.Booking);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getSubmodules(eq("Booking"));
    }

    @Test
    @DisplayName("getEntitlements - multiple entitlements - should return full list")
    void getEntitlements_multipleEntitlements_shouldReturnFullList() {
        List<Entitlement> multipleEntitlements = Arrays.asList(
                testEntitlement,
                Entitlement.builder().networkParticipantId(200).module(ModuleType.ShippingInstruction).build(),
                Entitlement.builder().networkParticipantId(300).module(ModuleType.BillOfLading).build()
        );
        when(mapper.getEntitlements(anyInt())).thenReturn(multipleEntitlements);

        List<Entitlement> result = entitlementsDao.getEntitlements(100);

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(mapper, times(1)).getEntitlements(eq(100));
    }

    @Test
    @DisplayName("getSubModuleEntitlements (3 params) - with empty result - should return empty list")
    void getSubModuleEntitlements_threeParams_withEmptyResult_shouldReturnEmptyList() {
        when(mapper.getSubModuleEntitlements(anyInt(), anyString())).thenReturn(Collections.emptyList());

        List<SubModuleEntitlement> result = entitlementsDao.getSubModuleEntitlements(100, ModuleType.Booking, false);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getSubModuleEntitlements(eq(100), eq("Booking"));
    }

    @Test
    @DisplayName("constructor - should initialize dao")
    void constructor_shouldInitializeDao() {
        EntitlementsDao dao = new EntitlementsDao();

        assertNotNull(dao);
    }
}
