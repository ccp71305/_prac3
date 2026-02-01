package com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora;

import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("IntegrationProfileFormatSQLBuilder - Unit Tests")
class IntegrationProfileFormatSQLBuilderUnitTest {

    private IntegrationProfileFormatSQLBuilder sqlBuilder;

    @BeforeEach
    void setUp() {
        sqlBuilder = new IntegrationProfileFormatSQLBuilder();
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with empty object - should return basic SELECT")
    void buildIntegrationProfileFormatSearchQuery_withEmptyObject_shouldReturnBasicSelect() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .build();

        String result = assertDoesNotThrow(() ->
            sqlBuilder.buildIntegrationProfileFormatSearchQuery(format)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM IntegrationProfileFormat ipf"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with integrationProfileId - should include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withIntegrationProfileId_shouldIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(123)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("ipf.integrationProfileId = #{integrationProfileId}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with zero integrationProfileId - should not include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withZeroIntegrationProfileId_shouldNotIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(!result.contains("ipf.integrationProfileId = #{integrationProfileId}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with formatId - should include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withFormatId_shouldIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .formatId(456)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("ipf.formatId = #{formatId}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with zero formatId - should not include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withZeroFormatId_shouldNotIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .formatId(0)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(!result.contains("ipf.formatId = #{formatId}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with transformer - should include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withTransformer_shouldIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .transformer("TestTransformer")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("ipf.transformerName = #{transformer}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with null transformer - should not include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withNullTransformer_shouldNotIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .transformer(null)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(!result.contains("ipf.transformerName = #{transformer}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with empty transformer - should not include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withEmptyTransformer_shouldNotIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .transformer("")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(!result.contains("ipf.transformerName = #{transformer}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with active true - should include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withActiveTrue_shouldIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .active(true)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("ipf.active = #{active}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with active false - should include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withActiveFalse_shouldIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .active(false)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("ipf.active = #{active}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with null active - should not include WHERE clause")
    void buildIntegrationProfileFormatSearchQuery_withNullActive_shouldNotIncludeWhereClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .active(null)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(!result.contains("ipf.active = #{active}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with single attribute - should include EXISTS clause")
    void buildIntegrationProfileFormatSearchQuery_withSingleAttribute_shouldIncludeExistsClause() {
        IntegrationProfileFormatAttribute attribute = IntegrationProfileFormatAttribute.builder()
            .code("TEST_CODE")
            .value("TEST_VALUE")
            .build();

        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .integrationProfileFormatAttributes(List.of(attribute))
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("exists (select 1 from IntegrationProfileFormatAttribute ipfa"));
        assertTrue(result.contains("integrationProfileFormatAttrTypeCode='TEST_CODE'"));
        assertTrue(result.contains("value='TEST_VALUE'"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with multiple attributes - should include multiple EXISTS clauses")
    void buildIntegrationProfileFormatSearchQuery_withMultipleAttributes_shouldIncludeMultipleExistsClauses() {
        IntegrationProfileFormatAttribute attribute1 = IntegrationProfileFormatAttribute.builder()
            .code("CODE1")
            .value("VALUE1")
            .build();

        IntegrationProfileFormatAttribute attribute2 = IntegrationProfileFormatAttribute.builder()
            .code("CODE2")
            .value("VALUE2")
            .build();

        List<IntegrationProfileFormatAttribute> attributes = new ArrayList<>();
        attributes.add(attribute1);
        attributes.add(attribute2);

        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .integrationProfileFormatAttributes(attributes)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("integrationProfileFormatAttrTypeCode='CODE1'"));
        assertTrue(result.contains("value='VALUE1'"));
        assertTrue(result.contains("integrationProfileFormatAttrTypeCode='CODE2'"));
        assertTrue(result.contains("value='VALUE2'"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with empty attributes list - should not include EXISTS clause")
    void buildIntegrationProfileFormatSearchQuery_withEmptyAttributesList_shouldNotIncludeExistsClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .integrationProfileFormatAttributes(Collections.emptyList())
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(!result.contains("exists (select 1 from IntegrationProfileFormatAttribute"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with null attributes - should not include EXISTS clause")
    void buildIntegrationProfileFormatSearchQuery_withNullAttributes_shouldNotIncludeExistsClause() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .integrationProfileFormatAttributes(null)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(!result.contains("exists (select 1 from IntegrationProfileFormatAttribute"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with format - should include formatId subquery")
    void buildIntegrationProfileFormatSearchQuery_withFormat_shouldIncludeFormatIdSubquery() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .format("XML")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("formatId in ("));
        assertTrue(result.contains("SELECT Id"));
        assertTrue(result.contains("FROM Format"));
        assertTrue(result.contains("format = #{format}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with envelopeVersion - should include formatId subquery")
    void buildIntegrationProfileFormatSearchQuery_withEnvelopeVersion_shouldIncludeFormatIdSubquery() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .envelopeVersion("1.0")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("formatId in ("));
        assertTrue(result.contains("SELECT Id"));
        assertTrue(result.contains("FROM Format"));
        assertTrue(result.contains("envelopeVersion = #{envelopeVersion}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with directionCode - should include formatId subquery")
    void buildIntegrationProfileFormatSearchQuery_withDirectionCode_shouldIncludeFormatIdSubquery() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .directionCode("INBOUND")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("formatId in ("));
        assertTrue(result.contains("SELECT Id"));
        assertTrue(result.contains("FROM Format"));
        assertTrue(result.contains("directionCode = #{directionCode}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with formatCode - should include formatId subquery")
    void buildIntegrationProfileFormatSearchQuery_withFormatCode_shouldIncludeFormatIdSubquery() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .formatCode("XML_V1")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("formatId in ("));
        assertTrue(result.contains("SELECT Id"));
        assertTrue(result.contains("FROM Format"));
        assertTrue(result.contains("code = #{formatCode}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with all format fields - should include all subquery conditions")
    void buildIntegrationProfileFormatSearchQuery_withAllFormatFields_shouldIncludeAllSubqueryConditions() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .format("XML")
            .envelopeVersion("1.0")
            .directionCode("INBOUND")
            .formatCode("XML_V1")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("formatId in ("));
        assertTrue(result.contains("code = #{formatCode}"));
        assertTrue(result.contains("format = #{format}"));
        assertTrue(result.contains("envelopeVersion = #{envelopeVersion}"));
        assertTrue(result.contains("directionCode = #{directionCode}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with null format fields - should not include formatId subquery")
    void buildIntegrationProfileFormatSearchQuery_withNullFormatFields_shouldNotIncludeFormatIdSubquery() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .format(null)
            .envelopeVersion(null)
            .directionCode(null)
            .formatCode(null)
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(!result.contains("formatId in ("));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with empty format fields - should not include formatId subquery")
    void buildIntegrationProfileFormatSearchQuery_withEmptyFormatFields_shouldNotIncludeFormatIdSubquery() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(0)
            .format("")
            .envelopeVersion("")
            .directionCode("")
            .formatCode("")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(!result.contains("formatId in ("));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with all fields populated - should include all WHERE clauses")
    void buildIntegrationProfileFormatSearchQuery_withAllFieldsPopulated_shouldIncludeAllWhereClauses() {
        IntegrationProfileFormatAttribute attribute = IntegrationProfileFormatAttribute.builder()
            .code("ATTR_CODE")
            .value("ATTR_VALUE")
            .build();

        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(100)
            .formatId(200)
            .transformer("MyTransformer")
            .active(true)
            .integrationProfileFormatAttributes(List.of(attribute))
            .format("JSON")
            .envelopeVersion("2.0")
            .directionCode("OUTBOUND")
            .formatCode("JSON_V2")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("ipf.integrationProfileId = #{integrationProfileId}"));
        assertTrue(result.contains("ipf.formatId = #{formatId}"));
        assertTrue(result.contains("ipf.transformerName = #{transformer}"));
        assertTrue(result.contains("ipf.active = #{active}"));
        assertTrue(result.contains("exists (select 1 from IntegrationProfileFormatAttribute"));
        assertTrue(result.contains("integrationProfileFormatAttrTypeCode='ATTR_CODE'"));
        assertTrue(result.contains("value='ATTR_VALUE'"));
        assertTrue(result.contains("formatId in ("));
        assertTrue(result.contains("code = #{formatCode}"));
        assertTrue(result.contains("format = #{format}"));
        assertTrue(result.contains("envelopeVersion = #{envelopeVersion}"));
        assertTrue(result.contains("directionCode = #{directionCode}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileFormatSearchQuery - with mixed conditions - should handle partial population")
    void buildIntegrationProfileFormatSearchQuery_withMixedConditions_shouldHandlePartialPopulation() {
        IntegrationProfileFormat format = IntegrationProfileFormat.builder()
            .integrationProfileId(50)
            .transformer("PartialTransformer")
            .format("CSV")
            .build();

        String result = sqlBuilder.buildIntegrationProfileFormatSearchQuery(format);

        assertNotNull(result);
        assertTrue(result.contains("ipf.integrationProfileId = #{integrationProfileId}"));
        assertTrue(result.contains("ipf.transformerName = #{transformer}"));
        assertTrue(result.contains("format = #{format}"));
        assertTrue(!result.contains("ipf.formatId = #{formatId}"));
        assertTrue(!result.contains("ipf.active = #{active}"));
    }
}
