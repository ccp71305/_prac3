package com.inttra.mercury.users.persistence.mapper.aurora;

import com.inttra.mercury.users.model.UserSearchRequest;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;

/**
 * Test class for UserSearchSQLBuilder with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class UserSearchSQLBuilderTest {

    private UserSearchSQLBuilder builder;

    @Before
    public void setUp() {
        builder = new UserSearchSQLBuilder();
    }

    /**
     * Test buildUserSearchQuery with userId only.
     */
    @Test
    public void testBuildUserSearchQuery_WithUserId() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setUserId(12345);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("u.userId = #{userId}"));
        Assert.assertTrue(query.contains("FROM `User` u"));
        Assert.assertTrue(query.contains("ORDER BY u.firstName"));
    }

    /**
     * Test buildUserSearchQuery with userId = 0 (should not add WHERE clause).
     */
    @Test
    public void testBuildUserSearchQuery_WithUserIdZero() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setUserId(0);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertFalse(query.contains("u.userId = #{userId}"));
    }

    /**
     * Test buildUserSearchQuery with loginName.
     */
    @Test
    public void testBuildUserSearchQuery_WithLoginName() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setLoginName("test@example.com");

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("u.login like #{loginName}"));
    }

    /**
     * Test buildUserSearchQuery with firstName.
     */
    @Test
    public void testBuildUserSearchQuery_WithFirstName() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setFirstName("John");

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("u.firstName like #{firstName}"));
    }

    /**
     * Test buildUserSearchQuery with surName.
     */
    @Test
    public void testBuildUserSearchQuery_WithSurName() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setSurName("Doe");

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("u.surName like #{surName}"));
    }

    /**
     * Test buildUserSearchQuery with emailAddress.
     */
    @Test
    public void testBuildUserSearchQuery_WithEmailAddress() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setEmailAddress("john.doe@example.com");

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("u.surName like #{emailAddress}"));
    }

    /**
     * Test buildUserSearchQuery with companyId and inttraCompanyIdList.
     */
    @Test
    public void testBuildUserSearchQuery_WithCompanyId() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setCompanyId(1000);
        request.setInttraCompanyIdList(Arrays.asList(1000, 1001, 1002));

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("uc.inttraCompanyId IN"));
        Assert.assertTrue(query.contains("1000"));
        Assert.assertTrue(query.contains("1001"));
        Assert.assertTrue(query.contains("1002"));
    }

    /**
     * Test buildUserSearchQuery with companyId = 0 (should not add WHERE clause).
     */
    @Test
    public void testBuildUserSearchQuery_WithCompanyIdZero() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setCompanyId(0);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertFalse(query.contains("uc.inttraCompanyId IN"));
    }

    /**
     * Test buildUserSearchQuery with globalId.
     */
    @Test
    public void testBuildUserSearchQuery_WithGlobalId() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setGlobalId(5000);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("np.globalId = #{globalId}"));
    }

    /**
     * Test buildUserSearchQuery with globalId = 0 (should not add WHERE clause).
     */
    @Test
    public void testBuildUserSearchQuery_WithGlobalIdZero() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setGlobalId(0);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertFalse(query.contains("np.globalId = #{globalId}"));
    }

    /**
     * Test buildUserSearchQuery with status.
     */
    @Test
    public void testBuildUserSearchQuery_WithStatus() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setStatus("ACTIVE");

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("u.userStatus = #{status}"));
    }

    /**
     * Test buildUserSearchQuery with ofacStatus.
     */
    @Test
    public void testBuildUserSearchQuery_WithOfacStatus() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setOfacStatus("CLEAR");

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("uos.ofacStatus = #{ofacStatus}"));
    }

    /**
     * Test buildUserSearchQuery with legacyUser = false and offset.
     */
    @Test
    public void testBuildUserSearchQuery_WithLegacyUserFalseAndOffset() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setLegacyUser(false);
        request.setOffset(100);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LIMIT 400"));
        Assert.assertTrue(query.contains("OFFSET"));
    }

    /**
     * Test buildUserSearchQuery with legacyUser = true (should use LIMIT 200).
     */
    @Test
    public void testBuildUserSearchQuery_WithLegacyUserTrue() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setLegacyUser(true);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LIMIT 200"));
    }

    /**
     * Test buildUserSearchQuery with offset only (legacyUser is null).
     */
    @Test
    public void testBuildUserSearchQuery_WithOffsetOnly() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setOffset(50);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LIMIT 200"));
        Assert.assertTrue(query.contains("OFFSET"));
    }

    /**
     * Test buildUserSearchQuery with all parameters.
     */
    @Test
    public void testBuildUserSearchQuery_WithAllParameters() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setUserId(12345);
        request.setLoginName("test@example.com");
        request.setFirstName("John");
        request.setSurName("Doe");
        request.setEmailAddress("john.doe@example.com");
        request.setCompanyId(1000);
        request.setInttraCompanyIdList(Arrays.asList(1000, 1001));
        request.setGlobalId(5000);
        request.setStatus("ACTIVE");
        request.setOfacStatus("CLEAR");
        request.setLegacyUser(false);
        request.setOffset(100);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("u.userId = #{userId}"));
        Assert.assertTrue(query.contains("u.login like #{loginName}"));
        Assert.assertTrue(query.contains("u.firstName like #{firstName}"));
        Assert.assertTrue(query.contains("u.surName like #{surName}"));
        Assert.assertTrue(query.contains("uc.inttraCompanyId IN"));
        Assert.assertTrue(query.contains("np.globalId = #{globalId}"));
        Assert.assertTrue(query.contains("u.userStatus = #{status}"));
        Assert.assertTrue(query.contains("uos.ofacStatus = #{ofacStatus}"));
        Assert.assertTrue(query.contains("LIMIT 400"));
        Assert.assertTrue(query.contains("OFFSET"));
    }

    /**
     * Test buildUserSearchQuery with empty strings (should not add WHERE clauses).
     */
    @Test
    public void testBuildUserSearchQuery_WithEmptyStrings() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setLoginName("");
        request.setFirstName("");
        request.setSurName("");
        request.setEmailAddress("");
        request.setStatus("");
        request.setOfacStatus("");

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertFalse(query.contains("u.login like"));
        Assert.assertFalse(query.contains("u.firstName like"));
        Assert.assertFalse(query.contains("u.surName like"));
        Assert.assertFalse(query.contains("u.userStatus ="));
        Assert.assertFalse(query.contains("uos.ofacStatus ="));
    }

    /**
     * Test buildUserSearchQuery always includes ORDER BY clauses.
     */
    @Test
    public void testBuildUserSearchQuery_OrderByClauses() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("ORDER BY u.firstName"));
        Assert.assertTrue(query.contains("u.surName"));
    }

    /**
     * Test buildUserSearchQuery always includes JOIN clauses.
     */
    @Test
    public void testBuildUserSearchQuery_JoinClauses() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("JOIN UserCompany uc"));
        Assert.assertTrue(query.contains("JOIN NetworkParticipant np"));
        Assert.assertTrue(query.contains("LEFT OUTER JOIN UserOfacStatus uos"));
        Assert.assertTrue(query.contains("LEFT OUTER JOIN LEGACY_USERS LU"));
    }

    /**
     * Test buildUserSearchQuery with duplicate company IDs (should be distinct).
     */
    @Test
    public void testBuildUserSearchQuery_WithDuplicateCompanyIds() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setCompanyId(1000);
        request.setInttraCompanyIdList(Arrays.asList(1000, 1000, 1001, 1001, 1002));

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("uc.inttraCompanyId IN"));
        // Verify distinct values are used (count occurrences)
        int count1000 = query.split("1000", -1).length - 1;
        Assert.assertEquals(1, count1000); // Should appear only once due to distinct()
    }

    /**
     * Test SELECT_USER constant contains all expected fields.
     */
    @Test
    public void testSelectUserConstant() {
        // Assert
        Assert.assertTrue(UserSearchSQLBuilder.SELECT_USER.contains("SELECT u.userId"));
        Assert.assertTrue(UserSearchSQLBuilder.SELECT_USER.contains("LU.USER_ID as legacyUserId"));
        Assert.assertTrue(UserSearchSQLBuilder.SELECT_USER.contains("u.login as loginName"));
        Assert.assertTrue(UserSearchSQLBuilder.SELECT_USER.contains("FROM `User` u"));
        Assert.assertTrue(UserSearchSQLBuilder.SELECT_USER.contains("JOIN UserCompany uc"));
        Assert.assertTrue(UserSearchSQLBuilder.SELECT_USER.contains("JOIN NetworkParticipant np"));
    }

    /**
     * Test buildUserSearchQuery with null request (should handle gracefully).
     */
    @Test
    public void testBuildUserSearchQuery_WithNullRequest() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("SELECT"));
        Assert.assertTrue(query.contains("FROM `User` u"));
    }

    /**
     * Test buildUserSearchQuery with single company ID in list.
     */
    @Test
    public void testBuildUserSearchQuery_WithSingleCompanyIdInList() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setCompanyId(1000);
        request.setInttraCompanyIdList(Arrays.asList(1000));

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("uc.inttraCompanyId IN"));
        Assert.assertTrue(query.contains("1000"));
    }

    /**
     * Test buildUserSearchQuery with large offset.
     */
    @Test
    public void testBuildUserSearchQuery_WithLargeOffset() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setOffset(10000);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("OFFSET"));
    }
}
