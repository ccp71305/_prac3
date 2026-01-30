package com.inttra.mercury.packagetype.persistence.mapper.aurora;

import com.inttra.mercury.model.Status;
import com.inttra.mercury.packagetype.model.DGSPackageType;
import com.inttra.mercury.packagetype.model.PackageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PackageTypeSQLBuilder - Unit Tests")
class PackageTypeSQLBuilderUnitTest {

    private final PackageTypeSQLBuilder builder = new PackageTypeSQLBuilder();

    // ========== buildPackageTypeSearchQuery Tests ==========

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with all null fields - should return base query with no WHERE clause")
    void buildPackageTypeSearchQuery_withAllNullFields_shouldReturnBaseQueryWithNoWhereClause() {
        // Given
        PackageType packageType = PackageType.builder().build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM PackageType pt"));
        assertFalse(query.contains("WHERE"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with standardName - should include WHERE clause")
    void buildPackageTypeSearchQuery_withStandardName_shouldIncludeWhereClause() {
        // Given
        PackageType packageType = PackageType.builder()
                .standardName("Box")
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.standardName = #{standardName}"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with shortName - should include WHERE clause")
    void buildPackageTypeSearchQuery_withShortName_shouldIncludeWhereClause() {
        // Given
        PackageType packageType = PackageType.builder()
                .shortName("BX")
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.shortName = #{shortName}"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with description - should include WHERE clause")
    void buildPackageTypeSearchQuery_withDescription_shouldIncludeWhereClause() {
        // Given
        PackageType packageType = PackageType.builder()
                .description("Standard Box")
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.description = #{description}"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with edifactCode - should include WHERE clause")
    void buildPackageTypeSearchQuery_withEdifactCode_shouldIncludeWhereClause() {
        // Given
        PackageType packageType = PackageType.builder()
                .edifactCode("BX")
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.edifactCode = #{edifactCode}"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with x12Code - should include WHERE clause")
    void buildPackageTypeSearchQuery_withX12Code_shouldIncludeWhereClause() {
        // Given
        PackageType packageType = PackageType.builder()
                .x12Code("CTN")
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.x12Code = #{x12Code}"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with xmlCode - should include WHERE clause")
    void buildPackageTypeSearchQuery_withXmlCode_shouldIncludeWhereClause() {
        // Given
        PackageType packageType = PackageType.builder()
                .xmlCode("BOX")
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.xmlCode = #{xmlCode}"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with statusCode - should include WHERE clause")
    void buildPackageTypeSearchQuery_withStatusCode_shouldIncludeWhereClause() {
        // Given
        PackageType packageType = PackageType.builder()
                .statusCode(Status.active)
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.statusCode = #{statusCode}"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with multiple fields - should include multiple WHERE clauses")
    void buildPackageTypeSearchQuery_withMultipleFields_shouldIncludeMultipleWhereClauses() {
        // Given
        PackageType packageType = PackageType.builder()
                .standardName("Box")
                .shortName("BX")
                .edifactCode("BX")
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.standardName = #{standardName}"));
        assertTrue(query.contains("pt.shortName = #{shortName}"));
        assertTrue(query.contains("pt.edifactCode = #{edifactCode}"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with all fields - should include all WHERE clauses")
    void buildPackageTypeSearchQuery_withAllFields_shouldIncludeAllWhereClauses() {
        // Given
        PackageType packageType = PackageType.builder()
                .standardName("Box")
                .shortName("BX")
                .description("Standard Box")
                .edifactCode("BX")
                .x12Code("CTN")
                .xmlCode("BOX")
                .statusCode(Status.active)
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.standardName = #{standardName}"));
        assertTrue(query.contains("pt.shortName = #{shortName}"));
        assertTrue(query.contains("pt.description = #{description}"));
        assertTrue(query.contains("pt.edifactCode = #{edifactCode}"));
        assertTrue(query.contains("pt.x12Code = #{x12Code}"));
        assertTrue(query.contains("pt.xmlCode = #{xmlCode}"));
        assertTrue(query.contains("pt.statusCode = #{statusCode}"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - should include all SELECT columns")
    void buildPackageTypeSearchQuery_shouldIncludeAllSelectColumns() {
        // Given
        PackageType packageType = PackageType.builder().build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("`Id`"));
        assertTrue(query.contains("`standardName`"));
        assertTrue(query.contains("`shortName`"));
        assertTrue(query.contains("`description`"));
        assertTrue(query.contains("`edifactCode`"));
        assertTrue(query.contains("`x12Code`"));
        assertTrue(query.contains("`xmlCode`"));
        assertTrue(query.contains("`statusCode`"));
        assertTrue(query.contains("`lastModifiedDate`"));
        assertTrue(query.contains("`lastModifiedBy`"));
    }

    @Test
    @DisplayName("buildPackageTypeSearchQuery - with empty strings - should not include WHERE clauses")
    void buildPackageTypeSearchQuery_withEmptyStrings_shouldNotIncludeWhereClauses() {
        // Given
        PackageType packageType = PackageType.builder()
                .standardName("")
                .shortName("")
                .description("")
                .build();

        // When
        String query = builder.buildPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("pt.standardName"));
        assertFalse(query.contains("pt.shortName"));
        assertFalse(query.contains("pt.description"));
    }

    // ========== buildDGSPackageTypeSearchQuery Tests ==========

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with null type - should default to outer type")
    void buildDGSPackageTypeSearchQuery_withNullType_shouldDefaultToOuterType() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type(null)
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("dpt.type = 'outer'"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with empty type - should default to outer type")
    void buildDGSPackageTypeSearchQuery_withEmptyType_shouldDefaultToOuterType() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("dpt.type = 'outer'"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with outer type - should use type parameter")
    void buildDGSPackageTypeSearchQuery_withOuterType_shouldUseTypeParameter() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("dpt.type = #{type}"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with inner type - should use type parameter and no UNION")
    void buildDGSPackageTypeSearchQuery_withInnerType_shouldUseTypeParameterAndNoUnion() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("inner")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("dpt.type = #{type}"));
        assertFalse(query.contains("UNION"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with imoCode - should include AND clause")
    void buildDGSPackageTypeSearchQuery_withImoCode_shouldIncludeAndClause() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .imoCode("4A")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("dpt.imoCode = #{imoCode}"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with standardName - should include AND clause")
    void buildDGSPackageTypeSearchQuery_withStandardName_shouldIncludeAndClause() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .standardName("Box")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("dpt.standardName = #{standardName}"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with shortName - should include AND clause")
    void buildDGSPackageTypeSearchQuery_withShortName_shouldIncludeAndClause() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .shortName("BX")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("dpt.shortName = #{shortName}"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with outer type and no imoCode - should include UNION")
    void buildDGSPackageTypeSearchQuery_withOuterTypeAndNoImoCode_shouldIncludeUnion() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("UNION"));
        assertTrue(query.contains("from PackageType pt"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with outer type and imoCode - should not include UNION")
    void buildDGSPackageTypeSearchQuery_withOuterTypeAndImoCode_shouldNotIncludeUnion() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .imoCode("4A")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("UNION"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with UNION and standardName - should include WHERE in UNION")
    void buildDGSPackageTypeSearchQuery_withUnionAndStandardName_shouldIncludeWhereInUnion() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .standardName("Box")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("UNION"));
        assertTrue(query.contains("pt.standardName = #{standardName}"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with UNION and multiple conditions - should include AND in UNION")
    void buildDGSPackageTypeSearchQuery_withUnionAndMultipleConditions_shouldIncludeAndInUnion() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .standardName("Box")
                .shortName("BX")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("UNION"));
        assertTrue(query.contains("pt.standardName = #{standardName}"));
        assertTrue(query.contains("pt.shortName = #{shortName}"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - should include DGSPackageType SELECT columns")
    void buildDGSPackageTypeSearchQuery_shouldIncludeDgsPackageTypeSelectColumns() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("`imoCode`"));
        assertTrue(query.contains("`type`"));
        assertTrue(query.contains("from DGSPackageType dpt"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - UNION should exclude DGS codes")
    void buildDGSPackageTypeSearchQuery_unionShouldExcludeDgsCodes() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("pt.edifactCode not in (SELECT imoCode from DGSPackageType"));
    }

    @ParameterizedTest
    @CsvSource({
        "outer, true",
        "inner, false",
        "'', true"
    })
    @DisplayName("buildDGSPackageTypeSearchQuery - parameterized type scenarios - should handle UNION correctly")
    void buildDGSPackageTypeSearchQuery_parameterizedTypeScenarios_shouldHandleUnionCorrectly(String type, boolean shouldHaveUnion) {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type(type)
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertEquals(shouldHaveUnion, query.contains("UNION"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with all DGS fields - should include all AND clauses")
    void buildDGSPackageTypeSearchQuery_withAllDgsFields_shouldIncludeAllAndClauses() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .imoCode("4A")
                .standardName("Box")
                .shortName("BX")
                .description("Standard Box")
                .edifactCode("BX")
                .x12Code("CTN")
                .xmlCode("BOX")
                .statusCode(Status.active)
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("dpt.imoCode = #{imoCode}"));
        assertTrue(query.contains("dpt.standardName = #{standardName}"));
        assertTrue(query.contains("dpt.shortName = #{shortName}"));
        assertTrue(query.contains("dpt.description = #{description}"));
        assertTrue(query.contains("dpt.edifactCode = #{edifactCode}"));
        assertTrue(query.contains("dpt.x12Code = #{x12Code}"));
        assertTrue(query.contains("dpt.xmlCode = #{xmlCode}"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with empty strings - should not include AND clauses")
    void buildDGSPackageTypeSearchQuery_withEmptyStrings_shouldNotIncludeAndClauses() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .type("outer")
                .imoCode("")
                .standardName("")
                .shortName("")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("dpt.imoCode = #{imoCode}"));
        assertFalse(query.contains("dpt.standardName = #{standardName}"));
        assertFalse(query.contains("dpt.shortName = #{shortName}"));
    }

    @Test
    @DisplayName("buildDGSPackageTypeSearchQuery - with default type and UNION conditions - should build complex query")
    void buildDGSPackageTypeSearchQuery_withDefaultTypeAndUnionConditions_shouldBuildComplexQuery() {
        // Given
        DGSPackageType packageType = DGSPackageType.DGSPackageTypeBuilder()
                .standardName("Box")
                .edifactCode("BX")
                .build();

        // When
        String query = builder.buildDGSPackageTypeSearchQuery(packageType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("dpt.type = 'outer'"));
        assertTrue(query.contains("UNION"));
        assertTrue(query.contains("WHERE"));
        assertTrue(query.contains("pt.standardName = #{standardName}"));
        assertTrue(query.contains("pt.edifactCode = #{edifactCode}"));
    }
}
