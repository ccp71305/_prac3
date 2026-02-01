package com.inttra.mercury.integrationprofile.persistence.mapper.aurora;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("IntegrationProfileSQLBuilder - Comprehensive Unit Tests")
class IntegrationProfileSQLBuilderUnitTest {

    private IntegrationProfileSQLBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new IntegrationProfileSQLBuilder();
    }

    // =========================
    // buildIntegrationProfileSearchQuery tests
    // =========================

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with empty profile - should return base query")
    void buildIntegrationProfileSearchQuery_withEmptyProfile_shouldReturnBaseQuery() {
        IntegrationProfile profile = IntegrationProfile.builder().build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("SELECT"));
        assertTrue(sql.contains("FROM IntegrationProfile ip"));
        assertTrue(sql.contains("Id, networkParticipantId, name, integrationProtocolCode, status"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with integrationProfileId - should include ID condition")
    void buildIntegrationProfileSearchQuery_withIntegrationProfileId_shouldIncludeIdCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProfileId(123)
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.Id = #{integrationProfileId}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with networkParticipantId - should include participant condition")
    void buildIntegrationProfileSearchQuery_withNetworkParticipantId_shouldIncludeParticipantCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .networkParticipantId(1000)
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.networkParticipantId = #{networkParticipantId}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with name - should include name condition")
    void buildIntegrationProfileSearchQuery_withName_shouldIncludeNameCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .name("Test Profile")
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.name = #{name}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with null name - should not include name condition")
    void buildIntegrationProfileSearchQuery_withNullName_shouldNotIncludeNameCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .name(null)
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("ip.name = #{name}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with empty name - should not include name condition")
    void buildIntegrationProfileSearchQuery_withEmptyName_shouldNotIncludeNameCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .name("")
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("ip.name = #{name}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with integrationProtocolCode - should include protocol condition")
    void buildIntegrationProfileSearchQuery_withIntegrationProtocolCode_shouldIncludeProtocolCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProtocolCode("API")
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.integrationProtocolCode = #{integrationProtocolCode}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with null integrationProtocolCode - should not include protocol condition")
    void buildIntegrationProfileSearchQuery_withNullIntegrationProtocolCode_shouldNotIncludeProtocolCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProtocolCode(null)
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("ip.integrationProtocolCode = #{integrationProtocolCode}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with empty integrationProtocolCode - should not include protocol condition")
    void buildIntegrationProfileSearchQuery_withEmptyIntegrationProtocolCode_shouldNotIncludeProtocolCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProtocolCode("")
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("ip.integrationProtocolCode = #{integrationProtocolCode}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with status - should include status condition")
    void buildIntegrationProfileSearchQuery_withStatus_shouldIncludeStatusCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .status("Active")
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.status = #{status}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with null status - should not include status condition")
    void buildIntegrationProfileSearchQuery_withNullStatus_shouldNotIncludeStatusCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .status(null)
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("ip.status = #{status}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with empty status - should not include status condition")
    void buildIntegrationProfileSearchQuery_withEmptyStatus_shouldNotIncludeStatusCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .status("")
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("ip.status = #{status}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with single attribute - should include exists clause")
    void buildIntegrationProfileSearchQuery_withSingleAttribute_shouldIncludeExistsClause() {
        IntegrationProfileAttribute attribute = IntegrationProfileAttribute.builder()
                .code("ediId")
                .value("TEST123")
                .build();

        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(attribute)))
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("exists"));
        assertTrue(sql.contains("IntegrationProfileAttribute ipa"));
        assertTrue(sql.contains("integrationProfileAttrTypeCode='ediId'"));
        assertTrue(sql.contains("value='TEST123'"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with multiple attributes - should include multiple exists clauses")
    void buildIntegrationProfileSearchQuery_withMultipleAttributes_shouldIncludeMultipleExistsClauses() {
        IntegrationProfileAttribute attr1 = IntegrationProfileAttribute.builder()
                .code("ediId")
                .value("TEST123")
                .build();

        IntegrationProfileAttribute attr2 = IntegrationProfileAttribute.builder()
                .code("ftpId")
                .value("FTP456")
                .build();

        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(attr1, attr2)))
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("integrationProfileAttrTypeCode='ediId'"));
        assertTrue(sql.contains("value='TEST123'"));
        assertTrue(sql.contains("integrationProfileAttrTypeCode='ftpId'"));
        assertTrue(sql.contains("value='FTP456'"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with null attributes - should not include exists clause")
    void buildIntegrationProfileSearchQuery_withNullAttributes_shouldNotIncludeExistsClause() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProfileAttributes(null)
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("exists"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with empty attributes - should not include exists clause")
    void buildIntegrationProfileSearchQuery_withEmptyAttributes_shouldNotIncludeExistsClause() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProfileAttributes(Collections.emptyList())
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("exists"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with all criteria - should include all conditions")
    void buildIntegrationProfileSearchQuery_withAllCriteria_shouldIncludeAllConditions() {
        IntegrationProfileAttribute attribute = IntegrationProfileAttribute.builder()
                .code("ediId")
                .value("TEST123")
                .build();

        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProfileId(123)
                .networkParticipantId(1000)
                .name("Test Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(attribute)))
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.Id = #{integrationProfileId}"));
        assertTrue(sql.contains("ip.networkParticipantId = #{networkParticipantId}"));
        assertTrue(sql.contains("ip.name = #{name}"));
        assertTrue(sql.contains("ip.integrationProtocolCode = #{integrationProtocolCode}"));
        assertTrue(sql.contains("ip.status = #{status}"));
        assertTrue(sql.contains("exists"));
        assertTrue(sql.contains("integrationProfileAttrTypeCode='ediId'"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with zero integrationProfileId - should not include ID condition")
    void buildIntegrationProfileSearchQuery_withZeroIntegrationProfileId_shouldNotIncludeIdCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProfileId(0)
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("ip.Id = #{integrationProfileId}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with zero networkParticipantId - should not include participant condition")
    void buildIntegrationProfileSearchQuery_withZeroNetworkParticipantId_shouldNotIncludeParticipantCondition() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .networkParticipantId(0)
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(!sql.contains("ip.networkParticipantId = #{networkParticipantId}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQuery - with mixed conditions - should include only specified conditions")
    void buildIntegrationProfileSearchQuery_withMixedConditions_shouldIncludeOnlySpecifiedConditions() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProfileId(123)
                .networkParticipantId(0)  // Should be excluded
                .name("Test Profile")
                .integrationProtocolCode("")  // Should be excluded
                .status("Active")
                .build();

        String sql = builder.buildIntegrationProfileSearchQuery(profile);

        assertNotNull(sql);
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.Id = #{integrationProfileId}"));
        assertTrue(!sql.contains("ip.networkParticipantId = #{networkParticipantId}"));
        assertTrue(sql.contains("ip.name = #{name}"));
        assertTrue(!sql.contains("ip.integrationProtocolCode = #{integrationProtocolCode}"));
        assertTrue(sql.contains("ip.status = #{status}"));
    }

    // =========================
    // buildIntegrationProfileSearchQueryByNameOrEdiId tests
    // =========================

    @Test
    @DisplayName("buildIntegrationProfileSearchQueryByNameOrEdiId - with search term - should return query with LIKE and exists")
    void buildIntegrationProfileSearchQueryByNameOrEdiId_withSearchTerm_shouldReturnQueryWithLikeAndExists() {
        String sql = builder.buildIntegrationProfileSearchQueryByNameOrEdiId("%test%");

        assertNotNull(sql);
        assertTrue(sql.contains("SELECT"));
        assertTrue(sql.contains("FROM IntegrationProfile ip"));
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.name like #{nameOrEdiId}"));
        assertTrue(sql.contains("OR exists"));
        assertTrue(sql.contains("IntegrationProfileAttribute ipa"));
        assertTrue(sql.contains("ipa.integrationProfileAttrTypeCode = 'ediId'"));
        assertTrue(sql.contains("ipa.value like #{nameOrEdiId}"));
        assertTrue(sql.contains("ipa.integrationProfileId = ip.id"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQueryByNameOrEdiId - with null - should return query structure")
    void buildIntegrationProfileSearchQueryByNameOrEdiId_withNull_shouldReturnQueryStructure() {
        String sql = builder.buildIntegrationProfileSearchQueryByNameOrEdiId(null);

        assertNotNull(sql);
        assertTrue(sql.contains("SELECT"));
        assertTrue(sql.contains("FROM IntegrationProfile ip"));
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.name like #{nameOrEdiId}"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQueryByNameOrEdiId - with empty string - should return query structure")
    void buildIntegrationProfileSearchQueryByNameOrEdiId_withEmptyString_shouldReturnQueryStructure() {
        String sql = builder.buildIntegrationProfileSearchQueryByNameOrEdiId("");

        assertNotNull(sql);
        assertTrue(sql.contains("SELECT"));
        assertTrue(sql.contains("FROM IntegrationProfile ip"));
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.name like #{nameOrEdiId}"));
        assertTrue(sql.contains("OR exists"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQueryByNameOrEdiId - should include all select columns")
    void buildIntegrationProfileSearchQueryByNameOrEdiId_shouldIncludeAllSelectColumns() {
        String sql = builder.buildIntegrationProfileSearchQueryByNameOrEdiId("test");

        assertNotNull(sql);
        assertTrue(sql.contains("Id"));
        assertTrue(sql.contains("networkParticipantId"));
        assertTrue(sql.contains("name"));
        assertTrue(sql.contains("integrationProtocolCode"));
        assertTrue(sql.contains("status"));
        assertTrue(sql.contains("createdDate"));
        assertTrue(sql.contains("createdBy"));
        assertTrue(sql.contains("lastModifiedDate"));
        assertTrue(sql.contains("lastModifiedBy"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQueryByNameOrEdiId - should search both name and ediId attribute")
    void buildIntegrationProfileSearchQueryByNameOrEdiId_shouldSearchBothNameAndEdiIdAttribute() {
        String sql = builder.buildIntegrationProfileSearchQueryByNameOrEdiId("search");

        assertNotNull(sql);
        // Should search in name field
        assertTrue(sql.contains("ip.name like #{nameOrEdiId}"));
        // Should also search in ediId attribute
        assertTrue(sql.contains("integrationProfileAttrTypeCode = 'ediId'"));
        assertTrue(sql.contains("ipa.value like #{nameOrEdiId}"));
        // Should use OR operator
        assertTrue(sql.contains("OR exists"));
    }

    @Test
    @DisplayName("buildIntegrationProfileSearchQueryByNameOrEdiId - with special characters - should return valid query")
    void buildIntegrationProfileSearchQueryByNameOrEdiId_withSpecialCharacters_shouldReturnValidQuery() {
        String sql = builder.buildIntegrationProfileSearchQueryByNameOrEdiId("%test_123%");

        assertNotNull(sql);
        assertTrue(sql.contains("SELECT"));
        assertTrue(sql.contains("FROM IntegrationProfile ip"));
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("ip.name like #{nameOrEdiId}"));
    }
}
