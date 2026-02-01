package com.inttra.mercury.user.persistence.inttra;

import com.inttra.mercury.user.persistence.inttra.model.ESDataSecurityDetail;
import com.inttra.mercury.user.persistence.inttra.model.ESUser;
import com.inttra.mercury.user.persistence.inttra.model.ESUserContact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("InttraUserDao - Unit Tests")
class InttraUserDaoUnitTest {

    @Mock
    private InttraUserMapper inttraUserMapper;

    @InjectMocks
    private InttraUserDao inttraUserDao;

    private static final String TEST_COMPANY_ID = "12345";
    private static final String TEST_LOGIN_NAME = "testuser@example.com";
    private static final Long TEST_USER_GROUP_ID = 100L;
    private static final Long TEST_USER_ID = 200L;
    private static final Long TEST_SECURITY_KEY = 300L;
    private static final int TEST_RESOURCE_ID = 400;
    private static final Long TEST_CONTACT_ID = 500L;
    private static final Long TEST_COMPANY_ID_LONG = 12345L;
    private static final Long TEST_OLD_USER_ID = 999L;
    private static final Long TEST_NEW_USER_ID = 1000L;

    @BeforeEach
    void setUp() {
        // Setup common mock behaviors
        when(inttraUserMapper.getUserGroupIdForCompany(anyString())).thenReturn(TEST_USER_GROUP_ID);
        when(inttraUserMapper.getUserId(anyString())).thenReturn(TEST_USER_ID);
        when(inttraUserMapper.getNextSequenceNumber(anyString())).thenReturn(TEST_SECURITY_KEY);
        when(inttraUserMapper.getESContactId(anyLong())).thenReturn(TEST_CONTACT_ID);
        when(inttraUserMapper.getUserCount(anyLong())).thenReturn(1);
    }

    @Test
    @DisplayName("getUserGroupIdForCompany - with valid company ID - should return user group ID")
    void getUserGroupIdForCompany_withValidCompanyId_shouldReturnUserGroupId() {
        // Given
        when(inttraUserMapper.getUserGroupIdForCompany(TEST_COMPANY_ID)).thenReturn(TEST_USER_GROUP_ID);

        // When
        Long result = inttraUserDao.getUserGroupIdForCompany(TEST_COMPANY_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_USER_GROUP_ID, result);
        verify(inttraUserMapper, times(1)).getUserGroupIdForCompany(TEST_COMPANY_ID);
    }

    @Test
    @DisplayName("getUserGroupIdForCompany - with null company ID - should not throw")
    void getUserGroupIdForCompany_withNullCompanyId_shouldNotThrow() {
        // Given
        when(inttraUserMapper.getUserGroupIdForCompany(null)).thenReturn(null);

        // When
        Long result = assertDoesNotThrow(() -> inttraUserDao.getUserGroupIdForCompany(null));

        // Then
        verify(inttraUserMapper, times(1)).getUserGroupIdForCompany(null);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test@example.com", "user123", " ", "admin@test.com"})
    @DisplayName("getUserGroupIdForCompany - with various company IDs - should not throw")
    void getUserGroupIdForCompany_withVariousCompanyIds_shouldNotThrow(String companyId) {
        assertDoesNotThrow(() -> inttraUserDao.getUserGroupIdForCompany(companyId));
        verify(inttraUserMapper).getUserGroupIdForCompany(companyId);
    }

    @Test
    @DisplayName("loginNameExist - with existing login name - should return true")
    void loginNameExist_withExistingLoginName_shouldReturnTrue() {
        // Given
        when(inttraUserMapper.getUserId(TEST_LOGIN_NAME)).thenReturn(TEST_USER_ID);

        // When
        boolean result = inttraUserDao.loginNameExist(TEST_LOGIN_NAME);

        // Then
        assertTrue(result);
        verify(inttraUserMapper, times(1)).getUserId(TEST_LOGIN_NAME);
    }

    @Test
    @DisplayName("loginNameExist - with non-existing login name - should return false")
    void loginNameExist_withNonExistingLoginName_shouldReturnFalse() {
        // Given
        when(inttraUserMapper.getUserId("nonexistent@example.com")).thenReturn(null);

        // When
        boolean result = inttraUserDao.loginNameExist("nonexistent@example.com");

        // Then
        assertFalse(result);
        verify(inttraUserMapper, times(1)).getUserId("nonexistent@example.com");
    }

    @Test
    @DisplayName("loginNameExist - with user ID zero - should return false")
    void loginNameExist_withUserIdZero_shouldReturnFalse() {
        // Given
        when(inttraUserMapper.getUserId("zerouser@example.com")).thenReturn(0L);

        // When
        boolean result = inttraUserDao.loginNameExist("zerouser@example.com");

        // Then
        assertFalse(result);
        verify(inttraUserMapper, times(1)).getUserId("zerouser@example.com");
    }

    @Test
    @DisplayName("loginNameExist - with negative user ID - should return false")
    void loginNameExist_withNegativeUserId_shouldReturnFalse() {
        // Given
        when(inttraUserMapper.getUserId("negativeuser@example.com")).thenReturn(-1L);

        // When
        boolean result = inttraUserDao.loginNameExist("negativeuser@example.com");

        // Then
        assertFalse(result);
        verify(inttraUserMapper, times(1)).getUserId("negativeuser@example.com");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "valid@email.com"})
    @DisplayName("loginNameExist - with various login names - should not throw")
    void loginNameExist_withVariousLoginNames_shouldNotThrow(String loginName) {
        assertDoesNotThrow(() -> inttraUserDao.loginNameExist(loginName));
        verify(inttraUserMapper).getUserId(loginName);
    }

