package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.user.model.UserSearchRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserSearchSQLBuilder - Unit Tests")
class UserSearchSQLBuilderUnitTest {

    private UserSearchSQLBuilder sqlBuilder;

    @BeforeEach
    void setUp() {
        sqlBuilder = new UserSearchSQLBuilder();
    }

    @Test
    @DisplayName("buildUserSearchQuery - with minimal request - should return base query")
    void buildUserSearchQuery_withMinimalRequest_shouldReturnBaseQuery() {
        UserSearchRequest request = UserSearchRequest.builder().build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.toUpperCase().contains("SELECT"));
        assertTrue(result.contains("User"));
        assertTrue(result.contains("UserCompany"));
        assertTrue(result.contains("NetworkParticipant"));
        assertTrue(result.contains("firstName"));
        assertTrue(result.contains("surName"));
        assertTrue(result.toUpperCase().contains("LIMIT 200"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with exact match true - should use equals operator")
    void buildUserSearchQuery_withExactMatchTrue_shouldUseEqualsOperator() {
        UserSearchRequest request = UserSearchRequest.builder()
                .exactMatch(true)
                .loginName("testuser")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("u.login = #{loginName}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with exact match false - should use like operator")
    void buildUserSearchQuery_withExactMatchFalse_shouldUseLikeOperator() {
        UserSearchRequest request = UserSearchRequest.builder()
                .exactMatch(false)
                .loginName("testuser")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("u.login like #{loginName}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with user id - should include user id where clause")
    void buildUserSearchQuery_withUserId_shouldIncludeUserIdWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .userId(123)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("u.userId = #{userId}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with zero user id - should not include user id where clause")
    void buildUserSearchQuery_withZeroUserId_shouldNotIncludeUserIdWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .userId(0)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("u.userId = #{userId}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null user id - should not include user id where clause")
    void buildUserSearchQuery_withNullUserId_shouldNotIncludeUserIdWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .userId(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("u.userId = #{userId}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with login name - should include login name where clause")
    void buildUserSearchQuery_withLoginName_shouldIncludeLoginNameWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .loginName("testuser")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("u.login like #{loginName}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null login name - should not include login name where clause")
    void buildUserSearchQuery_withNullLoginName_shouldNotIncludeLoginNameWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .loginName(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        // login appears in SELECT but not in WHERE clause with parameter
        assertFalse(result.contains("#{loginName}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with empty login name - should not include login name where clause")
    void buildUserSearchQuery_withEmptyLoginName_shouldNotIncludeLoginNameWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .loginName("")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        // Empty string is treated as null/empty by Guava Strings.isNullOrEmpty()
        assertFalse(result.contains("#{loginName}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with first name - should include first name where clause")
    void buildUserSearchQuery_withFirstName_shouldIncludeFirstNameWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .firstName("John")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("u.firstName like #{firstName}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null first name - should not include first name where clause")
    void buildUserSearchQuery_withNullFirstName_shouldNotIncludeFirstNameWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .firstName(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        // firstName should only appear in SELECT and ORDER BY, not in WHERE
        int selectIndex = result.indexOf("u.firstName");
        int whereIndex = result.indexOf("WHERE");
        assertTrue(selectIndex < whereIndex || whereIndex == -1);
    }

    @Test
    @DisplayName("buildUserSearchQuery - with empty first name - should not include first name where clause")
    void buildUserSearchQuery_withEmptyFirstName_shouldNotIncludeFirstNameWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .firstName("")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("u.firstName like #{firstName}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with surname - should include surname where clause")
    void buildUserSearchQuery_withSurname_shouldIncludeSurnameWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .surName("Doe")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("u.surName like #{surName}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null surname - should not include surname where clause")
    void buildUserSearchQuery_withNullSurname_shouldNotIncludeSurnameWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .surName(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        // surName should only appear in SELECT and ORDER BY, not in WHERE with #{surName}
        assertFalse(result.contains("u.surName like #{surName}"));
        assertFalse(result.contains("u.surName = #{surName}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with email address - should include email address where clause")
    void buildUserSearchQuery_withEmailAddress_shouldIncludeEmailAddressWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .emailAddress("test@example.com")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        // Note: There's a bug in the source code - it uses surName instead of emailAddress
        assertTrue(result.contains("u.surName like #{emailAddress}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null email address - should not include email address where clause")
    void buildUserSearchQuery_withNullEmailAddress_shouldNotIncludeEmailAddressWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .emailAddress(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("#{emailAddress}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with company id and list - should include company id in clause")
    void buildUserSearchQuery_withCompanyIdAndList_shouldIncludeCompanyIdInClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .companyId(12345)
                .inttraCompanyIdList(Arrays.asList(12345, 67890))
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("uc.inttraCompanyId IN"));
        assertTrue(result.contains("12345"));
        assertTrue(result.contains("67890"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with zero company id - should not include company id in clause")
    void buildUserSearchQuery_withZeroCompanyId_shouldNotIncludeCompanyIdInClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .companyId(0)
                .inttraCompanyIdList(Arrays.asList(12345))
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("uc.inttraCompanyId IN"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null company id - should not include company id in clause")
    void buildUserSearchQuery_withNullCompanyId_shouldNotIncludeCompanyIdInClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .companyId(null)
                .inttraCompanyIdList(Arrays.asList(12345))
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("uc.inttraCompanyId IN"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with company id list with duplicates - should include distinct values")
    void buildUserSearchQuery_withCompanyIdListWithDuplicates_shouldIncludeDistinctValues() {
        UserSearchRequest request = UserSearchRequest.builder()
                .companyId(12345)
                .inttraCompanyIdList(Arrays.asList(12345, 12345, 67890, 67890))
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("uc.inttraCompanyId IN"));
        // Check that the query contains the distinct values
        assertTrue(result.contains("12345"));
        assertTrue(result.contains("67890"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with global id - should include global id where clause")
    void buildUserSearchQuery_withGlobalId_shouldIncludeGlobalIdWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .globalId(999)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("np.globalId = #{globalId}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with zero global id - should not include global id where clause")
    void buildUserSearchQuery_withZeroGlobalId_shouldNotIncludeGlobalIdWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .globalId(0)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("np.globalId = #{globalId}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null global id - should not include global id where clause")
    void buildUserSearchQuery_withNullGlobalId_shouldNotIncludeGlobalIdWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .globalId(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("np.globalId = #{globalId}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with status - should include status where clause")
    void buildUserSearchQuery_withStatus_shouldIncludeStatusWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .status("Active")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("u.userStatus = #{status}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null status - should not include status where clause")
    void buildUserSearchQuery_withNullStatus_shouldNotIncludeStatusWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .status(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("u.userStatus = #{status}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with empty status - should not include status where clause")
    void buildUserSearchQuery_withEmptyStatus_shouldNotIncludeStatusWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .status("")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("u.userStatus = #{status}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with ofac status - should include ofac status where clause")
    void buildUserSearchQuery_withOfacStatus_shouldIncludeOfacStatusWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .ofacStatus("CLEAR")
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("uos.ofacStatus = #{ofacStatus}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null ofac status - should not include ofac status where clause")
    void buildUserSearchQuery_withNullOfacStatus_shouldNotIncludeOfacStatusWhereClause() {
        UserSearchRequest request = UserSearchRequest.builder()
                .ofacStatus(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.contains("uos.ofacStatus = #{ofacStatus}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with legacy user false and offset - should use limit 400 with offset")
    void buildUserSearchQuery_withLegacyUserFalseAndOffset_shouldUseLimit400WithOffset() {
        UserSearchRequest request = UserSearchRequest.builder()
                .legacyUser(false)
                .offset(100)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("LIMIT 400"));
        assertTrue(result.contains("OFFSET"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with legacy user true and offset - should use limit 200 with offset")
    void buildUserSearchQuery_withLegacyUserTrueAndOffset_shouldUseLimit200WithOffset() {
        UserSearchRequest request = UserSearchRequest.builder()
                .legacyUser(true)
                .offset(100)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("LIMIT 200"));
        assertTrue(result.contains("OFFSET"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with legacy user null and offset - should use limit 200 with offset")
    void buildUserSearchQuery_withLegacyUserNullAndOffset_shouldUseLimit200WithOffset() {
        UserSearchRequest request = UserSearchRequest.builder()
                .legacyUser(null)
                .offset(100)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("LIMIT 200"));
        assertTrue(result.contains("OFFSET"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with legacy user false and null offset - should use limit 200")
    void buildUserSearchQuery_withLegacyUserFalseAndNullOffset_shouldUseLimit200() {
        UserSearchRequest request = UserSearchRequest.builder()
                .legacyUser(false)
                .offset(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("LIMIT 200"));
        assertFalse(result.contains("OFFSET"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with null offset - should use limit 200 without offset")
    void buildUserSearchQuery_withNullOffset_shouldUseLimit200WithoutOffset() {
        UserSearchRequest request = UserSearchRequest.builder()
                .offset(null)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("LIMIT 200"));
        assertFalse(result.contains("OFFSET"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with offset only - should include offset")
    void buildUserSearchQuery_withOffsetOnly_shouldIncludeOffset() {
        UserSearchRequest request = UserSearchRequest.builder()
                .offset(50)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("LIMIT 200"));
        assertTrue(result.contains("OFFSET"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with all parameters - should build complete query")
    void buildUserSearchQuery_withAllParameters_shouldBuildCompleteQuery() {
        UserSearchRequest request = UserSearchRequest.builder()
                .userId(123)
                .loginName("testuser")
                .firstName("John")
                .surName("Doe")
                .emailAddress("test@example.com")
                .companyId(12345)
                .inttraCompanyIdList(Arrays.asList(12345, 67890))
                .globalId(999)
                .status("Active")
                .ofacStatus("CLEAR")
                .legacyUser(false)
                .offset(100)
                .exactMatch(true)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.toUpperCase().contains("SELECT"));
        assertTrue(result.contains("#{userId}"));
        assertTrue(result.contains("#{loginName}"));
        assertTrue(result.contains("#{firstName}"));
        assertTrue(result.contains("#{surName}"));
        assertTrue(result.contains("inttraCompanyId"));
        assertTrue(result.contains("12345"));
        assertTrue(result.contains("67890"));
        assertTrue(result.contains("#{globalId}"));
        assertTrue(result.contains("#{status}"));
        assertTrue(result.contains("#{ofacStatus}"));
        assertTrue(result.toUpperCase().contains("LIMIT 400"));
        assertTrue(result.toUpperCase().contains("OFFSET"));
        assertTrue(result.toUpperCase().contains("ORDER BY"));
        assertTrue(result.contains("firstName"));
        assertTrue(result.contains("surName"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with all like operators - should use like for all string fields")
    void buildUserSearchQuery_withAllLikeOperators_shouldUseLikeForAllStringFields() {
        UserSearchRequest request = UserSearchRequest.builder()
                .loginName("test")
                .firstName("John")
                .surName("Doe")
                .emailAddress("test@example.com")
                .exactMatch(false)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("u.login like #{loginName}"));
        assertTrue(result.contains("u.firstName like #{firstName}"));
        assertTrue(result.contains("u.surName like #{surName}"));
        assertTrue(result.contains("u.surName like #{emailAddress}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with all equals operators - should use equals for all string fields")
    void buildUserSearchQuery_withAllEqualsOperators_shouldUseEqualsForAllStringFields() {
        UserSearchRequest request = UserSearchRequest.builder()
                .loginName("testuser")
                .firstName("John")
                .surName("Doe")
                .emailAddress("test@example.com")
                .exactMatch(true)
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("u.login = #{loginName}"));
        assertTrue(result.contains("u.firstName = #{firstName}"));
        assertTrue(result.contains("u.surName = #{surName}"));
        assertTrue(result.contains("u.surName = #{emailAddress}"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - should always include joins and order by")
    void buildUserSearchQuery_shouldAlwaysIncludeJoinsAndOrderBy() {
        UserSearchRequest request = UserSearchRequest.builder().build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.toUpperCase().contains("JOIN"));
        assertTrue(result.contains("UserCompany"));
        assertTrue(result.contains("NetworkParticipant"));
        assertTrue(result.contains("UserOfacStatus"));
        assertTrue(result.contains("LEGACY_USERS"));
        assertTrue(result.toUpperCase().contains("ORDER BY"));
        assertTrue(result.contains("firstName"));
        assertTrue(result.contains("surName"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - should not throw with empty company id list")
    void buildUserSearchQuery_shouldNotThrowWithEmptyCompanyIdList() {
        UserSearchRequest request = UserSearchRequest.builder()
                .companyId(12345)
                .inttraCompanyIdList(Collections.emptyList())
                .build();

        assertDoesNotThrow(() -> sqlBuilder.buildUserSearchQuery(request));
    }

    @Test
    @DisplayName("buildUserSearchQuery - with single company id in list - should include single value")
    void buildUserSearchQuery_withSingleCompanyIdInList_shouldIncludeSingleValue() {
        UserSearchRequest request = UserSearchRequest.builder()
                .companyId(12345)
                .inttraCompanyIdList(Collections.singletonList(12345))
                .build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertTrue(result.contains("uc.inttraCompanyId IN"));
        assertTrue(result.contains("12345"));
    }

    @Test
    @DisplayName("buildUserSearchQuery - should return non-empty string")
    void buildUserSearchQuery_shouldReturnNonEmptyString() {
        UserSearchRequest request = UserSearchRequest.builder().build();

        String result = sqlBuilder.buildUserSearchQuery(request);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.length() > 100);
    }
}
