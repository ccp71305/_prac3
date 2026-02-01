package com.inttra.mercury.ums.services;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.user.DeprovisioningRequest;
import com.inttra.mercury.ums.model.user.ProvisioningModificationRequest;
import com.inttra.mercury.ums.model.user.ProvisioningRequest;
import com.inttra.mercury.ums.model.user.UmsUser;
import com.inttra.mercury.ums.model.user.UserAttributeSelection;
import com.inttra.mercury.ums.model.user.UserCompany;
import com.inttra.mercury.ums.model.user.UserProvisioningRequest;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.model.user.UserSelection;
import com.inttra.mercury.ums.model.user.UserSelections;
import com.inttra.mercury.ums.model.user.Users;
import com.inttra.mercury.ums.model.workflows.Workflow;
import com.inttra.mercury.ums.model.workflows.Workflows;
import com.inttra.mercury.ums.services.client.UserClient;
import com.inttra.mercury.user.persistence.mercury.model.OfacStatusType;
import com.inttra.mercury.user.service.UserService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UserMgmtService - Unit Tests")
class UserMgmtServiceUnitTest {

    @Mock
    private UserClient userClient;

    @Mock
    private WorkflowService workflowService;

    @Mock
    private OptionsService optionsService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private UserService mercuryUserService;

    private UserMgmtService userMgmtService;

    private String token;
    private String currentUser;
    private String userId;

    @BeforeEach
    void setUp() {
        token = UUID.randomUUID().toString();
        currentUser = "admin@test.com";
        userId = "testuser@test.com";

        // Setup workflows
        Workflow userWorkflow = new Workflow();
        userWorkflow.setId("E2open-to-INTTRA-user-workflow");
        userWorkflow.setDisplayName("User Workflow");
        userWorkflow.setAdmin(false);

        Workflow adminWorkflow = new Workflow();
        adminWorkflow.setId("E2open-to-INTTRA-admin-workflow");
        adminWorkflow.setDisplayName("Admin Workflow");
        adminWorkflow.setAdmin(true);

        Workflows workflows = new Workflows();
        workflows.setWorkflows(Arrays.asList(userWorkflow, adminWorkflow));

        lenient().when(workflowService.getWorkflows()).thenReturn(workflows);

        // Setup default GLV participants
        lenient().when(networkParticipantService.getAllActiveGLVParticipants())
                .thenReturn(Arrays.asList(
                        GLVParticipantModule.builder().inttraCompanyId("1000").build(),
                        GLVParticipantModule.builder().inttraCompanyId("2000").build()
                ));

        userMgmtService = new UserMgmtService(userClient, workflowService, optionsService,
                networkParticipantService, mercuryUserService);
    }

    // ==================== getAllManagedUsers Tests ====================

    @Test
    @DisplayName("getAllManagedUsers - with specific primary company - should return filtered users")
    void getAllManagedUsers_withSpecificPrimaryCompany_shouldReturnFilteredUsers() {
        User user1 = createTestUser("user1@test.com", 1000, "E2OPEN");
        User user2 = createTestUser("user2@test.com", 1000, "E2OPEN");
        when(userClient.getAllUsersForCompanyId(eq(token), eq(1000)))
                .thenReturn(Arrays.asList(user1, user2));

        Users result = userMgmtService.getAllManagedUsers(token, currentUser, null);

        assertNotNull(result);
        assertNotNull(result.getUsers());
        assertTrue(result.getUsers().contains("user1@test.com"));
        assertTrue(result.getUsers().contains("user2@test.com"));
    }

    @Test
    @DisplayName("getAllManagedUsers - with ALL_ENTITIES - should return all users")
    void getAllManagedUsers_withAllEntities_shouldReturnAllUsers() {
        User user1 = createTestUser("user1@test.com", 1000, "E2OPEN");
        User user2 = createTestUser("user2@test.com", 2000, "E2OPEN");
        
        when(userClient.getAllUsersForCompanyId(eq(token), eq(1000)))
                .thenReturn(Collections.singletonList(user1));
        when(userClient.getAllUsersForCompanyId(eq(token), eq(2000)))
                .thenReturn(Collections.singletonList(user2));

        Users result = userMgmtService.getAllManagedUsers(token, currentUser, null);

        assertNotNull(result);
        assertEquals(2, result.getUsers().size());
    }

    @Test
    @DisplayName("getAllManagedUsers - filters non-UMS users - should exclude non-E2OPEN users")
    void getAllManagedUsers_filtersNonUMSUsers_shouldExcludeNonE2OpenUsers() {
        User umsUser = createTestUser("user1@test.com", 1000, "E2OPEN");
        User nonUmsUser = createTestUser("user2@test.com", 1000, "OKTA");
        
        when(userClient.getAllUsersForCompanyId(eq(token), eq(1000)))
                .thenReturn(Arrays.asList(umsUser, nonUmsUser));

        Users result = userMgmtService.getAllManagedUsers(token, currentUser, null);

        assertNotNull(result);
        assertEquals(1, result.getUsers().size());
        assertTrue(result.getUsers().contains("user1@test.com"));
        assertFalse(result.getUsers().contains("user2@test.com"));
    }

