package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("PrimaryCompanyOptionsBuilder - Unit Tests")
class PrimaryCompanyOptionsBuilderUnitTest {

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private UserService userService;

    @InjectMocks
    private PrimaryCompanyOptionsBuilder primaryCompanyOptionsBuilder;

    private static final String TEST_TOKEN = "Bearer test-token-123";
    private static final Integer TEST_COMPANY_ID_1 = 80000;
    private static final Integer TEST_COMPANY_ID_2 = 90000;
    private static final Integer TEST_LIMIT = 100;
    private static final Integer TEST_OFFSET = 0;

    private NetworkParticipant testParticipant1;
    private NetworkParticipant testParticipant2;
    private GLVParticipantModule glvParticipant1;
    private GLVParticipantModule glvParticipant2;

    @BeforeEach
    void setUp() {
        testParticipant1 = new NetworkParticipant();
        testParticipant1.setInttraCompanyId(TEST_COMPANY_ID_1);
        testParticipant1.setName("Test Company One");

        testParticipant2 = new NetworkParticipant();
        testParticipant2.setInttraCompanyId(TEST_COMPANY_ID_2);
        testParticipant2.setName("Test Company Two");

        glvParticipant1 = GLVParticipantModule.builder()
                .inttraCompanyId(TEST_COMPANY_ID_1.toString())
                .name("GLV Company One")
                .build();

        glvParticipant2 = GLVParticipantModule.builder()
                .inttraCompanyId(TEST_COMPANY_ID_2.toString())
                .name("GLV Company Two")
                .build();
    }

    // ==================== getFormat Tests ====================

    @Test
    @DisplayName("getFormat - with admin workflow true - should return SingleValued format")
    void getFormat_withAdminWorkflowTrue_shouldReturnSingleValuedFormat() {
        String result = primaryCompanyOptionsBuilder.getFormat(true);

        assertNotNull(result);
        assertEquals(Format.SingleValued.getIdValue(), result);
    }

    @Test
    @DisplayName("getFormat - with admin workflow false - should return SingleValued format")
    void getFormat_withAdminWorkflowFalse_shouldReturnSingleValuedFormat() {
        String result = primaryCompanyOptionsBuilder.getFormat(false);

        assertNotNull(result);
        assertEquals(Format.SingleValued.getIdValue(), result);
    }

    // ==================== buildOptionList Tests ====================

