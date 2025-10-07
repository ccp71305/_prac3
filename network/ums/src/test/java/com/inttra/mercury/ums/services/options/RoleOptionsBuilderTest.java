package com.inttra.mercury.ums.services.options;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.services.client.UserClient;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class RoleOptionsBuilderTest {

    private UserClient userClient = mock(UserClient.class);
    private RoleOptionsBuilder builder;
    private String inttraCompanyId1 = "80000";
    private String inttraCompanyId2 = "80001";
    private Selections previousSelections;
    private Selection adminSelections;
    private String TESTROLE1 = "TESTROLE1";
    private String TESTROLE2 = "TESTROLE2";
    private String dummyToken = "test-token";

    @Before
    public void setUp() throws Exception {
        builder = new RoleOptionsBuilder(userClient);
        AttributeSelection attributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.PrimaryCompany.getIdValue()).options(ImmutableSet.of(inttraCompanyId1)).build();
        Selection previousSelection = Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(ImmutableSet.of(attributeSelection)).build();
        previousSelections = Selections.builder().selections(Collections.singletonList(previousSelection)).build();

        AttributeSelection roleAttributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.Role.getIdValue()).options(ImmutableSet.of(TESTROLE2)).build();
        adminSelections = Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(ImmutableSet.of(roleAttributeSelection)).build();

        List<UserRole> userRoles = new ArrayList<>();
        userRoles.add(UserRole.builder().role(TESTROLE1).name(TESTROLE1).build());
        userRoles.add(UserRole.builder().role(TESTROLE2).name(TESTROLE2).build());
        when(userClient.getUserRolesForCompany(Mockito.anyString(), Mockito.eq(inttraCompanyId1))).thenReturn(userRoles);
        when(userClient.getRolesForUserId(Mockito.anyString(), anyInt())).thenReturn(userRoles);
    }

    @Test
    public void getFormat() {
        Assert.assertEquals(Format.MultiValued.getIdValue(), builder.getFormat(false));
        Assert.assertEquals(Format.MultiValued.getIdValue(), builder.getFormat(true));
    }

    @Test
    public void buildOptionList() {
        String dummyToken = UUID.randomUUID().toString();
        Set<Option> userOptions = builder.buildOptionList(dummyToken, null, previousSelections,100,0,null);
        Assert.assertNotNull(userOptions);
        Assert.assertEquals(2, userOptions.size());
        Assert.assertTrue(userOptions.stream().anyMatch(ur -> ur.getId() == TESTROLE1));
        Assert.assertTrue(userOptions.stream().anyMatch(ur -> ur.getId() == TESTROLE2));

        Set<Option> userOptionsAdmin = builder.buildOptionList(dummyToken, adminSelections, previousSelections,100,0,null);
        Assert.assertNotNull(userOptionsAdmin);
        Assert.assertEquals(1, userOptionsAdmin.size());
        Assert.assertFalse(userOptionsAdmin.stream().anyMatch(ur -> ur.getId() == TESTROLE1));
        Assert.assertTrue(userOptionsAdmin.stream().anyMatch(ur -> ur.getId() == TESTROLE2));
    }

    @Test
    public void getOptionForUser() {
        String dummyToken = UUID.randomUUID().toString();
        User user = User.builder().userId(1928).build();
        Set<Option> roleOptions = builder.getOptionForUser(dummyToken, user);
        Assert.assertNotNull(roleOptions);
        Assert.assertEquals(2, roleOptions.size());
        verify(userClient, times(1)).getRolesForUserId(eq(dummyToken), eq(user.getUserId()));
        verifyNoMoreInteractions(userClient);
    }

    @Test
    public void getAllOptions_withValidInputsAndNoSearchText_shouldReturnAllOptions() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build(),
            UserRole.builder().role("USER").name("User").description("User role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(option -> "ADMIN".equals(option.getId())));
        assertTrue(result.stream().anyMatch(option -> "USER".equals(option.getId())));
        verify(userClient, times(1)).getUserRolesForCompany(dummyToken, inttraCompanyId1);
    }

    @Test
    public void getAllOptions_withEmptyPreviousSelectionList_shouldReturnEmptySet() {
        // Arrange
        List<String> emptyList = Collections.emptyList();

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, emptyList, null, null, null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getAllOptions_withNullPreviousSelectionList_shouldHandleGracefully() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            builder.getAllOptions(dummyToken, null, null, null, null);
        });
    }

    @Test
    public void getAllOptions_withSearchTextMatching_shouldReturnFilteredResults() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build(),
            UserRole.builder().role("USER").name("User Manager").description("User role").build(),
            UserRole.builder().role("GUEST").name("Guest User").description("Guest role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, "admin");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(option -> "ADMIN".equals(option.getId())));
        assertFalse(result.stream().anyMatch(option -> "USER".equals(option.getId())));
        assertFalse(result.stream().anyMatch(option -> "GUEST".equals(option.getId())));
    }

    @Test
    public void getAllOptions_withSearchTextCaseInsensitive_shouldReturnMatchingResults() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build(),
            UserRole.builder().role("USER").name("User Manager").description("User role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, "ADMIN");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(option -> "ADMIN".equals(option.getId())));
    }

    @Test
    public void getAllOptions_withSearchTextPartialMatch_shouldReturnMatchingResults() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build(),
            UserRole.builder().role("USER").name("User Manager").description("User role").build(),
            UserRole.builder().role("MANAGER").name("Project Manager").description("Manager role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, "manager");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(option -> "USER".equals(option.getId())));
        assertTrue(result.stream().anyMatch(option -> "MANAGER".equals(option.getId())));
        assertFalse(result.stream().anyMatch(option -> "ADMIN".equals(option.getId())));
    }

    @Test
    public void getAllOptions_withSearchTextNoMatch_shouldReturnEmptySet() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build(),
            UserRole.builder().role("USER").name("User Manager").description("User role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, "nonexistent");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getAllOptions_withEmptySearchText_shouldReturnAllResults() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build(),
            UserRole.builder().role("USER").name("User Manager").description("User role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, "");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void getAllOptions_withWhitespaceSearchText_shouldReturnAllResults() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build(),
            UserRole.builder().role("USER").name("User Manager").description("User role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, "   ");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void getAllOptions_withMultipleCompanies_shouldReturnCombinedResults() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1, inttraCompanyId2);
        List<UserRole> userRoles1 = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build()
        );
        List<UserRole> userRoles2 = Arrays.asList(
            UserRole.builder().role("USER").name("User Manager").description("User role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles1);
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId2)).thenReturn(userRoles2);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(option -> "ADMIN".equals(option.getId())));
        assertTrue(result.stream().anyMatch(option -> "USER".equals(option.getId())));
        verify(userClient, times(1)).getUserRolesForCompany(dummyToken, inttraCompanyId1);
        verify(userClient, times(1)).getUserRolesForCompany(dummyToken, inttraCompanyId2);
    }

    @Test
    public void getAllOptions_withDuplicateRolesAcrossCompanies_shouldReturnUniqueResults() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1, inttraCompanyId2);
        List<UserRole> userRoles1 = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build()
        );
        List<UserRole> userRoles2 = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build() // Same role
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles1);
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId2)).thenReturn(userRoles2);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size()); // Should be unique due to Set collection
        assertTrue(result.stream().anyMatch(option -> "ADMIN".equals(option.getId())));
    }

    @Test
    public void getAllOptions_withNullUserRoles_shouldFilterOutNulls() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role").build(),
            null, // Null user role
            UserRole.builder().role("USER").name("User Manager").description("User role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size()); // Should exclude null user role
        assertTrue(result.stream().anyMatch(option -> "ADMIN".equals(option.getId())));
        assertTrue(result.stream().anyMatch(option -> "USER".equals(option.getId())));
    }

    @Test
    public void getAllOptions_withUserRoleHavingNullName_shouldHandleGracefully() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name(null).description("Admin role").build(), // Null name
            UserRole.builder().role("USER").name("User Manager").description("User role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, "admin");

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size()); // Role with null name should not match search text
    }

    @Test
    public void getAllOptions_withSearchTextAndNullRoleName_shouldNotMatch() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name(null).description("Admin role").build(),
            UserRole.builder().role("USER").name("User Manager").description("User role").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, "user");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(option -> "USER".equals(option.getId())));
        assertFalse(result.stream().anyMatch(option -> "ADMIN".equals(option.getId())));
    }

    @Test
    public void getAllOptions_withEmptyUserRolesList_shouldReturnEmptySet() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(Collections.emptyList());

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getAllOptions_shouldCreateCorrectOptionObjects() {
        // Arrange
        List<String> previousSelectionList = Arrays.asList(inttraCompanyId1);
        List<UserRole> userRoles = Arrays.asList(
            UserRole.builder().role("ADMIN").name("Administrator").description("Admin role description").build()
        );
        when(userClient.getUserRolesForCompany(dummyToken, inttraCompanyId1)).thenReturn(userRoles);

        // Act
        Set<Option> result = builder.getAllOptions(dummyToken, previousSelectionList, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        Option option = result.iterator().next();
        assertEquals("ADMIN", option.getId());
        assertEquals("Administrator", option.getName());
        assertEquals("Admin role description", option.getDescription());
    }
}
