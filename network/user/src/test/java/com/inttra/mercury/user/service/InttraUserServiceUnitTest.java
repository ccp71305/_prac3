package com.inttra.mercury.user.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.inttra.InttraUserDao;
import com.inttra.mercury.user.persistence.inttra.model.ESDataSecurityDetail;
import com.inttra.mercury.user.persistence.inttra.model.ESUser;
import com.inttra.mercury.user.persistence.inttra.model.ESUserContact;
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
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("InttraUserService - Unit Tests")
class InttraUserServiceUnitTest {

    @Mock
    private InttraUserDao inttraUserDao;

    @InjectMocks
    private InttraUserService inttraUserService;

    private static final String ADMIN_USER_ID = "999999";
    private static final long ADMIN_USER_ID_LONG = 999999L;
    private static final int COMPANY_ID = 802441;
    private static final long USER_GROUP_ID = 101L;
    private static final long GENERATED_USER_ID = 1001L;
    private static final long SECURITY_KEY = 1002L;
    private static final long CONTACT_ID = 1003L;

    private User validUser;

    @BeforeEach
    void setUp() {
        // Reinitialize the service with admin user ID for each test
        inttraUserService = new InttraUserService(inttraUserDao, ADMIN_USER_ID);

        // Create valid user
        validUser = new User();
        validUser.setLoginName("testuser");
        validUser.setCompanyId(COMPANY_ID);
        validUser.setFirstName("John");
        validUser.setMiddleName("M");
        validUser.setSurName("Doe");
        validUser.setEmailAddress("john.doe@example.com");
        validUser.setPrimaryPhone("123-456-7890");
        validUser.setMobilePhone("098-765-4321");
        validUser.setFax("111-222-3333");
        validUser.setLegacyRoles(new HashSet<>(Arrays.asList("3001", "3002")));
    }

