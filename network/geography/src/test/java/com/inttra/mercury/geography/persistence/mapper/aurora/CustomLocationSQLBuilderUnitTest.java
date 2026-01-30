package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("CustomLocationSQLBuilder - Unit Tests")
class CustomLocationSQLBuilderUnitTest {

    private CustomLocationSQLBuilder sqlBuilder;

    @BeforeEach
    void setUp() {
        sqlBuilder = new CustomLocationSQLBuilder();
    }

    @Test
    @DisplayName("buildCustomLocationSearchQuery - with id only - should include id condition")
    void buildCustomLocationSearchQuery_withIdOnly_shouldIncludeIdCondition() {
        // Given
        CustomLocation customLocation = new CustomLocation();
        customLocation.setId(123);

        // When
        String query = sqlBuilder.buildCustomLocationSearchQuery(customLocation);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM CustomLocation s"));
        assertTrue(query.contains("WHERE"));
        assertTrue(query.contains("s.Id = #{id}"));
    }

    @Test
    @DisplayName("buildCustomLocationSearchQuery - with unloc code only - should include unloc condition")
    void buildCustomLocationSearchQuery_withUnlocCodeOnly_shouldIncludeUnlocCondition() {
        // Given
        CustomLocation customLocation = new CustomLocation();
        customLocation.setUnlocCode("USNYC");

        // When
        String query = sqlBuilder.buildCustomLocationSearchQuery(customLocation);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM CustomLocation s"));
        assertTrue(query.contains("WHERE"));
        assertTrue(query.contains("s.unloCode = #{unloCode}"));
    }

    @Test
    @DisplayName("buildCustomLocationSearchQuery - with id and unloc code - should include both conditions")
    void buildCustomLocationSearchQuery_withIdAndUnlocCode_shouldIncludeBothConditions() {
        // Given
        CustomLocation customLocation = new CustomLocation();
        customLocation.setId(456);
        customLocation.setUnlocCode("GBLON");

        // When
        String query = sqlBuilder.buildCustomLocationSearchQuery(customLocation);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.Id = #{id}"));
        assertTrue(query.contains("s.unloCode = #{unloCode}"));
        assertTrue(query.contains("AND") || query.toLowerCase().contains("and"));
    }

    @Test
    @DisplayName("buildCustomLocationSearchQuery - with zero id - should not include id condition")
    void buildCustomLocationSearchQuery_withZeroId_shouldNotIncludeIdCondition() {
        // Given
        CustomLocation customLocation = new CustomLocation();
        customLocation.setId(0);
        customLocation.setUnlocCode("TESTLOC");

        // When
        String query = sqlBuilder.buildCustomLocationSearchQuery(customLocation);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.unloCode = #{unloCode}"));
        assertTrue(!query.contains("s.Id = #{id}"));
    }

    @Test
    @DisplayName("buildCustomLocationSearchQuery - with empty customLocation - should return base query")
    void buildCustomLocationSearchQuery_withEmptyCustomLocation_shouldReturnBaseQuery() {
        // Given
        CustomLocation customLocation = new CustomLocation();

        // When
        String query = sqlBuilder.buildCustomLocationSearchQuery(customLocation);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM CustomLocation s"));
        assertTrue(!query.contains("WHERE") || query.endsWith("FROM CustomLocation s"));
    }

