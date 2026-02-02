package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.LocationIdentifierType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("GeographySqlBuilder - Unit Tests")
class GeographySqlBuilderUnitTest {

    private GeographySqlBuilder sqlBuilder;

    @BeforeEach
    void setUp() {
        sqlBuilder = new GeographySqlBuilder();
    }

    @Test
    @DisplayName("buildLocationCodeQuery - with location code and null effective date - should build query without date filter")
    void buildLocationCodeQuery_withLocationCodeAndNullEffectiveDate_shouldBuildQueryWithoutDateFilter() {
        // Given
        String locationCode = "USNYC";
        LocalDate effectiveDate = null;

        // When
        String query = sqlBuilder.buildLocationCodeQuery(locationCode, effectiveDate);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM Location l"));
        assertTrue(query.contains("li.value = '" + locationCode + "'"));
        assertTrue(query.contains("li.type = '" + LocationIdentifierType.UNLOCODE + "'"));
        assertTrue(!query.contains("effectiveFrom") && !query.contains("effectiveUntil"));
    }

    @Test
    @DisplayName("buildLocationCodeQuery - with location code and effective date - should include date filter")
    void buildLocationCodeQuery_withLocationCodeAndEffectiveDate_shouldIncludeDateFilter() {
        // Given
        String locationCode = "GBLON";
        LocalDate effectiveDate = LocalDate.of(2024, 1, 15);

        // When
        String query = sqlBuilder.buildLocationCodeQuery(locationCode, effectiveDate);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("li.value = '" + locationCode + "'"));
        assertTrue(query.contains("date(li.effectiveFrom) <= date('" + effectiveDate + "')"));
        assertTrue(query.contains("IFNULL(li.effectiveUntil, now()) > date('" + effectiveDate + "')"));
    }

    @Test
    @DisplayName("buildLocationCodeQuery - should include all required columns")
    void buildLocationCodeQuery_shouldIncludeAllRequiredColumns() {
        // Given
        String locationCode = "DEHAM";
        LocalDate effectiveDate = LocalDate.now();

        // When
        String query = sqlBuilder.buildLocationCodeQuery(locationCode, effectiveDate);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("l.id"));
        assertTrue(query.contains("countryId"));
        assertTrue(query.contains("countryName"));
        assertTrue(query.contains("subdivisionName"));
        assertTrue(query.contains("identifierId"));
        assertTrue(query.contains("locationName"));
        assertTrue(query.contains("unLocode"));
        assertTrue(query.contains("status"));
    }

    @Test
    @DisplayName("buildLocationCodeQuery - should include proper joins")
    void buildLocationCodeQuery_shouldIncludeProperJoins() {
        // Given
        String locationCode = "FRLEH";

        // When
        String query = sqlBuilder.buildLocationCodeQuery(locationCode, null);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("LEFT OUTER JOIN"));
        assertTrue(query.contains("Country c on  c.Id = l.countryReferenceId"));
        assertTrue(query.contains("Subdivision s on s.Id = l.subdivisionReferenceId"));
        assertTrue(query.contains("LocationIdentifier li on li.locationReferenceId  = l.id"));
    }

    @Test
    @DisplayName("buildLocationCodeQuery - should not throw exception")
    void buildLocationCodeQuery_shouldNotThrowException() {
        // Given
        String locationCode = "CNSHA";
        LocalDate effectiveDate = LocalDate.of(2025, 6, 30);

        // When & Then
        assertDoesNotThrow(() -> sqlBuilder.buildLocationCodeQuery(locationCode, effectiveDate));
    }

    @Test
    @DisplayName("buildLocationCodesQuery - with single location code - should build query with single value")
    void buildLocationCodesQuery_withSingleLocationCode_shouldBuildQueryWithSingleValue() {
        // Given
        Map<String, Object> params = new HashMap<>();
        params.put("locationCodes", Collections.singletonList("USNYC"));

        // When
        String query = sqlBuilder.buildLocationCodesQuery(params);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("li.value in ('USNYC')"));
        assertTrue(query.contains("li.type = '" + LocationIdentifierType.UNLOCODE + "'"));
    }

    @Test
    @DisplayName("buildLocationCodesQuery - with multiple location codes - should include all codes")
    void buildLocationCodesQuery_withMultipleLocationCodes_shouldIncludeAllCodes() {
        // Given
        Map<String, Object> params = new HashMap<>();
        List<String> locationCodes = Arrays.asList("USNYC", "GBLON", "DEHAM");
        params.put("locationCodes", locationCodes);

        // When
        String query = sqlBuilder.buildLocationCodesQuery(params);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("li.value in ('USNYC','GBLON','DEHAM')"));
        assertTrue(query.contains("USNYC"));
        assertTrue(query.contains("GBLON"));
        assertTrue(query.contains("DEHAM"));
    }

    @Test
    @DisplayName("buildLocationCodesQuery - should include all required columns")
    void buildLocationCodesQuery_shouldIncludeAllRequiredColumns() {
        // Given
        Map<String, Object> params = new HashMap<>();
        params.put("locationCodes", Arrays.asList("JPTYO", "AUMEL"));

        // When
        String query = sqlBuilder.buildLocationCodesQuery(params);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("l.id"));
        assertTrue(query.contains("countryName"));
        assertTrue(query.contains("subdivisionName"));
        assertTrue(query.contains("identifierId"));
        assertTrue(query.contains("locationName"));
        assertTrue(query.contains("unLocode"));
        assertTrue(query.contains("status"));
    }

    @Test
    @DisplayName("buildLocationCodesQuery - should include proper joins")
    void buildLocationCodesQuery_shouldIncludeProperJoins() {
        // Given
        Map<String, Object> params = new HashMap<>();
        params.put("locationCodes", Collections.singletonList("SGSIN"));

        // When
        String query = sqlBuilder.buildLocationCodesQuery(params);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("FROM Location l"));
        assertTrue(query.contains("LEFT OUTER JOIN"));
        assertTrue(query.contains("Country c on  c.Id = l.countryReferenceId"));
        assertTrue(query.contains("Subdivision s on s.Id = l.subdivisionReferenceId"));
        assertTrue(query.contains("LocationIdentifier li on li.locationReferenceId  = l.id"));
    }

    @Test
    @DisplayName("buildLocationCodesQuery - should not throw exception")
    void buildLocationCodesQuery_shouldNotThrowException() {
        // Given
        Map<String, Object> params = new HashMap<>();
        params.put("locationCodes", Arrays.asList("CODE1", "CODE2", "CODE3"));

        // When & Then
        assertDoesNotThrow(() -> sqlBuilder.buildLocationCodesQuery(params));
    }

    @Test
    @DisplayName("buildCompositeSearchQuery - with all null parameters - should build base query")
    void buildCompositeSearchQuery_withAllNullParameters_shouldBuildBaseQuery() {
        // Given
        String standardName = null;
        String status = null;
        String unlocode = null;
        String alternativeName = null;

        // When
        String query = sqlBuilder.buildCompositeSearchQuery(standardName, status, unlocode, alternativeName);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM Location l"));
        assertTrue(query.contains("LEFT OUTER JOIN"));
    }

    @Test
    @DisplayName("buildCompositeSearchQuery - with standard name only - should include standard name condition")
    void buildCompositeSearchQuery_withStandardNameOnly_shouldIncludeStandardNameCondition() {
        // Given
        String standardName = "New York";
        String status = null;
        String unlocode = null;
        String alternativeName = null;

        // When
        String query = sqlBuilder.buildCompositeSearchQuery(standardName, status, unlocode, alternativeName);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("l.standardName = #{standardName}"));
    }

    @Test
    @DisplayName("buildCompositeSearchQuery - with status only - should include status condition")
    void buildCompositeSearchQuery_withStatusOnly_shouldIncludeStatusCondition() {
        // Given
        String standardName = null;
        String status = "Active";
        String unlocode = null;
        String alternativeName = null;

        // When
        String query = sqlBuilder.buildCompositeSearchQuery(standardName, status, unlocode, alternativeName);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.statusCode = #{status}"));
    }

    @Test
    @DisplayName("buildCompositeSearchQuery - with unlocode only - should include unlocode subquery")
    void buildCompositeSearchQuery_withUnlocodeOnly_shouldIncludeUnlocodeSubquery() {
        // Given
        String standardName = null;
        String status = null;
        String unlocode = "USNYC";
        String alternativeName = null;

        // When
        String query = sqlBuilder.buildCompositeSearchQuery(standardName, status, unlocode, alternativeName);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("exists (select 1 from LocationIdentifier li"));
        assertTrue(query.contains("type='" + LocationIdentifierType.UNLOCODE + "'"));
        assertTrue(query.contains("value='" + unlocode + "'"));
        assertTrue(query.contains("li.locationReferenceId = s.id"));
    }

    @Test
    @DisplayName("buildCompositeSearchQuery - with alternative name only - should include alternative name subquery")
    void buildCompositeSearchQuery_withAlternativeNameOnly_shouldIncludeAlternativeNameSubquery() {
        // Given
        String standardName = null;
        String status = null;
        String unlocode = null;
        String alternativeName = "NYC";

        // When
        String query = sqlBuilder.buildCompositeSearchQuery(standardName, status, unlocode, alternativeName);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("exists (select 1 from LocationAKA ca"));
        assertTrue(query.contains("alternativeName='" + alternativeName + "'"));
        assertTrue(query.contains("ca.locationReferenceId = s.id"));
    }

    @Test
    @DisplayName("buildCompositeSearchQuery - with all parameters - should include all conditions")
    void buildCompositeSearchQuery_withAllParameters_shouldIncludeAllConditions() {
        // Given
        String standardName = "London";
        String status = "Active";
        String unlocode = "GBLON";
        String alternativeName = "LON";

        // When
        String query = sqlBuilder.buildCompositeSearchQuery(standardName, status, unlocode, alternativeName);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("l.standardName = #{standardName}"));
        assertTrue(query.contains("s.statusCode = #{status}"));
        assertTrue(query.contains("value='" + unlocode + "'"));
        assertTrue(query.contains("alternativeName='" + alternativeName + "'"));
    }

    @Test
    @DisplayName("buildCompositeSearchQuery - with empty strings - should not include conditions")
    void buildCompositeSearchQuery_withEmptyStrings_shouldNotIncludeConditions() {
        // Given
        String standardName = "";
        String status = "";
        String unlocode = "";
        String alternativeName = "";

        // When
        String query = sqlBuilder.buildCompositeSearchQuery(standardName, status, unlocode, alternativeName);

        // Then
        assertNotNull(query);
        assertTrue(!query.contains("WHERE") || !query.contains("l.standardName"));
    }

    @Test
    @DisplayName("buildCompositeSearchQuery - should include required columns")
    void buildCompositeSearchQuery_shouldIncludeRequiredColumns() {
        // Given
        String standardName = "Test";
        String status = "Active";
        String unlocode = "TEST";
        String alternativeName = "TST";

        // When
        String query = sqlBuilder.buildCompositeSearchQuery(standardName, status, unlocode, alternativeName);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("l.id"));
        assertTrue(query.contains("countryName"));
        assertTrue(query.contains("subdivisionName"));
        assertTrue(query.contains("locationName"));
        assertTrue(query.contains("status"));
    }

    @Test
    @DisplayName("buildCompositeSearchQuery - should not throw exception")
    void buildCompositeSearchQuery_shouldNotThrowException() {
        // Given
        String standardName = "Hamburg";
        String status = "Active";
        String unlocode = "DEHAM";
        String alternativeName = "HAM";

        // When & Then
        assertDoesNotThrow(() -> sqlBuilder.buildCompositeSearchQuery(standardName, status, unlocode, alternativeName));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - with both null - should build base query")
    void buildLocationQueryByCountryAndSubdivision_withBothNull_shouldBuildBaseQuery() {
        // Given
        Integer countryReferenceId = null;
        Integer subdivisionReferenceId = null;

        // When
        String query = sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM Location l"));
        assertTrue(query.contains("LEFT OUTER JOIN"));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - with country id only - should include country condition")
    void buildLocationQueryByCountryAndSubdivision_withCountryIdOnly_shouldIncludeCountryCondition() {
        // Given
        Integer countryReferenceId = 100;
        Integer subdivisionReferenceId = null;

        // When
        String query = sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("c.Id = #{countryReferenceId}"));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - with subdivision id only - should include subdivision condition")
    void buildLocationQueryByCountryAndSubdivision_withSubdivisionIdOnly_shouldIncludeSubdivisionCondition() {
        // Given
        Integer countryReferenceId = null;
        Integer subdivisionReferenceId = 200;

        // When
        String query = sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.Id = #{subdivisionReferenceId}"));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - with both ids - should include both conditions")
    void buildLocationQueryByCountryAndSubdivision_withBothIds_shouldIncludeBothConditions() {
        // Given
        Integer countryReferenceId = 100;
        Integer subdivisionReferenceId = 200;

        // When
        String query = sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("c.Id = #{countryReferenceId}"));
        assertTrue(query.contains("s.Id = #{subdivisionReferenceId}"));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - with zero country id - should not include country condition")
    void buildLocationQueryByCountryAndSubdivision_withZeroCountryId_shouldNotIncludeCountryCondition() {
        // Given
        Integer countryReferenceId = 0;
        Integer subdivisionReferenceId = 100;

        // When
        String query = sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId);

        // Then
        assertNotNull(query);
        assertTrue(!query.contains("c.Id = #{countryReferenceId}"));
        assertTrue(query.contains("s.Id = #{subdivisionReferenceId}"));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - with zero subdivision id - should not include subdivision condition")
    void buildLocationQueryByCountryAndSubdivision_withZeroSubdivisionId_shouldNotIncludeSubdivisionCondition() {
        // Given
        Integer countryReferenceId = 100;
        Integer subdivisionReferenceId = 0;

        // When
        String query = sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("c.Id = #{countryReferenceId}"));
        assertTrue(!query.contains("s.Id = #{subdivisionReferenceId}"));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - with negative country id - should not include country condition")
    void buildLocationQueryByCountryAndSubdivision_withNegativeCountryId_shouldNotIncludeCountryCondition() {
        // Given
        Integer countryReferenceId = -1;
        Integer subdivisionReferenceId = null;

        // When
        String query = sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId);

        // Then
        assertNotNull(query);
        assertTrue(!query.contains("c.Id = #{countryReferenceId}"));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - should include unlocode subquery")
    void buildLocationQueryByCountryAndSubdivision_shouldIncludeUnlocodeSubquery() {
        // Given
        Integer countryReferenceId = 150;
        Integer subdivisionReferenceId = 250;

        // When
        String query = sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("select li.value from LocationIdentifier li"));
        assertTrue(query.contains("li.locationReferenceId = l.id"));
        assertTrue(query.contains("li.`type` = 'UNLOCODE'"));
        assertTrue(query.contains("order by effectiveFrom desc limit 1"));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - should include all required columns")
    void buildLocationQueryByCountryAndSubdivision_shouldIncludeAllRequiredColumns() {
        // Given
        Integer countryReferenceId = 300;
        Integer subdivisionReferenceId = 400;

        // When
        String query = sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("l.id"));
        assertTrue(query.contains("countryId"));
        assertTrue(query.contains("countryName"));
        assertTrue(query.contains("subdivisionName"));
        assertTrue(query.contains("locationName"));
        assertTrue(query.contains("status"));
        assertTrue(query.contains("unLocode"));
    }

    @Test
    @DisplayName("buildLocationQueryByCountryAndSubdivision - should not throw exception")
    void buildLocationQueryByCountryAndSubdivision_shouldNotThrowException() {
        // Given
        Integer countryReferenceId = 500;
        Integer subdivisionReferenceId = 600;

        // When & Then
        assertDoesNotThrow(() -> sqlBuilder.buildLocationQueryByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId));
    }

    @Test
    @DisplayName("buildLocationCodeQuery - with special characters in location code - should build query")
    void buildLocationCodeQuery_withSpecialCharactersInLocationCode_shouldBuildQuery() {
        // Given
        String locationCode = "US-NYC-01";
        LocalDate effectiveDate = null;

        // When
        String query = sqlBuilder.buildLocationCodeQuery(locationCode, effectiveDate);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("li.value = '" + locationCode + "'"));
    }

    @Test
    @DisplayName("buildLocationCodesQuery - with empty location codes list - should build query with empty IN clause")
    void buildLocationCodesQuery_withEmptyLocationCodesList_shouldBuildQueryWithEmptyInClause() {
        // Given
        Map<String, Object> params = new HashMap<>();
        params.put("locationCodes", Collections.emptyList());

        // When
        String query = sqlBuilder.buildLocationCodesQuery(params);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("li.value in ()"));
    }
}
