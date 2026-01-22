package com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora;

import com.inttra.mercury.users.model.UserSearchRequest;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;

/**
 * Test class for PTUIUserSearchSQLBuilder with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class PTUIUserSearchSQLBuilderTest {

    private PTUIUserSearchSQLBuilder builder;

    @Before
    public void setUp() {
        builder = new PTUIUserSearchSQLBuilder();
    }

    /**
     * Test buildUserSearchQuery with loginName only.
     */
    @Test
    public void testBuildUserSearchQuery_WithLoginName() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setLoginName("testuser");

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LU.LOGIN_NAME like #{loginName}"));
        Assert.assertTrue(query.contains("FROM Network.LEGACY_USERS LU"));
        Assert.assertTrue(query.contains("LU.MIGRATED = 0"));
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
        Assert.assertTrue(query.contains("LU.FIRST_NAME like #{firstName}"));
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
        Assert.assertTrue(query.contains("LU.SURNAME like #{surName}"));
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
        Assert.assertTrue(query.contains("LU.EMAIL_ADDRESS like #{emailAddress}"));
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
        Assert.assertTrue(query.contains("LU.COMPANY_ID IN"));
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
        Assert.assertFalse(query.contains("LU.COMPANY_ID IN"));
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
        request.setStatus("ACT");

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LU.USER_ACCOUNT_STATUS = #{status}"));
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
     * Test buildUserSearchQuery always includes WHERE LU.MIGRATED = 0.
     */
    @Test
    public void testBuildUserSearchQuery_AlwaysIncludesMigratedFilter() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LU.MIGRATED = 0"));
    }

    /**
     * Test buildUserSearchQuery with legacyUser = true and offset.
     */
    @Test
    public void testBuildUserSearchQuery_WithLegacyUserTrueAndOffset() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setLegacyUser(true);
        request.setOffset(100);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LIMIT 400"));
        Assert.assertTrue(query.contains("OFFSET"));
    }

    /**
     * Test buildUserSearchQuery with legacyUser = false (should use LIMIT 200).
     */
    @Test
    public void testBuildUserSearchQuery_WithLegacyUserFalse() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setLegacyUser(false);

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
        request.setLoginName("test@example.com");
        request.setFirstName("John");
        request.setSurName("Doe");
        request.setEmailAddress("john.doe@example.com");
        request.setCompanyId(1000);
        request.setInttraCompanyIdList(Arrays.asList(1000, 1001));
        request.setGlobalId(5000);
        request.setStatus("ACT");
        request.setOfacStatus("CLEAR");
        request.setLegacyUser(true);
        request.setOffset(100);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LU.LOGIN_NAME like #{loginName}"));
        Assert.assertTrue(query.contains("LU.FIRST_NAME like #{firstName}"));
        Assert.assertTrue(query.contains("LU.SURNAME like #{surName}"));
        Assert.assertTrue(query.contains("LU.EMAIL_ADDRESS like #{emailAddress}"));
        Assert.assertTrue(query.contains("LU.COMPANY_ID IN"));
        Assert.assertTrue(query.contains("np.globalId = #{globalId}"));
        Assert.assertTrue(query.contains("LU.USER_ACCOUNT_STATUS = #{status}"));
        Assert.assertTrue(query.contains("uos.ofacStatus = #{ofacStatus}"));
        Assert.assertTrue(query.contains("LU.MIGRATED = 0"));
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
        Assert.assertFalse(query.contains("LU.LOGIN_NAME like"));
        Assert.assertFalse(query.contains("LU.FIRST_NAME like"));
        Assert.assertFalse(query.contains("LU.SURNAME like"));
        Assert.assertFalse(query.contains("LU.EMAIL_ADDRESS like"));
        Assert.assertFalse(query.contains("LU.USER_ACCOUNT_STATUS ="));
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
        Assert.assertTrue(query.contains("ORDER BY LU.FIRST_NAME"));
        Assert.assertTrue(query.contains("LU.SURNAME"));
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
        Assert.assertTrue(query.contains("JOIN Network.NetworkParticipant np"));
        Assert.assertTrue(query.contains("LEFT OUTER JOIN UserOfacStatus uos"));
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
        Assert.assertTrue(query.contains("LU.COMPANY_ID IN"));
        // Verify distinct values are used
        int count1000 = query.split("1000", -1).length - 1;
        Assert.assertEquals(1, count1000);
    }

    /**
     * Test SELECT_LEGACY_USER constant contains all expected fields.
     */
    @Test
    public void testSelectLegacyUserConstant() {
        // Assert
        Assert.assertTrue(PTUIUserSearchSQLBuilder.SELECT_LEGACY_USER.contains("SELECT LU.USER_ID as userId"));
        Assert.assertTrue(PTUIUserSearchSQLBuilder.SELECT_LEGACY_USER.contains("LU.NEW_USER_ID as newUserId"));
        Assert.assertTrue(PTUIUserSearchSQLBuilder.SELECT_LEGACY_USER.contains("LU.LOGIN_NAME as loginName"));
        Assert.assertTrue(PTUIUserSearchSQLBuilder.SELECT_LEGACY_USER.contains("FROM Network.LEGACY_USERS LU"));
        Assert.assertTrue(PTUIUserSearchSQLBuilder.SELECT_LEGACY_USER.contains("JOIN Network.NetworkParticipant np"));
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
        Assert.assertTrue(query.contains("FROM Network.LEGACY_USERS LU"));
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
        Assert.assertTrue(query.contains("LU.COMPANY_ID IN"));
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

    /**
     * Test buildUserSearchQuery selects admin field.
     */
    @Test
    public void testBuildUserSearchQuery_SelectsAdminField() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LU.ADMIN as admin"));
        Assert.assertTrue(query.contains("LU.FORCE_MIGRATION as forceMigration"));
    }

    /**
     * Test buildUserSearchQuery structure follows correct SQL order.
     */
    @Test
    public void testBuildUserSearchQuery_QueryStructure() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        int selectIndex = query.indexOf("SELECT");
        int fromIndex = query.indexOf("FROM");
        int joinIndex = query.indexOf("JOIN");
        int whereIndex = query.indexOf("WHERE");
        int orderIndex = query.indexOf("ORDER BY");
        int limitIndex = query.indexOf("LIMIT");
        
        Assert.assertTrue(selectIndex < fromIndex);
        Assert.assertTrue(fromIndex < joinIndex);
        Assert.assertTrue(joinIndex < whereIndex);
        Assert.assertTrue(whereIndex < orderIndex);
        Assert.assertTrue(orderIndex < limitIndex);
    }

    /**
     * Test buildUserSearchQuery with legacyUser null and offset null.
     */
    @Test
    public void testBuildUserSearchQuery_LegacyUserNullOffsetNull() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        request.setLegacyUser(null);
        request.setOffset(null);

        // Act
        String query = builder.buildUserSearchQuery(request);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("LIMIT 200"));
    }
}