    @Test
    @DisplayName("buildCustomLocationSearchQuery - should include all select columns")
    void buildCustomLocationSearchQuery_shouldIncludeAllSelectColumns() {
        // Given
        CustomLocation customLocation = new CustomLocation();
        customLocation.setId(1);

        // When
        String query = sqlBuilder.buildCustomLocationSearchQuery(customLocation);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("Id"));
        assertTrue(query.contains("unlocCode"));
        assertTrue(query.contains("countryReferenceId"));
        assertTrue(query.contains("subdivisionReferenceId"));
        assertTrue(query.contains("standardName"));
        assertTrue(query.contains("statusCode"));
        assertTrue(query.contains("createdDate"));
        assertTrue(query.contains("createdBy"));
        assertTrue(query.contains("lastModifiedDate"));
        assertTrue(query.contains("lastModifiedBy"));
    }

    @Test
    @DisplayName("buildCustomLocationSearchQuery - should not throw exception")
    void buildCustomLocationSearchQuery_shouldNotThrowException() {
        // Given
        CustomLocation customLocation = new CustomLocation();
        customLocation.setId(999);

        // When & Then
        assertDoesNotThrow(() -> sqlBuilder.buildCustomLocationSearchQuery(customLocation));
    }

    @Test
    @DisplayName("buildPartnerCustomLocationSearchQuery - with single company id - should build correct query")
    void buildPartnerCustomLocationSearchQuery_withSingleCompanyId_shouldBuildCorrectQuery() {
        // Given
        String inttraCompanyIds = "1000";
        String unlocCode = "USNYC";

        // When
        String query = sqlBuilder.buildPartnerCustomLocationSearchQuery(inttraCompanyIds, unlocCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM CustomLocation cl"));
        assertTrue(query.contains("PartnerCustomLocation pcl"));
        assertTrue(query.contains("cl.statusCode='Active'"));
        assertTrue(query.contains("pcl.customLocationId=cl.Id"));
        assertTrue(query.contains("cl.unlocCode =#{unlocCode}"));
        assertTrue(query.contains("pcl.inttraCompanyId IN (" + inttraCompanyIds + ")"));
    }

    @Test
    @DisplayName("buildPartnerCustomLocationSearchQuery - with multiple company ids - should include all ids")
    void buildPartnerCustomLocationSearchQuery_withMultipleCompanyIds_shouldIncludeAllIds() {
        // Given
        String inttraCompanyIds = "1000,2000,3000";
        String unlocCode = "GBLON";

        // When
        String query = sqlBuilder.buildPartnerCustomLocationSearchQuery(inttraCompanyIds, unlocCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pcl.inttraCompanyId IN (" + inttraCompanyIds + ")"));
        assertTrue(query.contains("1000"));
        assertTrue(query.contains("2000"));
        assertTrue(query.contains("3000"));
    }

    @Test
    @DisplayName("buildPartnerCustomLocationSearchQuery - should include all select columns with aliases")
    void buildPartnerCustomLocationSearchQuery_shouldIncludeAllSelectColumnsWithAliases() {
        // Given
        String inttraCompanyIds = "5000";
        String unlocCode = "DEHAM";

        // When
        String query = sqlBuilder.buildPartnerCustomLocationSearchQuery(inttraCompanyIds, unlocCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("cl.`Id` as Id"));
        assertTrue(query.contains("cl.`unlocCode` as unlocCode"));
        assertTrue(query.contains("cl.`countryReferenceId` as countryReferenceId"));
        assertTrue(query.contains("cl.`subdivisionReferenceId` as subdivisionReferenceId"));
        assertTrue(query.contains("cl.`standardName` as standardName"));
        assertTrue(query.contains("cl.`statusCode` as statusCode"));
        assertTrue(query.contains("cl.`createdDate` as createdDate"));
        assertTrue(query.contains("cl.`createdBy` as createdBy"));
        assertTrue(query.contains("cl.`lastModifiedDate` as lastModifiedDate"));
        assertTrue(query.contains("cl.`lastModifiedBy` as lastModifiedBy"));
    }

    @Test
    @DisplayName("buildPartnerCustomLocationSearchQuery - with empty company ids - should still build query")
    void buildPartnerCustomLocationSearchQuery_withEmptyCompanyIds_shouldStillBuildQuery() {
        // Given
        String inttraCompanyIds = "";
        String unlocCode = "CNSHA";

        // When
        String query = sqlBuilder.buildPartnerCustomLocationSearchQuery(inttraCompanyIds, unlocCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pcl.inttraCompanyId IN ()"));
    }

    @Test
    @DisplayName("buildPartnerCustomLocationSearchQuery - with null unloc code - should build query with null parameter")
    void buildPartnerCustomLocationSearchQuery_withNullUnlocCode_shouldBuildQueryWithNullParameter() {
        // Given
        String inttraCompanyIds = "7000";
        String unlocCode = null;

        // When
        String query = sqlBuilder.buildPartnerCustomLocationSearchQuery(inttraCompanyIds, unlocCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("cl.unlocCode =#{unlocCode}"));
    }

    @Test
    @DisplayName("buildPartnerCustomLocationSearchQuery - should include active status filter")
    void buildPartnerCustomLocationSearchQuery_shouldIncludeActiveStatusFilter() {
        // Given
        String inttraCompanyIds = "8000";
        String unlocCode = "JPTYO";

        // When
        String query = sqlBuilder.buildPartnerCustomLocationSearchQuery(inttraCompanyIds, unlocCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("cl.statusCode='Active'"));
    }

    @Test
    @DisplayName("buildPartnerCustomLocationSearchQuery - should join custom and partner tables")
    void buildPartnerCustomLocationSearchQuery_shouldJoinCustomAndPartnerTables() {
        // Given
        String inttraCompanyIds = "9000";
        String unlocCode = "FRLEH";

        // When
        String query = sqlBuilder.buildPartnerCustomLocationSearchQuery(inttraCompanyIds, unlocCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("CustomLocation cl"));
        assertTrue(query.contains("PartnerCustomLocation pcl"));
        assertTrue(query.contains("pcl.customLocationId=cl.Id"));
    }

    @Test
    @DisplayName("buildPartnerCustomLocationSearchQuery - should not throw exception")
    void buildPartnerCustomLocationSearchQuery_shouldNotThrowException() {
        // Given
        String inttraCompanyIds = "1000,2000";
        String unlocCode = "AUMEL";

        // When & Then
        assertDoesNotThrow(() -> sqlBuilder.buildPartnerCustomLocationSearchQuery(inttraCompanyIds, unlocCode));
    }

    @Test
    @DisplayName("buildPartnerCustomLocationSearchQuery - with special characters in unloc code - should build query")
    void buildPartnerCustomLocationSearchQuery_withSpecialCharactersInUnlocCode_shouldBuildQuery() {
        // Given
        String inttraCompanyIds = "3000";
        String unlocCode = "US-NYC";

        // When
        String query = sqlBuilder.buildPartnerCustomLocationSearchQuery(inttraCompanyIds, unlocCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("cl.unlocCode =#{unlocCode}"));
    }

    @Test
    @DisplayName("buildCustomLocationSearchQuery - with null unloc code - should only include id condition")
    void buildCustomLocationSearchQuery_withNullUnlocCode_shouldOnlyIncludeIdCondition() {
        // Given
        CustomLocation customLocation = new CustomLocation();
        customLocation.setId(100);
        customLocation.setUnlocCode(null);

        // When
        String query = sqlBuilder.buildCustomLocationSearchQuery(customLocation);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.Id = #{id}"));
        assertTrue(!query.contains("s.unloCode = #{unloCode}") || !query.contains("unloCode"));
    }

    @Test
    @DisplayName("buildCustomLocationSearchQuery - with negative id - should include id condition")
    void buildCustomLocationSearchQuery_withNegativeId_shouldIncludeIdCondition() {
        // Given
        CustomLocation customLocation = new CustomLocation();
        customLocation.setId(-1);

        // When
        String query = sqlBuilder.buildCustomLocationSearchQuery(customLocation);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.Id = #{id}"));
    }
}
