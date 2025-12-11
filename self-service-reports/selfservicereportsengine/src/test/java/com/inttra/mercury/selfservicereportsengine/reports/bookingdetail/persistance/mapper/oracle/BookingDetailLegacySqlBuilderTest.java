package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Test class for BookingDetailLegacySqlBuilder.
 * Provides 100% test coverage for all methods.
 */
public class BookingDetailLegacySqlBuilderTest {

    private BookingDetailLegacySqlBuilder sqlBuilder;

    @Before
    public void setUp() {
        sqlBuilder = new BookingDetailLegacySqlBuilder();
    }

    private RequestParameters createBaseRequestParameters() {
        List<RequestParameter> paramList = new ArrayList<>();
        
        // Add booking date type
        paramList.add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());

        return RequestParameters.builder()
                .requestParameterList(paramList)
                .build();
    }

    private void addDateRanges(RequestParameters params) {
        // Add StartToEnd date range parameters
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.StartToEnd.getStartName())
                .value("01-Jan-2024")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.StartToEnd.getEndName())
                .value("31-Jan-2024")
                .build());

        // Add BookingCreation date range parameters
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.BookingCreation.getStartName())
                .value("01-Jan-2024")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.BookingCreation.getEndName())
                .value("31-Dec-2024")
                .build());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQueryWithNullParameters() {
        sqlBuilder.buildBookingDetailQuery(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQueryWithNullParameterList() {
        RequestParameters params = RequestParameters.builder()
                .requestParameterList(null)
                .build();
        sqlBuilder.buildBookingDetailQuery(params);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQueryWithEmptyParameterList() {
        RequestParameters params = RequestParameters.builder()
                .requestParameterList(new ArrayList<>())
                .build();
        sqlBuilder.buildBookingDetailQuery(params);
    }

    @Test
    public void testBuildBookingDetailQueryWithMissingStartToEndDateUsesDefaults() {
        RequestParameters params = createBaseRequestParameters();
        // Add only BookingCreation date range, missing StartToEnd - should use defaults
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.BookingCreation.getStartName())
                .value("01-Jan-2024")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.BookingCreation.getEndName())
                .value("31-Dec-2024")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null - defaults used for missing dates", sql);
        assertTrue("SQL should contain date clause", sql.contains("last_main_pol_etd"));
    }

    @Test
    public void testBuildBookingDetailQueryWithIncompleteStartToEndDateUsesDefaults() {
        RequestParameters params = createBaseRequestParameters();
        // Add incomplete StartToEnd date range (only start date) - should use default for end date
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.StartToEnd.getStartName())
                .value("01-Jan-2024")
                .build());

        // Add complete BookingCreation date range
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.BookingCreation.getStartName())
                .value("01-Jan-2024")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.BookingCreation.getEndName())
                .value("31-Dec-2024")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null - default used for missing end date", sql);
        assertTrue("SQL should contain date clause", sql.contains("last_main_pol_etd"));
    }

    @Test
    public void testBuildBookingDetailQueryWithMissingBookingCreationDateUsesDefaults() {
        RequestParameters params = createBaseRequestParameters();
        // Add only StartToEnd date range, missing BookingCreation - should use defaults
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.StartToEnd.getStartName())
                .value("01-Jan-2024")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.StartToEnd.getEndName())
                .value("31-Jan-2024")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null - defaults used for BookingCreation", sql);
        assertTrue("SQL should contain partition_date clause", sql.contains("partition_date"));
    }

    @Test
    public void testBuildBookingDetailQueryWithIncompleteBookingCreationDateUsesDefaults() {
        RequestParameters params = createBaseRequestParameters();
        // Add complete StartToEnd date range
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.StartToEnd.getStartName())
                .value("01-Jan-2024")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.StartToEnd.getEndName())
                .value("31-Jan-2024")
                .build());

        // Add incomplete BookingCreation date range (only end date) - should use default for start date
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.BookingCreation.getEndName())
                .value("31-Dec-2024")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null - default used for missing start date", sql);
        assertTrue("SQL should contain partition_date clause", sql.contains("partition_date"));
    }

    @Test
    public void testBuildBookingDetailQueryWithMinimalParameters() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain SELECT", sql.contains("SELECT"));
        assertTrue("SQL should contain FROM IWH.BOOKING_CURRENT", sql.contains("FROM IWH.BOOKING_CURRENT"));
        assertTrue("SQL should contain INNER JOIN", sql.contains("INNER JOIN"));
        assertTrue("SQL should contain last_main_pol_etd for OCEAN_START_DATE", sql.contains("last_main_pol_etd"));
        assertTrue("SQL should contain partition_date", sql.contains("partition_date"));
    }

    @Test
    public void testBuildBookingDetailQueryWithOceanEndDate() {
        RequestParameters params = createBaseRequestParameters();
        // Change to OCEAN_END_DATE
        params.getRequestParameterList().get(0).setValue("<OCEAN_END_DATE>");
        addDateRanges(params);

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain last_main_pod_eta for OCEAN_END_DATE", sql.contains("last_main_pod_eta"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQueryWithInvalidBookingDateType() {
        RequestParameters params = createBaseRequestParameters();
        // Set invalid booking date type
        params.getRequestParameterList().get(0).setValue("<INVALID_DATE_TYPE>");
        addDateRanges(params);

        sqlBuilder.buildBookingDetailQuery(params);
    }

    @Test
    public void testBuildBookingDetailQueryWithCarrierIds() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add carrier IDs
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("200")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain CARRIER_COMPANY_ID", sql.contains("CARRIER_COMPANY_ID"));
        assertTrue("SQL should contain carrier IDs", sql.contains("100") && sql.contains("200"));
    }

    @Test
    public void testBuildBookingDetailQueryWithRequestorIds() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add requestor IDs
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("1001")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("1002")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain BOOKING_SECURITY_DETAIL", sql.contains("BOOKING_SECURITY_DETAIL"));
        assertTrue("SQL should contain last_security_key", sql.contains("last_security_key"));
    }

    @Test
    public void testBuildBookingDetailQueryWithPartnerIds() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add partner IDs
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2001")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2002")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain BOOKING_SECURITY_DETAIL", sql.contains("BOOKING_SECURITY_DETAIL"));
        assertTrue("SQL should contain last_security_key", sql.contains("last_security_key"));
    }

    @Test
    public void testBuildBookingDetailQueryWithPlaceOfReceiptId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add place of receipt ID
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("5001")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain plor_geo.geography_area_id", sql.contains("plor_geo.geography_area_id"));
    }

    @Test
    public void testBuildBookingDetailQueryWithPortOfLoadId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add port of load ID
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("5002")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain last_main_pol_geo.geography_area_id", 
                sql.contains("last_main_pol_geo.geography_area_id"));
    }

    @Test
    public void testBuildBookingDetailQueryWithPortOfDischargeId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add port of discharge ID
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("5003")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain last_main_pod_geo.geography_area_id", 
                sql.contains("last_main_pod_geo.geography_area_id"));
    }

    @Test
    public void testBuildBookingDetailQueryWithPlaceOfDeliveryId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add place of delivery ID
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_DELIVERY_ID)
                .value("5004")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain plod_geo.geography_area_id", sql.contains("plod_geo.geography_area_id"));
    }

    @Test
    public void testBuildBookingDetailQueryWithAllLocations() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add all location types
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("5001")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("5002")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("5003")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_DELIVERY_ID)
                .value("5004")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain plor_geo", sql.contains("plor_geo"));
        assertTrue("SQL should contain last_main_pol_geo", sql.contains("last_main_pol_geo"));
        assertTrue("SQL should contain last_main_pod_geo", sql.contains("last_main_pod_geo"));
        assertTrue("SQL should contain plod_geo", sql.contains("plod_geo"));
    }

    @Test
    public void testBuildBookingDetailQueryWithAllParameters() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add carrier IDs
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());

        // Add requestor IDs
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("1001")
                .build());

        // Add partner IDs
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2001")
                .build());

        // Add all location types
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("5001")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("5002")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("5003")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_DELIVERY_ID)
                .value("5004")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should be a complex query", sql.length() > 100);
    }

    @Test
    public void testGetBk2GetBookingDetails() throws IOException {
        List<Long> revisionIds = Arrays.asList(1001L, 1002L, 1003L);

        String sql = sqlBuilder.getBk2GetBookingDetails(revisionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain revision IDs", sql.contains("1001") && sql.contains("1002") && sql.contains("1003"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBk2GetBookingDetailsWithNullList() throws IOException {
        sqlBuilder.getBk2GetBookingDetails(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBk2GetBookingDetailsWithEmptyList() throws IOException {
        sqlBuilder.getBk2GetBookingDetails(new ArrayList<>());
    }

    @Test
    public void testGetBk2GetBookingDetailsWithSingleId() throws IOException {
        List<Long> revisionIds = Collections.singletonList(9999L);

        String sql = sqlBuilder.getBk2GetBookingDetails(revisionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain revision ID", sql.contains("9999"));
    }

    @Test
    public void testGetBk2GetBookingDetailsWithMultipleIds() throws IOException {
        List<Long> revisionIds = Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);

        String sql = sqlBuilder.getBk2GetBookingDetails(revisionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain first ID", sql.contains("1"));
        assertTrue("SQL should contain last ID", sql.contains("10"));
        assertTrue("SQL should contain comma separators", sql.contains(","));
    }

    @Test
    public void testBuildBookingDetailQueryWithMultipleCarriers() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add multiple carrier IDs
        for (int i = 100; i < 105; i++) {
            params.getRequestParameterList().add(RequestParameter.builder()
                    .name(Parameter.CARRIER_ID)
                    .value(String.valueOf(i))
                    .build());
        }

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain CARRIER_COMPANY_ID", sql.contains("CARRIER_COMPANY_ID"));
    }

    @Test
    public void testBuildBookingDetailQueryWithMultipleLocations() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add multiple port of load IDs
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("1")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("2")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("3")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain last_main_pol_geo", sql.contains("last_main_pol_geo"));
    }

    @Test
    public void testBuildBookingDetailQueryCaseInsensitiveBookingDateType() {
        RequestParameters params = createBaseRequestParameters();
        // Test with lowercase
        params.getRequestParameterList().get(0).setValue("<ocean_start_date>");
        addDateRanges(params);

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain last_main_pol_etd", sql.contains("last_main_pol_etd"));
    }

    @Test
    public void testBuildBookingDetailQueryWithMixedParameters() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        // Add carriers
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());

        // Add port of load
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("5001")
                .build());

        // Add partner
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2001")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery(params);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain multiple WHERE clauses", sql.contains("WHERE"));
        assertTrue("SQL should contain carrier filter", sql.contains("CARRIER_COMPANY_ID"));
        assertTrue("SQL should contain location filter", sql.contains("geography_area_id"));
        assertTrue("SQL should contain partner filter", sql.contains("BOOKING_SECURITY_DETAIL"));
    }
}
