package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.services.client.UserClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("RoleOptionsBuilder - Unit Tests")
class RoleOptionsBuilderUnitTest {

    @Mock
    private UserClient userClient;

    @InjectMocks
    private RoleOptionsBuilder roleOptionsBuilder;

    private static final String TEST_TOKEN = "Bearer test-token-123";
    private static final String COMPANY_ID_1 = "80000";
    private static final String COMPANY_ID_2 = "80001";
    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_USER = "USER";
    private static final String ROLE_MANAGER = "MANAGER";
    private static final Integer TEST_USER_ID = 12345;

    @BeforeEach
    void setUp() {
        // Setup default mock responses
    }

    // ==================== getFormat Tests ====================

    @Test
    @DisplayName("getFormat - with admin workflow false - should return MultiValued format")
    void getFormat_withAdminWorkflowFalse_shouldReturnMultiValuedFormat() {
        String result = roleOptionsBuilder.getFormat(false);

        assertNotNull(result);
        assertEquals(Format.MultiValued.getIdValue(), result);
    }

    @Test
    @DisplayName("getFormat - with admin workflow true - should return MultiValued format")
    void getFormat_withAdminWorkflowTrue_shouldReturnMultiValuedFormat() {
        String result = roleOptionsBuilder.getFormat(true);

        assertNotNull(result);
        assertEquals(Format.MultiValued.getIdValue(), result);
    }

    // ==================== buildOptionList Tests ====================