    @Test
    @DisplayName("getAllManagedUsers - with null users - should handle gracefully")
    void getAllManagedUsers_withNullUsers_shouldHandleGracefully() {
        when(userClient.getAllUsersForCompanyId(anyString(), anyInt()))
                .thenReturn(Collections.emptyList());

        Users result = userMgmtService.getAllManagedUsers(token, currentUser, null);

        assertNotNull(result);
        assertTrue(result.getUsers().isEmpty());
    }

    // ==================== addUser Tests ====================

    @Test
    @DisplayName("addUser - with valid request - should create user successfully")
    void addUser_withValidRequest_shouldCreateUserSuccessfully() {
        InttraPrincipal principal = createTestPrincipal();
        UserProvisioningRequest request = createUserProvisioningRequest();
        User createdUser = createTestUser(userId, 1000, "E2OPEN");
        createdUser.setUserOfacStatus(OfacStatusType.USER_APPROVED.name());

        when(mercuryUserService.createSSOUser(eq(principal), any(User.class), eq(token)))
                .thenReturn(createdUser);
        when(userClient.getUserRolesForCompany(anyString(), anyString()))
                .thenReturn(createTestUserRoles());

        userMgmtService.addUser(principal, token, currentUser, null, false, userId, request);

        verify(mercuryUserService, times(1)).createSSOUser(eq(principal), any(User.class), eq(token));
    }

    @Test
    @DisplayName("addUser - with OFAC check error - should rollback user creation")
    void addUser_withOfacCheckError_shouldRollbackUserCreation() {
        InttraPrincipal principal = createTestPrincipal();
        UserProvisioningRequest request = createUserProvisioningRequest();
        User createdUser = createTestUser(userId, 1000, "E2OPEN");
        createdUser.setUserOfacStatus(OfacStatusType.OFAC_CHECK_ERROR.name());
        createdUser.setUserId(100);

        when(mercuryUserService.createSSOUser(eq(principal), any(User.class), eq(token)))
                .thenReturn(createdUser);
        when(userClient.getUserRolesForCompany(anyString(), anyString()))
                .thenReturn(createTestUserRoles());
        doNothing().when(mercuryUserService).removeUser(anyInt());

        ProcessingException exception = assertThrows(ProcessingException.class, () ->
                userMgmtService.addUser(principal, token, currentUser, null, false, userId, request)
        );

        assertTrue(exception.getMessage().contains("Error during RPS check"));
        verify(mercuryUserService, times(1)).removeUser(100);
    }

    @Test
    @DisplayName("addUser - when exception occurs - should propagate exception")
    void addUser_whenExceptionOccurs_shouldPropagateException() {
        InttraPrincipal principal = createTestPrincipal();
        UserProvisioningRequest request = createUserProvisioningRequest();

        when(mercuryUserService.createSSOUser(any(), any(), anyString()))
                .thenThrow(new RuntimeException("Database error"));
        when(userClient.getUserRolesForCompany(anyString(), anyString()))
                .thenReturn(createTestUserRoles());

        assertThrows(RuntimeException.class, () ->
                userMgmtService.addUser(principal, token, currentUser, null, false, userId, request)
        );
    }

    // ==================== updateUserProfile Tests ====================

    @Test
    @DisplayName("updateUserProfile - with valid request - should update user")
    void updateUserProfile_withValidRequest_shouldUpdateUser() {
        User existingUser = createTestUser(userId, 1000, "E2OPEN");
        existingUser.setUserId(100);
        UserProvisioningRequest request = createUserProvisioningRequestForUpdate();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(existingUser);
        doNothing().when(userClient).updateUser(eq(token), any(User.class));

        userMgmtService.updateUserProfile(token, currentUser, null, false, userId, request);

        verify(userClient, times(1)).updateUser(eq(token), any(User.class));
    }

    @Test
    @DisplayName("updateUserProfile - with non-existent user - should throw NotFoundException")
    void updateUserProfile_withNonExistentUser_shouldThrowNotFoundException() {
        UserProvisioningRequest request = createUserProvisioningRequestForUpdate();
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(null);

        assertThrows(NotFoundException.class, () ->
                userMgmtService.updateUserProfile(token, currentUser, null, false, userId, request)
        );
    }

    // ==================== addNewSelections Tests ====================

    @Test
    @DisplayName("addNewSelections - with valid request - should add selections")
    void addNewSelections_withValidRequest_shouldAddSelections() {
        User user = createTestUser(userId, 1000, "E2OPEN");
        user.setUserId(100);
        ProvisioningRequest request = createProvisioningRequest();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        when(userClient.getLinkedCompaniesForUser(eq(token), eq(user)))
                .thenReturn(Collections.emptyList());
        when(userClient.getRolesForUserId(eq(token), eq(100)))
                .thenReturn(Collections.emptyList());
        when(userClient.getUserRolesForCompany(eq(token), anyString()))
                .thenReturn(createTestUserRoles());
        doNothing().when(userClient).linkCompanies(eq(token), any(), eq(user));
        doNothing().when(userClient).addRoles(eq(token), eq(100), any());

        userMgmtService.addNewSelections(token, currentUser, null, userId, false, request);

        verify(userClient, times(1)).linkCompanies(eq(token), any(), eq(user));
        verify(userClient, times(1)).addRoles(eq(token), eq(100), any());
    }

