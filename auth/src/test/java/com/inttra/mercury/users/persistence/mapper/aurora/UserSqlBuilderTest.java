package com.inttra.mercury.users.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.User;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * Test class for UserSqlBuilder with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class UserSqlBuilderTest {

    private UserSqlBuilder builder;

    @Before
    public void setUp() {
        builder = new UserSqlBuilder();
    }

    /**
     * Test buildUserUpdateQuery with all fields populated.
     */
    @Test
    public void testBuildUserUpdateQuery_AllFields() {
        // Arrange
        User user = User.builder()
                .userId(12345)
                .firstName("John")
                .middleName("Middle")
                .surName("Doe")
                .secondaryEmailAddress("john.doe@example.com")
                .primaryPhone("+1-123-456-7890")
                .mobilePhone("+1-987-654-3210")
                .fax("+1-555-555-5555")
                .lastModifiedBy("admin")
                .preferredLanguage("en")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("UPDATE `User`"));
        Assert.assertTrue(query.contains("firstName=#{firstName}"));
        Assert.assertTrue(query.contains("surName=#{surName}"));
        Assert.assertTrue(query.contains("primaryPhone=#{primaryPhone}"));
        Assert.assertTrue(query.contains("lastModifiedDate=CURRENT_TIMESTAMP"));
        Assert.assertTrue(query.contains("WHERE"));
        Assert.assertTrue(query.contains("userId=#{userId}"));
    }

    /**
     * Test buildUserUpdateQuery with minimal fields.
     */
    @Test
    public void testBuildUserUpdateQuery_MinimalFields() {
        // Arrange
        User user = User.builder()
                .userId(1)
                .firstName("Jane")
                .surName("Smith")
                .lastModifiedBy("user")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("UPDATE `User`"));
        Assert.assertTrue(query.contains("SET"));
        Assert.assertTrue(query.contains("WHERE"));
        Assert.assertTrue(query.contains("userId=#{userId}"));
        Assert.assertTrue(query.contains("userId=#{userId}"));
        Assert.assertTrue(query.contains("userId=#{userId}"));
    }

    /**
     * Test buildUserUpdateQuery with null middleName.
     */
    @Test
    public void testBuildUserUpdateQuery_NullMiddleName() {
        // Arrange
        User user = User.builder()
                .userId(100)
                .firstName("Alice")
                .middleName(null)
                .surName("Johnson")
                .lastModifiedBy("admin")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("middleName=#{middleName}"));
    }

    /**
     * Test buildUserUpdateQuery with null secondaryEmailAddress.
     */
    @Test
    public void testBuildUserUpdateQuery_NullSecondaryEmail() {
        // Arrange
        User user = User.builder()
                .userId(200)
                .firstName("Bob")
                .surName("Williams")
                .secondaryEmailAddress(null)
                .lastModifiedBy("system")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("secondaryEmailAddress=#{secondaryEmailAddress}"));
    }

    /**
     * Test buildUserUpdateQuery with null phone numbers.
     */
    @Test
    public void testBuildUserUpdateQuery_NullPhones() {
        // Arrange
        User user = User.builder()
                .userId(300)
                .firstName("Charlie")
                .surName("Brown")
                .primaryPhone(null)
                .mobilePhone(null)
                .fax(null)
                .lastModifiedBy("admin")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("primaryPhone=#{primaryPhone}"));
        Assert.assertTrue(query.contains("mobilePhone=#{mobilePhone}"));
        Assert.assertTrue(query.contains("fax=#{fax}"));
    }

    /**
     * Test buildUserUpdateQuery with empty preferredLanguage.
     */
    @Test
    public void testBuildUserUpdateQuery_EmptyPreferredLanguage() {
        // Arrange
        User user = User.builder()
                .userId(400)
                .firstName("Diana")
                .surName("Prince")
                .preferredLanguage("")
                .lastModifiedBy("user")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("preferredLanguage = #{preferredLanguage}"));
    }

    /**
     * Test buildUserUpdateQuery always sets lastModifiedDate to CURRENT_TIMESTAMP.
     */
    @Test
    public void testBuildUserUpdateQuery_CurrentTimestamp() {
        // Arrange
        User user = User.builder()
                .userId(500)
                .firstName("Eve")
                .surName("Adams")
                .lastModifiedBy("system")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("lastModifiedDate=CURRENT_TIMESTAMP"));
    }

    /**
     * Test buildUserUpdateQuery with different userId values.
     */
    @Test
    public void testBuildUserUpdateQuery_DifferentUserIds() {
        // Arrange
        User user1 = User.builder().userId(1).firstName("User").surName("One").lastModifiedBy("admin").build();
        User user2 = User.builder().userId(9999).firstName("User").surName("Two").lastModifiedBy("admin").build();

        // Act
        String query1 = builder.buildUserUpdateQuery(user1);
        String query2 = builder.buildUserUpdateQuery(user2);

        // Assert
        Assert.assertNotNull(query1);
        Assert.assertNotNull(query2);
        Assert.assertTrue(query1.contains("WHERE"));
        Assert.assertTrue(query1.contains("userId=#{userId}"));
        Assert.assertTrue(query2.contains("WHERE"));
        Assert.assertTrue(query2.contains("userId=#{userId}"));
    }

    /**
     * Test buildUserUpdateQuery with special characters in names.
     */
    @Test
    public void testBuildUserUpdateQuery_SpecialCharacters() {
        // Arrange
        User user = User.builder()
                .userId(600)
                .firstName("François")
                .middleName("José")
                .surName("García")
                .lastModifiedBy("admin")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("UPDATE `User`"));
        Assert.assertTrue(query.contains("firstName=#{firstName}"));
    }

    /**
     * Test buildUserUpdateQuery with long phone numbers.
     */
    @Test
    public void testBuildUserUpdateQuery_LongPhoneNumbers() {
        // Arrange
        User user = User.builder()
                .userId(700)
                .firstName("Frank")
                .surName("Miller")
                .primaryPhone("+1-123-456-7890-ext-1234")
                .mobilePhone("+44-20-1234-5678")
                .fax("+49-30-123456")
                .lastModifiedBy("system")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("primaryPhone=#{primaryPhone}"));
        Assert.assertTrue(query.contains("mobilePhone=#{mobilePhone}"));
        Assert.assertTrue(query.contains("fax=#{fax}"));
    }

    /**
     * Test buildUserUpdateQuery with different preferred languages.
     */
    @Test
    public void testBuildUserUpdateQuery_DifferentLanguages() {
        // Arrange
        User user1 = User.builder().userId(800).firstName("Hans").surName("Schmidt").preferredLanguage("de").lastModifiedBy("admin").build();
        User user2 = User.builder().userId(801).firstName("Marie").surName("Dupont").preferredLanguage("fr").lastModifiedBy("admin").build();
        User user3 = User.builder().userId(802).firstName("Carlos").surName("Rodriguez").preferredLanguage("es").lastModifiedBy("admin").build();

        // Act
        String query1 = builder.buildUserUpdateQuery(user1);
        String query2 = builder.buildUserUpdateQuery(user2);
        String query3 = builder.buildUserUpdateQuery(user3);

        // Assert
        Assert.assertNotNull(query1);
        Assert.assertNotNull(query2);
        Assert.assertNotNull(query3);
        Assert.assertTrue(query1.contains("preferredLanguage = #{preferredLanguage}"));
        Assert.assertTrue(query2.contains("preferredLanguage = #{preferredLanguage}"));
        Assert.assertTrue(query3.contains("preferredLanguage = #{preferredLanguage}"));
    }

    /**
     * Test buildUserUpdateQuery with empty strings for all optional fields.
     */
    @Test
    public void testBuildUserUpdateQuery_EmptyStrings() {
        // Arrange
        User user = User.builder()
                .userId(900)
                .firstName("")
                .middleName("")
                .surName("")
                .secondaryEmailAddress("")
                .primaryPhone("")
                .mobilePhone("")
                .fax("")
                .lastModifiedBy("")
                .preferredLanguage("")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("UPDATE `User`"));
        Assert.assertTrue(query.contains("WHERE"));
        Assert.assertTrue(query.contains("userId=#{userId}"));
    }

    /**
     * Test buildUserUpdateQuery structure is consistent.
     */
    @Test
    public void testBuildUserUpdateQuery_QueryStructure() {
        // Arrange
        User user = User.builder()
                .userId(1000)
                .firstName("Test")
                .surName("User")
                .lastModifiedBy("admin")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        // Verify UPDATE comes before SET
        int updateIndex = query.indexOf("UPDATE");
        int setIndex = query.indexOf("SET");
        int whereIndex = query.indexOf("WHERE");
        Assert.assertTrue(updateIndex < setIndex);
        Assert.assertTrue(setIndex < whereIndex);
    }

    /**
     * Test buildUserUpdateQuery with lastModifiedBy containing special characters.
     */
    @Test
    public void testBuildUserUpdateQuery_SpecialCharsInModifiedBy() {
        // Arrange
        User user = User.builder()
                .userId(1100)
                .firstName("Grace")
                .surName("Hopper")
                .lastModifiedBy("admin@system.com")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        Assert.assertTrue(query.contains("lastModifiedBy=#{lastModifiedBy}"));
    }

    /**
     * Test buildUserUpdateQuery includes all SET clauses.
     */
    @Test
    public void testBuildUserUpdateQuery_AllSetClauses() {
        // Arrange
        User user = User.builder()
                .userId(1200)
                .firstName("Henry")
                .surName("Ford")
                .lastModifiedBy("system")
                .build();

        // Act
        String query = builder.buildUserUpdateQuery(user);

        // Assert
        Assert.assertNotNull(query);
        String[] expectedSetClauses = {
            "firstName=#{firstName}",
            "middleName=#{middleName}",
            "surName=#{surName}",
            "secondaryEmailAddress=#{secondaryEmailAddress}",
            "primaryPhone=#{primaryPhone}",
            "mobilePhone=#{mobilePhone}",
            "fax=#{fax}",
            "lastModifiedDate=CURRENT_TIMESTAMP",
            "lastModifiedBy=#{lastModifiedBy}",
            "preferredLanguage = #{preferredLanguage}"
        };
        
        for (String clause : expectedSetClauses) {
            Assert.assertTrue("Query should contain: " + clause, query.contains(clause));
        }
    }
}
