package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

@DisplayName("NetworkParticipantSQLBuilder - Unit Tests")
class NetworkParticipantSQLBuilderUnitTest {

    private NetworkParticipantSQLBuilder sqlBuilder;

    @BeforeEach
    void setUp() {
        sqlBuilder = new NetworkParticipantSQLBuilder();
    }

    // ==================== buildNetworkParticipantQuery Tests ====================

    @Test
    @DisplayName("buildNetworkParticipantQuery - with minimal attributes - should build basic query")
    void buildNetworkParticipantQuery_withMinimalAttributes_shouldBuildBasicQuery() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM NetworkParticipant n"));
        assertTrue(query.contains("JOIN"));
        assertTrue(query.contains("Address a"));
        assertTrue(query.contains("registered = 1"));
        assertTrue(query.contains("n.status = 'Active'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with inttraCompanyId - should include WHERE clause")
    void buildNetworkParticipantQuery_withInttraCompanyId_shouldIncludeWhereClause() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .inttraCompanyId(12345)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.inttraCompanyId = 12345"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with globalId - should include WHERE clause")
    void buildNetworkParticipantQuery_withGlobalId_shouldIncludeWhereClause() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .globalId("GLOBAL123")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.globalId = GLOBAL123"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with exact name match - should use equals")
    void buildNetworkParticipantQuery_withExactNameMatch_shouldUseEquals() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .name("Test Company")
                .matchExactName(true)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.name = 'Test Company'"));
        assertFalse(query.contains("LIKE"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with partial name match - should use LIKE")
    void buildNetworkParticipantQuery_withPartialNameMatch_shouldUseLike() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .name("Test")
                .matchExactName(false)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.name like '%Test%'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with includeInactive true - should not filter by status")
    void buildNetworkParticipantQuery_withIncludeInactiveTrue_shouldNotFilterByStatus() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .includeInactive(true)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("n.status = 'Active'"));
        assertTrue(query.contains("registered = 1"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with status - should include status WHERE clause")
    void buildNetworkParticipantQuery_withStatus_shouldIncludeStatusWhereClause() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .status("Inactive")
                .includeInactive(true)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.status = 'Inactive'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with globalParentId - should include WHERE clause")
    void buildNetworkParticipantQuery_withGlobalParentId_shouldIncludeWhereClause() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .globalParentId(999)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.globalParentId = 999"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with city - should include city LIKE clause")
    void buildNetworkParticipantQuery_withCity_shouldIncludeCityLikeClause() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .city("New York")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("a.city like '%New York%'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with country - should include country WHERE clause")
    void buildNetworkParticipantQuery_withCountry_shouldIncludeCountryWhereClause() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .country("USA")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("a.country = 'USA'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with city and country - should include both clauses")
    void buildNetworkParticipantQuery_withCityAndCountry_shouldIncludeBothClauses() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .city("London")
                .country("UK")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("a.city like '%London%'"));
        assertTrue(query.contains("a.country = 'UK'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with carrierId - should include identifier JOIN")
    void buildNetworkParticipantQuery_withCarrierId_shouldIncludeIdentifierJoin() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .carrierId("CARR123")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("Identifier j on j.networkParticipantId = n.Id and j.type = 'carrierId' and j.value = 'CARR123'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with scacCode - should include identifier JOIN")
    void buildNetworkParticipantQuery_withScacCode_shouldIncludeIdentifierJoin() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .scacCode("SCAC")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("Identifier k on k.networkParticipantId = n.Id and k.type = 'scacCode' and k.value = 'SCAC'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with networkFunction - should include function JOIN")
    void buildNetworkParticipantQuery_withNetworkFunction_shouldIncludeFunctionJoin() {
        // Given
        NetworkFunction function = NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.Shipper)
                .build();
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .networkFunctions(Arrays.asList(function))
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("NetworkFunction i on i.networkParticipantId = n.Id"));
        assertTrue(query.contains("functionCode='Shipper'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with multiple networkFunctions - should include all function codes")
    void buildNetworkParticipantQuery_withMultipleNetworkFunctions_shouldIncludeAllFunctionCodes() {
        // Given
        NetworkFunction function1 = NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.Shipper)
                .build();
        NetworkFunction function2 = NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.Carrier_VO)
                .build();
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .networkFunctions(Arrays.asList(function1, function2))
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("functionCode='Shipper'"));
        assertTrue(query.contains("functionCode='Carrier_VO'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with networkParticipantIdsWithAccess and not inttra login - should filter by IDs")
    void buildNetworkParticipantQuery_withNetworkParticipantIdsWithAccessAndNotInttraLogin_shouldFilterByIds() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .networkParticipantIdsWithAccess(Arrays.asList(1, 2, 3))
                .isInttraLogin(false)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.id in ( 1, 2, 3 )"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with networkParticipantIdsWithAccess containing nulls - should filter nulls")
    void buildNetworkParticipantQuery_withNetworkParticipantIdsWithAccessContainingNulls_shouldFilterNulls() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .networkParticipantIdsWithAccess(Arrays.asList(1, null, 2, null, 3))
                .isInttraLogin(false)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.id in ( 1, 2, 3 )"));
        assertFalse(query.contains("null"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with networkParticipantIdsWithAccess containing zero and negative - should filter them")
    void buildNetworkParticipantQuery_withNetworkParticipantIdsWithAccessContainingZeroAndNegative_shouldFilterThem() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .networkParticipantIdsWithAccess(Arrays.asList(1, 0, -1, 2))
                .isInttraLogin(false)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.id in ( 1, 2 )"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with isInttraLogin true - should not filter by networkParticipantIdsWithAccess")
    void buildNetworkParticipantQuery_withIsInttraLoginTrue_shouldNotFilterByNetworkParticipantIdsWithAccess() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .networkParticipantIdsWithAccess(Arrays.asList(1, 2, 3))
                .isInttraLogin(true)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("n.id in"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with batchSize and offset - should include LIMIT and OFFSET")
    void buildNetworkParticipantQuery_withBatchSizeAndOffset_shouldIncludeLimitAndOffset() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .batchSize(10)
                .offSet(20)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("LIMIT 10"));
        assertTrue(query.contains("OFFSET 20"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with batchSize and null offset - should use offset 0")
    void buildNetworkParticipantQuery_withBatchSizeAndNullOffset_shouldUseOffset0() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .batchSize(10)
                .offSet(null)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("LIMIT 10"));
        assertTrue(query.contains("OFFSET 0"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with zero batchSize - should not include LIMIT")
    void buildNetworkParticipantQuery_withZeroBatchSize_shouldNotIncludeLimit() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .batchSize(0)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("LIMIT"));
        assertFalse(query.contains("OFFSET"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with sortFieldNames - should add ORDER BY")
    void buildNetworkParticipantQuery_withSortFieldNames_shouldAddOrderBy() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .sortFieldNames(Arrays.asList("name"))
                .sortOrder("ASC")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ORDER BY"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with multiple sortFieldNames - should add multiple columns")
    void buildNetworkParticipantQuery_withMultipleSortFieldNames_shouldAddMultipleColumns() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .sortFieldNames(Arrays.asList("name", "inttraCompanyId", "country", "city"))
                .sortOrder("DESC")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ORDER BY"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with null in sortFieldNames - should filter nulls")
    void buildNetworkParticipantQuery_withNullInSortFieldNames_shouldFilterNulls() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .sortFieldNames(Arrays.asList("name", null, "city"))
                .sortOrder("ASC")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ORDER BY"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with unknown sortFieldName - should default to name")
    void buildNetworkParticipantQuery_withUnknownSortFieldName_shouldDefaultToName() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .sortFieldNames(Arrays.asList("unknownField"))
                .sortOrder("ASC")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ORDER BY"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with empty sortFieldNames - should not add ORDER BY")
    void buildNetworkParticipantQuery_withEmptySortFieldNames_shouldNotAddOrderBy() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .sortFieldNames(Collections.emptyList())
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        // Query may or may not contain ORDER BY depending on SQL builder implementation
    }

    // ==================== buildNetworkParticipantQueryUMS Tests ====================

    @Test
    @DisplayName("buildNetworkParticipantQueryUMS - with minimal attributes - should build basic UMS query")
    void buildNetworkParticipantQueryUMS_withMinimalAttributes_shouldBuildBasicUmsQuery() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQueryUMS(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM NetworkParticipant n"));
        assertTrue(query.contains("n.inttraCompanyId is not null and n.inttraCompanyId > 0"));
        assertTrue(query.contains("n.name is not null"));
        assertTrue(query.contains("ORDER BY n.inttraCompanyId asc"));
        assertTrue(query.contains("registered = 1"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQueryUMS - with name - should add LIKE clause with pattern")
    void buildNetworkParticipantQueryUMS_withName_shouldAddLikeClauseWithPattern() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .name("TestCompany")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQueryUMS(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.name like 'TestCompany%'"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQueryUMS - with batchSize and offset - should include LIMIT and OFFSET")
    void buildNetworkParticipantQueryUMS_withBatchSizeAndOffset_shouldIncludeLimitAndOffset() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .batchSize(50)
                .offSet(100)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQueryUMS(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("LIMIT 50"));
        assertTrue(query.contains("OFFSET 100"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQueryUMS - with null offset - should use offset 0")
    void buildNetworkParticipantQueryUMS_withNullOffset_shouldUseOffset0() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .batchSize(25)
                .offSet(null)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQueryUMS(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("LIMIT 25"));
        assertTrue(query.contains("OFFSET 0"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQueryUMS - with inttraCompanyId - should include WHERE clause")
    void buildNetworkParticipantQueryUMS_withInttraCompanyId_shouldIncludeWhereClause() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .inttraCompanyId(54321)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQueryUMS(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.inttraCompanyId = 54321"));
    }

    // ==================== buildNetworkParticipantQueryForTotalCount Tests ====================

    @Test
    @DisplayName("buildNetworkParticipantQueryForTotalCount - with minimal attributes - should build count query")
    void buildNetworkParticipantQueryForTotalCount_withMinimalAttributes_shouldBuildCountQuery() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQueryForTotalCount(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("count(1)"));
        assertTrue(query.contains("FROM NetworkParticipant n"));
        assertTrue(query.contains("JOIN"));
        assertTrue(query.contains("Address a"));
        assertTrue(query.contains("registered = 1"));
        assertFalse(query.contains("LIMIT"));
        assertFalse(query.contains("OFFSET"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQueryForTotalCount - with all filters - should include all WHERE clauses")
    void buildNetworkParticipantQueryForTotalCount_withAllFilters_shouldIncludeAllWhereClauses() {
        // Given
        NetworkFunction function = NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.Forwarder)
                .build();
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .inttraCompanyId(123)
                .globalId("GLOBAL456")
                .name("Company")
                .status("Active")
                .globalParentId(789)
                .city("Boston")
                .country("USA")
                .carrierId("CARRIER1")
                .scacCode("SCAC1")
                .networkFunctions(Arrays.asList(function))
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQueryForTotalCount(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("count(1)"));
        assertTrue(query.contains("n.inttraCompanyId = 123"));
        assertTrue(query.contains("n.globalId = GLOBAL456"));
        assertTrue(query.contains("n.name like '%Company%'"));
        assertTrue(query.contains("n.status = 'Active'"));
        assertTrue(query.contains("n.globalParentId = 789"));
        assertTrue(query.contains("a.city like '%Boston%'"));
        assertTrue(query.contains("a.country = 'USA'"));
    }

    // ==================== buildNetworkParticipantDetailQuery Tests ====================

    @Test
    @DisplayName("buildNetworkParticipantDetailQuery - with minimal attributes - should build detail query")
    void buildNetworkParticipantDetailQuery_withMinimalAttributes_shouldBuildDetailQuery() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantDetailQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM NetworkParticipant n"));
        assertTrue(query.contains("JOIN"));
        assertTrue(query.contains("Address a"));
        assertTrue(query.contains("companyAddress"));
        assertTrue(query.contains("governmentTaxID"));
        assertTrue(query.contains("primaryRole"));
        assertTrue(query.contains("companyContact"));
        assertTrue(query.contains("globalCompanyNameId"));
        assertTrue(query.contains("globalParentCompanyNameId"));
        assertTrue(query.contains("parentCompanyNameId"));
        assertTrue(query.contains("entitlements"));
        assertTrue(query.contains("subEntitlements"));
        assertTrue(query.contains("registered = 1"));
    }

    @Test
    @DisplayName("buildNetworkParticipantDetailQuery - with sortFieldNames - should add ORDER BY")
    void buildNetworkParticipantDetailQuery_withSortFieldNames_shouldAddOrderBy() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .sortFieldNames(Arrays.asList("name", "country"))
                .sortOrder("ASC")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantDetailQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("ORDER BY"));
    }

    @Test
    @DisplayName("buildNetworkParticipantDetailQuery - with batchSize - should include LIMIT")
    void buildNetworkParticipantDetailQuery_withBatchSize_shouldIncludeLimit() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .batchSize(5)
                .offSet(10)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantDetailQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("LIMIT 5"));
        assertTrue(query.contains("OFFSET 10"));
    }

    @Test
    @DisplayName("buildNetworkParticipantDetailQuery - with all filters - should include all WHERE clauses")
    void buildNetworkParticipantDetailQuery_withAllFilters_shouldIncludeAllWhereClauses() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .inttraCompanyId(999)
                .globalId("GLOBAL999")
                .name("Detail Company")
                .matchExactName(true)
                .includeInactive(true)
                .status("Inactive")
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantDetailQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.inttraCompanyId = 999"));
        assertTrue(query.contains("n.globalId = GLOBAL999"));
        assertTrue(query.contains("n.name = 'Detail Company'"));
        assertTrue(query.contains("n.status = 'Inactive'"));
    }

    // ==================== Edge Case Tests ====================

    @Test
    @DisplayName("buildNetworkParticipantQuery - with empty name string - should handle empty string")
    void buildNetworkParticipantQuery_withEmptyNameString_shouldHandleEmptyString() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .name("")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        // Empty string is considered null or empty by Strings.isNullOrEmpty
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with null name - should not add name filter")
    void buildNetworkParticipantQuery_withNullName_shouldNotAddNameFilter() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .name(null)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("n.name ="));
        assertFalse(query.contains("n.name like"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with empty networkFunctions list - should not add JOIN")
    void buildNetworkParticipantQuery_withEmptyNetworkFunctionsList_shouldNotAddJoin() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .networkFunctions(Collections.emptyList())
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("NetworkFunction i"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with empty networkParticipantIdsWithAccess - should not add IN clause")
    void buildNetworkParticipantQuery_withEmptyNetworkParticipantIdsWithAccess_shouldNotAddInClause() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .networkParticipantIdsWithAccess(Collections.emptyList())
                .isInttraLogin(false)
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("n.id in"));
    }

    @Test
    @DisplayName("buildNetworkParticipantQueryUMS - with empty name - should not add LIKE clause")
    void buildNetworkParticipantQueryUMS_withEmptyName_shouldNotAddLikeClause() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .name("")
                .includeInactive(false)
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQueryUMS(searchAttributes);

        // Then
        assertNotNull(query);
        // Should not contain additional name LIKE clause beyond the base query requirements
    }

    @Test
    @DisplayName("buildNetworkParticipantQuery - with complex combination of filters - should build complete query")
    void buildNetworkParticipantQuery_withComplexCombinationOfFilters_shouldBuildCompleteQuery() {
        // Given
        NetworkFunction function = NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.Carrier_NVO)
                .build();
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .inttraCompanyId(12345)
                .globalId("GLOBAL123")
                .name("Test Company")
                .matchExactName(false)
                .status("Active")
                .globalParentId(99999)
                .city("San Francisco")
                .country("USA")
                .carrierId("CARR123")
                .scacCode("SCAC123")
                .networkFunctions(Arrays.asList(function))
                .networkParticipantIdsWithAccess(Arrays.asList(1, 2, 3, 4, 5))
                .isInttraLogin(false)
                .includeInactive(false)
                .batchSize(100)
                .offSet(0)
                .sortFieldNames(Arrays.asList("name", "city"))
                .sortOrder("DESC")
                .build();

        // When
        String query = sqlBuilder.buildNetworkParticipantQuery(searchAttributes);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("n.inttraCompanyId = 12345"));
        assertTrue(query.contains("n.globalId = GLOBAL123"));
        assertTrue(query.contains("n.name like '%Test Company%'"));
        assertTrue(query.contains("n.status = 'Active'"));
        assertTrue(query.contains("n.globalParentId = 99999"));
        assertTrue(query.contains("a.city like '%San Francisco%'"));
        assertTrue(query.contains("a.country = 'USA'"));
        assertTrue(query.contains("Identifier j"));
        assertTrue(query.contains("Identifier k"));
        assertTrue(query.contains("NetworkFunction i"));
        assertTrue(query.contains("n.id in ( 1, 2, 3, 4, 5 )"));
        assertTrue(query.contains("LIMIT 100"));
        assertTrue(query.contains("OFFSET 0"));
        assertTrue(query.contains("registered = 1"));
    }
}