    @Test
    @DisplayName("addNewSelections - with primary company change - should replace linked companies")
    void addNewSelections_withPrimaryCompanyChange_shouldReplaceLinkedCompanies() {
        User user = createTestUser(userId, 1000, "E2OPEN");
        user.setUserId(100);
        ProvisioningRequest request = createProvisioningRequest();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        when(userClient.getRolesForUserId(eq(token), eq(100)))
                .thenReturn(Collections.emptyList());
        when(userClient.getUserRolesForCompany(eq(token), anyString()))
                .thenReturn(createTestUserRoles());
        doNothing().when(userClient).linkCompanies(eq(token), any(), eq(user));
        doNothing().when(userClient).addRoles(eq(token), eq(100), any());

        userMgmtService.addNewSelections(token, currentUser, null, userId, false, request);

        verify(userClient, times(1)).linkCompanies(eq(token), any(), eq(user));
    }

    @Test
    @DisplayName("addNewSelections - without primary company - should append to existing")
    void addNewSelections_withoutPrimaryCompany_shouldAppendToExisting() {
        User user = createTestUser(userId, 1000, "E2OPEN");
        user.setUserId(100);
        ProvisioningRequest request = createProvisioningRequestWithoutPrimary();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        when(userClient.getLinkedCompaniesForUser(eq(token), eq(user)))
                .thenReturn(Arrays.asList(
                        UserCompany.builder().inttraCompanyId("1000").preferred(true).build()
                ));
        when(userClient.getRolesForUserId(eq(token), eq(100)))
                .thenReturn(Collections.emptyList());
        when(userClient.getUserRolesForCompany(eq(token), anyString()))
                .thenReturn(createTestUserRoles());
        doNothing().when(userClient).linkCompanies(eq(token), any(), eq(user));
        doNothing().when(userClient).addRoles(eq(token), eq(100), any());

        userMgmtService.addNewSelections(token, currentUser, null, userId, false, request);

        verify(userClient, times(1)).getLinkedCompaniesForUser(eq(token), eq(user));
    }

    // ==================== deleteSelections Tests ====================

    @Test
    @DisplayName("deleteSelections - with valid user - should remove user")
    void deleteSelections_withValidUser_shouldRemoveUser() {
        User user = createTestUser(userId, 1000, "E2OPEN");
        user.setUserId(100);
        DeprovisioningRequest request = new DeprovisioningRequest();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        doNothing().when(userClient).removeUser(eq(token), eq(100));

        userMgmtService.deleteSelections(token, currentUser, null, userId, false, request);

        verify(userClient, times(1)).removeUser(eq(token), eq(100));
    }

    @Test
    @DisplayName("deleteSelections - with non-existent user - should throw NotFoundException")
    void deleteSelections_withNonExistentUser_shouldThrowNotFoundException() {
        DeprovisioningRequest request = new DeprovisioningRequest();
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(null);

        assertThrows(NotFoundException.class, () ->
                userMgmtService.deleteSelections(token, currentUser, null, userId, false, request)
        );
    }

    // ==================== getUserSelections Tests ====================

    @Test
    @DisplayName("getUserSelections - for UMS created user - should return selections")
    void getUserSelections_forUmsCreatedUser_shouldReturnSelections() {
        User user = createTestUser(userId, 1000, "E2OPEN");
        user.setUserId(100);
        String appRefId = UUID.randomUUID().toString();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        when(optionsService.getUserAttributeSelectionsForUser(eq(token), eq(user)))
                .thenReturn(Collections.emptySet());

        UserSelections result = userMgmtService.getUserSelections(token, currentUser, null, appRefId, userId);

        assertNotNull(result);
        assertNotNull(result.getSelections());
        assertEquals(1, result.getSelections().size());
        assertEquals("E2open-to-INTTRA-user-workflow", result.getSelections().get(0).getWorkflowId());
    }

    @Test
    @DisplayName("getUserSelections - for admin user - should return admin workflow")
    void getUserSelections_forAdminUser_shouldReturnAdminWorkflow() {
        User user = createTestUser(userId, 1000, "E2OPEN");
        user.setUserId(100);
        user.setRoles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")));
        String appRefId = UUID.randomUUID().toString();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        when(optionsService.getUserAttributeSelectionsForUser(eq(token), eq(user)))
                .thenReturn(Collections.emptySet());

        UserSelections result = userMgmtService.getUserSelections(token, currentUser, null, appRefId, userId);

        assertNotNull(result);
        assertEquals("E2open-to-INTTRA-admin-workflow", result.getSelections().get(0).getWorkflowId());
    }

    @Test
    @DisplayName("getUserSelections - for non-UMS user - should throw NotFoundException")
    void getUserSelections_forNonUmsUser_shouldThrowNotFoundException() {
        User user = createTestUser(userId, 1000, "OKTA");
        user.setUserId(100);
        String appRefId = UUID.randomUUID().toString();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);

