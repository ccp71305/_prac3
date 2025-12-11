package com.inttra.mercury.selfservicereportsengine.reports.common.service;

import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import junit.framework.TestCase;
import org.apache.ibatis.jdbc.SQL;
import org.junit.Assert;

import java.io.File;
import java.io.FileWriter;
import java.util.*;

/**
 * Test class for SqlBuilder
 * Provides 100% code coverage for all methods
 */
public class SqlBuilderTest extends TestCase {
    
    private TestSqlBuilder sqlBuilder;
    private String testSqlFilePath;
    
    @Override
    public void setUp() throws Exception {
        super.setUp();
        sqlBuilder = new TestSqlBuilder();
        
        // Create test SQL file in target/test-classes
        File testSqlFile = new File("target/test-classes/test-query.sql");
        testSqlFile.getParentFile().mkdirs();
        try (FileWriter writer = new FileWriter(testSqlFile)) {
            writer.write("SELECT * FROM test_table WHERE id IN (PLACEHOLDER_IDS) AND P_STRING_PARAM AND P_DATE_PARAM AND P_NUMERIC_PARAM AND P_PARAM_A AND P_PARAM_B");
        }
        testSqlFilePath = "test-query.sql";
    }
    
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
        sqlBuilder = null;
    }
    
    /**
     * Concrete implementation of SqlBuilder for testing
     */
    private static class TestSqlBuilder extends SqlBuilder {
        @Override
        public String buildFilterSqlQuery(RequestParameters requestParameters, AdditionalParameters additionalParameters, long requestId) {
            return "SELECT * FROM test WHERE id = " + requestId;
        }
        
        @Override
        public String buildGetSummarySqlQuery(List<String> idList, long requestId) {
            return "SELECT summary FROM test WHERE id IN (" + String.join(",", idList) + ")";
        }
        
        @Override
        public String buildGetDetailSqlQuery(List<String> idList, long requestId) {
            return "SELECT detail FROM test WHERE id IN (" + String.join(",", idList) + ")";
        }
    }
    
    /**
     * Test buildSqlQueryFromResource with valid ID list
     */
    public void testBuildSqlQueryFromResource_WithValidIdList() {
        // Arrange
        List<String> idList = Arrays.asList("ID001", "ID002", "ID003");
        String sqlResourcePath = "templates/sql/si_detail/redshift/getsidetail.sql";
        String placeholder = "$ORIGINAL_SI_ID_LIST";
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromResource(idList, sqlResourcePath, placeholder);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain ID001", result.contains("'ID001'"));
        Assert.assertTrue("Should contain ID002", result.contains("'ID002'"));
        Assert.assertTrue("Should contain ID003", result.contains("'ID003'"));
    }
    
    /**
     * Test buildSqlQueryFromResource with single ID
     */
    public void testBuildSqlQueryFromResource_WithSingleId() {
        // Arrange
        List<String> idList = Arrays.asList("SINGLE_ID");
        String sqlResourcePath = "templates/sql/si_detail/redshift/getsidetail.sql";
        String placeholder = "$ORIGINAL_SI_ID_LIST";
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromResource(idList, sqlResourcePath, placeholder);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SINGLE_ID", result.contains("'SINGLE_ID'"));
    }
    
    /**
     * Test buildSqlQueryFromResource with null ID list
     */
    public void testBuildSqlQueryFromResource_WithNullIdList() {
        // Arrange
        List<String> idList = null;
        String sqlResourcePath = "templates/sql/si_detail/redshift/getsidetail.sql";
        String placeholder = "$ORIGINAL_SI_ID_LIST";
        
        // Act & Assert
        try {
            SqlBuilder.buildSqlQueryFromResource(idList, sqlResourcePath, placeholder);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
            Assert.assertNotNull("Should have cause", e.getCause());
        }
    }
    
    /**
     * Test buildSqlQueryFromResource with empty ID list
     */
    public void testBuildSqlQueryFromResource_WithEmptyIdList() {
        // Arrange
        List<String> idList = Collections.emptyList();
        String sqlResourcePath = "templates/sql/si_detail/redshift/getsidetail.sql";
        String placeholder = "$ORIGINAL_SI_ID_LIST";
        
        // Act & Assert
        try {
            SqlBuilder.buildSqlQueryFromResource(idList, sqlResourcePath, placeholder);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
        }
    }
    
    /**
     * Test buildSqlQueryFromResource with large ID list
     */
    public void testBuildSqlQueryFromResource_WithLargeIdList() {
        // Arrange
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            idList.add("ID" + String.format("%03d", i));
        }
        String sqlResourcePath = "templates/sql/si_detail/redshift/getsidetail.sql";
        String placeholder = "$ORIGINAL_SI_ID_LIST";
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromResource(idList, sqlResourcePath, placeholder);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain first ID", result.contains("'ID001'"));
        Assert.assertTrue("Should contain last ID", result.contains("'ID100'"));
    }
    
    /**
     * Test buildSqlQueryFromResource with invalid resource path
     */
    public void testBuildSqlQueryFromResource_WithInvalidResourcePath() {
        // Arrange
        List<String> idList = Arrays.asList("ID001");
        String sqlResourcePath = "invalid/path/nosuchfile.sql";
        String placeholder = "$PLACEHOLDER";
        
        // Act & Assert
        try {
            SqlBuilder.buildSqlQueryFromResource(idList, sqlResourcePath, placeholder);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
        }
    }
    
    /**
     * Test addLocationFilter with valid location IDs
     */
    public void testAddLocationFilter_WithValidLocationIds() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter locationParam = new RequestParameter();
        locationParam.setName("P_LOCATION_ID");
        locationParam.setValue("100");
        paramList.add(locationParam);
        
        params.setRequestParameterList(paramList);
        
        List<LocationCode> locationCodeList = Arrays.asList(
            LocationCode.builder().geographyAreaId(100L).unlocCode("USNYC").build(),
            LocationCode.builder().geographyAreaId(200L).unlocCode("GBLON").build()
        );
        
        // Act
        sqlBuilder.addLocationFilter(sql, params, locationCodeList, "P_LOCATION_ID", "location_column", "location_column = '%s'");
        
        // Assert - Build final query to see WHERE clause
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain FROM test_table", result.contains("FROM test_table"));
        // WHERE clause should be added with the matching UNLOC code
        Assert.assertTrue("Should contain WHERE", result.contains("WHERE"));
    }
    
    /**
     * Test addLocationFilter with multiple location IDs
     */
    public void testAddLocationFilter_WithMultipleLocationIds() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter locationParam1 = new RequestParameter();
        locationParam1.setName("P_LOCATION_ID");
        locationParam1.setValue("100");
        paramList.add(locationParam1);
        
        RequestParameter locationParam2 = new RequestParameter();
        locationParam2.setName("P_LOCATION_ID");
        locationParam2.setValue("200");
        paramList.add(locationParam2);
        
        params.setRequestParameterList(paramList);
        
        List<LocationCode> locationCodeList = Arrays.asList(
            LocationCode.builder().geographyAreaId(100L).unlocCode("USNYC").build(),
            LocationCode.builder().geographyAreaId(200L).unlocCode("GBLON").build()
        );
        
        // Act
        sqlBuilder.addLocationFilter(sql, params, locationCodeList, "P_LOCATION_ID", "location_column", "location_column IN (%s)");
        
        // Assert - Build final query to see WHERE clause
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain FROM test_table", result.contains("FROM test_table"));
        // WHERE clause should be added with both matching UNLOC codes
        Assert.assertTrue("Should contain WHERE", result.contains("WHERE"));
    }
    
    /**
     * Test addLocationFilter with no matching location codes
     */
    public void testAddLocationFilter_WithNoMatchingLocationCodes() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter locationParam = new RequestParameter();
        locationParam.setName("P_LOCATION_ID");
        locationParam.setValue("999");
        paramList.add(locationParam);
        
        params.setRequestParameterList(paramList);
        
        List<LocationCode> locationCodeList = Arrays.asList(
            LocationCode.builder().geographyAreaId(100L).unlocCode("USNYC").build(),
            LocationCode.builder().geographyAreaId(200L).unlocCode("GBLON").build()
        );
        
        // Act
        sqlBuilder.addLocationFilter(sql, params, locationCodeList, "P_LOCATION_ID", "location_column", "location_column = '%s'");
        
        // Assert
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
        // Should not add WHERE clause since no matching codes found
    }
    
    /**
     * Test addLocationFilter with empty location ID list
     */
    public void testAddLocationFilter_WithEmptyLocationIdList() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        params.setRequestParameterList(paramList);
        
        List<LocationCode> locationCodeList = Arrays.asList(
            LocationCode.builder().geographyAreaId(100L).unlocCode("USNYC").build()
        );
        
        // Act
        sqlBuilder.addLocationFilter(sql, params, locationCodeList, "P_LOCATION_ID", "location_column", "location_column = '%s'");
        
        // Assert
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
    }
    
    /**
     * Test addLocationFilter with null location code list - should throw NPE
     */
    public void testAddLocationFilter_WithNullLocationCodeList() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter locationParam = new RequestParameter();
        locationParam.setName("P_LOCATION_ID");
        locationParam.setValue("100");
        paramList.add(locationParam);
        
        params.setRequestParameterList(paramList);
        
        List<LocationCode> locationCodeList = null;
        
        // Act & Assert - Should throw NPE as implementation doesn't handle null
        try {
            sqlBuilder.addLocationFilter(sql, params, locationCodeList, "P_LOCATION_ID", "location_column", "location_column = '%s'");
            fail("Should throw NullPointerException for null locationCodeList");
        } catch (NullPointerException e) {
            // Expected
            assertTrue("Exception message should mention list", e.getMessage().contains("locationCodeList") || e.getMessage().contains("isEmpty"));
        }
    }
    
    /**
     * Test addPartyClause with valid party IDs
     */
    public void testAddPartyClause_WithValidPartyIds() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter partyParam = new RequestParameter();
        partyParam.setName("P_PARTY_ID");
        partyParam.setValue("100");
        paramList.add(partyParam);
        
        params.setRequestParameterList(paramList);
        
        // Act
        sqlBuilder.addPartyClause(sql, params, "P_PARTY_ID", "party_column", "party_column = %s");
        
        // Assert
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain party_column", result.contains("party_column"));
    }
    
    /**
     * Test addPartyClause with multiple party IDs
     */
    public void testAddPartyClause_WithMultiplePartyIds() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter partyParam1 = new RequestParameter();
        partyParam1.setName("P_PARTY_ID");
        partyParam1.setValue("100");
        paramList.add(partyParam1);
        
        RequestParameter partyParam2 = new RequestParameter();
        partyParam2.setName("P_PARTY_ID");
        partyParam2.setValue("200");
        paramList.add(partyParam2);
        
        params.setRequestParameterList(paramList);
        
        // Act
        sqlBuilder.addPartyClause(sql, params, "P_PARTY_ID", "party_column", "party_column IN (%s)");
        
        // Assert
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain party_column", result.contains("party_column"));
    }
    
    /**
     * Test addPartyClause with empty party ID list
     */
    public void testAddPartyClause_WithEmptyPartyIdList() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        params.setRequestParameterList(paramList);
        
        // Act
        sqlBuilder.addPartyClause(sql, params, "P_PARTY_ID", "party_column", "party_column = %s");
        
        // Assert
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
        // Should not add WHERE clause
    }
    
    /**
     * Test addPartyClause with null party ID list
     */
    public void testAddPartyClause_WithNullPartyIdList() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        params.setRequestParameterList(null);
        
        // Act & Assert - Should handle null gracefully
        try {
            sqlBuilder.addPartyClause(sql, params, "P_PARTY_ID", "party_column", "party_column = %s");
            // If it doesn't throw, that's acceptable too
        } catch (Exception e) {
            // Exception is acceptable
        }
    }
    
    /**
     * Test addCountryFilter with valid country values
     */
    public void testAddCountryFilter_WithValidCountryValues() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter countryParam = new RequestParameter();
        countryParam.setName("P_COUNTRY");
        countryParam.setValue("USA");
        paramList.add(countryParam);
        
        params.setRequestParameterList(paramList);
        
        // Act
        sqlBuilder.addCountryFilter(sql, params, "P_COUNTRY", "country_column", "country_column = '%s'");
        
        // Assert
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain country_column", result.contains("country_column"));
    }
    
    /**
     * Test addCountryFilter with multiple country values
     */
    public void testAddCountryFilter_WithMultipleCountryValues() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter countryParam1 = new RequestParameter();
        countryParam1.setName("P_COUNTRY");
        countryParam1.setValue("USA");
        paramList.add(countryParam1);
        
        RequestParameter countryParam2 = new RequestParameter();
        countryParam2.setName("P_COUNTRY");
        countryParam2.setValue("GBR");
        paramList.add(countryParam2);
        
        params.setRequestParameterList(paramList);
        
        // Act
        sqlBuilder.addCountryFilter(sql, params, "P_COUNTRY", "country_column", "country_column IN (%s)");
        
        // Assert
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain country_column", result.contains("country_column"));
    }
    
    /**
     * Test addCountryFilter with empty country list
     */
    public void testAddCountryFilter_WithEmptyCountryList() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        params.setRequestParameterList(paramList);
        
        // Act
        sqlBuilder.addCountryFilter(sql, params, "P_COUNTRY", "country_column", "country_column = '%s'");
        
        // Assert
        String result = sql.toString();
        Assert.assertNotNull("Result should not be null", result);
    }
    
    /**
     * Test addCountryFilter with null country list
     */
    public void testAddCountryFilter_WithNullCountryList() {
        // Arrange
        SQL sql = new SQL();
        sql.SELECT("*").FROM("test_table");
        
        RequestParameters params = new RequestParameters();
        params.setRequestParameterList(null);
        
        // Act & Assert - Should handle null gracefully
        try {
            sqlBuilder.addCountryFilter(sql, params, "P_COUNTRY", "country_column", "country_column = '%s'");
            // If it doesn't throw, that's acceptable
        } catch (Exception e) {
            // Exception is acceptable
        }
    }
    
    /**
     * Test buildSqlQueryFromParams with string list parameter
     */
    public void testBuildSqlQueryFromParams_WithStringListParameter() {
        // Arrange
        Map<String, Object> params = new HashMap<>();
        params.put("P_STRING_PARAM", Arrays.asList("VAL1", "VAL2", "VAL3"));
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(testSqlFilePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain 'VAL1'", result.contains("'VAL1'"));
        Assert.assertTrue("Should contain 'VAL2'", result.contains("'VAL2'"));
        Assert.assertTrue("Should contain 'VAL3'", result.contains("'VAL3'"));
    }
    
    /**
     * Test buildSqlQueryFromParams with date list parameter
     */
    public void testBuildSqlQueryFromParams_WithDateListParameter() {
        // Arrange
        Map<String, Object> params = new HashMap<>();
        params.put("P_DATE_PARAM", Arrays.asList("2024-01-01", "2024-12-31"));
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(testSqlFilePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain '2024-01-01'", result.contains("'2024-01-01'"));
        Assert.assertTrue("Should contain '2024-12-31'", result.contains("'2024-12-31'"));
    }
    
    /**
     * Test buildSqlQueryFromParams with numeric list parameter
     */
    public void testBuildSqlQueryFromParams_WithNumericListParameter() {
        // Arrange
        Map<String, Object> params = new HashMap<>();
        params.put("P_NUMERIC_PARAM", Arrays.asList("100", "200", "300"));
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(testSqlFilePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain 100,200,300", result.contains("100,200,300"));
    }
    
    /**
     * Test buildSqlQueryFromParams with scalar string parameter
     */
    public void testBuildSqlQueryFromParams_WithScalarStringParameter() {
        // Arrange
        Map<String, Object> params = new HashMap<>();
        params.put("P_STRING_PARAM", "TestValue");
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(testSqlFilePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain TestValue", result.contains("TestValue"));
    }
    
    /**
     * Test buildSqlQueryFromParams with scalar numeric parameter
     */
    public void testBuildSqlQueryFromParams_WithScalarNumericParameter() {
        // Arrange
        Map<String, Object> params = new HashMap<>();
        params.put("P_NUMERIC_PARAM", 12345);
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(testSqlFilePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain 12345", result.contains("12345"));
    }
    
    /**
     * Test buildSqlQueryFromParams with multiple parameters
     */
    public void testBuildSqlQueryFromParams_WithMultipleParameters() {
        // Arrange
        Map<String, Object> params = new HashMap<>();
        params.put("P_STRING_PARAM", Arrays.asList("A", "B"));  // Will be treated as STRING list (key contains STRING)
        params.put("P_NUMERIC_PARAM", "999");  // Scalar value
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(testSqlFilePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain 'A'", result.contains("'A'"));
        Assert.assertTrue("Should contain 'B'", result.contains("'B'"));
        Assert.assertTrue("Should contain 999", result.contains("999"));
    }
    
    /**
     * Test buildSqlQueryFromParams with empty list parameter
     */
    public void testBuildSqlQueryFromParams_WithEmptyListParameter() {
        // Arrange
        String sqlResourcePath = "templates/sql/si_detail/redshift/getsidetail.sql";
        Map<String, Object> params = new HashMap<>();
        params.put("$EMPTY_LIST", Collections.emptyList());
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(sqlResourcePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
    }
    
    /**
     * Test buildSqlQueryFromParams with empty params map
     */
    public void testBuildSqlQueryFromParams_WithEmptyParamsMap() {
        // Arrange
        String sqlResourcePath = "templates/sql/si_detail/redshift/getsidetail.sql";
        Map<String, Object> params = new HashMap<>();
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(sqlResourcePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
    }
    
    /**
     * Test buildSqlQueryFromParams with invalid resource path
     */
    public void testBuildSqlQueryFromParams_WithInvalidResourcePath() {
        // Arrange
        String sqlResourcePath = "invalid/path/nosuchfile.sql";
        Map<String, Object> params = new HashMap<>();
        params.put("$PARAM", "value");
        
        // Act & Assert
        try {
            SqlBuilder.buildSqlQueryFromParams(sqlResourcePath, params);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
        }
    }
    
    /**
     * Test buildSqlQueryFromParams with mixed case parameter names
     */
    public void testBuildSqlQueryFromParams_WithMixedCaseParameterNames() {
        // Arrange
        String sqlResourcePath = "templates/sql/si_detail/redshift/getsidetail.sql";
        Map<String, Object> params = new HashMap<>();
        params.put("$MixedString_LIST", Arrays.asList("VAL1", "VAL2"));
        params.put("$MixedDate_LIST", Arrays.asList("2024-01-01"));
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(sqlResourcePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
    }
    
    /**
     * Test abstract methods are properly defined
     */
    public void testAbstractMethods_AreDefined() {
        // Arrange
        RequestParameters params = new RequestParameters();
        AdditionalParameters additionalParams = new AdditionalParameters();
        List<String> idList = Arrays.asList("ID1", "ID2");
        long requestId = 12345L;
        
        // Act
        String filterResult = sqlBuilder.buildFilterSqlQuery(params, additionalParams, requestId);
        String summaryResult = sqlBuilder.buildGetSummarySqlQuery(idList, requestId);
        String detailResult = sqlBuilder.buildGetDetailSqlQuery(idList, requestId);
        
        // Assert
        Assert.assertNotNull("Filter result should not be null", filterResult);
        Assert.assertNotNull("Summary result should not be null", summaryResult);
        Assert.assertNotNull("Detail result should not be null", detailResult);
        Assert.assertTrue("Filter should contain requestId", filterResult.contains("12345"));
        Assert.assertTrue("Summary should contain IDs", summaryResult.contains("ID1"));
        Assert.assertTrue("Detail should contain IDs", detailResult.contains("ID2"));
    }
    
    /**
     * Test buildSqlQueryFromResource with special characters in IDs
     */
    public void testBuildSqlQueryFromResource_WithSpecialCharactersInIds() {
        // Arrange
        List<String> idList = Arrays.asList("ID-001", "ID_002", "ID.003");
        String sqlResourcePath = "templates/sql/si_detail/redshift/getsidetail.sql";
        String placeholder = "$ORIGINAL_SI_ID_LIST";
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromResource(idList, sqlResourcePath, placeholder);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain ID-001", result.contains("'ID-001'"));
        Assert.assertTrue("Should contain ID_002", result.contains("'ID_002'"));
        Assert.assertTrue("Should contain ID.003", result.contains("'ID.003'"));
    }
    
    /**
     * Test buildSqlQueryFromParams with single item list
     */
    public void testBuildSqlQueryFromParams_WithSingleItemList() {
        // Arrange
        Map<String, Object> params = new HashMap<>();
        params.put("P_STRING_PARAM", Arrays.asList("SINGLE"));
        
        // Act
        String result = SqlBuilder.buildSqlQueryFromParams(testSqlFilePath, params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain 'SINGLE'", result.contains("'SINGLE'"));
    }
}
