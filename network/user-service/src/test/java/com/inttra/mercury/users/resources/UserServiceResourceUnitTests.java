package com.inttra.mercury.users.resources;

import com.inttra.mercury.users.service.UserService;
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

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UserServiceResource - Supplemental Unit Tests")
class UserServiceResourceUnitTests {

    @Mock
    private UserService userService;

    private UserServiceResource userServiceResource;

    @BeforeEach
    void setUp() {
        userServiceResource = new UserServiceResource(userService);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid service - should initialize successfully")
    void constructor_withValidService_shouldInitializeSuccessfully() {
        // Act
        UserServiceResource resource = new UserServiceResource(userService);

        // Assert
        assertNotNull(resource);
    }

    @Test
    @DisplayName("Constructor - with null service - should not throw")
    void constructor_withNullService_shouldNotThrow() {
        // Act & Assert
        UserServiceResource resource = new UserServiceResource(null);
        assertNotNull(resource);
    }

    // ==================== getInttraCompanyIdForLogin - Success Tests ====================

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with valid login - should return company id")
    void getInttraCompanyIdForLogin_withValidLogin_shouldReturnCompanyId() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "12345";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertNotNull(result);
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with different valid login - should return company id")
    void getInttraCompanyIdForLogin_withDifferentValidLogin_shouldReturnCompanyId() {
        // Arrange
        String loginName = "admin@test.com";
        String expectedCompanyId = "99999";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @ParameterizedTest
    @ValueSource(strings = {"user1@test.com", "admin@example.org", "test.user@company.com", "a@b.c"})
    @DisplayName("getInttraCompanyIdForLogin - with various email formats - should return company id")
    void getInttraCompanyIdForLogin_withVariousEmailFormats_shouldReturnCompanyId(String loginName) {
        // Arrange
        String expectedCompanyId = "54321";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertNotNull(result);
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with numeric company id - should return as string")
    void getInttraCompanyIdForLogin_withNumericCompanyId_shouldReturnAsString() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "1000";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with alphanumeric company id - should return correctly")
    void getInttraCompanyIdForLogin_withAlphanumericCompanyId_shouldReturnCorrectly() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "ABC123XYZ";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    // ==================== getInttraCompanyIdForLogin - BadRequestException Tests ====================

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with null login name - should throw BadRequestException")
    void getInttraCompanyIdForLogin_withNullLoginName_shouldThrowBadRequestException() {
        // Act & Assert
        BadRequestException exception = assertThrows(BadRequestException.class, () ->
                userServiceResource.getInttraCompanyIdForLogin(null)
        );
        assertEquals("loginName cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with empty login name - should throw BadRequestException")
    void getInttraCompanyIdForLogin_withEmptyLoginName_shouldThrowBadRequestException() {
        // Act & Assert
        BadRequestException exception = assertThrows(BadRequestException.class, () ->
                userServiceResource.getInttraCompanyIdForLogin("")
        );
        assertEquals("loginName cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with whitespace login name - should delegate to service")
    void getInttraCompanyIdForLogin_withWhitespaceLoginName_shouldDelegateToService() {
        // Arrange
        String loginName = "   ";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(null);

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                userServiceResource.getInttraCompanyIdForLogin(loginName)
        );
        assertEquals("No inttracompany found for loginname " + loginName, exception.getMessage());
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    // ==================== getInttraCompanyIdForLogin - NotFoundException Tests ====================

    @Test
    @DisplayName("getInttraCompanyIdForLogin - when service returns null - should throw NotFoundException")
    void getInttraCompanyIdForLogin_whenServiceReturnsNull_shouldThrowNotFoundException() {
        // Arrange
        String loginName = "nonexistent@example.com";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(null);

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                userServiceResource.getInttraCompanyIdForLogin(loginName)
        );
        assertEquals("No inttracompany found for loginname " + loginName, exception.getMessage());
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - when service returns empty string - should throw NotFoundException")
    void getInttraCompanyIdForLogin_whenServiceReturnsEmptyString_shouldThrowNotFoundException() {
        // Arrange
        String loginName = "unknown@example.com";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn("");

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                userServiceResource.getInttraCompanyIdForLogin(loginName)
        );
        assertEquals("No inttracompany found for loginname " + loginName, exception.getMessage());
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - when service returns whitespace - should return whitespace")
    void getInttraCompanyIdForLogin_whenServiceReturnsWhitespace_shouldReturnWhitespace() {
        // Arrange
        String loginName = "test@example.com";
        String expectedCompanyId = "   ";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @ParameterizedTest
    @ValueSource(strings = {"user1@test.com", "user2@test.com", "user3@test.com"})
    @DisplayName("getInttraCompanyIdForLogin - with multiple users not found - should throw NotFoundException")
    void getInttraCompanyIdForLogin_withMultipleUsersNotFound_shouldThrowNotFoundException(String loginName) {
        // Arrange
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(null);

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                userServiceResource.getInttraCompanyIdForLogin(loginName)
        );
        assertEquals("No inttracompany found for loginname " + loginName, exception.getMessage());
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    // ==================== Edge Case Tests ====================

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with special characters in login - should handle correctly")
    void getInttraCompanyIdForLogin_withSpecialCharactersInLogin_shouldHandleCorrectly() {
        // Arrange
        String loginName = "user+test@example.com";
        String expectedCompanyId = "77777";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with very long login name - should handle correctly")
    void getInttraCompanyIdForLogin_withVeryLongLoginName_shouldHandleCorrectly() {
        // Arrange
        String loginName = "very.long.user.name.with.many.dots.and.segments@very.long.domain.name.example.com";
        String expectedCompanyId = "88888";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - called multiple times with same login - should return consistent results")
    void getInttraCompanyIdForLogin_calledMultipleTimesWithSameLogin_shouldReturnConsistentResults() {
        // Arrange
        String loginName = "test@example.com";
        String expectedCompanyId = "12345";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result1 = userServiceResource.getInttraCompanyIdForLogin(loginName);
        String result2 = userServiceResource.getInttraCompanyIdForLogin(loginName);
        String result3 = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result1);
        assertEquals(expectedCompanyId, result2);
        assertEquals(expectedCompanyId, result3);
        assertEquals(result1, result2);
        assertEquals(result2, result3);
        verify(userService, times(3)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - case sensitivity test - should preserve case in error message")
    void getInttraCompanyIdForLogin_caseSensitivityTest_shouldPreserveCaseInErrorMessage() {
        // Arrange
        String loginNameMixed = "Test@Example.COM";
        when(userService.getInttraCompanyIdForUserLogin(loginNameMixed)).thenReturn(null);

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                userServiceResource.getInttraCompanyIdForLogin(loginNameMixed)
        );
        assertEquals("No inttracompany found for loginname " + loginNameMixed, exception.getMessage());
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginNameMixed);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with company id containing special characters - should return correctly")
    void getInttraCompanyIdForLogin_withCompanyIdContainingSpecialCharacters_shouldReturnCorrectly() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "COMP-123-456";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with single character company id - should return correctly")
    void getInttraCompanyIdForLogin_withSingleCharacterCompanyId_shouldReturnCorrectly() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "1";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with very long company id - should return correctly")
    void getInttraCompanyIdForLogin_withVeryLongCompanyId_shouldReturnCorrectly() {
        // Arrange
        String loginName = "user@example.com";
        String expectedCompanyId = "1234567890123456789012345678901234567890";
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(expectedCompanyId);

        // Act
        String result = userServiceResource.getInttraCompanyIdForLogin(loginName);

        // Assert
        assertEquals(expectedCompanyId, result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin(loginName);
    }
}