        assertThrows(NotFoundException.class, () ->
                userMgmtService.getUserSelections(token, currentUser, null, appRefId, userId)
        );
    }

    @Test
    @DisplayName("getUserSelections - with invalid user - should throw NotFoundException")
    void getUserSelections_withInvalidUser_shouldThrowNotFoundException() {
        String appRefId = UUID.randomUUID().toString();
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(null);

        assertThrows(NotFoundException.class, () ->
                userMgmtService.getUserSelections(token, currentUser, null, appRefId, userId)
        );
    }

    // ==================== modifySelection Tests ====================

    @Test
    @DisplayName("modifySelection - with valid request - should modify selections")
    void modifySelection_withValidRequest_shouldModifySelections() {
        InttraPrincipal principal = createTestPrincipal();
        User currentUserObj = createTestUser(userId, 1000, "E2OPEN");
        currentUserObj.setUserId(100);
        
        ProvisioningModificationRequest request = createModificationRequest();
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(currentUserObj);
        when(userClient.getUserRolesForCompany(eq(token), anyString()))
                .thenReturn(createTestUserRoles());
        when(mercuryUserService.updateUser(eq(principal), eq(100), any(User.class))).thenReturn(currentUserObj);

        userMgmtService.modifySelection(token, currentUser, null, false, userId, principal, request);

        verify(mercuryUserService, times(1)).updateUser(eq(principal), eq(100), any(User.class));
    }

    @Test
    @DisplayName("modifySelection - with primary company change - should throw ForbiddenException")
    void modifySelection_withPrimaryCompanyChange_shouldThrowForbiddenException() {
        InttraPrincipal principal = createTestPrincipal();
        User currentUserObj = createTestUser(userId, 1000, "E2OPEN");
        currentUserObj.setUserId(100);
        
        ProvisioningModificationRequest request = createModificationRequestWithDifferentPrimary();
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(currentUserObj);
        when(userClient.getUserRolesForCompany(eq(token), anyString()))
                .thenReturn(createTestUserRoles());

        assertThrows(ForbiddenException.class, () ->
                userMgmtService.modifySelection(token, currentUser, null, false, userId, principal, request)
        );
    }

    @Test
    @DisplayName("modifySelection - with null selection - should throw BadRequestException")
    void modifySelection_withNullSelection_shouldThrowBadRequestException() {
        InttraPrincipal principal = createTestPrincipal();
        User currentUserObj = createTestUser(userId, 1000, "E2OPEN");
        
        ProvisioningModificationRequest request = new ProvisioningModificationRequest();
        request.setNewSelections(Collections.singletonList(null));
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(currentUserObj);

        assertThrows(BadRequestException.class, () ->
                userMgmtService.modifySelection(token, currentUser, null, false, userId, principal, request)
        );
    }

    // ==================== Private Method Tests (via public methods) ====================

    @Test
    @DisplayName("isAdminUser - with NETWORK_ADMIN role - should return true")
    void isAdminUser_withNetworkAdminRole_shouldReturnTrue() {
        User user = createTestUser(userId, 1000, "E2OPEN");
        user.setUserId(100);
        user.setRoles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")));
        String appRefId = UUID.randomUUID().toString();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        when(optionsService.getUserAttributeSelectionsForUser(any(), any()))
                .thenReturn(Collections.emptySet());

        UserSelections result = userMgmtService.getUserSelections(token, currentUser, null, appRefId, userId);

        assertEquals("E2open-to-INTTRA-admin-workflow", result.getSelections().get(0).getWorkflowId());
    }

    @Test
    @DisplayName("isAdminUser - with COMPANY_USER_ADMIN role - should return true")
    void isAdminUser_withCompanyUserAdminRole_shouldReturnTrue() {
        User user = createTestUser(userId, 1000, "E2OPEN");
        user.setUserId(100);
        user.setLegacyRoles(new HashSet<>(Arrays.asList("COMPANY_USER_ADMIN")));
        String appRefId = UUID.randomUUID().toString();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        when(optionsService.getUserAttributeSelectionsForUser(any(), any()))
                .thenReturn(Collections.emptySet());

        UserSelections result = userMgmtService.getUserSelections(token, currentUser, null, appRefId, userId);

        assertEquals("E2open-to-INTTRA-admin-workflow", result.getSelections().get(0).getWorkflowId());
    }

    @Test
    @DisplayName("isAdminUser - with regular user role - should return false")
    void isAdminUser_withRegularUserRole_shouldReturnFalse() {
        User user = createTestUser(userId, 1000, "E2OPEN");
        user.setUserId(100);
        user.setRoles(new HashSet<>(Arrays.asList("REGULAR_USER")));
        String appRefId = UUID.randomUUID().toString();

        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        when(optionsService.getUserAttributeSelectionsForUser(any(), any()))
                .thenReturn(Collections.emptySet());

        UserSelections result = userMgmtService.getUserSelections(token, currentUser, null, appRefId, userId);

        assertEquals("E2open-to-INTTRA-user-workflow", result.getSelections().get(0).getWorkflowId());
    }

    @Test
    @DisplayName("createdByUMS - with E2OPEN provider - should return true")
    void createdByUMS_withE2OpenProvider_shouldReturnTrue() {
        User user = createTestUser("user@test.com", 1000, "E2OPEN");
        
        when(userClient.getAllUsersForCompanyId(eq(token), eq(1000)))
                .thenReturn(Collections.singletonList(user));

        Users result = userMgmtService.getAllManagedUsers(token, currentUser, null);

        assertTrue(result.getUsers().contains("user@test.com"));
    }

    @Test
    @DisplayName("createdByUMS - with e2open lowercase provider - should return true")
    void createdByUMS_withE2OpenLowercaseProvider_shouldReturnTrue() {
        User user = createTestUser("user@test.com", 1000, "e2open");
        
        when(userClient.getAllUsersForCompanyId(eq(token), eq(1000)))
                .thenReturn(Collections.singletonList(user));

        Users result = userMgmtService.getAllManagedUsers(token, currentUser, null);

        assertTrue(result.getUsers().contains("user@test.com"));
    }

    @Test
    @DisplayName("createdByUMS - with non-E2OPEN provider - should return false")
    void createdByUMS_withNonE2OpenProvider_shouldReturnFalse() {
        User user = createTestUser("user@test.com", 1000, "OKTA");
        
        when(userClient.getAllUsersForCompanyId(eq(token), eq(1000)))
                .thenReturn(Collections.singletonList(user));

        Users result = userMgmtService.getAllManagedUsers(token, currentUser, null);

        assertFalse(result.getUsers().contains("user@test.com"));
    }

    @Test
    @DisplayName("getPrimaryCompanyIdFromUserProvisioningRequest - with invalid format - should throw RuntimeException")
    void getPrimaryCompanyIdFromUserProvisioningRequest_withInvalidFormat_shouldThrowRuntimeException() {
        InttraPrincipal principal = createTestPrincipal();
        UserProvisioningRequest request = createUserProvisioningRequestWithInvalidPrimary();

        when(userClient.getUserRolesForCompany(anyString(), anyString()))
                .thenReturn(createTestUserRoles());

        assertThrows(RuntimeException.class, () ->
                userMgmtService.addUser(principal, token, currentUser, null, false, userId, request)
        );
    }

    @Test
    @DisplayName("getLinkedCompaniesFromUserProvisioningRequest - with invalid format - should throw RuntimeException")
    void getLinkedCompaniesFromUserProvisioningRequest_withInvalidFormat_shouldThrowRuntimeException() {
        InttraPrincipal principal = createTestPrincipal();
        UserProvisioningRequest request = createUserProvisioningRequestWithInvalidSecondary();
        User createdUser = createTestUser(userId, 1000, "E2OPEN");

        when(userClient.getUserRolesForCompany(anyString(), anyString()))
                .thenReturn(createTestUserRoles());
        when(optionsService.getAllOptionsForAttributeId(anyString(), any(), anyString()))
                .thenReturn(Collections.emptySet());

        assertThrows(RuntimeException.class, () ->
                userMgmtService.addUser(principal, token, currentUser, null, false, userId, request)
        );
    }

    @Test
    @DisplayName("getOptionValues - with ALL_ENTITIES - should expand to all options")
    void getOptionValues_withAllEntities_shouldExpandToAllOptions() {
        InttraPrincipal principal = createTestPrincipal();
        UserProvisioningRequest request = createUserProvisioningRequestWithAllEntities();
        User createdUser = createTestUser(userId, 1000, "E2OPEN");
        createdUser.setUserOfacStatus(OfacStatusType.USER_APPROVED.name());

        Set<Option> allOptions = new HashSet<>();
        allOptions.add(Option.builder().id("2000").name("Company 2000").build());
        allOptions.add(Option.builder().id("3000").name("Company 3000").build());

        when(mercuryUserService.createSSOUser(eq(principal), any(User.class), eq(token)))
                .thenReturn(createdUser);
        when(userClient.getUserRolesForCompany(anyString(), anyString()))
                .thenReturn(createTestUserRoles());
        when(optionsService.getAllOptionsForAttributeId(eq(token), any(), eq("secondaryCompany")))
                .thenReturn(allOptions);

        userMgmtService.addUser(principal, token, currentUser, null, false, userId, request);

        verify(optionsService, times(1)).getAllOptionsForAttributeId(eq(token), any(), eq("secondaryCompany"));
    }

    @Test
    @DisplayName("validateAndGetUser - with user having zero companyId - should throw NotFoundException")
    void validateAndGetUser_withUserHavingZeroCompanyId_shouldThrowNotFoundException() {
        User user = createTestUser(userId, 0, "E2OPEN");
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);

        assertThrows(NotFoundException.class, () ->
                userMgmtService.getUserSelections(token, currentUser, null, UUID.randomUUID().toString(), userId)
        );
    }

    @Test
    @DisplayName("validateAndGetUser - with null companyId - should throw NotFoundException")
    void validateAndGetUser_withNullCompanyId_shouldThrowNotFoundException() {
        User user = User.builder()
                .loginName(userId)
                .userId(100)
                .idpProvider("E2OPEN")
                .build();
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);

        assertThrows(NotFoundException.class, () ->
                userMgmtService.getUserSelections(token, currentUser, null, UUID.randomUUID().toString(), userId)
        );
    }

    @Test
    @DisplayName("getPrimaryCompanyIdFromUserSelection - with missing primary company - should throw BadRequestException")
    void getPrimaryCompanyIdFromUserSelection_withMissingPrimaryCompany_shouldThrowBadRequestException() {
        InttraPrincipal principal = createTestPrincipal();
        User currentUserObj = createTestUser(userId, 1000, "E2OPEN");
        
        ProvisioningModificationRequest request = createModificationRequestWithoutPrimary();
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(currentUserObj);

        assertThrows(BadRequestException.class, () ->
                userMgmtService.modifySelection(token, currentUser, null, false, userId, principal, request)
        );
    }

    @Test
    @DisplayName("getLinkedCompaniesFromUserSelection - with invalid format - should throw BadRequestException")
    void getLinkedCompaniesFromUserSelection_withInvalidFormat_shouldThrowBadRequestException() {
        InttraPrincipal principal = createTestPrincipal();
        User currentUserObj = createTestUser(userId, 1000, "E2OPEN");
        
        ProvisioningModificationRequest request = createModificationRequestWithInvalidSecondary();
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(currentUserObj);
        when(userClient.getUserRolesForCompany(anyString(), anyString()))
                .thenReturn(createTestUserRoles());

        assertThrows(BadRequestException.class, () ->
                userMgmtService.modifySelection(token, currentUser, null, false, userId, principal, request)
        );
    }

    @Test
    @DisplayName("getUserRolesFromUserSelection - with empty roles - should add default roles")
    void getUserRolesFromUserSelection_withEmptyRoles_shouldAddDefaultRoles() {
        InttraPrincipal principal = createTestPrincipal();
        User currentUserObj = createTestUser(userId, 1000, "E2OPEN");
        currentUserObj.setUserId(100);
        
        ProvisioningModificationRequest request = createModificationRequestWithoutRoles();
        
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(currentUserObj);
        when(userClient.getUserRolesForCompany(eq(token), anyString()))
                .thenReturn(createTestUserRolesWithDefaults());
        when(mercuryUserService.updateUser(any(), anyInt(), any())).thenReturn(currentUserObj);

        userMgmtService.modifySelection(token, currentUser, null, false, userId, principal, request);

        verify(mercuryUserService, times(1)).updateUser(eq(principal), eq(100), any(User.class));
    }

    @Test
    @DisplayName("getInttraUser - separates network and legacy roles correctly")
    void getInttraUser_separatesNetworkAndLegacyRolesCorrectly() {
        InttraPrincipal principal = createTestPrincipal();
        UserProvisioningRequest request = createUserProvisioningRequestWithMixedRoles();
        User createdUser = createTestUser(userId, 1000, "E2OPEN");
        createdUser.setUserOfacStatus(OfacStatusType.USER_APPROVED.name());

        when(mercuryUserService.createSSOUser(eq(principal), any(User.class), eq(token)))
                .thenReturn(createdUser);
        when(userClient.getUserRolesForCompany(anyString(), anyString()))
                .thenReturn(createTestUserRolesWithMixedTypes());

        userMgmtService.addUser(principal, token, currentUser, null, false, userId, request);

        verify(mercuryUserService, times(1)).createSSOUser(eq(principal), any(User.class), eq(token));
    }

    @Test
    @DisplayName("getAllGlvParticipantCompanyId - returns all active GLV participants")
    void getAllGlvParticipantCompanyId_returnsAllActiveGlvParticipants() {
        when(networkParticipantService.getAllActiveGLVParticipants())
                .thenReturn(Arrays.asList(
                        GLVParticipantModule.builder().inttraCompanyId("1000").build(),
                        GLVParticipantModule.builder().inttraCompanyId("2000").build(),
                        GLVParticipantModule.builder().inttraCompanyId("3000").build()
                ));

        when(userClient.getAllUsersForCompanyId(eq(token), anyInt()))
                .thenReturn(Collections.emptyList());

        Users result = userMgmtService.getAllManagedUsers(token, currentUser, null);

        verify(networkParticipantService, times(1)).getAllActiveGLVParticipants();
        verify(userClient, times(3)).getAllUsersForCompanyId(anyString(), anyInt());
    }

    // ==================== Helper Methods ====================

    private User createTestUser(String loginName, Integer companyId, String idpProvider) {
        return User.builder()
                .loginName(loginName)
                .companyId(companyId)
                .idpProvider(idpProvider)
                .userId(100)
                .firstName("Test")
                .surName("User")
                .emailAddress(loginName)
                .preferredLanguage("en")
                .build();
    }

    private InttraPrincipal createTestPrincipal() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId(currentUser);
        principal.setRoles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")));
        return principal;
    }

    private UserProvisioningRequest createUserProvisioningRequest() {
        UmsUser umsUser = new UmsUser();
        umsUser.setFirstName("Test");
        umsUser.setLastName("User");
        umsUser.setEmail(userId);
        umsUser.setPreferredLocale("en");

        Set<AttributeSelection> attributes = new HashSet<>();
        attributes.add(AttributeSelection.builder()
                .attributeId("primaryCompany")
                .options(new HashSet<>(Arrays.asList("1000")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("secondaryCompany")
                .options(new HashSet<>(Arrays.asList("2000")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("role")
                .options(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .build());

        Selection selection = Selection.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId("E2open-to-INTTRA-user-workflow")
                .attributes(attributes)
                .build();

        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setUser(umsUser);
        request.setSelections(Collections.singletonList(selection));
        return request;
    }

    private UserProvisioningRequest createUserProvisioningRequestForUpdate() {
        UmsUser umsUser = new UmsUser();
        umsUser.setFirstName("Updated");
        umsUser.setLastName("User");
        umsUser.setEmail(userId);
        umsUser.setPreferredLocale("en");

        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setUser(umsUser);
        return request;
    }

    private UserProvisioningRequest createUserProvisioningRequestWithInvalidPrimary() {
        UmsUser umsUser = new UmsUser();
        umsUser.setFirstName("Test");
        umsUser.setLastName("User");
        umsUser.setEmail(userId);

        Set<AttributeSelection> attributes = new HashSet<>();
        attributes.add(AttributeSelection.builder()
                .attributeId("primaryCompany")
                .options(new HashSet<>(Arrays.asList("invalid")))
                .build());

        Selection selection = Selection.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId("E2open-to-INTTRA-user-workflow")
                .attributes(attributes)
                .build();

        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setUser(umsUser);
        request.setSelections(Collections.singletonList(selection));
        return request;
    }

    private UserProvisioningRequest createUserProvisioningRequestWithInvalidSecondary() {
        UmsUser umsUser = new UmsUser();
        umsUser.setFirstName("Test");
        umsUser.setLastName("User");
        umsUser.setEmail(userId);

        Set<AttributeSelection> attributes = new HashSet<>();
        attributes.add(AttributeSelection.builder()
                .attributeId("primaryCompany")
                .options(new HashSet<>(Arrays.asList("1000")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("secondaryCompany")
                .options(new HashSet<>(Arrays.asList("invalid")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("role")
                .options(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .build());

        Selection selection = Selection.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId("E2open-to-INTTRA-user-workflow")
                .attributes(attributes)
                .build();

        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setUser(umsUser);
        request.setSelections(Collections.singletonList(selection));
        return request;
    }

    private UserProvisioningRequest createUserProvisioningRequestWithAllEntities() {
        UmsUser umsUser = new UmsUser();
        umsUser.setFirstName("Test");
        umsUser.setLastName("User");
        umsUser.setEmail(userId);

        Set<AttributeSelection> attributes = new HashSet<>();
        attributes.add(AttributeSelection.builder()
                .attributeId("primaryCompany")
                .options(new HashSet<>(Arrays.asList("1000")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("secondaryCompany")
                .options(new HashSet<>(Arrays.asList("ALL_ENTITIES")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("role")
                .options(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .build());

        Selection selection = Selection.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId("E2open-to-INTTRA-user-workflow")
                .attributes(attributes)
                .build();

        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setUser(umsUser);
        request.setSelections(Collections.singletonList(selection));
        return request;
    }

    private UserProvisioningRequest createUserProvisioningRequestWithMixedRoles() {
        UmsUser umsUser = new UmsUser();
        umsUser.setFirstName("Test");
        umsUser.setLastName("User");
        umsUser.setEmail(userId);

        Set<AttributeSelection> attributes = new HashSet<>();
        attributes.add(AttributeSelection.builder()
                .attributeId("primaryCompany")
                .options(new HashSet<>(Arrays.asList("1000")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("role")
                .options(new HashSet<>(Arrays.asList("NETWORK_USER", "LEGACY_ROLE")))
                .build());

        Selection selection = Selection.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId("E2open-to-INTTRA-user-workflow")
                .attributes(attributes)
                .build();

        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setUser(umsUser);
        request.setSelections(Collections.singletonList(selection));
        return request;
    }

    private ProvisioningRequest createProvisioningRequest() {
        Set<AttributeSelection> attributes = new HashSet<>();
        attributes.add(AttributeSelection.builder()
                .attributeId("primaryCompany")
                .options(new HashSet<>(Arrays.asList("1000")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("secondaryCompany")
                .options(new HashSet<>(Arrays.asList("2000")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("role")
                .options(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .build());

        Selection selection = Selection.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId("E2open-to-INTTRA-user-workflow")
                .attributes(attributes)
                .build();

        ProvisioningRequest request = new ProvisioningRequest();
        request.setSelections(Collections.singletonList(selection));
        return request;
    }

    private ProvisioningRequest createProvisioningRequestWithoutPrimary() {
        Set<AttributeSelection> attributes = new HashSet<>();
        attributes.add(AttributeSelection.builder()
                .attributeId("secondaryCompany")
                .options(new HashSet<>(Arrays.asList("2000")))
                .build());
        attributes.add(AttributeSelection.builder()
                .attributeId("role")
                .options(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .build());

        Selection selection = Selection.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId("E2open-to-INTTRA-user-workflow")
                .attributes(attributes)
                .build();

        ProvisioningRequest request = new ProvisioningRequest();
        request.setSelections(Collections.singletonList(selection));
        return request;
    }

    private ProvisioningModificationRequest createModificationRequest() {
        UserSelection userSelection = createUserSelection("1000", "2000", "NETWORK_USER");
        
        ProvisioningModificationRequest request = new ProvisioningModificationRequest();
        request.setNewSelections(Collections.singletonList(userSelection));
        return request;
    }

    private ProvisioningModificationRequest createModificationRequestWithDifferentPrimary() {
        UserSelection userSelection = createUserSelection("2000", "3000", "NETWORK_USER");
        
        ProvisioningModificationRequest request = new ProvisioningModificationRequest();
        request.setNewSelections(Collections.singletonList(userSelection));
        return request;
    }

    private ProvisioningModificationRequest createModificationRequestWithoutPrimary() {
        UserSelection userSelection = new UserSelection();
        userSelection.setAttributes(Collections.emptySet());
        
        ProvisioningModificationRequest request = new ProvisioningModificationRequest();
        request.setNewSelections(Collections.singletonList(userSelection));
        return request;
    }

    private ProvisioningModificationRequest createModificationRequestWithInvalidSecondary() {
        UserSelection userSelection = createUserSelectionWithInvalidSecondary();
        
        ProvisioningModificationRequest request = new ProvisioningModificationRequest();
        request.setNewSelections(Collections.singletonList(userSelection));
        return request;
    }

    private ProvisioningModificationRequest createModificationRequestWithoutRoles() {
        UserSelection userSelection = createUserSelectionWithoutRoles();
        
        ProvisioningModificationRequest request = new ProvisioningModificationRequest();
        request.setNewSelections(Collections.singletonList(userSelection));
        return request;
    }

    private UserSelection createUserSelection(String primaryCompany, String secondaryCompany, String role) {
        Set<UserAttributeSelection> attributes = new HashSet<>();
        
        attributes.add(UserAttributeSelection.builder()
                .attributeId("primaryCompany")
                .options(Collections.singleton(Option.builder().id(primaryCompany).name("Company " + primaryCompany).build()))
                .build());
        
        attributes.add(UserAttributeSelection.builder()
                .attributeId("secondaryCompany")
                .options(Collections.singleton(Option.builder().id(secondaryCompany).name("Company " + secondaryCompany).build()))
                .build());
        
        attributes.add(UserAttributeSelection.builder()
                .attributeId("role")
                .options(Collections.singleton(Option.builder().id(role).name(role).build()))
                .build());

        UserSelection selection = new UserSelection();
        selection.setAttributes(attributes);
        return selection;
    }

    private UserSelection createUserSelectionWithInvalidSecondary() {
        Set<UserAttributeSelection> attributes = new HashSet<>();
        
        attributes.add(UserAttributeSelection.builder()
                .attributeId("primaryCompany")
                .options(Collections.singleton(Option.builder().id("1000").name("Company 1000").build()))
                .build());
        
        attributes.add(UserAttributeSelection.builder()
                .attributeId("secondaryCompany")
                .options(Collections.singleton(Option.builder().id("invalid").name("Invalid Company").build()))
                .build());

        UserSelection selection = new UserSelection();
        selection.setAttributes(attributes);
        return selection;
    }

    private UserSelection createUserSelectionWithoutRoles() {
        Set<UserAttributeSelection> attributes = new HashSet<>();
        
        attributes.add(UserAttributeSelection.builder()
                .attributeId("primaryCompany")
                .options(Collections.singleton(Option.builder().id("1000").name("Company 1000").build()))
                .build());

        UserSelection selection = new UserSelection();
        selection.setAttributes(attributes);
        return selection;
    }

    private List<UserRole> createTestUserRoles() {
        List<UserRole> roles = new ArrayList<>();
        roles.add(createUserRole("NETWORK_USER", "new"));
        roles.add(createUserRole("OCEANSCHEDULE_USER", "new"));
        return roles;
    }

    private List<UserRole> createTestUserRolesWithDefaults() {
        List<UserRole> roles = new ArrayList<>();
        roles.add(createUserRole("NETWORK_USER", "new"));
        roles.add(createUserRole("OCEANSCHEDULE_USER", "new"));
        return roles;
    }

    private List<UserRole> createTestUserRolesWithMixedTypes() {
        List<UserRole> roles = new ArrayList<>();
        roles.add(createUserRole("NETWORK_USER", "new"));
        roles.add(createUserRole("OCEANSCHEDULE_USER", "new"));
        roles.add(createUserRole("LEGACY_ROLE", "legacy"));
        return roles;
    }

    private UserRole createUserRole(String role, String type) {
        UserRole userRole = new UserRole();
        userRole.setRole(role);
        userRole.setType(type);
        return userRole;
    }
}