    @Test
    @DisplayName("getNextSecurityKeyValue - should return next sequence number")
    void getNextSecurityKeyValue_shouldReturnNextSequenceNumber() {
        // Given
        when(inttraUserMapper.getNextSequenceNumber("es_data_security_seq")).thenReturn(TEST_SECURITY_KEY);

        // When
        Long result = inttraUserDao.getNextSecurityKeyValue();

        // Then
        assertNotNull(result);
        assertEquals(TEST_SECURITY_KEY, result);
        verify(inttraUserMapper, times(1)).getNextSequenceNumber("es_data_security_seq");
    }

    @Test
    @DisplayName("getNextSecurityKeyValue - should use correct sequence name")
    void getNextSecurityKeyValue_shouldUseCorrectSequenceName() {
        // When
        inttraUserDao.getNextSecurityKeyValue();

        // Then
        verify(inttraUserMapper, times(1)).getNextSequenceNumber(eq("es_data_security_seq"));
    }

    @Test
    @DisplayName("insertESDataSecurity - with valid parameters - should insert data security")
    void insertESDataSecurity_withValidParameters_shouldInsertDataSecurity() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESDataSecurity(TEST_SECURITY_KEY, TEST_RESOURCE_ID));

        // Then
        verify(inttraUserMapper, times(1)).insertDataSecurity(TEST_SECURITY_KEY, TEST_RESOURCE_ID);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, -1, 100, 999999})
    @DisplayName("insertESDataSecurity - with various resource IDs - should not throw")
    void insertESDataSecurity_withVariousResourceIds_shouldNotThrow(int resourceId) {
        assertDoesNotThrow(() -> inttraUserDao.insertESDataSecurity(TEST_SECURITY_KEY, resourceId));
        verify(inttraUserMapper).insertDataSecurity(TEST_SECURITY_KEY, resourceId);
    }

    @Test
    @DisplayName("insertESDataSecurityDetail - with valid detail - should insert detail")
    void insertESDataSecurityDetail_withValidDetail_shouldInsertDetail() {
        // Given
        ESDataSecurityDetail detail = createTestDataSecurityDetail();

        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESDataSecurityDetail(detail));

        // Then
        verify(inttraUserMapper, times(1)).insertDataSecurityDetail(detail);
    }

    @Test
    @DisplayName("insertESDataSecurityDetail - with null detail - should not throw")
    void insertESDataSecurityDetail_withNullDetail_shouldNotThrow() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESDataSecurityDetail(null));

        // Then
        verify(inttraUserMapper, times(1)).insertDataSecurityDetail(null);
    }

    @Test
    @DisplayName("getNextESContactId - should return next sequence number")
    void getNextESContactId_shouldReturnNextSequenceNumber() {
        // Given
        when(inttraUserMapper.getNextSequenceNumber("es_contact_seq")).thenReturn(TEST_CONTACT_ID);

        // When
        Long result = inttraUserDao.getNextESContactId();

        // Then
        assertNotNull(result);
        assertEquals(TEST_CONTACT_ID, result);
        verify(inttraUserMapper, times(1)).getNextSequenceNumber("es_contact_seq");
    }

    @Test
    @DisplayName("getNextESContactId - should use correct sequence name")
    void getNextESContactId_shouldUseCorrectSequenceName() {
        // When
        inttraUserDao.getNextESContactId();

        // Then
        verify(inttraUserMapper, times(1)).getNextSequenceNumber(eq("es_contact_seq"));
    }

    @Test
    @DisplayName("getESContactId - with valid user ID - should return contact ID")
    void getESContactId_withValidUserId_shouldReturnContactId() {
        // Given
        when(inttraUserMapper.getESContactId(TEST_USER_ID)).thenReturn(TEST_CONTACT_ID);

        // When
        Long result = inttraUserDao.getESContactId(TEST_USER_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_CONTACT_ID, result);
        verify(inttraUserMapper, times(1)).getESContactId(TEST_USER_ID);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, -1L, 100L, 999999L})
    @DisplayName("getESContactId - with various user IDs - should not throw")
    void getESContactId_withVariousUserIds_shouldNotThrow(long userId) {
        assertDoesNotThrow(() -> inttraUserDao.getESContactId(userId));
        verify(inttraUserMapper).getESContactId(userId);
    }

    @Test
    @DisplayName("getNextESUserId - should return next sequence number")
    void getNextESUserId_shouldReturnNextSequenceNumber() {
        // Given
        when(inttraUserMapper.getNextSequenceNumber("es_user_seq")).thenReturn(TEST_USER_ID);

        // When
        Long result = inttraUserDao.getNextESUserId();

        // Then
        assertNotNull(result);
        assertEquals(TEST_USER_ID, result);
        verify(inttraUserMapper, times(1)).getNextSequenceNumber("es_user_seq");
    }

    @Test
    @DisplayName("getNextESUserId - should use correct sequence name")
    void getNextESUserId_shouldUseCorrectSequenceName() {
        // When
        inttraUserDao.getNextESUserId();

        // Then
        verify(inttraUserMapper, times(1)).getNextSequenceNumber(eq("es_user_seq"));
    }

    @Test
    @DisplayName("insertESUser - with valid user - should insert user")
    void insertESUser_withValidUser_shouldInsertUser() {
        // Given
        ESUser esUser = createTestESUser();

        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESUser(esUser));

        // Then
        verify(inttraUserMapper, times(1)).insertESUser(esUser);
    }

    @Test
    @DisplayName("insertESUser - with null user - should not throw")
    void insertESUser_withNullUser_shouldNotThrow() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESUser(null));

        // Then
        verify(inttraUserMapper, times(1)).insertESUser(null);
    }

    @Test
    @DisplayName("updateESContact - with valid contact - should update contact")
    void updateESContact_withValidContact_shouldUpdateContact() {
        // Given
        ESUserContact contact = createTestESUserContact();

        // When
        assertDoesNotThrow(() -> inttraUserDao.updateESContact(contact));

        // Then
        verify(inttraUserMapper, times(1)).updateESContact(contact);
    }

    @Test
    @DisplayName("updateESContact - with null contact - should not throw")
    void updateESContact_withNullContact_shouldNotThrow() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.updateESContact(null));

        // Then
        verify(inttraUserMapper, times(1)).updateESContact(null);
    }

    @Test
    @DisplayName("updateGroupUsers - with valid parameters - should update group users")
    void updateGroupUsers_withValidParameters_shouldUpdateGroupUsers() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.updateGroupUsers(TEST_USER_ID, TEST_USER_GROUP_ID));

        // Then
        verify(inttraUserMapper, times(1)).updateGroupUsers(TEST_USER_ID, TEST_USER_GROUP_ID);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, -1L, 100L, 999999L})
    @DisplayName("updateGroupUsers - with various user IDs - should not throw")
    void updateGroupUsers_withVariousUserIds_shouldNotThrow(long userId) {
        assertDoesNotThrow(() -> inttraUserDao.updateGroupUsers(userId, TEST_USER_GROUP_ID));
        verify(inttraUserMapper).updateGroupUsers(userId, TEST_USER_GROUP_ID);
    }

    @Test
    @DisplayName("deleteESRoles - with valid user ID - should delete roles")
    void deleteESRoles_withValidUserId_shouldDeleteRoles() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.deleteESRoles(TEST_USER_ID));

        // Then
        verify(inttraUserMapper, times(1)).deleteESRoles(TEST_USER_ID);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, -1L, 100L, 999999L})
    @DisplayName("deleteESRoles - with various user IDs - should not throw")
    void deleteESRoles_withVariousUserIds_shouldNotThrow(long userId) {
        assertDoesNotThrow(() -> inttraUserDao.deleteESRoles(userId));
        verify(inttraUserMapper).deleteESRoles(userId);
    }

    @Test
    @DisplayName("updateESDataSecurityDetail - with valid parameters - should update detail")
    void updateESDataSecurityDetail_withValidParameters_shouldUpdateDetail() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.updateESDataSecurityDetail(TEST_COMPANY_ID_LONG, TEST_USER_GROUP_ID, TEST_USER_ID));

        // Then
        verify(inttraUserMapper, times(1)).updateESDataSecurityDetail(TEST_COMPANY_ID_LONG, TEST_USER_GROUP_ID, TEST_USER_ID);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, -1L, 100L, 999999L})
    @DisplayName("updateESDataSecurityDetail - with various company IDs - should not throw")
    void updateESDataSecurityDetail_withVariousCompanyIds_shouldNotThrow(long companyId) {
        assertDoesNotThrow(() -> inttraUserDao.updateESDataSecurityDetail(companyId, TEST_USER_GROUP_ID, TEST_USER_ID));
        verify(inttraUserMapper).updateESDataSecurityDetail(companyId, TEST_USER_GROUP_ID, TEST_USER_ID);
    }

    @Test
    @DisplayName("insertESRoles - with valid parameters and roles list - should insert roles")
    void insertESRoles_withValidParametersAndRolesList_shouldInsertRoles() {
        // Given
        List<Long> rolesList = Arrays.asList(1L, 2L, 3L);

        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESRoles(TEST_USER_ID, TEST_USER_GROUP_ID, TEST_COMPANY_ID_LONG, rolesList));

        // Then
        verify(inttraUserMapper, times(1)).insertESRoles(TEST_USER_ID, TEST_USER_GROUP_ID, TEST_COMPANY_ID_LONG, rolesList);
    }

    @Test
    @DisplayName("insertESRoles - with empty roles list - should not throw")
    void insertESRoles_withEmptyRolesList_shouldNotThrow() {
        // Given
        List<Long> emptyRolesList = Collections.emptyList();

        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESRoles(TEST_USER_ID, TEST_USER_GROUP_ID, TEST_COMPANY_ID_LONG, emptyRolesList));

        // Then
        verify(inttraUserMapper, times(1)).insertESRoles(TEST_USER_ID, TEST_USER_GROUP_ID, TEST_COMPANY_ID_LONG, emptyRolesList);
    }

    @Test
    @DisplayName("insertESRoles - with null roles list - should not throw")
    void insertESRoles_withNullRolesList_shouldNotThrow() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESRoles(TEST_USER_ID, TEST_USER_GROUP_ID, TEST_COMPANY_ID_LONG, null));

        // Then
        verify(inttraUserMapper, times(1)).insertESRoles(TEST_USER_ID, TEST_USER_GROUP_ID, TEST_COMPANY_ID_LONG, null);
    }

    @Test
    @DisplayName("insertESRoles - with single role - should insert role")
    void insertESRoles_withSingleRole_shouldInsertRole() {
        // Given
        List<Long> singleRole = Collections.singletonList(1L);

        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESRoles(TEST_USER_ID, TEST_USER_GROUP_ID, TEST_COMPANY_ID_LONG, singleRole));

        // Then
        verify(inttraUserMapper, times(1)).insertESRoles(TEST_USER_ID, TEST_USER_GROUP_ID, TEST_COMPANY_ID_LONG, singleRole);
    }

    @Test
    @DisplayName("insertESContact - with valid contact - should insert contact")
    void insertESContact_withValidContact_shouldInsertContact() {
        // Given
        ESUserContact contact = createTestESUserContact();

        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESContact(contact));

        // Then
        verify(inttraUserMapper, times(1)).insertESContact(contact);
    }

    @Test
    @DisplayName("insertESContact - with null contact - should not throw")
    void insertESContact_withNullContact_shouldNotThrow() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.insertESContact(null));

        // Then
        verify(inttraUserMapper, times(1)).insertESContact(null);
    }

    @Test
    @DisplayName("insertToGroupUsers - with valid parameters - should insert into group users")
    void insertToGroupUsers_withValidParameters_shouldInsertIntoGroupUsers() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.insertToGroupUsers(TEST_USER_ID, TEST_USER_GROUP_ID));

        // Then
        verify(inttraUserMapper, times(1)).insertIntoGroupUsers(TEST_USER_ID, TEST_USER_GROUP_ID);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, -1L, 100L, 999999L})
    @DisplayName("insertToGroupUsers - with various user IDs - should not throw")
    void insertToGroupUsers_withVariousUserIds_shouldNotThrow(long userId) {
        assertDoesNotThrow(() -> inttraUserDao.insertToGroupUsers(userId, TEST_USER_GROUP_ID));
        verify(inttraUserMapper).insertIntoGroupUsers(userId, TEST_USER_GROUP_ID);
    }

    @Test
    @DisplayName("adminUserExists - with existing user - should return true")
    void adminUserExists_withExistingUser_shouldReturnTrue() {
        // Given
        when(inttraUserMapper.getUserCount(TEST_USER_ID)).thenReturn(1);

        // When
        boolean result = inttraUserDao.adminUserExists(TEST_USER_ID);

        // Then
        assertTrue(result);
        verify(inttraUserMapper, times(1)).getUserCount(TEST_USER_ID);
    }

    @Test
    @DisplayName("adminUserExists - with non-existing user - should return false")
    void adminUserExists_withNonExistingUser_shouldReturnFalse() {
        // Given
        when(inttraUserMapper.getUserCount(999L)).thenReturn(0);

        // When
        boolean result = inttraUserDao.adminUserExists(999L);

        // Then
        assertFalse(result);
        verify(inttraUserMapper, times(1)).getUserCount(999L);
    }

    @Test
    @DisplayName("adminUserExists - with multiple matching users - should return true")
    void adminUserExists_withMultipleMatchingUsers_shouldReturnTrue() {
        // Given
        when(inttraUserMapper.getUserCount(TEST_USER_ID)).thenReturn(5);

        // When
        boolean result = inttraUserDao.adminUserExists(TEST_USER_ID);

        // Then
        assertTrue(result);
        verify(inttraUserMapper, times(1)).getUserCount(TEST_USER_ID);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, -1L, 100L, 999999L})
    @DisplayName("adminUserExists - with various user IDs - should not throw")
    void adminUserExists_withVariousUserIds_shouldNotThrow(long userId) {
        assertDoesNotThrow(() -> inttraUserDao.adminUserExists(userId));
        verify(inttraUserMapper).getUserCount(userId);
    }

    @Test
    @DisplayName("updateUserIdOnDataSecurityDetail - with valid parameters - should update user ID")
    void updateUserIdOnDataSecurityDetail_withValidParameters_shouldUpdateUserId() {
        // When
        assertDoesNotThrow(() -> inttraUserDao.updateUserIdOnDataSecurityDetail(TEST_NEW_USER_ID, TEST_OLD_USER_ID, TEST_COMPANY_ID_LONG, TEST_SECURITY_KEY));

        // Then
        verify(inttraUserMapper, times(1)).updateUserIdOnDataSecurityDetail(TEST_NEW_USER_ID, TEST_OLD_USER_ID, TEST_COMPANY_ID_LONG, TEST_SECURITY_KEY);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, -1L, 100L, 999999L})
    @DisplayName("updateUserIdOnDataSecurityDetail - with various new user IDs - should not throw")
    void updateUserIdOnDataSecurityDetail_withVariousNewUserIds_shouldNotThrow(long newUserId) {
        assertDoesNotThrow(() -> inttraUserDao.updateUserIdOnDataSecurityDetail(newUserId, TEST_OLD_USER_ID, TEST_COMPANY_ID_LONG, TEST_SECURITY_KEY));
        verify(inttraUserMapper).updateUserIdOnDataSecurityDetail(newUserId, TEST_OLD_USER_ID, TEST_COMPANY_ID_LONG, TEST_SECURITY_KEY);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, -1L, 100L, 999999L})
    @DisplayName("updateUserIdOnDataSecurityDetail - with various old user IDs - should not throw")
    void updateUserIdOnDataSecurityDetail_withVariousOldUserIds_shouldNotThrow(long oldUserId) {
        assertDoesNotThrow(() -> inttraUserDao.updateUserIdOnDataSecurityDetail(TEST_NEW_USER_ID, oldUserId, TEST_COMPANY_ID_LONG, TEST_SECURITY_KEY));
        verify(inttraUserMapper).updateUserIdOnDataSecurityDetail(TEST_NEW_USER_ID, oldUserId, TEST_COMPANY_ID_LONG, TEST_SECURITY_KEY);
    }

    // Helper methods
    private ESDataSecurityDetail createTestDataSecurityDetail() {
        ESDataSecurityDetail detail = new ESDataSecurityDetail();
        detail.setSecurityKey(TEST_SECURITY_KEY);
        detail.setUserId(TEST_USER_ID);
        detail.setCompanyId(TEST_COMPANY_ID_LONG);
        return detail;
    }

    private ESUser createTestESUser() {
        ESUser esUser = new ESUser();
        esUser.setUserId(TEST_USER_ID);
        esUser.setLoginName(TEST_LOGIN_NAME);
        return esUser;
    }

    private ESUserContact createTestESUserContact() {
        ESUserContact contact = new ESUserContact();
        contact.setContactId(TEST_CONTACT_ID);
        contact.setEmailAddress(TEST_LOGIN_NAME);
        contact.setFirstName("Test");
        contact.setSurName("User");
        return contact;
    }
}
