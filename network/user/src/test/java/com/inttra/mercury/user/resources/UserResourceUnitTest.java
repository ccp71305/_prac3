package com.inttra.mercury.user.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.model.CookieConsentAttributeType;
import com.inttra.mercury.user.model.ValidateResponse;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.service.UserService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UserResource - Unit Tests")
class UserResourceUnitTest {

    @Mock
    private UserService userService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private UserResource userResource;

    private InttraPrincipal testPrincipal;
    private User testUser;
    private LinkedUser testLinkedUser;

    @BeforeEach
    void setUp() {
        testPrincipal = createTestPrincipal();
        testUser = createTestUser();
        testLinkedUser = createTestLinkedUser();
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
    }

    // getInttraCompanyIdForLogin tests

    @Test
    @DisplayName("getInttraCompanyIdForLogin - with valid loginName - should return companyId")
    void getInttraCompanyIdForLogin_withValidLoginName_shouldReturnCompanyId() {
        when(userService.getInttraCompanyIdForUserLogin("testUser")).thenReturn("1000");

        String result = userResource.getInttraCompanyIdForLogin("testUser");

        assertNotNull(result);
        assertEquals("1000", result);
        verify(userService, times(1)).getInttraCompanyIdForUserLogin("testUser");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("getInttraCompanyIdForLogin - with null or empty loginName - should throw BadRequestException")
    void getInttraCompanyIdForLogin_withNullOrEmptyLoginName_shouldThrowBadRequestException(String loginName) {
        assertThrows(BadRequestException.class, () ->
            userResource.getInttraCompanyIdForLogin(loginName)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "  "})
    @DisplayName("getInttraCompanyIdForLogin - with whitespace loginName - should throw NotFoundException")
    void getInttraCompanyIdForLogin_withWhitespaceLoginName_shouldThrowNotFoundException(String loginName) {
        when(userService.getInttraCompanyIdForUserLogin(loginName)).thenReturn(null);
        
        assertThrows(NotFoundException.class, () ->
            userResource.getInttraCompanyIdForLogin(loginName)
        );
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - when service returns null - should throw NotFoundException")
    void getInttraCompanyIdForLogin_whenServiceReturnsNull_shouldThrowNotFoundException() {
        when(userService.getInttraCompanyIdForUserLogin("unknown")).thenReturn(null);

        assertThrows(NotFoundException.class, () ->
            userResource.getInttraCompanyIdForLogin("unknown")
        );
    }

    @Test
    @DisplayName("getInttraCompanyIdForLogin - when service returns empty string - should throw NotFoundException")
    void getInttraCompanyIdForLogin_whenServiceReturnsEmptyString_shouldThrowNotFoundException() {
        when(userService.getInttraCompanyIdForUserLogin("unknown")).thenReturn("");

        assertThrows(NotFoundException.class, () ->
            userResource.getInttraCompanyIdForLogin("unknown")
        );
    }

    // validateEmailAddress tests

    @Test
    @DisplayName("validateEmailAddress - with valid new email - should return valid true")
    void validateEmailAddress_withValidNewEmail_shouldReturnValidTrue() {
        when(userService.validateUserEmailAddress("new@test.com")).thenReturn(true);
        when(userService.emailAddressExists("new@test.com")).thenReturn(false);

        ValidateResponse result = userResource.validateEmailAddress("new@test.com");

        assertNotNull(result);
        assertEquals("EmailAddress", result.getPropertyToValidate());
        assertTrue(result.getIsValid());
        verify(userService, times(1)).validateUserEmailAddress("new@test.com");
        verify(userService, times(1)).emailAddressExists("new@test.com");
    }

    @Test
    @DisplayName("validateEmailAddress - with existing email - should return valid false")
    void validateEmailAddress_withExistingEmail_shouldReturnValidFalse() {
        when(userService.validateUserEmailAddress("existing@test.com")).thenReturn(true);
        when(userService.emailAddressExists("existing@test.com")).thenReturn(true);

        ValidateResponse result = userResource.validateEmailAddress("existing@test.com");

        assertNotNull(result);
        assertEquals("EmailAddress", result.getPropertyToValidate());
        assertFalse(result.getIsValid());
    }

    @Test
    @DisplayName("validateEmailAddress - with invalid email format - should return valid false")
    void validateEmailAddress_withInvalidEmailFormat_shouldReturnValidFalse() {
        when(userService.validateUserEmailAddress("invalid@10minutemail.com")).thenReturn(false);

        ValidateResponse result = userResource.validateEmailAddress("invalid@10minutemail.com");

        assertNotNull(result);
        assertEquals("EmailAddress", result.getPropertyToValidate());
        assertFalse(result.getIsValid());
        verify(userService, times(1)).validateUserEmailAddress("invalid@10minutemail.com");
    }

    @ParameterizedTest
    @ValueSource(strings = {"test@example.com", "user@domain.org", "admin@company.net"})
    @DisplayName("validateEmailAddress - with multiple valid emails - should validate correctly")
    void validateEmailAddress_withMultipleValidEmails_shouldValidateCorrectly(String email) {
        when(userService.validateUserEmailAddress(email)).thenReturn(true);
        when(userService.emailAddressExists(email)).thenReturn(false);

        ValidateResponse result = userResource.validateEmailAddress(email);

        assertNotNull(result);
        assertTrue(result.getIsValid());
    }

    // createUser tests

    @Test
    @DisplayName("createUser - with valid user and authorization - should create and return user")
    void createUser_withValidUserAndAuthorization_shouldCreateAndReturnUser() {
        User newUser = createTestUser();
        newUser.setUserId(100);
        when(userService.createUser(any(InttraPrincipal.class), any(User.class), anyString()))
            .thenReturn(newUser);

        User result = userResource.createUser(securityContext, testUser, "Bearer token123");

        assertNotNull(result);
        assertEquals(100, result.getUserId());
        verify(userService, times(1)).createUser(any(InttraPrincipal.class), eq(testUser), eq("Bearer token123"));
    }

    @Test
    @DisplayName("createUser - with null user - should invoke service")
    void createUser_withNullUser_shouldInvokeService() {
        when(userService.createUser(any(InttraPrincipal.class), any(), anyString()))
            .thenReturn(null);

        userResource.createUser(securityContext, null, "Bearer token123");

        verify(userService, times(1)).createUser(any(InttraPrincipal.class), any(), eq("Bearer token123"));
    }

    // createSSOUser tests

    @Test
    @DisplayName("createSSOUser - with valid SSO user - should create and return user")
    void createSSOUser_withValidSSOUser_shouldCreateAndReturnUser() {
        User ssoUser = createTestUser();
        ssoUser.setUserId(200);
        ssoUser.setIdpProvider("AZURE_AD");
        when(userService.createSSOUser(any(InttraPrincipal.class), any(User.class), anyString()))
            .thenReturn(ssoUser);

        User result = userResource.createSSOUser(securityContext, testUser, "Bearer token456");

        assertNotNull(result);
        assertEquals(200, result.getUserId());
        verify(userService, times(1)).createSSOUser(any(InttraPrincipal.class), eq(testUser), eq("Bearer token456"));
    }

    @Test
    @DisplayName("createSSOUser - with different idpProviders - should create users")
    void createSSOUser_withDifferentIdpProviders_shouldCreateUsers() {
        User ssoUser = createTestUser();
        ssoUser.setIdpProvider("OKTA");
        when(userService.createSSOUser(any(InttraPrincipal.class), any(User.class), anyString()))
            .thenReturn(ssoUser);

        User result = userResource.createSSOUser(securityContext, ssoUser, "Bearer token789");

        assertNotNull(result);
        verify(userService, times(1)).createSSOUser(any(InttraPrincipal.class), eq(ssoUser), anyString());
    }

    // getUser tests

    @Test
    @DisplayName("getUser - with valid userId - should return user")
    void getUser_withValidUserId_shouldReturnUser() {
        when(userService.getUser(any(InttraPrincipal.class), eq(123)))
            .thenReturn(testUser);

        User result = userResource.getUser(securityContext, 123);

        assertNotNull(result);
        assertEquals("testuser@example.com", result.getEmailAddress());
        verify(userService, times(1)).getUser(any(InttraPrincipal.class), eq(123));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100, 999, 5000})
    @DisplayName("getUser - with multiple userIds - should return users")
    void getUser_withMultipleUserIds_shouldReturnUsers(int userId) {
        when(userService.getUser(any(InttraPrincipal.class), eq(userId)))
            .thenReturn(testUser);

        User result = userResource.getUser(securityContext, userId);

        assertNotNull(result);
        verify(userService, times(1)).getUser(any(InttraPrincipal.class), eq(userId));
    }

    // addLinkedUser tests

    @Test
    @DisplayName("addLinkedUser - with new linked user (id=0) - should add and return")
    void addLinkedUser_withNewLinkedUser_shouldAddAndReturn() {
        LinkedUser newLinkedUser = LinkedUser.builder()
            .id(0)
            .userId(100)
            .linkedUserId(200)
            .build();
        
        LinkedUser createdLinkedUser = LinkedUser.builder()
            .id(1)
            .userId(100)
            .linkedUserId(200)
            .active(true)
            .build();
        
        when(userService.addLinkedUser(any(InttraPrincipal.class), eq(100), eq(200)))
            .thenReturn(createdLinkedUser);

        LinkedUser result = userResource.addLinkedUser(securityContext, newLinkedUser);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertTrue(result.isActive());
        verify(userService, times(1)).addLinkedUser(any(InttraPrincipal.class), eq(100), eq(200));
    }

    @Test
    @DisplayName("addLinkedUser - with existing linked user (id>0) - should update and return")
    void addLinkedUser_withExistingLinkedUser_shouldUpdateAndReturn() {
        LinkedUser existingLinkedUser = LinkedUser.builder()
            .id(5)
            .userId(100)
            .linkedUserId(300)
            .active(false)
            .build();
        
        LinkedUser updatedLinkedUser = LinkedUser.builder()
            .id(5)
            .userId(100)
            .linkedUserId(300)
            .active(false)
            .build();
        
        when(userService.updateLinkedUser(any(InttraPrincipal.class), eq(existingLinkedUser)))
            .thenReturn(updatedLinkedUser);

        LinkedUser result = userResource.addLinkedUser(securityContext, existingLinkedUser);

        assertNotNull(result);
        assertEquals(5, result.getId());
        assertFalse(result.isActive());
        verify(userService, times(1)).updateLinkedUser(any(InttraPrincipal.class), eq(existingLinkedUser));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100})
    @DisplayName("addLinkedUser - with different existing ids - should update")
    void addLinkedUser_withDifferentExistingIds_shouldUpdate(int id) {
        LinkedUser existingLinkedUser = LinkedUser.builder()
            .id(id)
            .userId(100)
            .linkedUserId(200)
            .build();
        
        when(userService.updateLinkedUser(any(InttraPrincipal.class), any(LinkedUser.class)))
            .thenReturn(existingLinkedUser);

        LinkedUser result = userResource.addLinkedUser(securityContext, existingLinkedUser);

        assertNotNull(result);
        verify(userService, times(1)).updateLinkedUser(any(InttraPrincipal.class), eq(existingLinkedUser));
    }

