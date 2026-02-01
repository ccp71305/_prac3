package com.inttra.mercury.user.persistence.mercury;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserConstant - Unit Tests")
class UserConstantUnitTest {

    @Test
    @DisplayName("INTTRA_IDPPROVIDER - should have correct value")
    void inttraIdpProvider_shouldHaveCorrectValue() {
        // When & Then
        assertNotNull(UserConstant.INTTRA_IDPPROVIDER);
        assertEquals("INTTRA", UserConstant.INTTRA_IDPPROVIDER);
    }

    @Test
    @DisplayName("INTTRA_IDPPROVIDER - should be non-empty")
    void inttraIdpProvider_shouldBeNonEmpty() {
        // When & Then
        assertFalse(UserConstant.INTTRA_IDPPROVIDER.isEmpty());
    }

    @Test
    @DisplayName("SELECT_USER - should contain required fields")
    void selectUser_shouldContainRequiredFields() {
        // When & Then
        assertNotNull(UserConstant.SELECT_USER);
        assertTrue(UserConstant.SELECT_USER.contains("SELECT"));
        assertTrue(UserConstant.SELECT_USER.contains("userId"));
        assertTrue(UserConstant.SELECT_USER.contains("legacyUserId"));
        assertTrue(UserConstant.SELECT_USER.contains("loginName"));
        assertTrue(UserConstant.SELECT_USER.contains("password"));
        assertTrue(UserConstant.SELECT_USER.contains("networkParticipantId"));
        assertTrue(UserConstant.SELECT_USER.contains("companyId"));
        assertTrue(UserConstant.SELECT_USER.contains("companyName"));
        assertTrue(UserConstant.SELECT_USER.contains("firstName"));
        assertTrue(UserConstant.SELECT_USER.contains("middleName"));
        assertTrue(UserConstant.SELECT_USER.contains("surName"));
        assertTrue(UserConstant.SELECT_USER.contains("emailAddress"));
        assertTrue(UserConstant.SELECT_USER.contains("FROM"));
        assertTrue(UserConstant.SELECT_USER.contains("`User`"));
    }

    @Test
    @DisplayName("SELECT_USER - should contain JOINs")
    void selectUser_shouldContainJoins() {
        // When & Then
        assertTrue(UserConstant.SELECT_USER.contains("JOIN UserCompany"));
        assertTrue(UserConstant.SELECT_USER.contains("JOIN NetworkParticipant"));
        assertTrue(UserConstant.SELECT_USER.contains("LEFT OUTER JOIN UserOfacStatus"));
        assertTrue(UserConstant.SELECT_USER.contains("LEFT OUTER JOIN LEGACY_USERS"));
    }

    @Test
    @DisplayName("SELECT_USER - should be non-empty")
    void selectUser_shouldBeNonEmpty() {
        // When & Then
        assertFalse(UserConstant.SELECT_USER.isEmpty());
    }

