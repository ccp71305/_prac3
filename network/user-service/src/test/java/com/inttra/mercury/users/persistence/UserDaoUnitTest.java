package com.inttra.mercury.users.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UserDao - Unit Tests")
class UserDaoUnitTest {

    @Mock
    private UserReadOnlyMapper userReadOnlyMapper;

    private UserDao userDao;

    @BeforeEach
    void setUp() {
        userDao = new UserDao(userReadOnlyMapper);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid mapper - should initialize successfully")
    void constructor_withValidMapper_shouldInitializeSuccessfully() {
        // Act
        UserDao dao = new UserDao(userReadOnlyMapper);

        // Assert
        assertNotNull(dao);
    }

    @Test
    @DisplayName("Constructor - with null mapper - should not throw")
    void constructor_withNullMapper_shouldNotThrow() {
        // Act & Assert
        UserDao dao = new UserDao(null);
        assertNotNull(dao);
    }

    // ==================== getInttraCompanyIdForUserLogin Tests ====================

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with valid login name - should return company id")
    void getInttraCompanyIdForUserLogin_withValidLoginName_shouldReturnCompanyId() {
        // Arrange
        String loginName = "test@example.com";
        String expectedCompanyId = "12345";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNotNull(result);
        assertEquals(expectedCompanyId, result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with non-existent login - should return null")
    void getInttraCompanyIdForUserLogin_withNonExistentLogin_shouldReturnNull() {
        // Arrange
        String loginName = "nonexistent@example.com";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(null);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNull(result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with null login name - should delegate to mapper")
    void getInttraCompanyIdForUserLogin_withNullLoginName_shouldDelegateToMapper() {
        // Arrange
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(null)).thenReturn(null);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(null);

        // Assert
        assertNull(result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(null);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with empty login name - should delegate to mapper")
    void getInttraCompanyIdForUserLogin_withEmptyLoginName_shouldDelegateToMapper() {
        // Arrange
        String loginName = "";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(null);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNull(result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @ParameterizedTest
    @ValueSource(strings = {"user@test.com", "admin@example.com", "test.user@company.org", "a@b.c"})
    @DisplayName("getInttraCompanyIdForUserLogin - with various valid email formats - should return company id")
    void getInttraCompanyIdForUserLogin_withVariousValidEmailFormats_shouldReturnCompanyId(String loginName) {
        // Arrange
        String expectedCompanyId = "99999";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNotNull(result);
        assertEquals(expectedCompanyId, result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with whitespace login name - should delegate to mapper")
    void getInttraCompanyIdForUserLogin_withWhitespaceLoginName_shouldDelegateToMapper() {
        // Arrange
        String loginName = "   ";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(null);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNull(result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with special characters in login - should handle correctly")
    void getInttraCompanyIdForUserLogin_withSpecialCharactersInLogin_shouldHandleCorrectly() {
        // Arrange
        String loginName = "user+test@example.com";
        String expectedCompanyId = "54321";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with very long login name - should handle correctly")
    void getInttraCompanyIdForUserLogin_withVeryLongLoginName_shouldHandleCorrectly() {
        // Arrange
        String loginName = "very.long.user.name.with.many.dots@very.long.domain.name.example.com";
        String expectedCompanyId = "11111";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - called multiple times with same login - should return consistent results")
    void getInttraCompanyIdForUserLogin_calledMultipleTimesWithSameLogin_shouldReturnConsistentResults() {
        // Arrange
        String loginName = "test@example.com";
        String expectedCompanyId = "12345";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result1 = userDao.getInttraCompanyIdForUserLogin(loginName);
        String result2 = userDao.getInttraCompanyIdForUserLogin(loginName);
        String result3 = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result1);
        assertEquals(expectedCompanyId, result2);
        assertEquals(expectedCompanyId, result3);
        assertEquals(result1, result2);
        assertEquals(result2, result3);
        verify(userReadOnlyMapper, times(3)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with numeric company id - should return as string")
    void getInttraCompanyIdForUserLogin_withNumericCompanyId_shouldReturnAsString() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "99999";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with alphanumeric company id - should return as string")
    void getInttraCompanyIdForUserLogin_withAlphanumericCompanyId_shouldReturnAsString() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "ABC12345";
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userDao.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - case sensitivity test - should preserve case")
    void getInttraCompanyIdForUserLogin_caseSensitivityTest_shouldPreserveCase() {
        // Arrange
        String loginNameLower = "test@example.com";
        String loginNameUpper = "TEST@EXAMPLE.COM";
        String companyIdLower = "12345";
        String companyIdUpper = "67890";
        
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginNameLower)).thenReturn(companyIdLower);
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginNameUpper)).thenReturn(companyIdUpper);

        // Act
        String resultLower = userDao.getInttraCompanyIdForUserLogin(loginNameLower);
        String resultUpper = userDao.getInttraCompanyIdForUserLogin(loginNameUpper);

        // Assert
        assertEquals(companyIdLower, resultLower);
        assertEquals(companyIdUpper, resultUpper);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginNameLower);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(loginNameUpper);
    }
}