    // deleteLinkedUser tests

    @Test
    @DisplayName("deleteLinkedUser - with valid id - should invoke service")
    void deleteLinkedUser_withValidId_shouldInvokeService() {
        doNothing().when(userService).deleteLinkedUser(123);

        userResource.deleteLinkedUser(123);

        verify(userService, times(1)).deleteLinkedUser(123);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 50, 999, 10000})
    @DisplayName("deleteLinkedUser - with multiple ids - should delete")
    void deleteLinkedUser_withMultipleIds_shouldDelete(int id) {
        doNothing().when(userService).deleteLinkedUser(id);

        userResource.deleteLinkedUser(id);

        verify(userService, times(1)).deleteLinkedUser(id);
    }

    @Test
    @DisplayName("deleteLinkedUser - with zero id - should invoke service")
    void deleteLinkedUser_withZeroId_shouldInvokeService() {
        doNothing().when(userService).deleteLinkedUser(0);

        userResource.deleteLinkedUser(0);

        verify(userService, times(1)).deleteLinkedUser(0);
    }

    // getLinkedUserById tests

    @Test
    @DisplayName("getLinkedUserById - with valid id - should return linked user")
    void getLinkedUserById_withValidId_shouldReturnLinkedUser() {
        when(userService.getLinkedUserById(456))
            .thenReturn(testLinkedUser);

        LinkedUser result = userResource.getLinkedUserById(456);

        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(userService, times(1)).getLinkedUserById(456);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 25, 500, 9999})
    @DisplayName("getLinkedUserById - with multiple ids - should return linked users")
    void getLinkedUserById_withMultipleIds_shouldReturnLinkedUsers(int id) {
        when(userService.getLinkedUserById(id))
            .thenReturn(testLinkedUser);

        LinkedUser result = userResource.getLinkedUserById(id);

        assertNotNull(result);
        verify(userService, times(1)).getLinkedUserById(id);
    }

    @Test
    @DisplayName("getLinkedUserById - when not found - should return null")
    void getLinkedUserById_whenNotFound_shouldReturnNull() {
        when(userService.getLinkedUserById(999))
            .thenReturn(null);

        LinkedUser result = userResource.getLinkedUserById(999);

        assertEquals(null, result);
    }

    // updatePayCargoLegal tests

    @Test
    @DisplayName("updatePayCargoLegal - with accepted status - should return true")
    void updatePayCargoLegal_withAcceptedStatus_shouldReturnTrue() {
        User principal = createTestUser();
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(userService.updatePayCargoLegal(any(User.class), eq(true)))
            .thenReturn(true);

        boolean result = userResource.updatePayCargoLegal(securityContext, LegalAgreementStatus.accepted);

        assertTrue(result);
        verify(userService, times(1)).updatePayCargoLegal(any(User.class), eq(true));
    }

    @Test
    @DisplayName("updatePayCargoLegal - with declined status - should return false")
    void updatePayCargoLegal_withDeclinedStatus_shouldReturnFalse() {
        User principal = createTestUser();
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(userService.updatePayCargoLegal(any(User.class), eq(false)))
            .thenReturn(false);

        boolean result = userResource.updatePayCargoLegal(securityContext, LegalAgreementStatus.declined);

        assertFalse(result);
        verify(userService, times(1)).updatePayCargoLegal(any(User.class), eq(false));
    }

    @Test
    @DisplayName("updatePayCargoLegal - with accepted status returning true - should succeed")
    void updatePayCargoLegal_withAcceptedStatusReturningTrue_shouldSucceed() {
        User principal = createTestUser();
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(userService.updatePayCargoLegal(any(User.class), eq(true)))
            .thenReturn(true);

        boolean result = userResource.updatePayCargoLegal(securityContext, LegalAgreementStatus.accepted);

        assertTrue(result);
    }

    // upsertCookieConsent tests

    @Test
    @DisplayName("upsertCookieConsent - with valid attributes - should invoke service")
    void upsertCookieConsent_withValidAttributes_shouldInvokeService() {
        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Cookie_Consent, true);
        attributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, false);
        
        doNothing().when(userService).upsertCookieConsentAttributes(
            any(InttraPrincipal.class), eq(100), eq(attributes)
        );

        userResource.upsertCookieConsent(securityContext, 100, attributes);

        verify(userService, times(1)).upsertCookieConsentAttributes(
            any(InttraPrincipal.class), eq(100), eq(attributes)
        );
    }

    @Test
    @DisplayName("upsertCookieConsent - with empty attributes - should invoke service")
    void upsertCookieConsent_withEmptyAttributes_shouldInvokeService() {
        Map<CookieConsentAttributeType, Object> emptyAttributes = Collections.emptyMap();
        
        doNothing().when(userService).upsertCookieConsentAttributes(
            any(InttraPrincipal.class), eq(200), eq(emptyAttributes)
        );

        userResource.upsertCookieConsent(securityContext, 200, emptyAttributes);

        verify(userService, times(1)).upsertCookieConsentAttributes(
            any(InttraPrincipal.class), eq(200), eq(emptyAttributes)
        );
    }

    @Test
    @DisplayName("upsertCookieConsent - with all consent types - should invoke service")
    void upsertCookieConsent_withAllConsentTypes_shouldInvokeService() {
        Map<CookieConsentAttributeType, Object> allAttributes = new HashMap<>();
        allAttributes.put(CookieConsentAttributeType.Cookie_Consent, true);
        allAttributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, true);
        allAttributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, false);
        
        doNothing().when(userService).upsertCookieConsentAttributes(
            any(InttraPrincipal.class), anyInt(), any()
        );

        userResource.upsertCookieConsent(securityContext, 300, allAttributes);

        verify(userService, times(1)).upsertCookieConsentAttributes(
            any(InttraPrincipal.class), eq(300), eq(allAttributes)
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100, 500, 9999})
    @DisplayName("upsertCookieConsent - with multiple user ids - should invoke service")
    void upsertCookieConsent_withMultipleUserIds_shouldInvokeService(int userId) {
        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Cookie_Consent, true);
        
        doNothing().when(userService).upsertCookieConsentAttributes(
            any(InttraPrincipal.class), eq(userId), any()
        );

        userResource.upsertCookieConsent(securityContext, userId, attributes);

        verify(userService, times(1)).upsertCookieConsentAttributes(
            any(InttraPrincipal.class), eq(userId), any()
        );
    }

    // getCookieConsent tests

    @Test
    @DisplayName("getCookieConsent - with valid userId - should return attributes")
    void getCookieConsent_withValidUserId_shouldReturnAttributes() {
        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Cookie_Consent, true);
        attributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, false);
        
        when(userService.getCookieConsentAttributes(any(InttraPrincipal.class), eq(100)))
            .thenReturn(attributes);

        Map<CookieConsentAttributeType, Object> result = userResource.getCookieConsent(securityContext, 100);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue((Boolean) result.get(CookieConsentAttributeType.Cookie_Consent));
        assertFalse((Boolean) result.get(CookieConsentAttributeType.Functional_Cookie_Consent));
        verify(userService, times(1)).getCookieConsentAttributes(any(InttraPrincipal.class), eq(100));
    }

    @Test
    @DisplayName("getCookieConsent - with no attributes - should return empty map")
    void getCookieConsent_withNoAttributes_shouldReturnEmptyMap() {
        when(userService.getCookieConsentAttributes(any(InttraPrincipal.class), eq(200)))
            .thenReturn(Collections.emptyMap());

        Map<CookieConsentAttributeType, Object> result = userResource.getCookieConsent(securityContext, 200);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 50, 999})
    @DisplayName("getCookieConsent - with multiple user ids - should return attributes")
    void getCookieConsent_withMultipleUserIds_shouldReturnAttributes(int userId) {
        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Cookie_Consent, true);
        
        when(userService.getCookieConsentAttributes(any(InttraPrincipal.class), eq(userId)))
            .thenReturn(attributes);

        Map<CookieConsentAttributeType, Object> result = userResource.getCookieConsent(securityContext, userId);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    // Helper methods

    private InttraPrincipal createTestPrincipal() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("12345");
        principal.setCompanyId(1000);
        return principal;
    }

    private User createTestUser() {
        return User.builder()
            .userId(100)
            .loginName("testuser")
            .emailAddress("testuser@example.com")
            .firstName("Test")
            .surName("User")
            .companyId(1000)
            .build();
    }

    private LinkedUser createTestLinkedUser() {
        return LinkedUser.builder()
            .id(1)
            .userId(100)
            .linkedUserId(200)
            .active(true)
            .createdDate(new Date())
            .lastModifiedDate(new Date())
            .build();
    }
}