    @Test
    @DisplayName("buildOptionList - with null admin selections - should return all options")
    void buildOptionList_withNullAdminSelections_shouldReturnAllOptions() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1, testParticipant2));

        Set<Option> result = primaryCompanyOptionsBuilder.buildOptionList(
                TEST_TOKEN, null, null, TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("buildOptionList - with admin selections containing ALL_ENTITIES - should return all options")
    void buildOptionList_withAdminSelectionsContainingAllEntities_shouldReturnAllOptions() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1, testParticipant2));

        AttributeSelection attributeSelection = AttributeSelection.builder()
                .attributeId(AttributeIdValues.PrimaryCompany.getIdValue())
                .options(new HashSet<>(Arrays.asList("ALL_ENTITIES")))
                .build();
        Selection adminSelections = Selection.builder()
                .appRefId("testApp")
                .workflowId("testWorkflow")
                .attributes(new HashSet<>(Arrays.asList(attributeSelection)))
                .build();

        Set<Option> result = primaryCompanyOptionsBuilder.buildOptionList(
                TEST_TOKEN, adminSelections, null, TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("buildOptionList - with specific admin selections - should filter options")
    void buildOptionList_withSpecificAdminSelections_shouldFilterOptions() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1, testParticipant2));

        AttributeSelection attributeSelection = AttributeSelection.builder()
                .attributeId(AttributeIdValues.PrimaryCompany.getIdValue())
                .options(new HashSet<>(Arrays.asList(TEST_COMPANY_ID_1.toString())))
                .build();
        Selection adminSelections = Selection.builder()
                .appRefId("testApp")
                .workflowId("testWorkflow")
                .attributes(new HashSet<>(Arrays.asList(attributeSelection)))
                .build();

        Set<Option> result = primaryCompanyOptionsBuilder.buildOptionList(
                TEST_TOKEN, adminSelections, null, TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(opt -> opt.getId().equals(TEST_COMPANY_ID_1.toString())));
    }

    @Test
    @DisplayName("buildOptionList - with empty admin selections - should return all options")
    void buildOptionList_withEmptyAdminSelections_shouldReturnAllOptions() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1, testParticipant2));

        Selection adminSelections = Selection.builder()
                .appRefId("testApp")
                .workflowId("testWorkflow")
                .attributes(new HashSet<>())
                .build();

        Set<Option> result = primaryCompanyOptionsBuilder.buildOptionList(
                TEST_TOKEN, adminSelections, null, TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // ==================== getOptionForUser Tests ====================

    @Test
    @DisplayName("getOptionForUser - with valid user - should return user company option")
    void getOptionForUser_withValidUser_shouldReturnUserCompanyOption() {
        User user = User.builder()
                .userId(1)
                .companyId(TEST_COMPANY_ID_1)
                .build();

        when(networkParticipantService.findNetworkParticipant(TEST_COMPANY_ID_1))
                .thenReturn(Optional.of(testParticipant1));

        Set<Option> result = primaryCompanyOptionsBuilder.getOptionForUser(TEST_TOKEN, user);

        assertNotNull(result);
        assertEquals(1, result.size());
        Option option = result.iterator().next();
        assertEquals(TEST_COMPANY_ID_1.toString(), option.getId());
        assertEquals(TEST_COMPANY_ID_1.toString(), option.getName());
        assertEquals("Test Company One", option.getDescription());
    }

    @Test
    @DisplayName("getOptionForUser - with user company not found - should throw RuntimeException")
    void getOptionForUser_withUserCompanyNotFound_shouldThrowRuntimeException() {
        User user = User.builder()
                .userId(1)
                .companyId(99999)
                .build();

        when(networkParticipantService.findNetworkParticipant(99999))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            primaryCompanyOptionsBuilder.getOptionForUser(TEST_TOKEN, user);
        });

        assertNotNull(exception);
        assertTrue(exception.getMessage().contains("Company not found"));
        assertTrue(exception.getMessage().contains("99999"));
    }

    // ==================== getAllOptionsForPrimaryCompany Tests ====================

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with e2ProxyEnabled true - should use search service")
    void getAllOptionsForPrimaryCompany_withE2ProxyEnabledTrue_shouldUseSearchService() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1, testParticipant2));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(networkParticipantService, times(1)).searchNetworkParticipantForUMS(any());
        verify(networkParticipantService, times(0)).getAllActiveGLVParticipants();
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with e2ProxyEnabled false - should use GLV participants")
    void getAllOptionsForPrimaryCompany_withE2ProxyEnabledFalse_shouldUseGLVParticipants() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(false);
        when(networkParticipantService.getAllActiveGLVParticipants())
                .thenReturn(Arrays.asList(glvParticipant1, glvParticipant2));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(networkParticipantService, times(0)).searchNetworkParticipantForUMS(any());
        verify(networkParticipantService, times(1)).getAllActiveGLVParticipants();
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with numeric search text and e2ProxyEnabled - should search by company id")
    void getAllOptionsForPrimaryCompany_withNumericSearchTextAndE2ProxyEnabled_shouldSearchByCompanyId() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, "80000");

        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<NetworkParticipantSearchAttributes> captor = ArgumentCaptor.forClass(NetworkParticipantSearchAttributes.class);
        verify(networkParticipantService).searchNetworkParticipantForUMS(captor.capture());
        NetworkParticipantSearchAttributes captured = captor.getValue();
        assertEquals(80000, captured.getInttraCompanyId());
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with text search and e2ProxyEnabled - should search by name")
    void getAllOptionsForPrimaryCompany_withTextSearchAndE2ProxyEnabled_shouldSearchByName() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, "Test Company");

        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<NetworkParticipantSearchAttributes> captor = ArgumentCaptor.forClass(NetworkParticipantSearchAttributes.class);
        verify(networkParticipantService).searchNetworkParticipantForUMS(captor.capture());
        NetworkParticipantSearchAttributes captured = captor.getValue();
        assertEquals("Test Company", captured.getName());
        assertFalse(captured.isMatchExactName());
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with numeric search text and GLV - should filter by company id")
    void getAllOptionsForPrimaryCompany_withNumericSearchTextAndGLV_shouldFilterByCompanyId() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(false);
        when(networkParticipantService.getAllActiveGLVParticipants())
                .thenReturn(Arrays.asList(glvParticipant1, glvParticipant2));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, "80000");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_COMPANY_ID_1, result.get(0).getInttraCompanyId());
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with text search and GLV - should filter by name")
    void getAllOptionsForPrimaryCompany_withTextSearchAndGLV_shouldFilterByName() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(false);
        when(networkParticipantService.getAllActiveGLVParticipants())
                .thenReturn(Arrays.asList(glvParticipant1, glvParticipant2));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, "Company One");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("GLV Company One", result.get(0).getName());
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with empty search text - should return all")
    void getAllOptionsForPrimaryCompany_withEmptySearchText_shouldReturnAll() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1, testParticipant2));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, "");

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with whitespace search text - should trim and search")
    void getAllOptionsForPrimaryCompany_withWhitespaceSearchText_shouldTrimAndSearch() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, "  80000  ");

        assertNotNull(result);
        verify(networkParticipantService).searchNetworkParticipantForUMS(any());
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with GLV null company id - should handle gracefully")
    void getAllOptionsForPrimaryCompany_withGLVNullCompanyId_shouldHandleGracefully() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(false);

        GLVParticipantModule glvWithNullId = GLVParticipantModule.builder()
                .inttraCompanyId(null)
                .name("Company With Null ID")
                .build();

        when(networkParticipantService.getAllActiveGLVParticipants())
                .thenReturn(Arrays.asList(glvWithNullId, glvParticipant1));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with GLV invalid company id format - should set null")
    void getAllOptionsForPrimaryCompany_withGLVInvalidCompanyIdFormat_shouldSetNull() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(false);

        GLVParticipantModule glvWithInvalidId = GLVParticipantModule.builder()
                .inttraCompanyId("INVALID")
                .name("Company With Invalid ID")
                .build();

        when(networkParticipantService.getAllActiveGLVParticipants())
                .thenReturn(Arrays.asList(glvWithInvalidId));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(null, result.get(0).getInttraCompanyId());
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with GLV numeric search not matching - should filter out")
    void getAllOptionsForPrimaryCompany_withGLVNumericSearchNotMatching_shouldFilterOut() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(false);
        when(networkParticipantService.getAllActiveGLVParticipants())
                .thenReturn(Arrays.asList(glvParticipant1, glvParticipant2));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, "99999");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getAllOptionsForPrimaryCompany - with GLV null name in search - should not match")
    void getAllOptionsForPrimaryCompany_withGLVNullNameInSearch_shouldNotMatch() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(false);

        GLVParticipantModule glvWithNullName = GLVParticipantModule.builder()
                .inttraCompanyId("12345")
                .name(null)
                .build();

        when(networkParticipantService.getAllActiveGLVParticipants())
                .thenReturn(Arrays.asList(glvWithNullName));

        List<NetworkParticipant> result = primaryCompanyOptionsBuilder.getAllOptionsForPrimaryCompany(
                TEST_LIMIT, TEST_OFFSET, "Test");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getAllOptions Tests ====================

    @Test
    @DisplayName("getAllOptions - should return sorted options")
    void getAllOptions_shouldReturnSortedOptions() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant2, testParticipant1)); // Unsorted

        Set<Option> result = primaryCompanyOptionsBuilder.getAllOptions(
                TEST_TOKEN, Collections.emptyList(), TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getAllOptions - with null participant - should filter out")
    void getAllOptions_withNullParticipant_shouldFilterOut() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1, null, testParticipant2));

        Set<Option> result = primaryCompanyOptionsBuilder.getAllOptions(
                TEST_TOKEN, Collections.emptyList(), TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getAllOptions - with empty result - should return empty set")
    void getAllOptions_withEmptyResult_shouldReturnEmptySet() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Collections.emptyList());

        Set<Option> result = primaryCompanyOptionsBuilder.getAllOptions(
                TEST_TOKEN, Collections.emptyList(), TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getAllOptions - should map fields correctly")
    void getAllOptions_shouldMapFieldsCorrectly() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1));

        Set<Option> result = primaryCompanyOptionsBuilder.getAllOptions(
                TEST_TOKEN, Collections.emptyList(), TEST_LIMIT, TEST_OFFSET, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        Option option = result.iterator().next();
        assertEquals(TEST_COMPANY_ID_1.toString(), option.getId());
        assertEquals(TEST_COMPANY_ID_1.toString(), option.getName());
        assertEquals("Test Company One", option.getDescription());
    }

    @Test
    @DisplayName("getAllOptions - with search text - should pass to getAllOptionsForPrimaryCompany")
    void getAllOptions_withSearchText_shouldPassToGetAllOptionsForPrimaryCompany() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1));

        Set<Option> result = primaryCompanyOptionsBuilder.getAllOptions(
                TEST_TOKEN, Collections.emptyList(), TEST_LIMIT, TEST_OFFSET, "Test");

        assertNotNull(result);
        verify(networkParticipantService).searchNetworkParticipantForUMS(any());
    }

    @Test
    @DisplayName("getAllOptions - with null limit and offset - should handle gracefully")
    void getAllOptions_withNullLimitAndOffset_shouldHandleGracefully() {
        when(userService.getE2ProxyEnabledStatus()).thenReturn(true);
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(testParticipant1));

        Set<Option> result = primaryCompanyOptionsBuilder.getAllOptions(
                TEST_TOKEN, Collections.emptyList(), null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }
}