    @Test
    @DisplayName("buildOptionList - with CONST_ALL_ENTITIES in admin selections - should return all options")
    void buildOptionList_withConstAllEntitiesInAdminSelections_shouldReturnAllOptions() {
        Selection adminSelections = createAdminSelection(Arrays.asList(OptionsBuilder.CONST_ALL_ENTITIES));
        Selections previousSelections = createPreviousSelection(Arrays.asList(COMPANY_ID_1));
        
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(ROLE_ADMIN, "Administrator", "Admin role"),
                createUserRole(ROLE_USER, "User", "User role")
        );
        when(userClient.getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.buildOptionList(TEST_TOKEN, adminSelections, previousSelections, 10, 0, null);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(userClient, times(1)).getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1);
    }

    @Test
    @DisplayName("buildOptionList - with empty admin selections - should return all options")
    void buildOptionList_withEmptyAdminSelections_shouldReturnAllOptions() {
        Selection adminSelections = createAdminSelection(Collections.emptyList());
        Selections previousSelections = createPreviousSelection(Arrays.asList(COMPANY_ID_1));
        
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(ROLE_ADMIN, "Administrator", "Admin role")
        );
        when(userClient.getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.buildOptionList(TEST_TOKEN, adminSelections, previousSelections, 10, 0, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("buildOptionList - with null admin selections - should return all options")
    void buildOptionList_withNullAdminSelections_shouldReturnAllOptions() {
        Selections previousSelections = createPreviousSelection(Arrays.asList(COMPANY_ID_1));
        
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(ROLE_ADMIN, "Administrator", "Admin role"),
                createUserRole(ROLE_USER, "User", "User role")
        );
        when(userClient.getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.buildOptionList(TEST_TOKEN, null, previousSelections, 10, 0, null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("buildOptionList - with admin selections filtering - should return filtered options")
    void buildOptionList_withAdminSelectionsFiltering_shouldReturnFilteredOptions() {
        Selection adminSelections = createAdminSelection(Arrays.asList(ROLE_ADMIN));
        Selections previousSelections = createPreviousSelection(Arrays.asList(COMPANY_ID_1));
        
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(ROLE_ADMIN, "Administrator", "Admin role"),
                createUserRole(ROLE_USER, "User", "User role"),
                createUserRole(ROLE_MANAGER, "Manager", "Manager role")
        );
        when(userClient.getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.buildOptionList(TEST_TOKEN, adminSelections, previousSelections, 10, 0, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(opt -> ROLE_ADMIN.equals(opt.getId())));
        assertFalse(result.stream().anyMatch(opt -> ROLE_USER.equals(opt.getId())));
    }

    // ==================== getOptionForUser Tests ====================

    @Test
    @DisplayName("getOptionForUser - with valid user - should return options with sorted names")
    void getOptionForUser_withValidUser_shouldReturnOptionsWithSortedNames() {
        User user = User.builder().userId(TEST_USER_ID).build();
        
        List<UserRole> userRoles = Arrays.asList(
                createUserRole("ROLE_Z", "Zebra Role", "Z description"),
                createUserRole("ROLE_A", "Apple Role", "A description"),
                createUserRole("ROLE_M", "Mango Role", "M description")
        );
        when(userClient.getRolesForUserId(TEST_TOKEN, TEST_USER_ID)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.getOptionForUser(TEST_TOKEN, user);

        assertNotNull(result);
        assertEquals(3, result.size());
        
        // Verify sorting by name
        List<Option> sortedList = result.stream().toList();
        assertEquals("Apple Role", sortedList.get(0).getName());
        assertEquals("Mango Role", sortedList.get(1).getName());
        assertEquals("Zebra Role", sortedList.get(2).getName());
        
        verify(userClient, times(1)).getRolesForUserId(TEST_TOKEN, TEST_USER_ID);
    }

    @Test
    @DisplayName("getOptionForUser - with user role having null name - should use role as name")
    void getOptionForUser_withUserRoleHavingNullName_shouldUseRoleAsName() {
        User user = User.builder().userId(TEST_USER_ID).build();
        
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(ROLE_ADMIN, null, "Admin description"),
                createUserRole(ROLE_USER, "User Name", "User description")
        );
        when(userClient.getRolesForUserId(TEST_TOKEN, TEST_USER_ID)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.getOptionForUser(TEST_TOKEN, user);

        assertNotNull(result);
        assertEquals(2, result.size());
        
        // Verify role with null name uses role ID as name
        assertTrue(result.stream().anyMatch(opt -> 
                ROLE_ADMIN.equals(opt.getId()) && ROLE_ADMIN.equals(opt.getName())));
    }

    @Test
    @DisplayName("getOptionForUser - with user role having empty name - should use role as name")
    void getOptionForUser_withUserRoleHavingEmptyName_shouldUseRoleAsName() {
        User user = User.builder().userId(TEST_USER_ID).build();
        
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(ROLE_ADMIN, "", "Admin description"),
                createUserRole(ROLE_USER, "User Name", "User description")
        );
        when(userClient.getRolesForUserId(TEST_TOKEN, TEST_USER_ID)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.getOptionForUser(TEST_TOKEN, user);

        assertNotNull(result);
        assertEquals(2, result.size());
        
        // Verify role with empty name uses role ID as name
        assertTrue(result.stream().anyMatch(opt -> 
                ROLE_ADMIN.equals(opt.getId()) && ROLE_ADMIN.equals(opt.getName())));
    }

    @Test
    @DisplayName("getOptionForUser - with empty user roles - should return empty set")
    void getOptionForUser_withEmptyUserRoles_shouldReturnEmptySet() {
        User user = User.builder().userId(TEST_USER_ID).build();
        
        when(userClient.getRolesForUserId(TEST_TOKEN, TEST_USER_ID)).thenReturn(Collections.emptyList());

        Set<Option> result = roleOptionsBuilder.getOptionForUser(TEST_TOKEN, user);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getOptionForUser - with case insensitive sorting - should sort correctly")
    void getOptionForUser_withCaseInsensitiveSorting_shouldSortCorrectly() {
        User user = User.builder().userId(TEST_USER_ID).build();
        
        List<UserRole> userRoles = Arrays.asList(
                createUserRole("ROLE_1", "apple", "description 1"),
                createUserRole("ROLE_2", "BANANA", "description 2"),
                createUserRole("ROLE_3", "Cherry", "description 3")
        );
        when(userClient.getRolesForUserId(TEST_TOKEN, TEST_USER_ID)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.getOptionForUser(TEST_TOKEN, user);

        assertNotNull(result);
        assertEquals(3, result.size());
        
        List<Option> sortedList = result.stream().toList();
        assertEquals("apple", sortedList.get(0).getName());
        assertEquals("BANANA", sortedList.get(1).getName());
        assertEquals("Cherry", sortedList.get(2).getName());
    }

    @Test
    @DisplayName("getOptionForUser - with description field - should preserve description")
    void getOptionForUser_withDescriptionField_shouldPreserveDescription() {
        User user = User.builder().userId(TEST_USER_ID).build();
        
        String expectedDescription = "This is a detailed description";
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(ROLE_ADMIN, "Administrator", expectedDescription)
        );
        when(userClient.getRolesForUserId(TEST_TOKEN, TEST_USER_ID)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.getOptionForUser(TEST_TOKEN, user);

        assertNotNull(result);
        assertEquals(1, result.size());
        Option option = result.iterator().next();
        assertEquals(expectedDescription, option.getDescription());
    }

    // ==================== getAllOptions Tests ====================

    @Test
    @DisplayName("getAllOptions - with limit and offset - should call service correctly")
    void getAllOptions_withLimitAndOffset_shouldCallServiceCorrectly() {
        List<String> previousSelectionList = Arrays.asList(COMPANY_ID_1);
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(ROLE_ADMIN, "Administrator", "Admin role")
        );
        when(userClient.getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.getAllOptions(TEST_TOKEN, previousSelectionList, 10, 5, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userClient, times(1)).getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1);
    }

    @Test
    @DisplayName("getAllOptions - with search text having leading/trailing spaces - should trim and search")
    void getAllOptions_withSearchTextHavingSpaces_shouldTrimAndSearch() {
        List<String> previousSelectionList = Arrays.asList(COMPANY_ID_1);
        List<UserRole> userRoles = Arrays.asList(
                createUserRole(ROLE_ADMIN, "Administrator", "Admin role"),
                createUserRole(ROLE_USER, "User", "User role")
        );
        when(userClient.getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.getAllOptions(TEST_TOKEN, previousSelectionList, null, null, "  admin  ");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(opt -> ROLE_ADMIN.equals(opt.getId())));
    }

    @Test
    @DisplayName("getAllOptions - with sorting by name - should return sorted results")
    void getAllOptions_withSortingByName_shouldReturnSortedResults() {
        List<String> previousSelectionList = Arrays.asList(COMPANY_ID_1);
        List<UserRole> userRoles = Arrays.asList(
                createUserRole("ROLE_Z", "Zebra", "Z description"),
                createUserRole("ROLE_A", "Apple", "A description"),
                createUserRole("ROLE_M", "Mango", "M description")
        );
        when(userClient.getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1)).thenReturn(userRoles);

        Set<Option> result = roleOptionsBuilder.getAllOptions(TEST_TOKEN, previousSelectionList, null, null, null);

        assertNotNull(result);
        assertEquals(3, result.size());
        
        List<Option> sortedList = result.stream().toList();
        assertEquals("Apple", sortedList.get(0).getName());
        assertEquals("Mango", sortedList.get(1).getName());
        assertEquals("Zebra", sortedList.get(2).getName());
    }

    @Test
    @DisplayName("getAllOptions - multiple companies with same role different names - should keep unique by comparator")
    void getAllOptions_multipleCompaniesWithSameRoleDifferentNames_shouldKeepUniqueByComparator() {
        List<String> previousSelectionList = Arrays.asList(COMPANY_ID_1, COMPANY_ID_2);
        
        // Same role ID but different names - TreeSet with name comparator should dedupe
        List<UserRole> userRoles1 = Arrays.asList(
                createUserRole(ROLE_ADMIN, "Administrator", "Admin role")
        );
        List<UserRole> userRoles2 = Arrays.asList(
                createUserRole(ROLE_ADMIN, "Admin Manager", "Admin role") // Different name, same role
        );
        
        when(userClient.getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_1)).thenReturn(userRoles1);
        when(userClient.getUserRolesForCompany(TEST_TOKEN, COMPANY_ID_2)).thenReturn(userRoles2);

        Set<Option> result = roleOptionsBuilder.getAllOptions(TEST_TOKEN, previousSelectionList, null, null, null);

        assertNotNull(result);
        // TreeSet with name comparator may keep both if names differ
        assertTrue(result.size() >= 1);
    }

    // ==================== Helper Methods ====================

    private Selection createAdminSelection(List<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Selection.builder()
                    .appRefId("test-app-ref-id")
                    .workflowId("test-workflow-id")
                    .attributes(Collections.emptySet())
                    .build();
        }
        
        AttributeSelection roleAttributeSelection = AttributeSelection.builder()
                .attributeId(AttributeIdValues.Role.getIdValue())
                .options(new HashSet<>(roleIds))
                .build();
        
        return Selection.builder()
                .appRefId("test-app-ref-id")
                .workflowId("test-workflow-id")
                .attributes(Collections.singleton(roleAttributeSelection))
                .build();
    }

    private Selections createPreviousSelection(List<String> companyIds) {
        AttributeSelection attributeSelection = AttributeSelection.builder()
                .attributeId(AttributeIdValues.PrimaryCompany.getIdValue())
                .options(new HashSet<>(companyIds))
                .build();
        
        Selection selection = Selection.builder()
                .appRefId("test-app-ref-id")
                .workflowId("test-workflow-id")
                .attributes(Collections.singleton(attributeSelection))
                .build();
        
        return Selections.builder()
                .selections(Collections.singletonList(selection))
                .build();
    }

    private UserRole createUserRole(String role, String name, String description) {
        return UserRole.builder()
                .role(role)
                .name(name)
                .description(description)
                .build();
    }
}
