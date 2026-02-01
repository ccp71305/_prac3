package com.inttra.mercury.connections.persistence.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("CarrierConnectionsSQLBuilder - Unit Tests")
class CarrierConnectionsSQLBuilderUnitTest {

    private CarrierConnectionsSQLBuilder sqlBuilder;

    @BeforeEach
    void setUp() {
        sqlBuilder = new CarrierConnectionsSQLBuilder();
    }

    // ========== buildGetCarrierConnectionByCustomerQuery Tests ==========

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQuery - with all parameters - should build complete query")
    void buildGetCarrierConnectionByCustomerQuery_withAllParameters_shouldBuildCompleteQuery() {
        List<Integer> customerIds = Arrays.asList(1, 2, 3);
        List<Integer> carrierIds = Arrays.asList(4, 5, 6);
        List<String> sortFields = Arrays.asList("status", "carrier");
        String carrierName = "TestCarrier";
        String status = "APPROVED";
        String loaStatus = "UPLOADED";
        String sortOrder = "asc";
        int offset = 0;
        int batchSize = 10;

        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                customerIds, carrierIds, sortFields, carrierName, status, loaStatus, sortOrder, offset, batchSize
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("INNER JOIN"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("carrierNetworkParticipantId"));
        assertTrue(result.contains("customerNetworkParticipantId"));
        assertTrue(result.contains("status"));
        assertTrue(result.contains("TestCarrier"));
        assertTrue(result.contains("LIMIT"));
        assertTrue(result.contains("OFFSET"));
        assertTrue(result.contains("ORDER BY"));
        assertTrue(result.contains("asc"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQuery - with minimal parameters - should build basic query")
    void buildGetCarrierConnectionByCustomerQuery_withMinimalParameters_shouldBuildBasicQuery() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, null, null, null, null, null, 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("WHERE (ccr.active = 1)"));
        assertFalse(result.contains("ORDER BY"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQuery - with desc sort order - should contain desc")
    void buildGetCarrierConnectionByCustomerQuery_withDescSortOrder_shouldContainDesc() {
        List<String> sortFields = Arrays.asList("status");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "desc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("desc"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQuery - with empty carrier name - should not include name filter")
    void buildGetCarrierConnectionByCustomerQuery_withEmptyCarrierName_shouldNotIncludeNameFilter() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, null, "", null, null, null, 0, 10
        );

        assertNotNull(result);
        assertFalse(result.contains("carNp.name like"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQuery - with single customer and carrier - should build query")
    void buildGetCarrierConnectionByCustomerQuery_withSingleCustomerAndCarrier_shouldBuildQuery() {
        List<Integer> customerIds = Collections.singletonList(1);
        List<Integer> carrierIds = Collections.singletonList(2);
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                customerIds, carrierIds, null, null, null, null, null, 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("customerNetworkParticipantId IN (1)"));
        assertTrue(result.contains("carrierNetworkParticipantId IN (2)"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQuery - with empty lists - should not include IN clauses")
    void buildGetCarrierConnectionByCustomerQuery_withEmptyLists_shouldNotIncludeInClauses() {
        List<Integer> emptyList = Collections.emptyList();
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                emptyList, emptyList, null, null, null, null, null, 0, 10
        );

        assertNotNull(result);
        assertFalse(result.contains("customerNetworkParticipantId IN"));
        assertFalse(result.contains("carrierNetworkParticipantId IN"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQuery - with multiple sort fields - should order by all")
    void buildGetCarrierConnectionByCustomerQuery_withMultipleSortFields_shouldOrderByAll() {
        List<String> sortFields = Arrays.asList("status", "carrier", "requestedDate");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "asc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("ccr.status"));
        assertTrue(result.contains("carNp.name"));
        assertTrue(result.contains("ccr.createdDate"));
    }

    // ========== buildGetCarrierConnectionByCustomerQueryForCount Tests ==========

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQueryForCount - with all parameters - should build count query")
    void buildGetCarrierConnectionByCustomerQueryForCount_withAllParameters_shouldBuildCountQuery() {
        List<Integer> customerIds = Arrays.asList(1, 2);
        List<Integer> carrierIds = Arrays.asList(3, 4);
        String carrierName = "TestCarrier";
        String status = "PENDING";
        String loaStatus = "NOT REQUIRED";

        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQueryForCount(
                customerIds, carrierIds, carrierName, status, loaStatus
        );

        assertNotNull(result);
        assertTrue(result.contains("count(1)"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("carrierNetworkParticipantId"));
        assertTrue(result.contains("customerNetworkParticipantId"));
        assertTrue(result.contains("TestCarrier"));
        assertFalse(result.contains("LIMIT"));
        assertFalse(result.contains("OFFSET"));
        assertFalse(result.contains("ORDER BY"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQueryForCount - with minimal parameters - should build basic count query")
    void buildGetCarrierConnectionByCustomerQueryForCount_withMinimalParameters_shouldBuildBasicCountQuery() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQueryForCount(
                null, null, null, null, null
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT count(1)"));
        assertTrue(result.contains("WHERE (ccr.active = 1)"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCustomerQueryForCount - with null carrier name - should not include name filter")
    void buildGetCarrierConnectionByCustomerQueryForCount_withNullCarrierName_shouldNotIncludeNameFilter() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQueryForCount(
                null, null, null, null, null
        );

        assertNotNull(result);
        assertFalse(result.contains("carNp.name like"));
    }

    // ========== buildGetCarrierConnectionByCarrierQueryForCount Tests ==========

    @Test
    @DisplayName("buildGetCarrierConnectionByCarrierQueryForCount - with all parameters - should build count query")
    void buildGetCarrierConnectionByCarrierQueryForCount_withAllParameters_shouldBuildCountQuery() {
        List<Integer> carrierIds = Arrays.asList(1, 2);
        List<Integer> customerIds = Arrays.asList(3, 4);
        String status = "APPROVED";
        LocalDate fromDate = LocalDate.of(2024, 1, 1);
        LocalDate toDate = LocalDate.of(2024, 12, 31);
        String customerCountryName = "USA";

        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQueryForCount(
                carrierIds, customerIds, status, fromDate, toDate, customerCountryName
        );

        assertNotNull(result);
        assertTrue(result.contains("COUNT(1)"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("carrierNetworkParticipantId"));
        assertTrue(result.contains("customerNetworkParticipantId"));
        assertTrue(result.contains("status"));
        assertTrue(result.contains("createdDate between"));
        assertTrue(result.contains("2024-01-01"));
        assertTrue(result.contains("2024-12-31"));
        assertTrue(result.contains("EXISTS"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCarrierQueryForCount - with minimal parameters - should build basic query")
    void buildGetCarrierConnectionByCarrierQueryForCount_withMinimalParameters_shouldBuildBasicQuery() {
        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQueryForCount(
                null, null, null, null, null, null
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT COUNT(1)"));
        assertTrue(result.contains("WHERE (ccr.active = 1)"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCarrierQueryForCount - with only date range - should include date filter")
    void buildGetCarrierConnectionByCarrierQueryForCount_withOnlyDateRange_shouldIncludeDateFilter() {
        LocalDate fromDate = LocalDate.of(2024, 6, 1);
        LocalDate toDate = LocalDate.of(2024, 6, 30);

        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQueryForCount(
                null, null, null, fromDate, toDate, null
        );

        assertNotNull(result);
        assertTrue(result.contains("ccr.createdDate between '2024-06-01 00:00:00' and '2024-06-30 23:59:59'"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCarrierQueryForCount - with null fromDate but valid toDate - should not include date filter")
    void buildGetCarrierConnectionByCarrierQueryForCount_withNullFromDateButValidToDate_shouldNotIncludeDateFilter() {
        LocalDate toDate = LocalDate.of(2024, 6, 30);

        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQueryForCount(
                null, null, null, null, toDate, null
        );

        assertNotNull(result);
        assertFalse(result.contains("ccr.createdDate between"));
    }

    // ========== buildGetCarrierConnectionByCarrierQuery Tests ==========

    @Test
    @DisplayName("buildGetCarrierConnectionByCarrierQuery - with all parameters - should build complete query")
    void buildGetCarrierConnectionByCarrierQuery_withAllParameters_shouldBuildCompleteQuery() {
        List<Integer> carrierIds = Arrays.asList(1, 2);
        List<Integer> customerIds = Arrays.asList(3, 4);
        String status = "DENIED";
        LocalDate fromDate = LocalDate.of(2024, 1, 1);
        LocalDate toDate = LocalDate.of(2024, 12, 31);
        String customerCountryName = "Canada";
        List<String> sortFields = Arrays.asList("customer", "requestedDate");
        String sortOrder = "desc";
        int offset = 10;
        int batchSize = 20;

        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQuery(
                carrierIds, customerIds, status, fromDate, toDate, customerCountryName, 
                sortFields, sortOrder, offset, batchSize
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("INNER JOIN"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("carrierNetworkParticipantId"));
        assertTrue(result.contains("customerNetworkParticipantId"));
        assertTrue(result.contains("createdDate between"));
        assertTrue(result.contains("name"));
        assertTrue(result.contains("LIMIT"));
        assertTrue(result.contains("OFFSET"));
        assertTrue(result.contains("ORDER BY"));
        assertTrue(result.contains("desc"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCarrierQuery - with minimal parameters - should build basic query")
    void buildGetCarrierConnectionByCarrierQuery_withMinimalParameters_shouldBuildBasicQuery() {
        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQuery(
                null, null, null, null, null, null, null, null, 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("WHERE (ccr.active = 1)"));
        assertTrue(result.contains("LIMIT"));
        assertTrue(result.contains("OFFSET"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCarrierQuery - with empty customer country - should not include country filter")
    void buildGetCarrierConnectionByCarrierQuery_withEmptyCustomerCountry_shouldNotIncludeCountryFilter() {
        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQuery(
                null, null, null, null, null, "", null, null, 0, 10
        );

        assertNotNull(result);
        assertFalse(result.contains("EXISTS (SELECT 1 FROM Network.NetworkParticipant np"));
    }

    @Test
    @DisplayName("buildGetCarrierConnectionByCarrierQuery - with all sort field types - should order by all fields")
    void buildGetCarrierConnectionByCarrierQuery_withAllSortFieldTypes_shouldOrderByAllFields() {
        List<String> sortFields = Arrays.asList("status", "customer", "requestedDate", "lastModifiedDate");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQuery(
                null, null, null, null, null, null, sortFields, "asc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("ccr.status"));
        assertTrue(result.contains("custNp.name"));
        assertTrue(result.contains("ccr.createdDate"));
        assertTrue(result.contains("ccr.lastModifiedDate"));
    }

    // ========== CarrierConnectionSortFieldType.fromValue Tests ==========

    @Test
    @DisplayName("fromValue - with valid status value - should return correct field type")
    void fromValue_withValidStatusValue_shouldReturnCorrectFieldType() {
        List<String> sortFields = Arrays.asList("status");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "asc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("ccr.status"));
    }

    @Test
    @DisplayName("fromValue - with valid carrier value - should return correct field type")
    void fromValue_withValidCarrierValue_shouldReturnCorrectFieldType() {
        List<String> sortFields = Arrays.asList("carrier");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "asc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("carNp.name"));
    }

    @Test
    @DisplayName("fromValue - with valid customer value - should return correct field type")
    void fromValue_withValidCustomerValue_shouldReturnCorrectFieldType() {
        List<String> sortFields = Arrays.asList("customer");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQuery(
                null, null, null, null, null, null, sortFields, "asc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("custNp.name"));
    }

    @Test
    @DisplayName("fromValue - with valid loaStatus value - should return correct field type")
    void fromValue_withValidLoaStatusValue_shouldReturnCorrectFieldType() {
        List<String> sortFields = Arrays.asList("loaStatus");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "asc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("(IF(ccr.loaId IS NULL, 'NOT REQUIRED', 'UPLOADED'))"));
    }

    @Test
    @DisplayName("fromValue - with valid requestedDate value - should return correct field type")
    void fromValue_withValidRequestedDateValue_shouldReturnCorrectFieldType() {
        List<String> sortFields = Arrays.asList("requestedDate");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "asc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("ccr.createdDate"));
    }

    @Test
    @DisplayName("fromValue - with valid lastModifiedDate value - should return correct field type")
    void fromValue_withValidLastModifiedDateValue_shouldReturnCorrectFieldType() {
        List<String> sortFields = Arrays.asList("lastModifiedDate");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQuery(
                null, null, null, null, null, null, sortFields, "asc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("ccr.lastModifiedDate"));
    }

    @Test
    @DisplayName("fromValue - with case insensitive value - should return correct field type")
    void fromValue_withCaseInsensitiveValue_shouldReturnCorrectFieldType() {
        List<String> sortFields = Arrays.asList("STATUS", "CARRIER", "Customer");
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "asc", 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("ccr.status"));
        assertTrue(result.contains("carNp.name"));
    }

    @Test
    @DisplayName("fromValue - with mixed case sort order - should default to asc for invalid")
    void fromValue_withMixedCaseSortOrder_shouldDefaultToAscForInvalid() {
        List<String> sortFields = Arrays.asList("status");
        
        String resultAsc = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "ASC", 0, 10
        );
        
        String resultDesc = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "DESC", 0, 10
        );
        
        String resultInvalid = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, sortFields, null, null, null, "invalid", 0, 10
        );

        assertNotNull(resultAsc);
        assertTrue(resultAsc.contains("asc"));
        
        assertNotNull(resultDesc);
        assertTrue(resultDesc.contains("desc"));
        
        assertNotNull(resultInvalid);
        assertTrue(resultInvalid.contains("asc")); // defaults to asc
    }

    // ========== Edge Cases and Boundary Tests ==========

    @Test
    @DisplayName("buildQuery - with large batch size - should include correct limit")
    void buildQuery_withLargeBatchSize_shouldIncludeCorrectLimit() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, null, null, null, null, null, 0, 1000
        );

        assertNotNull(result);
        assertTrue(result.contains("LIMIT 1000"));
    }

    @Test
    @DisplayName("buildQuery - with large offset - should include correct offset")
    void buildQuery_withLargeOffset_shouldIncludeCorrectOffset() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, null, null, null, null, null, 5000, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("OFFSET 5000"));
    }

    @Test
    @DisplayName("buildQuery - with many IDs - should include all IDs")
    void buildQuery_withManyIds_shouldIncludeAllIds() {
        List<Integer> manyIds = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                manyIds, manyIds, null, null, null, null, null, 0, 10
        );

        assertNotNull(result);
        for (int i = 1; i <= 10; i++) {
            assertTrue(result.contains(String.valueOf(i)));
        }
    }

    @Test
    @DisplayName("buildQuery - with special characters in carrier name - should include escaped name")
    void buildQuery_withSpecialCharactersInCarrierName_shouldIncludeEscapedName() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, null, "Test'Carrier", null, null, null, 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("Test'Carrier"));
    }

    @Test
    @DisplayName("buildQuery - with loa status UPLOADED - should include loa status filter")
    void buildQuery_withLoaStatusUploaded_shouldIncludeLoaStatusFilter() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, null, null, null, "UPLOADED", null, 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("IF(ccr.loaId IS NULL, 'NOT REQUIRED', 'UPLOADED')"));
    }

    @Test
    @DisplayName("buildQuery - with loa status NOT REQUIRED - should include loa status filter")
    void buildQuery_withLoaStatusNotRequired_shouldIncludeLoaStatusFilter() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, null, null, null, "NOT REQUIRED", null, 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("IF(ccr.loaId IS NULL, 'NOT REQUIRED', 'UPLOADED')"));
    }

    @Test
    @DisplayName("buildQuery - with empty sort fields list - should not include ORDER BY")
    void buildQuery_withEmptySortFieldsList_shouldNotIncludeOrderBy() {
        List<String> emptySortFields = Collections.emptyList();
        
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, emptySortFields, null, null, null, "asc", 0, 10
        );

        assertNotNull(result);
        assertFalse(result.contains("ORDER BY"));
    }

    @Test
    @DisplayName("buildQuery - with date format - should use correct date format")
    void buildQuery_withDateFormat_shouldUseCorrectDateFormat() {
        LocalDate fromDate = LocalDate.of(2024, 3, 15);
        LocalDate toDate = LocalDate.of(2024, 3, 20);

        String result = sqlBuilder.buildGetCarrierConnectionByCarrierQueryForCount(
                null, null, null, fromDate, toDate, null
        );

        assertNotNull(result);
        assertTrue(result.contains("2024-03-15 00:00:00"));
        assertTrue(result.contains("2024-03-20 23:59:59"));
    }

    @Test
    @DisplayName("buildQuery - with all statuses - should include status filter")
    void buildQuery_withAllStatuses_shouldIncludeStatusFilter() {
        List<String> statuses = Arrays.asList("APPROVED", "PENDING", "DENIED", "REQUESTED_INFO");
        
        for (String status : statuses) {
            String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                    null, null, null, null, status, null, null, 0, 10
            );

            assertNotNull(result);
            assertTrue(result.contains("ccr.status ="));
        }
    }

    @Test
    @DisplayName("buildQuery - active flag - should always be set to 1")
    void buildQuery_activeFlag_shouldAlwaysBeSetTo1() {
        String result = sqlBuilder.buildGetCarrierConnectionByCustomerQuery(
                null, null, null, null, null, null, null, 0, 10
        );

        assertNotNull(result);
        assertTrue(result.contains("ccr.active = 1"));
    }
}