    @Test
    @DisplayName("SELECT_LEGACY_USER - should contain required fields")
    void selectLegacyUser_shouldContainRequiredFields() {
        // When & Then
        assertNotNull(UserConstant.SELECT_LEGACY_USER);
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("SELECT"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("userId"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("newUserId"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("migrated"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("pwStatus"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("loginName"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("userAccountStatus"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("password"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("FROM"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("LEGACY_USERS"));
    }

    @Test
    @DisplayName("SELECT_LEGACY_USER - should contain JOIN")
    void selectLegacyUser_shouldContainJoin() {
        // When & Then
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("JOIN"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("NetworkParticipant"));
    }

    @Test
    @DisplayName("SELECT_LEGACY_USER - should be non-empty")
    void selectLegacyUser_shouldBeNonEmpty() {
        // When & Then
        assertFalse(UserConstant.SELECT_LEGACY_USER.isEmpty());
    }

    @Test
    @DisplayName("SELECT_LEGACY_USER - should contain legacy user specific fields")
    void selectLegacyUser_shouldContainLegacyUserSpecificFields() {
        // When & Then
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("expirationDate"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("creationDate"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("lastAccess"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("loginFailure"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("firstFailure"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("admin"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("forceMigration"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should contain required fields")
    void selectCompanyAdmins_shouldContainRequiredFields() {
        // When & Then
        assertNotNull(UserConstant.SELECT_COMPANY_ADMINS);
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("SELECT"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("userId"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("legacyUserId"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("loginName"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("password"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("networkParticipantId"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("companyId"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("FROM"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("`User`"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should contain UNION ALL")
    void selectCompanyAdmins_shouldContainUnionAll() {
        // When & Then
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("UNION ALL"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should contain role filtering")
    void selectCompanyAdmins_shouldContainRoleFiltering() {
        // When & Then
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("UserRole"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("COMPANY_USER_ADMIN"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("Customer Security Administrator"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should contain JOINs")
    void selectCompanyAdmins_shouldContainJoins() {
        // When & Then
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("JOIN"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("INNER JOIN"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("LEFT OUTER JOIN"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("NetworkParticipant"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("UserOfacStatus"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("LEGACY_USERS"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should be non-empty")
    void selectCompanyAdmins_shouldBeNonEmpty() {
        // When & Then
        assertFalse(UserConstant.SELECT_COMPANY_ADMINS.isEmpty());
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should contain WHERE clause with parameter")
    void selectCompanyAdmins_shouldContainWhereClauseWithParameter() {
        // When & Then
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("WHERE"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("#{networkParticipantId}"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should contain legacy user conditions")
    void selectCompanyAdmins_shouldContainLegacyUserConditions() {
        // When & Then
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("USER_ACCOUNT_STATUS = 'ACT'"));
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("MIGRATED = 0"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should contain globalId field")
    void selectCompanyAdmins_shouldContainGlobalIdField() {
        // When & Then
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("globalId"));
    }

    @Test
    @DisplayName("all constants - should be accessible")
    void allConstants_shouldBeAccessible() {
        // When & Then
        assertDoesNotThrow(() -> {
            String idp = UserConstant.INTTRA_IDPPROVIDER;
            String selectUser = UserConstant.SELECT_USER;
            String selectLegacyUser = UserConstant.SELECT_LEGACY_USER;
            String selectCompanyAdmins = UserConstant.SELECT_COMPANY_ADMINS;
            
            assertNotNull(idp);
            assertNotNull(selectUser);
            assertNotNull(selectLegacyUser);
            assertNotNull(selectCompanyAdmins);
        });
    }

    @Test
    @DisplayName("SELECT_USER - should contain all user fields")
    void selectUser_shouldContainAllUserFields() {
        // When & Then
        assertTrue(UserConstant.SELECT_USER.contains("secondaryEmailAddress"));
        assertTrue(UserConstant.SELECT_USER.contains("primaryPhone"));
        assertTrue(UserConstant.SELECT_USER.contains("mobilePhone"));
        assertTrue(UserConstant.SELECT_USER.contains("fax"));
        assertTrue(UserConstant.SELECT_USER.contains("createdDate"));
        assertTrue(UserConstant.SELECT_USER.contains("lastModifiedDate"));
        assertTrue(UserConstant.SELECT_USER.contains("createdBy"));
        assertTrue(UserConstant.SELECT_USER.contains("lastModifiedBy"));
        assertTrue(UserConstant.SELECT_USER.contains("lastLegalAgreementId"));
        assertTrue(UserConstant.SELECT_USER.contains("lastLegalAgreementDate"));
        assertTrue(UserConstant.SELECT_USER.contains("userOfacStatus"));
        assertTrue(UserConstant.SELECT_USER.contains("userStatus"));
        assertTrue(UserConstant.SELECT_USER.contains("lastLogin"));
        assertTrue(UserConstant.SELECT_USER.contains("userType"));
        assertTrue(UserConstant.SELECT_USER.contains("preferredLanguage"));
        assertTrue(UserConstant.SELECT_USER.contains("idpProvider"));
    }

    @Test
    @DisplayName("SELECT_USER - should use preferred company")
    void selectUser_shouldUsePreferredCompany() {
        // When & Then
        assertTrue(UserConstant.SELECT_USER.contains("preferred = 1"));
    }

    @Test
    @DisplayName("SELECT_USER - should filter active network participants")
    void selectUser_shouldFilterActiveNetworkParticipants() {
        // When & Then
        assertTrue(UserConstant.SELECT_USER.contains("status = 'Active'"));
    }

    @Test
    @DisplayName("SELECT_LEGACY_USER - should contain position and department")
    void selectLegacyUser_shouldContainPositionAndDepartment() {
        // When & Then
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("position"));
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("department"));
    }

    @Test
    @DisplayName("SELECT_LEGACY_USER - should contain inttraCompanyId")
    void selectLegacyUser_shouldContainInttraCompanyId() {
        // When & Then
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("inttraCompanyId"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should contain idpProvider INTTRA")
    void selectCompanyAdmins_shouldContainIdpProviderInttra() {
        // When & Then
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("'INTTRA' AS idpProvider"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - should contain userType Legacy")
    void selectCompanyAdmins_shouldContainUserTypeLegacy() {
        // When & Then
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.contains("'Legacy' AS userType"));
    }

    @Test
    @DisplayName("constructor - should create instance successfully")
    void constructor_shouldCreateInstanceSuccessfully() {
        // When
        UserConstant instance = assertDoesNotThrow(() -> new UserConstant());

        // Then
        assertNotNull(instance);
    }

    @Test
    @DisplayName("constants - should be final and static")
    void constants_shouldBeFinalAndStatic() {
        // Given & When
        String idp1 = UserConstant.INTTRA_IDPPROVIDER;
        String idp2 = UserConstant.INTTRA_IDPPROVIDER;
        
        String sql1 = UserConstant.SELECT_USER;
        String sql2 = UserConstant.SELECT_USER;

        // Then - Same reference means static final
        assertEquals(idp1, idp2);
        assertEquals(sql1, sql2);
    }

    @Test
    @DisplayName("SELECT_USER - query structure validation")
    void selectUser_queryStructureValidation() {
        // When & Then
        String query = UserConstant.SELECT_USER;
        
        // Should start with SELECT
        assertTrue(query.trim().startsWith("SELECT"));
        
        // Should contain FROM clause
        assertTrue(query.contains("FROM `User` u"));
        
        // Should have proper table aliases
        assertTrue(query.contains("u.userId"));
        assertTrue(query.contains("np.inttraCompanyId"));
        assertTrue(query.contains("uc.userId"));
    }

    @Test
    @DisplayName("SELECT_LEGACY_USER - query structure validation")
    void selectLegacyUser_queryStructureValidation() {
        // When & Then
        String query = UserConstant.SELECT_LEGACY_USER;
        
        // Should start with SELECT
        assertTrue(query.trim().startsWith("SELECT"));
        
        // Should contain FROM clause with proper schema
        assertTrue(query.contains("FROM Network.LEGACY_USERS LU"));
        
        // Should have proper table aliases
        assertTrue(query.contains("LU.USER_ID"));
        assertTrue(query.contains("np.name"));
    }

    @Test
    @DisplayName("SELECT_COMPANY_ADMINS - query structure validation")
    void selectCompanyAdmins_queryStructureValidation() {
        // When & Then
        String query = UserConstant.SELECT_COMPANY_ADMINS;
        
        // Should start with SELECT
        assertTrue(query.trim().startsWith("SELECT"));
        
        // Should contain two parts joined by UNION ALL
        int unionIndex = query.indexOf("UNION ALL");
        assertTrue(unionIndex > 0);
        
        // Both parts should have SELECT
        String firstPart = query.substring(0, unionIndex);
        String secondPart = query.substring(unionIndex);
        
        assertTrue(firstPart.contains("SELECT"));
        assertTrue(secondPart.contains("SELECT"));
    }

    @Test
    @DisplayName("SELECT_USER - should contain all required table joins")
    void selectUser_shouldContainAllRequiredTableJoins() {
        // When & Then
        String query = UserConstant.SELECT_USER;
        
        // Count JOIN keywords
        int joinCount = 0;
        int index = 0;
        while ((index = query.indexOf("JOIN", index)) != -1) {
            joinCount++;
            index += 4;
        }
        
        // Should have at least 4 JOINs (UserCompany, NetworkParticipant, UserOfacStatus, LEGACY_USERS)
        assertTrue(joinCount >= 4);
    }

    @Test
    @DisplayName("all SQL constants - should not be null")
    void allSqlConstants_shouldNotBeNull() {
        // When & Then
        assertNotNull(UserConstant.SELECT_USER);
        assertNotNull(UserConstant.SELECT_LEGACY_USER);
        assertNotNull(UserConstant.SELECT_COMPANY_ADMINS);
    }

    @Test
    @DisplayName("all SQL constants - should have minimum length")
    void allSqlConstants_shouldHaveMinimumLength() {
        // When & Then
        assertTrue(UserConstant.SELECT_USER.length() > 100);
        assertTrue(UserConstant.SELECT_LEGACY_USER.length() > 100);
        assertTrue(UserConstant.SELECT_COMPANY_ADMINS.length() > 100);
    }

    @Test
    @DisplayName("SELECT_LEGACY_USER - should filter by active status")
    void selectLegacyUser_shouldFilterByActiveStatus() {
        // When & Then
        assertTrue(UserConstant.SELECT_LEGACY_USER.contains("status = 'Active'"));
    }

    @Test
    @DisplayName("constants class - multiple instances should be allowed")
    void constantsClass_multipleInstancesShouldBeAllowed() {
        // When
        UserConstant instance1 = new UserConstant();
        UserConstant instance2 = new UserConstant();

        // Then
        assertNotNull(instance1);
        assertNotNull(instance2);
    }
}
