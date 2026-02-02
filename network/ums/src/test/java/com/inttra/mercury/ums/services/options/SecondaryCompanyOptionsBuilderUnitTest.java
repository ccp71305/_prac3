package com.inttra.mercury.ums.services.options;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.service.UserService;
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
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SecondaryCompanyOptionsBuilder - Unit Tests")
class SecondaryCompanyOptionsBuilderUnitTest {

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private UserService userService;

    @InjectMocks
    private SecondaryCompanyOptionsBuilder builder;

    private String token;
    private String primaryCompanyId;
    private Selections previousSelections;

    @BeforeEach
    void setUp() {
        token = UUID.randomUUID().toString();
        primaryCompanyId = "100000";

        // Setup default previous selections with primary company
        AttributeSelection primaryCompanyAttribute = AttributeSelection.builder()
                .attributeId(AttributeIdValues.PrimaryCompany.getIdValue())
                .options(ImmutableSet.of(primaryCompanyId))
                .build();
        Selection previousSelection = createSelection(primaryCompanyAttribute);
        previousSelections = Selections.builder()
                .selections(Collections.singletonList(previousSelection))
                .build();

        // Setup default network participant
        NetworkParticipant primaryParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(Integer.parseInt(primaryCompanyId))
                .globalParentId(200)
                .build();
        lenient().when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId)))
                .thenReturn(Optional.of(primaryParticipant));

        NetworkParticipant globalParent = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(90001)
                .name("Global Parent")
                .build();
        lenient().when(networkParticipantService.getNetworkParticipantById(200))
                .thenReturn(Optional.of(globalParent));

        lenient().when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Collections.emptyList());
    }

    // ==================== getFormat Tests ====================

    @Test
    @DisplayName("getFormat - with admin workflow false - should return MultiValued")
    void getFormat_withAdminWorkflowFalse_shouldReturnMultiValued() {
        String result = builder.getFormat(false);
        assertEquals(Format.MultiValued.getIdValue(), result);
    }

    @Test
    @DisplayName("getFormat - with admin workflow true - should return MultiValued")
    void getFormat_withAdminWorkflowTrue_shouldReturnMultiValued() {
        String result = builder.getFormat(true);
        assertEquals(Format.MultiValued.getIdValue(), result);
    }

    // ==================== buildOptionList Tests ====================

    @Test
    @DisplayName("buildOptionList - with null previous selections - should throw RuntimeException")
    void buildOptionList_withNullPreviousSelections_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                builder.buildOptionList(token, null, null, 100, 0, null)
        );
        assertEquals("PrimaryCompanyId(s) is required.", exception.getMessage());
    }

    @Test
    @DisplayName("buildOptionList - with empty previous selections - should throw RuntimeException")
    void buildOptionList_withEmptyPreviousSelections_shouldThrowRuntimeException() {
        Selections emptySelections = Selections.builder()
                .selections(Collections.emptyList())
                .build();

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                builder.buildOptionList(token, null, emptySelections, 100, 0, null)
        );
        assertEquals("PrimaryCompanyId(s) is required.", exception.getMessage());
    }

    @Test
    @DisplayName("buildOptionList - with CONST_ALL_ENTITIES in admin selections - should not filter")
    void buildOptionList_withConstAllEntitiesInAdminSelections_shouldNotFilter() {
        NetworkParticipant relatedCompany1 = NetworkParticipant.builder()
                .inttraCompanyId(80001)
                .name("Related Company 1")
                .build();
        NetworkParticipant relatedCompany2 = NetworkParticipant.builder()
                .inttraCompanyId(80002)
                .name("Related Company 2")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(relatedCompany1, relatedCompany2));

        AttributeSelection adminAttribute = AttributeSelection.builder()
                .attributeId(AttributeIdValues.SecondaryCompany.getIdValue())
                .options(ImmutableSet.of("ALL_ENTITIES"))
                .build();
        Selection adminSelection = createSelection(adminAttribute);

        Set<Option> result = builder.buildOptionList(token, adminSelection, previousSelections, 100, 0, null);

        assertNotNull(result);
        assertTrue(result.size() >= 2); // Includes global parent + related companies
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80002")));
    }

    @Test
    @DisplayName("buildOptionList - with null admin selections - should return all options")
    void buildOptionList_withNullAdminSelections_shouldReturnAllOptions() {
        NetworkParticipant relatedCompany = NetworkParticipant.builder()
                .inttraCompanyId(80001)
                .name("Related Company")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Collections.singletonList(relatedCompany));

        Set<Option> result = builder.buildOptionList(token, null, previousSelections, 100, 0, null);

        assertNotNull(result);
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
    }

    @Test
    @DisplayName("buildOptionList - with admin filtering - should filter by admin selections")
    void buildOptionList_withAdminFiltering_shouldFilterByAdminSelections() {
        NetworkParticipant relatedCompany1 = NetworkParticipant.builder()
                .inttraCompanyId(80001)
                .name("Related Company 1")
                .build();
        NetworkParticipant relatedCompany2 = NetworkParticipant.builder()
                .inttraCompanyId(80002)
                .name("Related Company 2")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(relatedCompany1, relatedCompany2));

        AttributeSelection adminAttribute = AttributeSelection.builder()
                .attributeId(AttributeIdValues.SecondaryCompany.getIdValue())
                .options(ImmutableSet.of("80001"))
                .build();
        Selection adminSelection = createSelection(adminAttribute);

        Set<Option> result = builder.buildOptionList(token, adminSelection, previousSelections, 100, 0, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
        assertFalse(result.stream().anyMatch(option -> option.getId().equals("80002")));
    }

    @Test
    @DisplayName("buildOptionList - with empty admin selections list - should return all options")
    void buildOptionList_withEmptyAdminSelectionsList_shouldReturnAllOptions() {
        NetworkParticipant relatedCompany = NetworkParticipant.builder()
                .inttraCompanyId(80001)
                .name("Related Company")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Collections.singletonList(relatedCompany));

        AttributeSelection adminAttribute = AttributeSelection.builder()
                .attributeId(AttributeIdValues.SecondaryCompany.getIdValue())
                .options(ImmutableSet.of())
                .build();
        Selection adminSelection = createSelection(adminAttribute);

        Set<Option> result = builder.buildOptionList(token, adminSelection, previousSelections, 100, 0, null);

        assertNotNull(result);
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
    }

    // ==================== getOptionForUser Tests ====================

    @Test
    @DisplayName("getOptionForUser - with null user companies - should return empty set")
    void getOptionForUser_withNullUserCompanies_shouldReturnEmptySet() {
        when(userService.getUserCompanies(anyInt())).thenReturn(null);

        User user = User.builder().userId(101).companyId(100000).build();
        Set<Option> result = builder.getOptionForUser(token, user);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getOptionForUser - with empty user companies - should return empty set")
    void getOptionForUser_withEmptyUserCompanies_shouldReturnEmptySet() {
        when(userService.getUserCompanies(anyInt())).thenReturn(Collections.emptyList());

        User user = User.builder().userId(101).companyId(100000).build();
        Set<Option> result = builder.getOptionForUser(token, user);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getOptionForUser - with preferred company - should exclude preferred company")
    void getOptionForUser_withPreferredCompany_shouldExcludePreferredCompany() {
        UserCompany preferredCompany = UserCompany.builder()
                .inttraCompanyId(100000)
                .companyName("Preferred Company")
                .preferred(true)
                .build();
        UserCompany secondaryCompany = UserCompany.builder()
                .inttraCompanyId(80001)
                .companyName("Secondary Company")
                .preferred(false)
                .build();

        when(userService.getUserCompanies(101)).thenReturn(Arrays.asList(preferredCompany, secondaryCompany));

        User user = User.builder().userId(101).companyId(100000).build();
        Set<Option> result = builder.getOptionForUser(token, user);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
        assertFalse(result.stream().anyMatch(option -> option.getId().equals("100000")));
    }

    @Test
    @DisplayName("getOptionForUser - with multiple secondary companies - should return all non-preferred")
    void getOptionForUser_withMultipleSecondaryCompanies_shouldReturnAllNonPreferred() {
        UserCompany company1 = UserCompany.builder()
                .inttraCompanyId(80001)
                .companyName("Secondary Company 1")
                .preferred(false)
                .build();
        UserCompany company2 = UserCompany.builder()
                .inttraCompanyId(80002)
                .companyName("Secondary Company 2")
                .preferred(false)
                .build();

        when(userService.getUserCompanies(101)).thenReturn(Arrays.asList(company1, company2));

        User user = User.builder().userId(101).companyId(100000).build();
        Set<Option> result = builder.getOptionForUser(token, user);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80002")));
    }

    @Test
    @DisplayName("getOptionForUser - with null companies in list - should filter out nulls")
    void getOptionForUser_withNullCompaniesInList_shouldFilterOutNulls() {
        UserCompany validCompany = UserCompany.builder()
                .inttraCompanyId(80001)
                .companyName("Valid Company")
                .preferred(false)
                .build();

        List<UserCompany> companiesWithNull = new ArrayList<>();
        companiesWithNull.add(null);
        companiesWithNull.add(validCompany);
        companiesWithNull.add(null);

        when(userService.getUserCompanies(101)).thenReturn(companiesWithNull);

        User user = User.builder().userId(101).companyId(100000).build();
        Set<Option> result = builder.getOptionForUser(token, user);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
    }

    @Test
    @DisplayName("getOptionForUser - with company name - should set description correctly")
    void getOptionForUser_withCompanyName_shouldSetDescriptionCorrectly() {
        UserCompany company = UserCompany.builder()
                .inttraCompanyId(80001)
                .companyName("Test Company Name")
                .preferred(false)
                .build();

        when(userService.getUserCompanies(101)).thenReturn(Collections.singletonList(company));

        User user = User.builder().userId(101).companyId(100000).build();
        Set<Option> result = builder.getOptionForUser(token, user);

        assertNotNull(result);
        assertEquals(1, result.size());
        Option option = result.iterator().next();
        assertEquals("80001", option.getId());
        assertEquals("80001", option.getName());
        assertEquals("Test Company Name", option.getDescription());
    }

    // ==================== getAllOptions Tests ====================

    @Test
    @DisplayName("getAllOptions - with null previous selection list - should return empty set")
    void getAllOptions_withNullPreviousSelectionList_shouldReturnEmptySet() {
        Set<Option> result = builder.getAllOptions(token, null, 100, 0, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getAllOptions - with empty previous selection list - should return empty set")
    void getAllOptions_withEmptyPreviousSelectionList_shouldReturnEmptySet() {
        Set<Option> result = builder.getAllOptions(token, Collections.emptyList(), 100, 0, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getAllOptions - with valid data - should return options")
    void getAllOptions_withValidData_shouldReturnOptions() {
        NetworkParticipant relatedCompany = NetworkParticipant.builder()
                .inttraCompanyId(80001)
                .name("Related Company")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Collections.singletonList(relatedCompany));

        Set<Option> result = builder.getAllOptions(token, Collections.singletonList(primaryCompanyId), 100, 0, null);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
    }

    @Test
    @DisplayName("getAllOptions - with search text - should pass to getRelatedNetworkParticipantList")
    void getAllOptions_withSearchText_shouldPassToGetRelatedNetworkParticipantList() {
        NetworkParticipant searchResult = NetworkParticipant.builder()
                .inttraCompanyId(80002)
                .name("Search Result Company")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Collections.singletonList(searchResult));

        Set<Option> result = builder.getAllOptions(token, Collections.singletonList(primaryCompanyId), 100, 0, "Test Search");

        assertNotNull(result);
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80002")));
    }

    @Test
    @DisplayName("getAllOptions - with null participants in list - should filter out nulls")
    void getAllOptions_withNullParticipantsInList_shouldFilterOutNulls() {
        NetworkParticipant validParticipant = NetworkParticipant.builder()
                .inttraCompanyId(80001)
                .name("Valid Company")
                .build();

        List<NetworkParticipant> participantsWithNull = new ArrayList<>();
        participantsWithNull.add(null);
        participantsWithNull.add(validParticipant);
        participantsWithNull.add(null);

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(participantsWithNull);

        Set<Option> result = builder.getAllOptions(token, Collections.singletonList(primaryCompanyId), 100, 0, null);

        assertNotNull(result);
        assertTrue(result.size() >= 1); // May include global parent
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
    }

    @Test
    @DisplayName("getAllOptions - with multiple primary companies - should aggregate results")
    void getAllOptions_withMultiplePrimaryCompanies_shouldAggregateResults() {
        String primaryCompanyId2 = "100001";

        NetworkParticipant primaryParticipant2 = NetworkParticipant.builder()
                .id(101)
                .inttraCompanyId(Integer.parseInt(primaryCompanyId2))
                .globalParentId(201)
                .build();
        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId2)))
                .thenReturn(Optional.of(primaryParticipant2));

        NetworkParticipant globalParent2 = NetworkParticipant.builder()
                .id(201)
                .inttraCompanyId(90002)
                .name("Global Parent 2")
                .build();
        when(networkParticipantService.getNetworkParticipantById(201))
                .thenReturn(Optional.of(globalParent2));

        NetworkParticipant relatedCompany1 = NetworkParticipant.builder()
                .inttraCompanyId(80001)
                .name("Related Company 1")
                .build();
        NetworkParticipant relatedCompany2 = NetworkParticipant.builder()
                .inttraCompanyId(80002)
                .name("Related Company 2")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(relatedCompany1, relatedCompany2));

        Set<Option> result = builder.getAllOptions(token, Arrays.asList(primaryCompanyId, primaryCompanyId2), 100, 0, null);

        assertNotNull(result);
        assertTrue(result.size() >= 2);
    }

    @Test
    @DisplayName("getAllOptions - option mapping - should set id name and description correctly")
    void getAllOptions_optionMapping_shouldSetIdNameAndDescriptionCorrectly() {
        NetworkParticipant participant = NetworkParticipant.builder()
                .inttraCompanyId(80001)
                .name("Test Company Name")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Collections.singletonList(participant));

        Set<Option> result = builder.getAllOptions(token, Collections.singletonList(primaryCompanyId), 100, 0, null);

        assertNotNull(result);
        assertTrue(result.size() >= 1); // May include global parent
        
        // Find and verify the specific option
        Optional<Option> targetOption = result.stream()
                .filter(option -> option.getId().equals("80001"))
                .findFirst();
        
        assertTrue(targetOption.isPresent());
        Option option = targetOption.get();
        assertEquals("80001", option.getId());
        assertEquals("80001", option.getName());
        assertEquals("Test Company Name", option.getDescription());
    }

    // ==================== Integration Scenarios ====================

    @Test
    @DisplayName("buildOptionList - with limit and offset - should pass to getAllOptions")
    void buildOptionList_withLimitAndOffset_shouldPassToGetAllOptions() {
        NetworkParticipant relatedCompany = NetworkParticipant.builder()
                .inttraCompanyId(80001)
                .name("Related Company")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Collections.singletonList(relatedCompany));

        Set<Option> result = builder.buildOptionList(token, null, previousSelections, 50, 10, null);

        assertNotNull(result);
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80001")));
    }

    @Test
    @DisplayName("buildOptionList - with search text - should pass to getAllOptions")
    void buildOptionList_withSearchText_shouldPassToGetAllOptions() {
        NetworkParticipant searchResult = NetworkParticipant.builder()
                .inttraCompanyId(80002)
                .name("Search Result")
                .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Collections.singletonList(searchResult));

        Set<Option> result = builder.buildOptionList(token, null, previousSelections, 100, 0, "SearchText");

        assertNotNull(result);
        assertTrue(result.stream().anyMatch(option -> option.getId().equals("80002")));
    }

    // ==================== Helper Methods ====================

    private Selection createSelection(AttributeSelection attributeSelection) {
        return Selection.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId(UUID.randomUUID().toString())
                .attributes(ImmutableSet.of(attributeSelection))
                .build();
    }
}
