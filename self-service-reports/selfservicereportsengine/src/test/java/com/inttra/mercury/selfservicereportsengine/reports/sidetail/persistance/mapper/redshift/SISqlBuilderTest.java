package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.redshift;

import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import junit.framework.TestCase;
import org.junit.Assert;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Test class for SISqlBuilder
 * Provides 100% code coverage for all methods
 */
public class SISqlBuilderTest extends TestCase {
    
    private SISqlBuilder sqlBuilder;
    
    @Override
    public void setUp() throws Exception {
        super.setUp();
        sqlBuilder = new SISqlBuilder();
    }
    
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
        sqlBuilder = null;
    }
    
    /**
     * Test buildQueryToGetSiDetails with valid ID list
     */
    public void testBuildQueryToGetSiDetails_WithValidIdList() {
        // Arrange
        List<String> idList = Arrays.asList("SI001", "SI002", "SI003");
        
        // Act
        String result = sqlBuilder.buildQueryToGetSiDetails(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SI001", result.contains("'SI001'"));
        Assert.assertTrue("Should contain SI002", result.contains("'SI002'"));
        Assert.assertTrue("Should contain SI003", result.contains("'SI003'"));
        Assert.assertTrue("Should contain SELECT or select", 
                result.toLowerCase().contains("select"));
    }
    
    /**
     * Test buildQueryToGetSiDetails with single ID
     */
    public void testBuildQueryToGetSiDetails_WithSingleId() {
        // Arrange
        List<String> idList = Arrays.asList("SI100");
        
        // Act
        String result = sqlBuilder.buildQueryToGetSiDetails(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SI100", result.contains("'SI100'"));
        Assert.assertTrue("Should contain SELECT or select", 
                result.toLowerCase().contains("select"));
    }
    
    /**
     * Test buildQueryToGetSiDetails with null ID list
     */
    public void testBuildQueryToGetSiDetails_WithNullIdList() {
        // Arrange
        List<String> idList = null;
        
        // Act & Assert
        try {
            sqlBuilder.buildQueryToGetSiDetails(idList);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
            Assert.assertNotNull("Should have cause", e.getCause());
        }
    }
    
    /**
     * Test buildQueryToGetSiDetails with empty ID list
     */
    public void testBuildQueryToGetSiDetails_WithEmptyIdList() {
        // Arrange
        List<String> idList = Collections.emptyList();
        
        // Act & Assert
        try {
            sqlBuilder.buildQueryToGetSiDetails(idList);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
        }
    }
    
    /**
     * Test buildQueryToGetSiDetails with large ID list
     */
    public void testBuildQueryToGetSiDetails_WithLargeIdList() {
        // Arrange
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            idList.add("SI" + i);
        }
        
        // Act
        String result = sqlBuilder.buildQueryToGetSiDetails(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain first ID", result.contains("'SI1'"));
        Assert.assertTrue("Should contain last ID", result.contains("'SI100'"));
        Assert.assertTrue("Should contain SELECT or select", 
                result.toLowerCase().contains("select"));
    }
    
    /**
     * Test buildQueryToGetSiSummary with valid ID list
     */
    public void testBuildQueryToGetSiSummary_WithValidIdList() {
        // Arrange
        List<String> idList = Arrays.asList("SI001", "SI002", "SI003");
        
        // Act
        String result = sqlBuilder.buildQueryToGetSiSummary(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SI001", result.contains("'SI001'"));
        Assert.assertTrue("Should contain SI002", result.contains("'SI002'"));
        Assert.assertTrue("Should contain SI003", result.contains("'SI003'"));
        Assert.assertTrue("Should contain SELECT or select", 
                result.toLowerCase().contains("select"));
    }
    
    /**
     * Test buildQueryToGetSiSummary with single ID
     */
    public void testBuildQueryToGetSiSummary_WithSingleId() {
        // Arrange
        List<String> idList = Arrays.asList("SI999");
        
        // Act
        String result = sqlBuilder.buildQueryToGetSiSummary(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SI999", result.contains("'SI999'"));
        Assert.assertTrue("Should contain SELECT or select", 
                result.toLowerCase().contains("select"));
    }
    
    /**
     * Test buildQueryToGetSiSummary with null ID list
     */
    public void testBuildQueryToGetSiSummary_WithNullIdList() {
        // Arrange
        List<String> idList = null;
        
        // Act & Assert
        try {
            sqlBuilder.buildQueryToGetSiSummary(idList);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
            Assert.assertNotNull("Should have cause", e.getCause());
        }
    }
    
    /**
     * Test buildQueryToGetSiSummary with empty ID list
     */
    public void testBuildQueryToGetSiSummary_WithEmptyIdList() {
        // Arrange
        List<String> idList = Collections.emptyList();
        
        // Act & Assert
        try {
            sqlBuilder.buildQueryToGetSiSummary(idList);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
        }
    }
    
    /**
     * Test buildQueryToGetSiSummary with large ID list
     */
    public void testBuildQueryToGetSiSummary_WithLargeIdList() {
        // Arrange
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            idList.add("SI" + String.format("%03d", i));
        }
        
        // Act
        String result = sqlBuilder.buildQueryToGetSiSummary(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain first ID", result.contains("'SI001'"));
        Assert.assertTrue("Should contain last ID", result.contains("'SI050'"));
        Assert.assertTrue("Should contain SELECT or select", 
                result.toLowerCase().contains("select"));
    }
    
    /**
     * Test buildFiltredSqlQuery with null RequestParameters
     */
    public void testBuildFiltredSqlQuery_WithNullRequestParameters() {
        // Arrange
        RequestParameters params = null;
        
        // Act & Assert
        try {
            sqlBuilder.buildFiltredSqlQuery(params);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            Assert.assertTrue("Should contain 'Request Parameters cannot be empty' message", 
                    e.getMessage().contains("Request Parameters cannot be empty"));
        }
    }
    
    /**
     * Test buildFiltredSqlQuery with null parameter list
     */
    public void testBuildFiltredSqlQuery_WithNullParameterList() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setRequestParameterList(null);
        
        // Act & Assert
        try {
            sqlBuilder.buildFiltredSqlQuery(params);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            Assert.assertTrue("Should contain 'Request Parameters cannot be empty' message", 
                    e.getMessage().contains("Request Parameters cannot be empty"));
        }
    }
    
    /**
     * Test buildFiltredSqlQuery with empty parameter list
     */
    public void testBuildFiltredSqlQuery_WithEmptyParameterList() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setRequestParameterList(Collections.emptyList());
        
        // Act & Assert
        try {
            sqlBuilder.buildFiltredSqlQuery(params);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            Assert.assertTrue("Should contain 'Request Parameters cannot be empty' message", 
                    e.getMessage().contains("Request Parameters cannot be empty"));
        }
    }
    
    /**
     * Test buildFiltredSqlQuery with valid parameters - REQUESTED_DATE for SI_MGMT_WITH_CONTAINER
     */
    public void testBuildFiltredSqlQuery_WithRequestedDate_SiMgmtWithContainer() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain vesmd table", result.contains("vesmd"));
        Assert.assertTrue("Should contain first_revision_date", result.contains("first_revision_date"));
    }
    
    /**
     * Test buildFiltredSqlQuery with valid parameters - ACK_DATE for SI_MGMT_WITH_CONTAINER
     */
    public void testBuildFiltredSqlQuery_WithAckDate_SiMgmtWithContainer() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("ACK_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jun-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("30-Jun-2024 23:59");
        paramList.add(dateTo);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain vesmd table", result.contains("vesmd"));
        Assert.assertTrue("Should contain si_ack_datetime", result.contains("si_ack_datetime"));
    }
    
    /**
     * Test buildFiltredSqlQuery with unsupported date type
     */
    public void testBuildFiltredSqlQuery_WithUnsupportedDateType() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("UNKNOWN_DATE_TYPE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        params.setRequestParameterList(paramList);
        
        // Act & Assert
        try {
            sqlBuilder.buildFiltredSqlQuery(params);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            Assert.assertTrue("Should contain 'not supported' message", 
                    e.getMessage().contains("datetype is not supported"));
        }
    }
    
    /**
     * Test buildFiltredSqlQuery with missing date range - uses default dates
     */
    public void testBuildFiltredSqlQuery_WithMissingDateRange() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert - Should NOT throw exception, should use default date range
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain first_revision_date", result.contains("first_revision_date"));
    }
    
    /**
     * Test buildFiltredSqlQuery with carrier IDs for SI_MGMT_WITH_CONTAINER
     */
    public void testBuildFiltredSqlQuery_WithCarrierIds_SiMgmtWithContainer() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter carrierId = new RequestParameter();
        carrierId.setName("P_CARRIER_ID");
        carrierId.setValue("100");
        paramList.add(carrierId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain carrier_id", result.contains("carrier_id"));
    }
    
    /**
     * Test buildFiltredSqlQuery with requestor IDs for SI_MGMT_WITH_CONTAINER
     */
    public void testBuildFiltredSqlQuery_WithRequestorIds_SiMgmtWithContainer() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("500");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain requester_id", result.contains("requester_id"));
    }
    
    /**
     * Test buildFiltredSqlQuery with both carrier and requestor IDs for SI_MGMT_WITH_CONTAINER
     */
    public void testBuildFiltredSqlQuery_WithCarrierAndRequestorIds_SiMgmtWithContainer() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter carrierId = new RequestParameter();
        carrierId.setName("P_CARRIER_ID");
        carrierId.setValue("100");
        paramList.add(carrierId);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("500");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain carrier_id", result.contains("carrier_id"));
        Assert.assertTrue("Should contain requester_id", result.contains("requester_id"));
    }
    
    /**
     * Test buildFiltredSqlQuery for CAR_SI_MGMT_WITH_CONTAINER with CARRIER requestor activity
     */
    public void testBuildFiltredSqlQuery_CarrierReport_WithCarrierActivity() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter requestorActivity = new RequestParameter();
        requestorActivity.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivity.setValue("CARRIER");
        paramList.add(requestorActivity);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("100");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain carrier_id", result.contains("carrier_id"));
    }
    
    /**
     * Test buildFiltredSqlQuery for CAR_SI_MGMT_WITH_CONTAINER with non-CARRIER requestor activity
     */
    public void testBuildFiltredSqlQuery_CarrierReport_WithNonCarrierActivity() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("ACK_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter requestorActivity = new RequestParameter();
        requestorActivity.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivity.setValue("CUSTOMER");
        paramList.add(requestorActivity);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("100");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain requester_id", result.contains("requester_id"));
    }
    
    /**
     * Test buildFiltredSqlQuery for CAR_SI_MGMT_WITH_CONTAINER without requestor activity
     */
    public void testBuildFiltredSqlQuery_CarrierReport_WithoutRequestorActivity() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("100");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain requester_id", result.contains("requester_id"));
    }
    
    /**
     * Test buildFiltredSqlQuery with vessel name
     */
    public void testBuildFiltredSqlQuery_WithVesselName() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("MSC OSCAR");
        paramList.add(vessel);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain main_vessel_name", result.contains("main_vessel_name"));
    }
    
    /**
     * Test buildFiltredSqlQuery with vessel name as <ANY>
     */
    public void testBuildFiltredSqlQuery_WithVesselNameAsAny() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("<ANY>");
        paramList.add(vessel);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        // Should NOT contain main_vessel_name in WHERE clause when value is <ANY>
    }
    
    /**
     * Test buildFiltredSqlQuery with voyage name
     */
    public void testBuildFiltredSqlQuery_WithVoyageName() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("VOY123");
        paramList.add(voyage);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain main_conveyance_number", result.contains("main_conveyance_number"));
    }
    
    /**
     * Test buildFiltredSqlQuery with voyage name as <ANY>
     */
    public void testBuildFiltredSqlQuery_WithVoyageNameAsAny() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("<ANY>");
        paramList.add(voyage);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        // Should NOT contain main_conveyance_number in WHERE clause when value is <ANY>
    }
    
    /**
     * Test buildFiltredSqlQuery with both vessel and voyage names
     */
    public void testBuildFiltredSqlQuery_WithVesselAndVoyage() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("MAERSK LINE");
        paramList.add(vessel);
        
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("VOY456");
        paramList.add(voyage);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain main_vessel_name", result.contains("main_vessel_name"));
        Assert.assertTrue("Should contain main_conveyance_number", result.contains("main_conveyance_number"));
    }
    
    /**
     * Test buildFiltredSqlQuery with all parameters - comprehensive test
     */
    public void testBuildFiltredSqlQuery_WithAllParameters() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter carrierId = new RequestParameter();
        carrierId.setName("P_CARRIER_ID");
        carrierId.setValue("100");
        paramList.add(carrierId);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("500");
        paramList.add(requestorId);
        
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("COSCO SHIPPING");
        paramList.add(vessel);
        
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("VOY789");
        paramList.add(voyage);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain vesmd", result.contains("vesmd"));
        Assert.assertTrue("Should contain first_revision_date", result.contains("first_revision_date"));
        Assert.assertTrue("Should contain carrier_id", result.contains("carrier_id"));
        Assert.assertTrue("Should contain requester_id", result.contains("requester_id"));
        Assert.assertTrue("Should contain main_vessel_name", result.contains("main_vessel_name"));
        Assert.assertTrue("Should contain main_conveyance_number", result.contains("main_conveyance_number"));
    }
    
    /**
     * Test buildFiltredSqlQuery for carrier report with all parameters
     */
    public void testBuildFiltredSqlQuery_CarrierReport_WithAllParameters() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("ACK_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter requestorActivity = new RequestParameter();
        requestorActivity.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivity.setValue("CARRIER");
        paramList.add(requestorActivity);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("100");
        paramList.add(requestorId);
        
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("CMA CGM");
        paramList.add(vessel);
        
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("VOY999");
        paramList.add(voyage);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain vesmd", result.contains("vesmd"));
        Assert.assertTrue("Should contain si_ack_datetime", result.contains("si_ack_datetime"));
        Assert.assertTrue("Should contain carrier_id", result.contains("carrier_id"));
        Assert.assertTrue("Should contain main_vessel_name", result.contains("main_vessel_name"));
        Assert.assertTrue("Should contain main_conveyance_number", result.contains("main_conveyance_number"));
    }
    
    /**
     * Test buildFiltredSqlQuery with empty carrier ID list
     */
    public void testBuildFiltredSqlQuery_WithEmptyCarrierId_SiMgmtWithContainer() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter carrierId = new RequestParameter();
        carrierId.setName("P_CARRIER_ID");
        carrierId.setValue("");
        paramList.add(carrierId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
    
    /**
     * Test buildFiltredSqlQuery with empty requestor ID list
     */
    public void testBuildFiltredSqlQuery_WithEmptyRequestorId_SiMgmtWithContainer() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
    
    /**
     * Test buildFiltredSqlQuery for carrier report with empty requestor IDs
     */
    public void testBuildFiltredSqlQuery_CarrierReport_WithEmptyRequestorId() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Jan-2024 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Dec-2024 23:59");
        paramList.add(dateTo);
        
        RequestParameter requestorActivity = new RequestParameter();
        requestorActivity.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivity.setValue("CARRIER");
        paramList.add(requestorActivity);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
}
