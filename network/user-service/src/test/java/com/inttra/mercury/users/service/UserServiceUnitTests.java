package com.inttra.mercury.users.service;

import com.inttra.mercury.users.persistence.UserDao;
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
@DisplayName("UserService - Supplemental Unit Tests")
class UserServiceUnitTests {

    @Mock
    private UserDao userDao;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userDao);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid DAO - should initialize successfully")
    void constructor_withValidDao_shouldInitializeSuccessfully() {
        // Act
        UserService service = new UserService(userDao);

        // Assert
        assertNotNull(service);
    }

    @Test
    @DisplayName("Constructor - with null DAO - should not throw")
    void constructor_withNullDao_shouldNotThrow() {
        // Act & Assert
        UserService service = new UserService(null);
        assertNotNull(service);
    }

    // ==================== getInttraCompanyIdForUserLogin - Success Tests ====================

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with valid login - should return company id")
    void getInttraCompanyIdForUserLogin_withValidLogin_shouldReturnCompanyId() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "12345";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNotNull(result);
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with different login - should return correct company id")
    void getInttraCompanyIdForUserLogin_withDifferentLogin_shouldReturnCorrectCompanyId() {
        // Arrange
        String loginName = "admin@test.com";
        String expectedCompanyId = "99999";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @ParameterizedTest
    @ValueSource(strings = {"user1@test.com", "admin@example.org", "test.user@company.com", "a@b.c"})
    @DisplayName("getInttraCompanyIdForUserLogin - with various email formats - should return company id")
    void getInttraCompanyIdForUserLogin_withVariousEmailFormats_shouldReturnCompanyId(String loginName) {
        // Arrange
        String expectedCompanyId = "54321";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNotNull(result);
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with numeric company id - should return as string")
    void getInttraCompanyIdForUserLogin_withNumericCompanyId_shouldReturnAsString() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "1000";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with alphanumeric company id - should return correctly")
    void getInttraCompanyIdForUserLogin_withAlphanumericCompanyId_shouldReturnCorrectly() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "ABC123XYZ";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    // ==================== getInttraCompanyIdForUserLogin - Null/Empty Returns ====================

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - when DAO returns null - should return null")
    void getInttraCompanyIdForUserLogin_whenDaoReturnsNull_shouldReturnNull() {
        // Arrange
        String loginName = "nonexistent@example.com";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(null);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNull(result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - when DAO returns empty string - should return empty string")
    void getInttraCompanyIdForUserLogin_whenDaoReturnsEmptyString_shouldReturnEmptyString() {
        // Arrange
        String loginName = "unknown@example.com";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn("");

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNotNull(result);
        assertEquals("", result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - when DAO returns whitespace - should return whitespace")
    void getInttraCompanyIdForUserLogin_whenDaoReturnsWhitespace_shouldReturnWhitespace() {
        // Arrange
        String loginName = "test@example.com";
        String expectedCompanyId = "   ";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    // ==================== getInttraCompanyIdForUserLogin - Edge Cases ====================

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with null login name - should delegate to DAO")
    void getInttraCompanyIdForUserLogin_withNullLoginName_shouldDelegateToDao() {
        // Arrange
        when(userDao.getInttraCompanyIdForUserLogin(null)).thenReturn(null);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(null);

        // Assert
        assertNull(result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(null);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with empty login name - should delegate to DAO")
    void getInttraCompanyIdForUserLogin_withEmptyLoginName_shouldDelegateToDao() {
        // Arrange
        String loginName = "";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(null);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertNull(result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with special characters in login - should handle correctly")
    void getInttraCompanyIdForUserLogin_withSpecialCharactersInLogin_shouldHandleCorrectly() {
        // Arrange
        String loginName = "user+test@example.com";
        String expectedCompanyId = "77777";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with very long login name - should handle correctly")
    void getInttraCompanyIdForUserLogin_withVeryLongLoginName_shouldHandleCorrectly() {
        // Arrange
        String loginName = "very.long.user.name.with.many.dots.and.segments@very.long.domain.name.example.com";
        String expectedCompanyId = "88888";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - called multiple times with same login - should return consistent results")
    void getInttraCompanyIdForUserLogin_calledMultipleTimesWithSameLogin_shouldReturnConsistentResults() {
        // Arrange
        String loginName = "test@example.com";
        String expectedCompanyId = "12345";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result1 = userService.getInttraCompanyIdForUserLogin(loginName);
        String result2 = userService.getInttraCompanyIdForUserLogin(loginName);
        String result3 = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result1);
        assertEquals(expectedCompanyId, result2);
        assertEquals(expectedCompanyId, result3);
        assertEquals(result1, result2);
        assertEquals(result2, result3);
        verify(userDao, times(3)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with company id containing special characters - should return correctly")
    void getInttraCompanyIdForUserLogin_withCompanyIdContainingSpecialCharacters_shouldReturnCorrectly() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "COMP-123-456";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with single character company id - should return correctly")
    void getInttraCompanyIdForUserLogin_withSingleCharacterCompanyId_shouldReturnCorrectly() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "1";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with very long company id - should return correctly")
    void getInttraCompanyIdForUserLogin_withVeryLongCompanyId_shouldReturnCorrectly() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "1234567890123456789012345678901234567890";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - case sensitivity test - should preserve case")
    void getInttraCompanyIdForUserLogin_caseSensitivityTest_shouldPreserveCase() {
        // Arrange
        String loginNameLower = "test@example.com";
        String loginNameUpper = "TEST@EXAMPLE.COM";
        String companyIdLower = "12345";
        String companyIdUpper = "67890";
        
        when(userDao.getInttraCompanyIdForUserLogin(loginNameLower)).thenReturn(companyIdLower);
        when(userDao.getInttraCompanyIdForUserLogin(loginNameUpper)).thenReturn(companyIdUpper);

        // Act
        String resultLower = userService.getInttraCompanyIdForUserLogin(loginNameLower);
        String resultUpper = userService.getInttraCompanyIdForUserLogin(loginNameUpper);

        // Assert
        assertEquals(companyIdLower, resultLower);
        assertEquals(companyIdUpper, resultUpper);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginNameLower);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginNameUpper);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with whitespace in login name - should handle correctly")
    void getInttraCompanyIdForUserLogin_withWhitespaceInLoginName_shouldHandleCorrectly() {
        // Arrange
        String loginName = "   test@example.com   ";
        String expectedCompanyId = "11111";
        when(userDao.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userService.getInttraCompanyIdForUserLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userDao, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }
}
