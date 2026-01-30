package com.inttra.mercury.containertype.persistence.mapper.aurora;

import com.inttra.mercury.containertype.model.ContainerType;
import com.inttra.mercury.model.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ContainerTypeSQLBuilder - Unit Tests")
class ContainerTypeSQLBuilderUnitTest {

    private ContainerTypeSQLBuilder sqlBuilder;

    @BeforeEach
    void setUp() {
        sqlBuilder = new ContainerTypeSQLBuilder();
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with all null parameters and false displayFlag - should generate basic query")
    void buildContainerTypeSearchQuery_withAllNullParametersAndFalseDisplayFlag_shouldGenerateBasicQuery() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(null)
                .groupCode(null)
                .typeCategory(null)
                .description(null)
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("`Id`"));
        assertTrue(query.contains("`typeCode`"));
        assertTrue(query.contains("`groupCode`"));
        assertTrue(query.contains("`typeCategory`"));
        assertTrue(query.contains("`description`"));
        assertTrue(query.contains("`displayFlag`"));
        assertTrue(query.contains("`statusCode`"));
        assertTrue(query.contains("`teu`"));
        assertTrue(query.contains("FROM ContainerType ct"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
        
        // Should NOT contain optional WHERE clauses
        assertFalse(query.contains("ct.typeCode = #{typeCode}"));
        assertFalse(query.contains("ct.groupCode = #{groupCode}"));
        assertFalse(query.contains("ct.typeCategory = #{typeCategory}"));
        assertFalse(query.contains("ct.description = #{description}"));
        assertFalse(query.contains("ct.displayFlag = #{displayFlag}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with typeCode only - should include typeCode WHERE clause")
    void buildContainerTypeSearchQuery_withTypeCodeOnly_shouldIncludeTypeCodeWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode("20GP")
                .groupCode(null)
                .typeCategory(null)
                .description(null)
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.typeCode = #{typeCode}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
        assertFalse(query.contains("ct.groupCode = #{groupCode}"));
        assertFalse(query.contains("ct.typeCategory = #{typeCategory}"));
        assertFalse(query.contains("ct.description = #{description}"));
        assertFalse(query.contains("ct.displayFlag = #{displayFlag}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with groupCode only - should include groupCode WHERE clause")
    void buildContainerTypeSearchQuery_withGroupCodeOnly_shouldIncludeGroupCodeWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(null)
                .groupCode("DRY")
                .typeCategory(null)
                .description(null)
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.groupCode = #{groupCode}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
        assertFalse(query.contains("ct.typeCode = #{typeCode}"));
        assertFalse(query.contains("ct.typeCategory = #{typeCategory}"));
        assertFalse(query.contains("ct.description = #{description}"));
        assertFalse(query.contains("ct.displayFlag = #{displayFlag}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with typeCategory only - should include typeCategory WHERE clause")
    void buildContainerTypeSearchQuery_withTypeCategoryOnly_shouldIncludeTypeCategoryWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(null)
                .groupCode(null)
                .typeCategory("STANDARD")
                .description(null)
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.typeCategory = #{typeCategory}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
        assertFalse(query.contains("ct.typeCode = #{typeCode}"));
        assertFalse(query.contains("ct.groupCode = #{groupCode}"));
        assertFalse(query.contains("ct.description = #{description}"));
        assertFalse(query.contains("ct.displayFlag = #{displayFlag}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with description only - should include description WHERE clause")
    void buildContainerTypeSearchQuery_withDescriptionOnly_shouldIncludeDescriptionWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(null)
                .groupCode(null)
                .typeCategory(null)
                .description("20 foot General Purpose")
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.description = #{description}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
        assertFalse(query.contains("ct.typeCode = #{typeCode}"));
        assertFalse(query.contains("ct.groupCode = #{groupCode}"));
        assertFalse(query.contains("ct.typeCategory = #{typeCategory}"));
        assertFalse(query.contains("ct.displayFlag = #{displayFlag}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with displayFlag true - should include displayFlag WHERE clause")
    void buildContainerTypeSearchQuery_withDisplayFlagTrue_shouldIncludeDisplayFlagWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(null)
                .groupCode(null)
                .typeCategory(null)
                .description(null)
                .displayFlag(true)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.displayFlag = #{displayFlag}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
        assertFalse(query.contains("ct.typeCode = #{typeCode}"));
        assertFalse(query.contains("ct.groupCode = #{groupCode}"));
        assertFalse(query.contains("ct.typeCategory = #{typeCategory}"));
        assertFalse(query.contains("ct.description = #{description}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with all parameters specified - should include all WHERE clauses")
    void buildContainerTypeSearchQuery_withAllParametersSpecified_shouldIncludeAllWhereClauses() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode("20GP")
                .groupCode("DRY")
                .typeCategory("STANDARD")
                .description("20 foot General Purpose")
                .displayFlag(true)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.typeCode = #{typeCode}"));
        assertTrue(query.contains("ct.groupCode = #{groupCode}"));
        assertTrue(query.contains("ct.typeCategory = #{typeCategory}"));
        assertTrue(query.contains("ct.description = #{description}"));
        assertTrue(query.contains("ct.displayFlag = #{displayFlag}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - should always include statusCode WHERE clause")
    void buildContainerTypeSearchQuery_shouldAlwaysIncludeStatusCodeWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(null)
                .groupCode(null)
                .typeCategory(null)
                .description(null)
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - should include TEU calculation in SELECT")
    void buildContainerTypeSearchQuery_shouldIncludeTeuCalculationInSelect() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("`length` / 20 as `teu`") || 
                   query.contains("`length` / " + ContainerTypeSQLBuilder.TEU + " as `teu`"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - should include all required columns in SELECT")
    void buildContainerTypeSearchQuery_shouldIncludeAllRequiredColumnsInSelect() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("`Id`"));
        assertTrue(query.contains("`typeCode`"));
        assertTrue(query.contains("`groupCode`"));
        assertTrue(query.contains("`typeCategory`"));
        assertTrue(query.contains("`description`"));
        assertTrue(query.contains("`shortDescription`"));
        assertTrue(query.contains("`oogFlag`"));
        assertTrue(query.contains("`listHeight`"));
        assertTrue(query.contains("`height`"));
        assertTrue(query.contains("`listLength`"));
        assertTrue(query.contains("`length`"));
        assertTrue(query.contains("`listWidth`"));
        assertTrue(query.contains("`width`"));
        assertTrue(query.contains("`spareIndicator`"));
        assertTrue(query.contains("`nonStandardType`"));
        assertTrue(query.contains("`displayFlag`"));
        assertTrue(query.contains("`displayCategory`"));
        assertTrue(query.contains("`statusCode`"));
        assertTrue(query.contains("`lastModifiedDate`"));
        assertTrue(query.contains("`lastModifiedBy`"));
        assertTrue(query.contains("`teu`"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with empty string typeCode - should not include typeCode WHERE clause")
    void buildContainerTypeSearchQuery_withEmptyStringTypeCode_shouldNotIncludeTypeCodeWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode("")
                .groupCode(null)
                .typeCategory(null)
                .description(null)
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("ct.typeCode = #{typeCode}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with empty string groupCode - should not include groupCode WHERE clause")
    void buildContainerTypeSearchQuery_withEmptyStringGroupCode_shouldNotIncludeGroupCodeWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(null)
                .groupCode("")
                .typeCategory(null)
                .description(null)
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("ct.groupCode = #{groupCode}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with empty string typeCategory - should not include typeCategory WHERE clause")
    void buildContainerTypeSearchQuery_withEmptyStringTypeCategory_shouldNotIncludeTypeCategoryWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(null)
                .groupCode(null)
                .typeCategory("")
                .description(null)
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("ct.typeCategory = #{typeCategory}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with empty string description - should not include description WHERE clause")
    void buildContainerTypeSearchQuery_withEmptyStringDescription_shouldNotIncludeDescriptionWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(null)
                .groupCode(null)
                .typeCategory(null)
                .description("")
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("ct.description = #{description}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
    }

    @ParameterizedTest
    @CsvSource({
        "'20GP', true, true",
        "'40HC', true, true",
        "'', false, false",
        ", false, false"
    })
    @DisplayName("buildContainerTypeSearchQuery - parameterized typeCode scenarios")
    void buildContainerTypeSearchQuery_parameterizedTypeCodeScenarios(String typeCode, boolean shouldBeInQuery, boolean checkCondition) {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode(typeCode)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        if (checkCondition) {
            assertTrue(query.contains("ct.typeCode = #{typeCode}") == shouldBeInQuery);
        }
    }

    @ParameterizedTest
    @CsvSource({
        "true, true",
        "false, false"
    })
    @DisplayName("buildContainerTypeSearchQuery - parameterized displayFlag scenarios")
    void buildContainerTypeSearchQuery_parameterizedDisplayFlagScenarios(boolean displayFlag, boolean shouldBeInQuery) {
        // Given
        ContainerType containerType = ContainerType.builder()
                .displayFlag(displayFlag)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.displayFlag = #{displayFlag}") == shouldBeInQuery);
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - should use table alias ct")
    void buildContainerTypeSearchQuery_shouldUseTableAliasCt() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("FROM ContainerType ct"));
        assertTrue(query.contains("ct.statusCode"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - with whitespace-only typeCode - should not include typeCode WHERE clause")
    void buildContainerTypeSearchQuery_withWhitespaceOnlyTypeCode_shouldNotIncludeTypeCodeWhereClause() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode("   ")
                .groupCode(null)
                .typeCategory(null)
                .description(null)
                .displayFlag(false)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        // Guava's Strings.isNullOrEmpty doesn't treat whitespace as empty, so this SHOULD be included
        assertTrue(query.contains("ct.typeCode = #{typeCode}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - multiple combinations with two parameters")
    void buildContainerTypeSearchQuery_multipleCombinationsWithTwoParameters() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode("20GP")
                .groupCode("DRY")
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.typeCode = #{typeCode}"));
        assertTrue(query.contains("ct.groupCode = #{groupCode}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
        assertFalse(query.contains("ct.typeCategory = #{typeCategory}"));
        assertFalse(query.contains("ct.description = #{description}"));
        assertFalse(query.contains("ct.displayFlag = #{displayFlag}"));
    }

    @Test
    @DisplayName("buildContainerTypeSearchQuery - multiple combinations with three parameters")
    void buildContainerTypeSearchQuery_multipleCombinationsWithThreeParameters() {
        // Given
        ContainerType containerType = ContainerType.builder()
                .typeCode("20GP")
                .groupCode("DRY")
                .typeCategory("STANDARD")
                .displayFlag(true)
                .statusCode(Status.active)
                .build();

        // When
        String query = sqlBuilder.buildContainerTypeSearchQuery(containerType);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ct.typeCode = #{typeCode}"));
        assertTrue(query.contains("ct.groupCode = #{groupCode}"));
        assertTrue(query.contains("ct.typeCategory = #{typeCategory}"));
        assertTrue(query.contains("ct.displayFlag = #{displayFlag}"));
        assertTrue(query.contains("ct.statusCode = #{statusCode}"));
        assertFalse(query.contains("ct.description = #{description}"));
    }

    @Test
    @DisplayName("TEU constant - should be 20")
    void teuConstant_shouldBe20() {
        // Then
        assertTrue(ContainerTypeSQLBuilder.TEU == 20);
    }
}