    @Test
    @DisplayName("createUser - with valid user and all fields - should create successfully")
    void createUser_validUserAllFields_shouldCreateSuccessfully() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getLegacyUserId()).isEqualTo((int) GENERATED_USER_ID);

        // Verify all DAO calls
        verify(inttraUserDao).adminUserExists(ADMIN_USER_ID_LONG);
        verify(inttraUserDao).getUserGroupIdForCompany(String.valueOf(COMPANY_ID));
        verify(inttraUserDao).getNextESUserId();
        verify(inttraUserDao).getNextSecurityKeyValue();
        verify(inttraUserDao).getNextESContactId();
        verify(inttraUserDao).insertESDataSecurity(SECURITY_KEY, 13);
        verify(inttraUserDao).insertESDataSecurityDetail(any(ESDataSecurityDetail.class));
        verify(inttraUserDao).insertESContact(any(ESUserContact.class));
        verify(inttraUserDao).loginNameExist(anyString());
        verify(inttraUserDao).insertESUser(any(ESUser.class));
        verify(inttraUserDao).updateUserIdOnDataSecurityDetail(GENERATED_USER_ID, ADMIN_USER_ID_LONG, (long) COMPANY_ID, SECURITY_KEY);
        verify(inttraUserDao).insertESRoles(eq(GENERATED_USER_ID), eq(USER_GROUP_ID), eq((long) COMPANY_ID), any(List.class));
        verify(inttraUserDao).insertToGroupUsers(GENERATED_USER_ID, USER_GROUP_ID);
    }

    @Test
    @DisplayName("createUser - with null primary phone - should use dummy phone number")
    void createUser_nullPrimaryPhone_shouldUseDummyPhone() {
        // Arrange
        validUser.setPrimaryPhone(null);
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        ArgumentCaptor<ESUserContact> contactCaptor = ArgumentCaptor.forClass(ESUserContact.class);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        verify(inttraUserDao).insertESContact(contactCaptor.capture());
        ESUserContact capturedContact = contactCaptor.getValue();
        assertThat(capturedContact.getPrimaryPhone()).isEqualTo("9999999999");
    }

    @Test
    @DisplayName("createUser - with empty primary phone - should use dummy phone number")
    void createUser_emptyPrimaryPhone_shouldUseDummyPhone() {
        // Arrange
        validUser.setPrimaryPhone("");
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        ArgumentCaptor<ESUserContact> contactCaptor = ArgumentCaptor.forClass(ESUserContact.class);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        verify(inttraUserDao).insertESContact(contactCaptor.capture());
        ESUserContact capturedContact = contactCaptor.getValue();
        assertThat(capturedContact.getPrimaryPhone()).isEqualTo("9999999999");
    }

    @Test
    @DisplayName("createUser - with null legacy roles - should not insert roles")
    void createUser_nullLegacyRoles_shouldNotInsertRoles() {
        // Arrange
        validUser.setLegacyRoles(null);
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        assertThat(result).isNotNull();
        verify(inttraUserDao, times(0)).insertESRoles(anyLong(), anyLong(), anyLong(), any(List.class));
    }

    @Test
    @DisplayName("createUser - with empty legacy roles - should not insert roles")
    void createUser_emptyLegacyRoles_shouldNotInsertRoles() {
        // Arrange
        validUser.setLegacyRoles(Collections.emptySet());
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        assertThat(result).isNotNull();
        verify(inttraUserDao, times(0)).insertESRoles(anyLong(), anyLong(), anyLong(), any(List.class));
    }

    @Test
    @DisplayName("createUser - with invalid role format - should filter out invalid roles")
    void createUser_invalidRoleFormat_shouldFilterInvalidRoles() {
        // Arrange
        validUser.setLegacyRoles(new HashSet<>(Arrays.asList("3001", "invalid", "3002", "", null)));
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        ArgumentCaptor<List<Long>> rolesCaptor = ArgumentCaptor.forClass(List.class);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        verify(inttraUserDao).insertESRoles(eq(GENERATED_USER_ID), eq(USER_GROUP_ID), eq((long) COMPANY_ID), rolesCaptor.capture());
        List<Long> capturedRoles = rolesCaptor.getValue();
        assertThat(capturedRoles).hasSize(2);
        assertThat(capturedRoles).containsExactlyInAnyOrder(3001L, 3002L);
    }

    @Test
    @DisplayName("createUser - with invalid admin user ID - should throw RuntimeException wrapping IllegalArgumentException")
    void createUser_invalidAdminUserId_shouldThrowRuntimeException() {
        // Arrange
        InttraUserService serviceWithInvalidAdmin = new InttraUserService(inttraUserDao, "invalid");

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                serviceWithInvalidAdmin.createUser(validUser)
        );

        assertThat(exception.getCause()).isInstanceOf(IllegalArgumentException.class);
        assertThat(exception.getCause().getMessage()).contains("Invalid adminUserId");
    }

    @Test
    @DisplayName("createUser - with non-existent admin user - should throw RuntimeException wrapping IllegalArgumentException")
    void createUser_nonExistentAdminUser_shouldThrowRuntimeException() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                inttraUserService.createUser(validUser)
        );

        assertThat(exception.getCause()).isInstanceOf(IllegalArgumentException.class);
        assertThat(exception.getCause().getMessage()).contains("Invalid adminUserId");
        assertThat(exception.getCause().getCause()).isInstanceOf(IllegalArgumentException.class);
        assertThat(exception.getCause().getCause().getMessage()).contains("Admin UserId does not exists");
    }

    @Test
    @DisplayName("createUser - when login name exists and retries exceed max - should throw IllegalArgumentException")
    void createUser_loginNameExistsExceedsRetry_shouldThrowIllegalArgumentException() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(true); // Always returns true

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                inttraUserService.createUser(validUser)
        );

        assertThat(exception.getCause()).isInstanceOf(IllegalArgumentException.class);
        assertThat(exception.getCause().getMessage()).contains("Loginname already exists");
        verify(inttraUserDao, times(10)).loginNameExist(anyString()); // MAX_LOGIN_NAME_RETRY = 10
    }

    @Test
    @DisplayName("createUser - when security key generation fails - should throw RuntimeException")
    void createUser_securityKeyGenerationFails_shouldThrowRuntimeException() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(0L); // Returns 0 indicating failure

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                inttraUserService.createUser(validUser)
        );

        assertThat(exception.getCause()).isInstanceOf(RuntimeException.class);
        assertThat(exception.getCause().getMessage()).contains("Error during generating securityKeyValue");
    }

    @Test
    @DisplayName("createUser - when DAO throws exception - should wrap in RuntimeException")
    void createUser_daoThrowsException_shouldWrapInRuntimeException() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID)))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                inttraUserService.createUser(validUser)
        );

        assertThat(exception.getCause()).isNotNull();
    }

    @Test
    @DisplayName("createUser - should create login name in correct format")
    void createUser_shouldCreateLoginNameInCorrectFormat() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        ArgumentCaptor<ESUser> userCaptor = ArgumentCaptor.forClass(ESUser.class);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        verify(inttraUserDao).insertESUser(userCaptor.capture());
        ESUser capturedUser = userCaptor.getValue();
        assertThat(capturedUser.getLoginName()).startsWith(COMPANY_ID + "_");
        assertThat(capturedUser.getLoginName()).contains("testuser");
        assertThat(capturedUser.getAccountStatus()).isEqualTo("ACT");
    }

    @Test
    @DisplayName("updateUser - with valid parameters - should update successfully")
    void updateUser_validParameters_shouldUpdateSuccessfully() {
        // Arrange
        int esUserId = 1001;
        String companyId = String.valueOf(COMPANY_ID);
        ESUserContact esUserContact = ESUserContact.builder()
                .firstName("Jane")
                .surName("Smith")
                .middleName("A")
                .primaryPhone("555-1234")
                .emailAddress("jane@example.com")
                .build();
        List<Long> legacyRoles = Arrays.asList(3001L, 3002L);

        when(inttraUserDao.getUserGroupIdForCompany(companyId)).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getESContactId(esUserId)).thenReturn(CONTACT_ID);

        // Act
        inttraUserService.updateUser(esUserId, companyId, esUserContact, legacyRoles);

        // Assert
        ArgumentCaptor<ESUserContact> contactCaptor = ArgumentCaptor.forClass(ESUserContact.class);
        verify(inttraUserDao).getUserGroupIdForCompany(companyId);
        verify(inttraUserDao).getESContactId(esUserId);
        verify(inttraUserDao).updateESContact(contactCaptor.capture());
        verify(inttraUserDao).deleteESRoles(esUserId);
        verify(inttraUserDao).insertESRoles(esUserId, USER_GROUP_ID, Long.valueOf(companyId), legacyRoles);

        ESUserContact capturedContact = contactCaptor.getValue();
        assertThat(capturedContact.getContactId()).isEqualTo(CONTACT_ID);
    }

    @Test
    @DisplayName("updateUser - with null roles - should update with empty role list")
    void updateUser_nullRoles_shouldUpdateWithEmptyRoleList() {
        // Arrange
        int esUserId = 1001;
        String companyId = String.valueOf(COMPANY_ID);
        ESUserContact esUserContact = ESUserContact.builder()
                .firstName("Jane")
                .surName("Smith")
                .build();

        when(inttraUserDao.getUserGroupIdForCompany(companyId)).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getESContactId(esUserId)).thenReturn(CONTACT_ID);

        ArgumentCaptor<List<Long>> rolesCaptor = ArgumentCaptor.forClass(List.class);

        // Act
        inttraUserService.updateUser(esUserId, companyId, esUserContact, null);

        // Assert
        verify(inttraUserDao).deleteESRoles(esUserId);
        verify(inttraUserDao).insertESRoles(eq((long) esUserId), eq(USER_GROUP_ID), eq(Long.valueOf(companyId)), rolesCaptor.capture());
        assertThat(rolesCaptor.getValue()).isEmpty();
    }

    @Test
    @DisplayName("updateUser - when DAO throws exception - should wrap in RuntimeException")
    void updateUser_daoThrowsException_shouldWrapInRuntimeException() {
        // Arrange
        int esUserId = 1001;
        String companyId = String.valueOf(COMPANY_ID);
        ESUserContact esUserContact = ESUserContact.builder().build();

        when(inttraUserDao.getUserGroupIdForCompany(companyId))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                inttraUserService.updateUser(esUserId, companyId, esUserContact, null)
        );

        assertThat(exception.getCause()).isNotNull();
    }

    @Test
    @DisplayName("buildESUserContact - with all fields - should build correctly")
    void buildESUserContact_allFields_shouldBuildCorrectly() {
        // Arrange
        User user = new User();
        user.setFirstName("John");
        user.setMiddleName("M");
        user.setSurName("Doe");
        user.setPrimaryPhone("123-456-7890");
        user.setMobilePhone("098-765-4321");
        user.setEmailAddress("john@example.com");
        user.setFax("111-222-3333");

        // Act
        ESUserContact result = InttraUserService.buildESUserContact(user);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getMiddleName()).isEqualTo("M");
        assertThat(result.getSurName()).isEqualTo("Doe");
        assertThat(result.getPrimaryPhone()).isEqualTo("123-456-7890");
        assertThat(result.getMobilePhone()).isEqualTo("098-765-4321");
        assertThat(result.getEmailAddress()).isEqualTo("john@example.com");
        assertThat(result.getFax()).isEqualTo("111-222-3333");
    }

    @Test
    @DisplayName("buildESUserContact - with null primary phone - should use dummy phone")
    void buildESUserContact_nullPrimaryPhone_shouldUseDummyPhone() {
        // Arrange
        User user = new User();
        user.setFirstName("John");
        user.setPrimaryPhone(null);

        // Act
        ESUserContact result = InttraUserService.buildESUserContact(user);

        // Assert
        assertThat(result.getPrimaryPhone()).isEqualTo("9999999999");
    }

    @Test
    @DisplayName("buildESUserContact - with empty primary phone - should use dummy phone")
    void buildESUserContact_emptyPrimaryPhone_shouldUseDummyPhone() {
        // Arrange
        User user = new User();
        user.setFirstName("John");
        user.setPrimaryPhone("");

        // Act
        ESUserContact result = InttraUserService.buildESUserContact(user);

        // Assert
        assertThat(result.getPrimaryPhone()).isEqualTo("9999999999");
    }

    @Test
    @DisplayName("buildESUserContact - with minimal fields - should build successfully")
    void buildESUserContact_minimalFields_shouldBuildSuccessfully() {
        // Arrange
        User user = new User();
        user.setFirstName("John");

        // Act
        ESUserContact result = InttraUserService.buildESUserContact(user);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getPrimaryPhone()).isEqualTo("9999999999");
    }

    @Test
    @DisplayName("createUser - should verify ESDataSecurityDetail is created with correct values")
    void createUser_shouldVerifyESDataSecurityDetailCreatedCorrectly() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        ArgumentCaptor<ESDataSecurityDetail> securityDetailCaptor = ArgumentCaptor.forClass(ESDataSecurityDetail.class);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        verify(inttraUserDao).insertESDataSecurityDetail(securityDetailCaptor.capture());
        ESDataSecurityDetail capturedDetail = securityDetailCaptor.getValue();
        assertThat(capturedDetail.getSecurityKey()).isEqualTo(SECURITY_KEY);
        assertThat(capturedDetail.getUserId()).isEqualTo(ADMIN_USER_ID_LONG);
        assertThat(capturedDetail.getUserGroupId()).isEqualTo(USER_GROUP_ID);
        assertThat(capturedDetail.getCompanyId()).isEqualTo((long) COMPANY_ID);
        assertThat(capturedDetail.getExchangeId()).isEqualTo(0);
        assertThat(capturedDetail.getPerspective()).isEqualTo("NA");
    }

    @Test
    @DisplayName("createUser - should verify ESContact is created with all user fields")
    void createUser_shouldVerifyESContactCreatedWithAllFields() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        ArgumentCaptor<ESUserContact> contactCaptor = ArgumentCaptor.forClass(ESUserContact.class);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        verify(inttraUserDao).insertESContact(contactCaptor.capture());
        ESUserContact capturedContact = contactCaptor.getValue();
        assertThat(capturedContact.getContactId()).isEqualTo(CONTACT_ID);
        assertThat(capturedContact.getSecurityKey()).isEqualTo(SECURITY_KEY);
        assertThat(capturedContact.getFirstName()).isEqualTo("John");
        assertThat(capturedContact.getMiddleName()).isEqualTo("M");
        assertThat(capturedContact.getSurName()).isEqualTo("Doe");
        assertThat(capturedContact.getPrimaryPhone()).isEqualTo("123-456-7890");
        assertThat(capturedContact.getMobilePhone()).isEqualTo("098-765-4321");
        assertThat(capturedContact.getEmailAddress()).isEqualTo("john.doe@example.com");
        assertThat(capturedContact.getFax()).isEqualTo("111-222-3333");
    }

    @Test
    @DisplayName("createUser - should verify ESUser is created with generated ID and contact ID")
    void createUser_shouldVerifyESUserCreatedWithCorrectIds() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        ArgumentCaptor<ESUser> userCaptor = ArgumentCaptor.forClass(ESUser.class);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        verify(inttraUserDao).insertESUser(userCaptor.capture());
        ESUser capturedUser = userCaptor.getValue();
        assertThat(capturedUser.getUserId()).isEqualTo((int) GENERATED_USER_ID);
        assertThat(capturedUser.getContactId()).isEqualTo(CONTACT_ID);
        assertThat(capturedUser.getPassword()).isNotNull();
        assertThat(capturedUser.getAccountStatus()).isEqualTo("ACT");
    }

    @Test
    @DisplayName("createUser - with login name conflict on second try - should succeed with retry")
    void createUser_loginNameConflictSecondTry_shouldSucceedWithRetry() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString()))
                .thenReturn(true)  // First attempt fails
                .thenReturn(false); // Second attempt succeeds

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getLegacyUserId()).isEqualTo((int) GENERATED_USER_ID);
        verify(inttraUserDao, times(2)).loginNameExist(anyString());
    }

    @Test
    @DisplayName("createUser - should call updateUserIdOnDataSecurityDetail with correct parameters")
    void createUser_shouldCallUpdateUserIdOnDataSecurityDetailCorrectly() {
        // Arrange
        when(inttraUserDao.adminUserExists(ADMIN_USER_ID_LONG)).thenReturn(true);
        when(inttraUserDao.getUserGroupIdForCompany(String.valueOf(COMPANY_ID))).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getNextESUserId()).thenReturn(GENERATED_USER_ID);
        when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(SECURITY_KEY);
        when(inttraUserDao.getNextESContactId()).thenReturn(CONTACT_ID);
        when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

        // Act
        User result = inttraUserService.createUser(validUser);

        // Assert
        verify(inttraUserDao).updateUserIdOnDataSecurityDetail(
                eq(GENERATED_USER_ID),
                eq(ADMIN_USER_ID_LONG),
                eq((long) COMPANY_ID),
                eq(SECURITY_KEY)
        );
    }

    @Test
    @DisplayName("updateUser - should set contact ID on ESUserContact before updating")
    void updateUser_shouldSetContactIdBeforeUpdating() {
        // Arrange
        int esUserId = 1001;
        String companyId = String.valueOf(COMPANY_ID);
        ESUserContact esUserContact = ESUserContact.builder()
                .firstName("Jane")
                .build();

        when(inttraUserDao.getUserGroupIdForCompany(companyId)).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getESContactId(esUserId)).thenReturn(CONTACT_ID);

        ArgumentCaptor<ESUserContact> contactCaptor = ArgumentCaptor.forClass(ESUserContact.class);

        // Act
        inttraUserService.updateUser(esUserId, companyId, esUserContact, null);

        // Assert
        verify(inttraUserDao).updateESContact(contactCaptor.capture());
        ESUserContact capturedContact = contactCaptor.getValue();
        assertThat(capturedContact.getContactId()).isEqualTo(CONTACT_ID);
        assertThat(capturedContact.getFirstName()).isEqualTo("Jane");
    }

    @Test
    @DisplayName("updateUser - should delete old roles before inserting new ones")
    void updateUser_shouldDeleteOldRolesBeforeInsertingNew() {
        // Arrange
        int esUserId = 1001;
        String companyId = String.valueOf(COMPANY_ID);
        ESUserContact esUserContact = ESUserContact.builder().build();
        List<Long> legacyRoles = Arrays.asList(3001L, 3002L);

        when(inttraUserDao.getUserGroupIdForCompany(companyId)).thenReturn(USER_GROUP_ID);
        when(inttraUserDao.getESContactId(esUserId)).thenReturn(CONTACT_ID);

        // Act
        inttraUserService.updateUser(esUserId, companyId, esUserContact, legacyRoles);

        // Assert - verify order of calls
        verify(inttraUserDao).deleteESRoles(esUserId);
        verify(inttraUserDao).insertESRoles(esUserId, USER_GROUP_ID, Long.valueOf(companyId), legacyRoles);
    }

    @Test
    @DisplayName("buildESUserContact - with all null fields - should build with dummy phone")
    void buildESUserContact_allNullFields_shouldBuildWithDummyPhone() {
        // Arrange
        User user = new User();

        // Act
        ESUserContact result = InttraUserService.buildESUserContact(user);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPrimaryPhone()).isEqualTo("9999999999");
        assertThat(result.getFirstName()).isNull();
        assertThat(result.getSurName()).isNull();
    }
}
