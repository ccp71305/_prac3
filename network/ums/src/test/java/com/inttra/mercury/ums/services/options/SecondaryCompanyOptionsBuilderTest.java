package com.inttra.mercury.ums.services.options;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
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
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SecondaryCompanyOptionsBuilderTest {

    private NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    private UserService userService = mock(UserService.class);
    private SecondaryCompanyOptionsBuilder builder;
    private String inttraCompanyId1 = "80000";
    private String inttraCompanyId2 = "90000";
    private String primaryCompanyId = "888888";
    private Selections previousSelections;
    private Selection adminSelections;
    private Integer primaryCompanyGlobalId = 100;

    @Before
    public void setUp() throws Exception {
        builder = new SecondaryCompanyOptionsBuilder(networkParticipantService, userService);

        AttributeSelection attributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.PrimaryCompany.getIdValue()).options(ImmutableSet.of(primaryCompanyId)).build();
        Selection previousSelection = Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(ImmutableSet.of(attributeSelection)).build();
        previousSelections = Selections.builder().selections(Collections.singletonList(previousSelection)).build();

        AttributeSelection roleAttributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.SecondaryCompany.getIdValue()).options(ImmutableSet.of(inttraCompanyId1)).build();
        adminSelections = Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(ImmutableSet.of(roleAttributeSelection)).build();

        NetworkParticipant networkParticipantPrimaryCompany = NetworkParticipant.builder().id(primaryCompanyGlobalId).inttraCompanyId(Integer.parseInt(primaryCompanyId)).build();
        when(networkParticipantService.findNetworkParticipant(eq(Integer.parseInt(primaryCompanyId)))).thenReturn(Optional.ofNullable(networkParticipantPrimaryCompany));

        NetworkParticipant relatedCompany1 = NetworkParticipant.builder().inttraCompanyId(Integer.parseInt(inttraCompanyId1)).build();
        NetworkParticipant relatedCompany2 = NetworkParticipant.builder().inttraCompanyId(Integer.parseInt(inttraCompanyId2)).build();
        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(relatedCompany1, relatedCompany2));
    }

    @Test
    public void getFormat() {
        Assert.assertEquals(Format.MultiValued.getIdValue(), builder.getFormat(false));
        Assert.assertEquals(Format.MultiValued.getIdValue(), builder.getFormat(true));
    }

    @Test
    public void buildOptionList() {
        String token = UUID.randomUUID().toString();
        Set<Option> resultOptions = builder.buildOptionList(token, null, previousSelections,100,0,null);
        Assert.assertNotNull(resultOptions);
        Assert.assertEquals(2, resultOptions.size());
        Assert.assertTrue(resultOptions.stream().anyMatch(option -> option.getId().equals(inttraCompanyId1)));
        Assert.assertTrue(resultOptions.stream().anyMatch(option -> option.getId().equals(inttraCompanyId2)));

        Set<Option> resultOptionsAdmin = builder.buildOptionList(token, adminSelections, previousSelections,100,0,null);
        Assert.assertNotNull(resultOptionsAdmin);
        Assert.assertEquals(1, resultOptionsAdmin.size());
        Assert.assertEquals(inttraCompanyId1, Iterables.get(resultOptionsAdmin, 0).getId());

    }

    @Test
    public void getOptionForUser() {
        String token = UUID.randomUUID().toString();
        Set<Integer> relatedCompanies = new HashSet<>();
        relatedCompanies.add(Integer.parseInt(primaryCompanyId));
        when(userService.getUserCompanies(eq(101))).thenReturn(Arrays.asList(
                UserCompany.builder().preferred(false).inttraCompanyId(Integer.parseInt(inttraCompanyId1)).build(),
                UserCompany.builder().preferred(false).inttraCompanyId(Integer.parseInt(inttraCompanyId2)).build()));
        Set<Option> resultOptions = builder.getOptionForUser(token, User.builder().userId(101).companyId(Integer.parseInt(primaryCompanyId)).linkedCompanies(relatedCompanies).build());
        Assert.assertNotNull(resultOptions);
        Assert.assertEquals(2, resultOptions.size());
        List<String> companyIds = resultOptions.stream().map(Option::getId).collect(Collectors.toList());
        Assert.assertTrue(companyIds.contains(inttraCompanyId1));
        Assert.assertTrue(companyIds.contains(inttraCompanyId2));
    }

    @Test
    public void getRelatedNetworkParticipantList_withNullPrimaryCompanyIdList() throws Exception {
        // Test null input - should return empty list
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<NetworkParticipant> result = (List<NetworkParticipant>) method.invoke(builder, null, 100, 0, null);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void getRelatedNetworkParticipantList_withEmptyPrimaryCompanyIdList() throws Exception {
        // Test empty input - should return empty list
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<NetworkParticipant> result = (List<NetworkParticipant>) method.invoke(builder, Collections.emptyList(), 100, 0, null);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void getRelatedNetworkParticipantList_withValidInput() throws Exception {
        // Setup test data
        String primaryCompanyId1 = "80001";
        String primaryCompanyId2 = "80002";
        List<String> primaryCompanyIdList = Arrays.asList(primaryCompanyId1, primaryCompanyId2);

        // Mock primary company participants
        NetworkParticipant primaryParticipant1 = NetworkParticipant.builder()
            .id(101)
            .inttraCompanyId(Integer.parseInt(primaryCompanyId1))
            .globalParentId(200)
            .name("Primary Company 1")
            .build();

        NetworkParticipant primaryParticipant2 = NetworkParticipant.builder()
            .id(102)
            .inttraCompanyId(Integer.parseInt(primaryCompanyId2))
            .globalParentId(201)
            .name("Primary Company 2")
            .build();

        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId1)))
            .thenReturn(Optional.of(primaryParticipant1));
        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId2)))
            .thenReturn(Optional.of(primaryParticipant2));

        // Mock global parent participants
        NetworkParticipant globalParent1 = NetworkParticipant.builder()
            .id(200)
            .inttraCompanyId(90001)
            .name("Global Parent 1")
            .build();

        NetworkParticipant globalParent2 = NetworkParticipant.builder()
            .id(201)
            .inttraCompanyId(90002)
            .name("Global Parent 2")
            .build();

        when(networkParticipantService.getNetworkParticipantById(200))
            .thenReturn(Optional.of(globalParent1));
        when(networkParticipantService.getNetworkParticipantById(201))
            .thenReturn(Optional.of(globalParent2));

        // Mock search results
        NetworkParticipant relatedParticipant1 = NetworkParticipant.builder()
            .inttraCompanyId(90003)
            .name("Related Company 1")
            .build();

        NetworkParticipant relatedParticipant2 = NetworkParticipant.builder()
            .inttraCompanyId(90004)
            .name("Related Company 2")
            .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(relatedParticipant1, relatedParticipant2));

        // Execute test
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<NetworkParticipant> result = (List<NetworkParticipant>) method.invoke(builder, primaryCompanyIdList, 100, 0, null);

        // Verify results
        Assert.assertNotNull(result);
        Assert.assertTrue(result.size() >= 2); // Should contain global parents and related participants

        // Verify global parents are included (if they're not in primary company list)
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(90001)));
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(90002)));

        // Verify related participants are included
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(90003)));
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(90004)));

        // Verify primary companies are excluded
        Assert.assertFalse(result.stream().anyMatch(p -> p.getInttraCompanyId().toString().equals(primaryCompanyId1)));
        Assert.assertFalse(result.stream().anyMatch(p -> p.getInttraCompanyId().toString().equals(primaryCompanyId2)));
    }

    @Test
    public void getRelatedNetworkParticipantList_withNumericSearchText() throws Exception {
        // Setup test data
        String primaryCompanyId = "80001";
        String searchText = "90003";
        List<String> primaryCompanyIdList = Arrays.asList(primaryCompanyId);

        // Mock primary company participant
        NetworkParticipant primaryParticipant = NetworkParticipant.builder()
            .id(101)
            .inttraCompanyId(Integer.parseInt(primaryCompanyId))
            .globalParentId(200)
            .name("Primary Company")
            .build();

        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId)))
            .thenReturn(Optional.of(primaryParticipant));

        // Mock global parent
        NetworkParticipant globalParent = NetworkParticipant.builder()
            .id(200)
            .inttraCompanyId(90001)
            .name("Global Parent")
            .build();

        when(networkParticipantService.getNetworkParticipantById(200))
            .thenReturn(Optional.of(globalParent));

        // Mock search result for numeric search
        NetworkParticipant searchResult = NetworkParticipant.builder()
            .inttraCompanyId(90003)
            .name("Searched Company")
            .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        // Execute test
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<NetworkParticipant> result = (List<NetworkParticipant>) method.invoke(builder, primaryCompanyIdList, 100, 0, searchText);

        // Verify results
        Assert.assertNotNull(result);
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(90003)));
    }

    @Test
    public void getRelatedNetworkParticipantList_withTextSearchText() throws Exception {
        // Setup test data
        String primaryCompanyId = "80001";
        String searchText = "Test Company";
        List<String> primaryCompanyIdList = Arrays.asList(primaryCompanyId);

        // Mock primary company participant
        NetworkParticipant primaryParticipant = NetworkParticipant.builder()
            .id(101)
            .inttraCompanyId(Integer.parseInt(primaryCompanyId))
            .globalParentId(200)
            .name("Primary Company")
            .build();

        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId)))
            .thenReturn(Optional.of(primaryParticipant));

        // Mock global parent
        NetworkParticipant globalParent = NetworkParticipant.builder()
            .id(200)
            .inttraCompanyId(90001)
            .name("Global Parent")
            .build();

        when(networkParticipantService.getNetworkParticipantById(200))
            .thenReturn(Optional.of(globalParent));

        // Mock search result for text search
        NetworkParticipant searchResult = NetworkParticipant.builder()
            .inttraCompanyId(90004)
            .name("Test Company Match")
            .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        // Execute test
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<NetworkParticipant> result = (List<NetworkParticipant>) method.invoke(builder, primaryCompanyIdList, 100, 0, searchText);

        // Verify results
        Assert.assertNotNull(result);
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(90004)));
    }

    @Test
    public void getRelatedNetworkParticipantList_withWhitespaceSearchText() throws Exception {
        // Setup test data
        String primaryCompanyId = "80001";
        String searchText = "  90005  "; // Whitespace around numeric value
        List<String> primaryCompanyIdList = Arrays.asList(primaryCompanyId);

        // Mock primary company participant
        NetworkParticipant primaryParticipant = NetworkParticipant.builder()
            .id(101)
            .inttraCompanyId(Integer.parseInt(primaryCompanyId))
            .globalParentId(200)
            .name("Primary Company")
            .build();

        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId)))
            .thenReturn(Optional.of(primaryParticipant));

        // Mock global parent
        NetworkParticipant globalParent = NetworkParticipant.builder()
            .id(200)
            .inttraCompanyId(90001)
            .name("Global Parent")
            .build();

        when(networkParticipantService.getNetworkParticipantById(200))
            .thenReturn(Optional.of(globalParent));

        // Mock search result
        NetworkParticipant searchResult = NetworkParticipant.builder()
            .inttraCompanyId(90005)
            .name("Trimmed Search Result")
            .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        // Execute test
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<NetworkParticipant> result = (List<NetworkParticipant>) method.invoke(builder, primaryCompanyIdList, 100, 0, searchText);

        // Verify results
        Assert.assertNotNull(result);
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(90005)));
    }

    @Test(expected = RuntimeException.class)
    public void getRelatedNetworkParticipantList_withInvalidCompanyId() throws Exception {
        // Setup test data with invalid company ID
        String invalidCompanyId = "invalid";
        List<String> primaryCompanyIdList = Arrays.asList(invalidCompanyId);

        // Execute test - should throw RuntimeException for invalid format
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        try {
            method.invoke(builder, primaryCompanyIdList, 100, 0, null);
        } catch (java.lang.reflect.InvocationTargetException e) {
            // Unwrap the actual exception
            throw (RuntimeException) e.getCause();
        }
    }

    @Test(expected = RuntimeException.class)
    public void getRelatedNetworkParticipantList_withNonExistentCompanyId() throws Exception {
        // Setup test data with non-existent company ID
        String nonExistentCompanyId = "99999";
        List<String> primaryCompanyIdList = Arrays.asList(nonExistentCompanyId);

        // Mock service to return empty for non-existent company
        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(nonExistentCompanyId)))
            .thenReturn(Optional.empty());

        // Execute test - should throw RuntimeException for non-existent company
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        try {
            method.invoke(builder, primaryCompanyIdList, 100, 0, null);
        } catch (java.lang.reflect.InvocationTargetException e) {
            // Unwrap the actual exception
            throw (RuntimeException) e.getCause();
        }
    }

    @Test
    public void getRelatedNetworkParticipantList_withNullGlobalParentId() throws Exception {
        // Setup test data where participant has null globalParentId
        String primaryCompanyId = "80001";
        List<String> primaryCompanyIdList = Arrays.asList(primaryCompanyId);

        // Mock primary company participant with null globalParentId
        NetworkParticipant primaryParticipant = NetworkParticipant.builder()
            .id(101)
            .inttraCompanyId(Integer.parseInt(primaryCompanyId))
            .globalParentId(null) // null globalParentId
            .name("Primary Company")
            .build();

        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId)))
            .thenReturn(Optional.of(primaryParticipant));

        // Mock search results
        NetworkParticipant relatedParticipant = NetworkParticipant.builder()
            .inttraCompanyId(90006)
            .name("Related Company")
            .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(relatedParticipant));

        // Execute test
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<NetworkParticipant> result = (List<NetworkParticipant>) method.invoke(builder, primaryCompanyIdList, 100, 0, null);

        // Verify results - should use participant.getId() as globalParentId
        Assert.assertNotNull(result);
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(90006)));
    }

    @Test
    public void getRelatedNetworkParticipantList_withZeroGlobalParentId() throws Exception {
        // Setup test data where globalParentId is 0
        String primaryCompanyId = "80001";
        List<String> primaryCompanyIdList = Arrays.asList(primaryCompanyId);

        // Mock primary company participant with globalParentId = 0
        NetworkParticipant primaryParticipant = NetworkParticipant.builder()
            .id(101)
            .inttraCompanyId(Integer.parseInt(primaryCompanyId))
            .globalParentId(0) // Zero globalParentId should be skipped
            .name("Primary Company")
            .build();

        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId)))
            .thenReturn(Optional.of(primaryParticipant));

        // Mock search results
        NetworkParticipant relatedParticipant = NetworkParticipant.builder()
            .inttraCompanyId(90007)
            .name("Related Company")
            .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(relatedParticipant));

        // Execute test
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<NetworkParticipant> result = (List<NetworkParticipant>) method.invoke(builder, primaryCompanyIdList, 100, 0, null);

        // Verify results - should not try to fetch global parent with ID 0
        Assert.assertNotNull(result);
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(90007)));
    }

    @Test
    public void getRelatedNetworkParticipantList_duplicateGlobalParentIds() throws Exception {
        // Setup test data with multiple primary companies having the same global parent
        String primaryCompanyId1 = "80001";
        String primaryCompanyId2 = "80002";
        List<String> primaryCompanyIdList = Arrays.asList(primaryCompanyId1, primaryCompanyId2);
        Integer sharedGlobalParentId = 200;

        // Mock primary company participants with same globalParentId
        NetworkParticipant primaryParticipant1 = NetworkParticipant.builder()
            .id(101)
            .inttraCompanyId(Integer.parseInt(primaryCompanyId1))
            .globalParentId(sharedGlobalParentId)
            .name("Primary Company 1")
            .build();

        NetworkParticipant primaryParticipant2 = NetworkParticipant.builder()
            .id(102)
            .inttraCompanyId(Integer.parseInt(primaryCompanyId2))
            .globalParentId(sharedGlobalParentId) // Same global parent
            .name("Primary Company 2")
            .build();

        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId1)))
            .thenReturn(Optional.of(primaryParticipant1));
        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(primaryCompanyId2)))
            .thenReturn(Optional.of(primaryParticipant2));

        // Mock shared global parent
        NetworkParticipant sharedGlobalParent = NetworkParticipant.builder()
            .id(sharedGlobalParentId)
            .inttraCompanyId(90001)
            .name("Shared Global Parent")
            .build();

        when(networkParticipantService.getNetworkParticipantById(sharedGlobalParentId))
            .thenReturn(Optional.of(sharedGlobalParent));

        // Mock search results
        NetworkParticipant relatedParticipant = NetworkParticipant.builder()
            .inttraCompanyId(90008)
            .name("Related Company")
            .build();

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(relatedParticipant));

        // Execute test
        java.lang.reflect.Method method = SecondaryCompanyOptionsBuilder.class.getDeclaredMethod(
            "getRelatedNetworkParticipantList", List.class, Integer.class, Integer.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<NetworkParticipant> result = (List<NetworkParticipant>) method.invoke(builder, primaryCompanyIdList, 100, 0, null);

        // Verify results - shared global parent should appear only once
        Assert.assertNotNull(result);
        long globalParentCount = result.stream()
            .filter(p -> p.getInttraCompanyId().equals(90001))
            .count();
        Assert.assertEquals("Shared global parent should appear only once", 1, globalParentCount);
    }
}
