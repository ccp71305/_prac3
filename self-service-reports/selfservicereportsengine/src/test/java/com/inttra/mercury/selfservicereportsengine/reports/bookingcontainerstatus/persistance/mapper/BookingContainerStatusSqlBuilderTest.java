package com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class BookingContainerStatusSqlBuilderTest {

    private BookingContainerStatusSqlBuilder sqlBuilder;
    private RequestParameters requestParameters;
    private AdditionalParameters additionalParameters;
    private final Long requestId = 12345L;

    @Before
    public void setUp() {
        sqlBuilder = new BookingContainerStatusSqlBuilder();
        requestParameters = new RequestParameters();
        List<RequestParameter> paramList = new ArrayList<>();
        requestParameters.setRequestParameterList(paramList);
        
        // Add date parameters for OceanStartDate (format: dd-MMM-yyyy)
        RequestParameter fromDateParam = RequestParameter.builder()
                .name(Parameter.P_FROM_OCEAN_START_DATE)
                .value("01-Jan-2024")
                .build();
        RequestParameter toDateParam = RequestParameter.builder()
                .name(Parameter.P_TO_OCEAN_START_DATE)
                .value("31-Dec-2024")
                .build();
        paramList.add(fromDateParam);
        paramList.add(toDateParam);
        
        additionalParameters = AdditionalParameters.builder()
                .locationCodeList(new ArrayList<>())
                .build();
    }
    
    // Helper methods to add parameters
    private void addLongParameters(String parameterName, List<Long> values) {
        for (Long value : values) {
            RequestParameter param = RequestParameter.builder()
                    .name(parameterName)
                    .value(String.valueOf(value))
                    .build();
            requestParameters.getRequestParameterList().add(param);
        }
    }
    
    private void addStringParameters(String parameterName, List<String> values) {
        for (String value : values) {
            RequestParameter param = RequestParameter.builder()
                    .name(parameterName)
                    .value(value)
                    .build();
            requestParameters.getRequestParameterList().add(param);
        }
    }

    @Test
    public void testBuildFilterSqlQuery_WithValidParameters() {
        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain SELECT", sql.contains("SELECT"));
        assertTrue("SQL should contain FROM", sql.contains("FROM"));
        assertTrue("SQL should contain inttra_reference", sql.contains("inttra_reference"));
        assertTrue("SQL should contain v_edw_booking_report", sql.contains("v_edw_booking_report"));
        assertTrue("SQL should contain ORDER BY", sql.contains("ORDER BY"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildFilterSqlQuery_WithNullRequestParameters() {
        // Execute
        sqlBuilder.buildFilterSqlQuery(null, additionalParameters, requestId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildFilterSqlQuery_WithNullParameterList() {
        // Setup
        requestParameters.setRequestParameterList(null);

        // Execute
        sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildFilterSqlQuery_WithEmptyParameterList() {
        // Setup
        requestParameters.setRequestParameterList(new ArrayList<>());

        // Execute
        sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);
    }

    @Test
    public void testBuildFilterSqlQuery_WithMissingOceanStartDate() {
        // Setup - remove date parameter
        requestParameters.setRequestParameterList(new ArrayList<>());
        RequestParameter nonDateParam = RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("123")
                .build();
        requestParameters.getRequestParameterList().add(nonDateParam);

        // Execute - should succeed with default date values
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);
        
        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain carrier filter", sql.contains("carrier_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithIncompleteDateRange() {
        // Setup - date range with only 'from' date
        requestParameters.getRequestParameterList().clear();
        RequestParameter dateParam = RequestParameter.builder()
                .name(Parameter.P_FROM_OCEAN_START_DATE)
                .value("01-Jan-2024")
                .build();
        requestParameters.getRequestParameterList().add(dateParam);
        // Missing P_TO_OCEAN_START_DATE - will get default value

        // Execute - should succeed with default TO date
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);
        
        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain date filter", sql.contains("main_pol_etd"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithCarrierIds() {
        // Setup - add multiple carrier IDs as separate parameters
        addLongParameters(Parameter.CARRIER_ID, Arrays.asList(100L, 200L, 300L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain carrier_id filter", sql.contains("carrier_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithRequestorId() {
        // Setup
        addLongParameters(Parameter.REQUESTOR_ID, Arrays.asList(500L, 600L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain requestor filter", 
                sql.contains("v_edw_booking_report_party") || sql.contains("company_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithPartnerId() {
        // Setup
        addLongParameters(Parameter.PARTNER_ID, Arrays.asList(700L, 800L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain booker_id filter", sql.contains("booker_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithOriginCountry() {
        // Setup
        addStringParameters(Parameter.ORIGIN_COUNTRY_ID, Arrays.asList("USA", "Canada"));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain origin country filter", sql.contains("plor_country_name"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithDestinationCountry() {
        // Setup
        addStringParameters(Parameter.DESTINATION_COUNTRY_ID, Arrays.asList("UK", "Germany"));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain destination country filter", sql.contains("plod_country_name"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithPortOfLoad() {
        // Setup
        LocationCode locationCode1 = LocationCode.builder()
                .geographyAreaId(1L)
                .unlocCode("USNYC")
                .countryName("USA")
                .build();
        LocationCode locationCode2 = LocationCode.builder()
                .geographyAreaId(2L)
                .unlocCode("USLAX")
                .countryName("USA")
                .build();
        additionalParameters.setLocationCodeList(Arrays.asList(locationCode1, locationCode2));

        addLongParameters(Parameter.PORT_OF_LOAD_ID, Arrays.asList(1L, 2L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POL filter", sql.contains("main_pol_city_unlocode"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithPortOfDischarge() {
        // Setup
        LocationCode locationCode = LocationCode.builder()
                .geographyAreaId(3L)
                .unlocCode("GBLON")
                .countryName("UK")
                .build();
        additionalParameters.setLocationCodeList(Collections.singletonList(locationCode));

        addLongParameters(Parameter.PORT_OF_DISCHARGE_ID, Collections.singletonList(3L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POD filter", sql.contains("main_pod_city_unlocode"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithAllParameters() {
        // Setup - add all possible parameters
        LocationCode locationCode = LocationCode.builder()
                .geographyAreaId(1L)
                .unlocCode("USNYC")
                .countryName("USA")
                .build();
        additionalParameters.setLocationCodeList(Collections.singletonList(locationCode));

        addLongParameters(Parameter.CARRIER_ID, Collections.singletonList(100L));
        addLongParameters(Parameter.REQUESTOR_ID, Collections.singletonList(200L));
        addLongParameters(Parameter.PARTNER_ID, Collections.singletonList(300L));
        addStringParameters(Parameter.ORIGIN_COUNTRY_ID, Collections.singletonList("USA"));
        addStringParameters(Parameter.DESTINATION_COUNTRY_ID, Collections.singletonList("UK"));
        addLongParameters(Parameter.PORT_OF_LOAD_ID, Collections.singletonList(1L));
        addLongParameters(Parameter.PORT_OF_DISCHARGE_ID, Collections.singletonList(1L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain carrier filter", sql.contains("carrier_id"));
        assertTrue("SQL should contain booker filter", sql.contains("booker_id"));
        assertTrue("SQL should contain origin country filter", sql.contains("plor_country_name"));
        assertTrue("SQL should contain destination country filter", sql.contains("plod_country_name"));
        assertTrue("SQL should contain POL filter", sql.contains("main_pol_city_unlocode"));
        assertTrue("SQL should contain POD filter", sql.contains("main_pod_city_unlocode"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithEmptyCollections() {
        // Setup - empty collections will have no parameters added
        // No carrier or POL parameters added

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify - should not contain empty filters
        assertNotNull("SQL should not be null", sql);
        // Empty collections should not add WHERE clauses
    }

    @Test
    public void testBuildGetSummarySqlQuery_WithValidIdList() {
        // Setup
        List<String> idList = Arrays.asList("REF001", "REF002", "REF003");

        // Execute
        String sql = sqlBuilder.buildGetSummarySqlQuery(idList, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain first ID", sql.contains("REF001"));
        assertTrue("SQL should contain second ID", sql.contains("REF002"));
        assertTrue("SQL should contain third ID", sql.contains("REF003"));
    }

    @Test(expected = RuntimeException.class)
    public void testBuildGetSummarySqlQuery_WithNullIdList() {
        // Execute
        sqlBuilder.buildGetSummarySqlQuery(null, requestId);
    }

    @Test(expected = RuntimeException.class)
    public void testBuildGetSummarySqlQuery_WithEmptyIdList() {
        // Execute
        sqlBuilder.buildGetSummarySqlQuery(Collections.emptyList(), requestId);
    }

    @Test
    public void testBuildGetSummarySqlQuery_WithSingleId() {
        // Setup
        List<String> idList = Collections.singletonList("SINGLE_REF");

        // Execute
        String sql = sqlBuilder.buildGetSummarySqlQuery(idList, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain the ID", sql.contains("SINGLE_REF"));
    }

    @Test
    public void testBuildGetSummarySqlQuery_WithSpecialCharactersInIds() {
        // Setup
        List<String> idList = Arrays.asList("REF-001", "REF_002", "REF.003");

        // Execute
        String sql = sqlBuilder.buildGetSummarySqlQuery(idList, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain first ID", sql.contains("REF-001"));
        assertTrue("SQL should contain second ID", sql.contains("REF_002"));
        assertTrue("SQL should contain third ID", sql.contains("REF.003"));
    }

    @Test
    public void testBuildGetDetailSqlQuery_WithValidIdList() {
        // Setup
        List<String> idList = Arrays.asList("REF001", "REF002", "REF003");

        // Execute
        String sql = sqlBuilder.buildGetDetailSqlQuery(idList, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain first ID", sql.contains("REF001"));
        assertTrue("SQL should contain second ID", sql.contains("REF002"));
        assertTrue("SQL should contain third ID", sql.contains("REF003"));
    }

    @Test(expected = RuntimeException.class)
    public void testBuildGetDetailSqlQuery_WithNullIdList() {
        // Execute
        sqlBuilder.buildGetDetailSqlQuery(null, requestId);
    }

    @Test(expected = RuntimeException.class)
    public void testBuildGetDetailSqlQuery_WithEmptyIdList() {
        // Execute
        sqlBuilder.buildGetDetailSqlQuery(Collections.emptyList(), requestId);
    }

    @Test
    public void testBuildGetDetailSqlQuery_WithSingleId() {
        // Setup
        List<String> idList = Collections.singletonList("DETAIL_REF");

        // Execute
        String sql = sqlBuilder.buildGetDetailSqlQuery(idList, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain the ID", sql.contains("DETAIL_REF"));
    }

    @Test
    public void testBuildGetDetailSqlQuery_WithLargeIdList() {
        // Setup - create a large list
        List<String> idList = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            idList.add("REF" + i);
        }

        // Execute
        String sql = sqlBuilder.buildGetDetailSqlQuery(idList, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain first ID", sql.contains("REF0"));
        assertTrue("SQL should contain last ID", sql.contains("REF99"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithNullCarrierId() {
        // Setup - null value parameter
        RequestParameter carrierParam = RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value(null)
                .build();
        requestParameters.getRequestParameterList().add(carrierParam);

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify - should not fail, just not add the carrier filter
        assertNotNull("SQL should not be null", sql);
    }

    @Test
    public void testBuildFilterSqlQuery_WithLocationCodeNotFound() {
        // Setup - POL IDs that don't match any location codes
        LocationCode locationCode = LocationCode.builder()
                .geographyAreaId(1L)
                .unlocCode("USNYC")
                .countryName("USA")
                .build();
        additionalParameters.setLocationCodeList(Collections.singletonList(locationCode));

        addLongParameters(Parameter.PORT_OF_LOAD_ID, Arrays.asList(99L, 100L)); // IDs that don't exist

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify - should not add filter if no matching location codes
        assertNotNull("SQL should not be null", sql);
    }

    @Test
    public void testBuildFilterSqlQuery_WithEmptyLocationCodeList() {
        // Setup
        additionalParameters.setLocationCodeList(Collections.emptyList());

        addLongParameters(Parameter.PORT_OF_LOAD_ID, Collections.singletonList(1L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
    }

    @Test
    public void testBuildFilterSqlQuery_DateFormatInQuery() {
        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify - should contain date field reference
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain main_pol_etd", sql.contains("main_pol_etd"));
    }

    @Test
    public void testBuildFilterSqlQuery_OrderByClause() {
        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain ORDER BY", sql.contains("ORDER BY"));
        assertTrue("SQL should order by inttra_reference", 
                sql.toLowerCase().contains("order by") && sql.contains("inttra_reference"));
    }

    @Test
    public void testBuildFilterSqlQuery_DistinctClause() {
        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain DISTINCT", sql.toUpperCase().contains("DISTINCT"));
    }

    @Test
    public void testBuildFilterSqlQuery_MultipleCarriers() {
        // Setup
        addLongParameters(Parameter.CARRIER_ID, Arrays.asList(100L, 200L, 300L, 400L, 500L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain carrier_id filter", sql.contains("carrier_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_MultipleRequestors() {
        // Setup
        addLongParameters(Parameter.REQUESTOR_ID, Arrays.asList(100L, 200L, 300L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain company_id or requestor filter", 
                sql.contains("company_id") || sql.contains("v_edw_booking_report_party"));
    }

    @Test
    public void testBuildFilterSqlQuery_MultiplePartners() {
        // Setup
        addLongParameters(Parameter.PARTNER_ID, Arrays.asList(500L, 600L, 700L, 800L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain booker_id filter", sql.contains("booker_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_MultipleOriginCountries() {
        // Setup
        addStringParameters(Parameter.ORIGIN_COUNTRY_ID, Arrays.asList("USA", "Canada", "Mexico"));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain origin country filter", sql.contains("plor_country_name"));
    }

    @Test
    public void testBuildFilterSqlQuery_MultipleDestinationCountries() {
        // Setup
        addStringParameters(Parameter.DESTINATION_COUNTRY_ID, Arrays.asList("UK", "Germany", "France", "Spain"));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain destination country filter", sql.contains("plod_country_name"));
    }

    @Test
    public void testBuildFilterSqlQuery_MultiplePortsOfLoad() {
        // Setup
        List<LocationCode> locationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("USLAX").build(),
                LocationCode.builder().geographyAreaId(3L).unlocCode("USSEA").build()
        );
        additionalParameters.setLocationCodeList(locationCodes);

        addLongParameters(Parameter.PORT_OF_LOAD_ID, Arrays.asList(1L, 2L, 3L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POL filter", sql.contains("main_pol_city_unlocode"));
    }

    @Test
    public void testBuildFilterSqlQuery_MultiplePortsOfDischarge() {
        // Setup
        List<LocationCode> locationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(4L).unlocCode("GBLON").build(),
                LocationCode.builder().geographyAreaId(5L).unlocCode("DEHAM").build(),
                LocationCode.builder().geographyAreaId(6L).unlocCode("NLRTM").build()
        );
        additionalParameters.setLocationCodeList(locationCodes);

        addLongParameters(Parameter.PORT_OF_DISCHARGE_ID, Arrays.asList(4L, 5L, 6L));

        // Execute
        String sql = sqlBuilder.buildFilterSqlQuery(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POD filter", sql.contains("main_pod_city_unlocode"));
    }
}
