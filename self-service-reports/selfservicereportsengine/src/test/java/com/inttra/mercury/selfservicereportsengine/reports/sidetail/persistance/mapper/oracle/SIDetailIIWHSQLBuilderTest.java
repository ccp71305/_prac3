package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.oracle;

import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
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
 * Test class for SIDetailIIWHSQLBuilder
 * Provides 100% code coverage for all methods
 */
public class SIDetailIIWHSQLBuilderTest extends TestCase {
    
    private SIDetailIIWHSQLBuilder sqlBuilder;
    
    @Override
    public void setUp() throws Exception {
        super.setUp();
        sqlBuilder = new SIDetailIIWHSQLBuilder();
    }
    
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
        sqlBuilder = null;
    }
    
    /**
     * Test buildQueryToGetIWHSiDetails with valid ID list
     */
    public void testBuildQueryToGetIWHSiDetails_WithValidIdList() {
        // Arrange
        List<String> idList = Arrays.asList("SI001", "SI002", "SI003");
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiDetails(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SI001", result.contains("'SI001'"));
        Assert.assertTrue("Should contain SI002", result.contains("'SI002'"));
        Assert.assertTrue("Should contain SI003", result.contains("'SI003'"));
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
    
    /**
     * Test buildQueryToGetIWHSiDetails with single ID
     */
    public void testBuildQueryToGetIWHSiDetails_WithSingleId() {
        // Arrange
        List<String> idList = Arrays.asList("SI100");
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiDetails(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SI100", result.contains("'SI100'"));
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
    
    /**
     * Test buildQueryToGetIWHSiDetails with null ID list
     */
    public void testBuildQueryToGetIWHSiDetails_WithNullIdList() {
        // Arrange
        List<String> idList = null;
        
        // Act & Assert
        try {
            sqlBuilder.buildQueryToGetIWHSiDetails(idList);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
            Assert.assertNotNull("Should have cause", e.getCause());
        }
    }
    
    /**
     * Test buildQueryToGetIWHSiDetails with empty ID list
     */
    public void testBuildQueryToGetIWHSiDetails_WithEmptyIdList() {
        // Arrange
        List<String> idList = Collections.emptyList();
        
        // Act & Assert
        try {
            sqlBuilder.buildQueryToGetIWHSiDetails(idList);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
        }
    }
    
    /**
     * Test buildQueryToGetIWHSiDetails with multiple IDs
     */
    public void testBuildQueryToGetIWHSiDetails_WithMultipleIds() {
        // Arrange
        List<String> idList = Arrays.asList("SI001", "SI002", "SI003", "SI004", "SI005");
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiDetails(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain all IDs", result.contains("'SI001'"));
        Assert.assertTrue("Should contain all IDs", result.contains("'SI005'"));
    }
    
    /**
     * Test buildQueryToGetIWHSiSummary with valid ID list
     */
    public void testBuildQueryToGetIWHSiSummary_WithValidIdList() {
        // Arrange
        List<String> idList = Arrays.asList("SI001", "SI002", "SI003");
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiSummary(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SI001", result.contains("'SI001'"));
        Assert.assertTrue("Should contain SI002", result.contains("'SI002'"));
        Assert.assertTrue("Should contain SI003", result.contains("'SI003'"));
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
    
    /**
     * Test buildQueryToGetIWHSiSummary with single ID
     */
    public void testBuildQueryToGetIWHSiSummary_WithSingleId() {
        // Arrange
        List<String> idList = Arrays.asList("SI200");
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiSummary(idList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SI200", result.contains("'SI200'"));
    }
    
    /**
     * Test buildQueryToGetIWHSiSummary with null ID list
     */
    public void testBuildQueryToGetIWHSiSummary_WithNullIdList() {
        // Arrange
        List<String> idList = null;
        
        // Act & Assert
        try {
            sqlBuilder.buildQueryToGetIWHSiSummary(idList);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
        }
    }
    
    /**
     * Test buildQueryToGetIWHSiSummary with empty ID list
     */
    public void testBuildQueryToGetIWHSiSummary_WithEmptyIdList() {
        // Arrange
        List<String> idList = Collections.emptyList();
        
        // Act & Assert
        try {
            sqlBuilder.buildQueryToGetIWHSiSummary(idList);
            Assert.fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            Assert.assertTrue("Should contain 'Error while building' message", 
                    e.getMessage().contains("Error while building"));
        }
    }
    
    /**
     * Test buildQueryToGetIWHSiDashBoard with valid where clause
     */
    public void testBuildQueryToGetIWHSiDashBoard_WithValidWhereClause() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Mar-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-MAR-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS'))";
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain where clause", result.contains("REVISION_DATE"));
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
    
    /**
     * Test buildQueryToGetIWHSiDashBoard with empty where clause
     */
    public void testBuildQueryToGetIWHSiDashBoard_WithEmptyWhereClause() {
        // Arrange
        String whereClause = "";
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
    
    /**
     * Test buildQueryToGetIWHSiDashBoard with complex where clause
     */
    public void testBuildQueryToGetIWHSiDashBoard_WithComplexWhereClause() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Jan-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-DEC-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND si.CARRIER_COMPANY_ID IN (800388, 821973, 835943))";
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain where clause", result.contains("CARRIER_COMPANY_ID"));
    }
    
    /**
     * Test buildQueryToGetIWHSiDashBoardForCarrier with valid where clause
     */
    public void testBuildQueryToGetIWHSiDashBoardForCarrier_WithValidWhereClause() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Mar-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-MAR-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS'))";
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiDashBoardForCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain where clause", result.contains("REVISION_DATE"));
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
    
    /**
     * Test buildQueryToGetIWHSiDashBoardForCarrier with empty where clause
     */
    public void testBuildQueryToGetIWHSiDashBoardForCarrier_WithEmptyWhereClause() {
        // Arrange
        String whereClause = "";
        
        // Act
        String result = sqlBuilder.buildQueryToGetIWHSiDashBoardForCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
    
    /**
     * Test buildFiltredSqlQuery with valid parameters (SI_MGMT_WITH_CONTAINER)
     */
    public void testBuildFiltredSqlQuery_WithValidParameters_CustomerReport() throws Exception {
        // Arrange
        RequestParameters params = JsonSupport.fromJson(
                ResourceHelper.getResourceAsString("samples/siparameters.json"), 
                RequestParameters.class);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain FROM", result.contains("FROM"));
        Assert.assertTrue("Should contain WHERE", result.contains("WHERE"));
        Assert.assertTrue("Should contain CARRIER_COMPANY_ID", result.contains("CARRIER_COMPANY_ID"));
    }
    
    /**
     * Test buildFiltredSqlQuery with null parameters
     */
    public void testBuildFiltredSqlQuery_WithNullParameters() {
        // Arrange
        RequestParameters params = null;
        
        // Act & Assert
        try {
            sqlBuilder.buildFiltredSqlQuery(params);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            Assert.assertTrue("Should contain 'Request Parameters' message", 
                    e.getMessage().contains("Request Parameters"));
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
            Assert.assertTrue("Should contain 'Request Parameters' message", 
                    e.getMessage().contains("Request Parameters"));
        }
    }
    
    /**
     * Test buildFiltredSqlQuery with carrier report type (with CARRIER flag)
     */
    public void testBuildFiltredSqlQuery_CarrierReport_WithCarrierFlag() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter requestorActivities = new RequestParameter();
        requestorActivities.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivities.setValue("CARRIER");
        paramList.add(requestorActivities);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("800388");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain CARRIER_COMPANY_ID", result.contains("CARRIER_COMPANY_ID"));
    }
    
    /**
     * Test buildFiltredSqlQuery with carrier report type (without CARRIER flag)
     */
    public void testBuildFiltredSqlQuery_CarrierReport_WithoutCarrierFlag() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter requestorActivities = new RequestParameter();
        requestorActivities.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivities.setValue("CUSTOMER");
        paramList.add(requestorActivities);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("802442");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
        Assert.assertTrue("Should contain REQUESTOR_COMPANY_ID", result.contains("REQUESTOR_COMPANY_ID"));
    }
    
    /**
     * Test buildFiltredSqlQuery with ACK_DATE filter
     */
    public void testBuildFiltredSqlQuery_WithAckDate() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("ACK_DATE");
        paramList.add(dateType);
        
        RequestParameter carrierId = new RequestParameter();
        carrierId.setName("P_CARRIER_ID");
        carrierId.setValue("800388");
        paramList.add(carrierId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain ACKNOWLEDGEMENT_DATE", result.contains("ACKNOWLEDGEMENT_DATE"));
    }
    
    /**
     * Test buildFiltredSqlQuery with vessel filter
     */
    public void testBuildFiltredSqlQuery_WithVesselFilter() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("MAERSK SEATTLE");
        paramList.add(vessel);
        
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("<ANY>");
        paramList.add(voyage);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain MAIN_TRANSPORT_NAME", result.contains("MAIN_TRANSPORT_NAME"));
        Assert.assertTrue("Should contain vessel name", result.contains("MAERSK SEATTLE"));
    }
    
    /**
     * Test buildFiltredSqlQuery with voyage filter
     */
    public void testBuildFiltredSqlQuery_WithVoyageFilter() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("<ANY>");
        paramList.add(vessel);
        
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("V123");
        paramList.add(voyage);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain MAIN_CONVEYANCE_NUMBER", result.contains("MAIN_CONVEYANCE_NUMBER"));
        Assert.assertTrue("Should contain voyage name", result.contains("V123"));
    }
    
    /**
     * Test buildFiltredSqlQuery with both vessel and voyage filters
     */
    public void testBuildFiltredSqlQuery_WithBothVesselAndVoyageFilters() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("ACK_DATE");
        paramList.add(dateType);
        
        RequestParameter requestorActivities = new RequestParameter();
        requestorActivities.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivities.setValue("CUSTOMER");
        paramList.add(requestorActivities);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("800000");
        paramList.add(requestorId);
        
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("CMA CGM ANTOINE DE SAINT EXUPERY");
        paramList.add(vessel);
        
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("0MFGCE1MA");
        paramList.add(voyage);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain ACKNOWLEDGEMENT_DATE", result.contains("ACKNOWLEDGEMENT_DATE"));
        Assert.assertTrue("Should contain MAIN_TRANSPORT_NAME", result.contains("MAIN_TRANSPORT_NAME"));
        Assert.assertTrue("Should contain MAIN_CONVEYANCE_NUMBER", result.contains("MAIN_CONVEYANCE_NUMBER"));
        Assert.assertTrue("Should contain vessel name", result.contains("CMA CGM ANTOINE DE SAINT EXUPERY"));
        Assert.assertTrue("Should contain voyage name", result.contains("0MFGCE1MA"));
    }
    
    /**
     * Test buildFiltredSqlQuery with unsupported date type
     */
    public void testBuildFiltredSqlQuery_WithUnsupportedDateType() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("INVALID_DATE_TYPE");
        paramList.add(dateType);
        
        params.setRequestParameterList(paramList);
        
        // Act & Assert
        try {
            sqlBuilder.buildFiltredSqlQuery(params);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            Assert.assertTrue("Should contain 'datetype is not supported' message", 
                    e.getMessage().contains("datetype is not supported"));
        }
    }
    
    /**
     * Test buildFiltredSqlQuery with missing date range - uses default dates
     * Note: When date parameters are not provided, RequestParameters.getDateRange()
     * returns default dates (current time - 4 years to now), so no exception is thrown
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
        Assert.assertTrue("Should contain SELECT clause", result.contains("SELECT"));
        Assert.assertTrue("Should contain REVISION_DATE", result.contains("REVISION_DATE"));
        Assert.assertTrue("Should contain BETWEEN clause for date range", result.contains("BETWEEN"));
    }
    
    /**
     * Test buildFiltredSqlQuery with customer report and requestor IDs
     */
    public void testBuildFiltredSqlQuery_CustomerReport_WithRequestorIds() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter carrierId = new RequestParameter();
        carrierId.setName("P_CARRIER_ID");
        carrierId.setValue("800388");
        paramList.add(carrierId);
        
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("802442");
        paramList.add(requestorId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain CARRIER_COMPANY_ID", result.contains("CARRIER_COMPANY_ID"));
        Assert.assertTrue("Should contain requestor filter", result.contains("exists"));
    }
    
    /**
     * Test buildFiltredSqlQuery with customer report without requestor IDs
     */
    public void testBuildFiltredSqlQuery_CustomerReport_WithoutRequestorIds() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter carrierId = new RequestParameter();
        carrierId.setName("P_CARRIER_ID");
        carrierId.setValue("800388");
        paramList.add(carrierId);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain CARRIER_COMPANY_ID", result.contains("CARRIER_COMPANY_ID"));
        Assert.assertFalse("Should not contain requestor filter", result.contains("exists"));
    }
    
    /**
     * Test buildFiltredSqlQuery with carrier report without requestor IDs
     */
    public void testBuildFiltredSqlQuery_CarrierReport_WithoutRequestorIds() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);
        
        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);
        
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);
        
        RequestParameter requestorActivities = new RequestParameter();
        requestorActivities.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivities.setValue("CARRIER");
        paramList.add(requestorActivities);
        
        params.setRequestParameterList(paramList);
        
        // Act
        String result = sqlBuilder.buildFiltredSqlQuery(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain SELECT", result.contains("SELECT"));
    }
}
