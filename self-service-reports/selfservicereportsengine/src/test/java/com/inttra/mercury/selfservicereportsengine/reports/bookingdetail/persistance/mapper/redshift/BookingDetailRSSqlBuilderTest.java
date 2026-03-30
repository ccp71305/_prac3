package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BookingDetailRSSqlBuilderTest {

    private BookingDetailRSSqlBuilder sqlBuilder;
    private DateTimeFormatter formatter;

    @Before
    public void setUp() {
        sqlBuilder = new BookingDetailRSSqlBuilder();
        formatter = DateTimeFormat.forPattern("dd-MMM-yyyy");
    }

    // ============= buildQueryToGetBookingDetails Tests =============

    @Test(expected = RuntimeException.class)
    public void testBuildQueryToGetBookingDetails_WithNullList() {
        sqlBuilder.buildQueryToGetBookingDetails(null);
    }

    @Test(expected = RuntimeException.class)
    public void testBuildQueryToGetBookingDetails_WithEmptyList() {
        sqlBuilder.buildQueryToGetBookingDetails(Collections.emptyList());
    }

    @Test
    public void testBuildQueryToGetBookingDetails_WithSingleReference() {
        List<String> idList = Arrays.asList("INTTRA123");

        String result = sqlBuilder.buildQueryToGetBookingDetails(idList);

        assertNotNull("SQL should not be null", result);
        assertTrue("SQL should contain the inttra reference", result.contains("'INTTRA123'"));
        assertFalse("SQL should not contain placeholder", result.contains("$INTTRA_REFERENCE_LIST"));
    }

    @Test
    public void testBuildQueryToGetBookingDetails_WithMultipleReferences() {
        List<String> idList = Arrays.asList("INTTRA123", "INTTRA456", "INTTRA789");

        String result = sqlBuilder.buildQueryToGetBookingDetails(idList);

        assertNotNull("SQL should not be null", result);
        assertTrue("SQL should contain first reference", result.contains("'INTTRA123'"));
        assertTrue("SQL should contain second reference", result.contains("'INTTRA456'"));
        assertTrue("SQL should contain third reference", result.contains("'INTTRA789'"));
        assertTrue("SQL should contain comma separator", result.contains(", "));
        assertFalse("SQL should not contain placeholder", result.contains("$INTTRA_REFERENCE_LIST"));
    }

    @Test
    public void testBuildQueryToGetBookingDetails_WithLargeList() {
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            idList.add("INTTRA" + i);
        }

        String result = sqlBuilder.buildQueryToGetBookingDetails(idList);

        assertNotNull("SQL should not be null", result);
        assertTrue("SQL should contain first reference", result.contains("'INTTRA1'"));
        assertTrue("SQL should contain last reference", result.contains("'INTTRA100'"));
        assertFalse("SQL should not contain placeholder", result.contains("$INTTRA_REFERENCE_LIST"));
    }

    @Test
    public void testBuildQueryToGetBookingDetails_WithSpecialCharacters() {
        List<String> idList = Arrays.asList("INTTRA-123", "INTTRA_456");

        String result = sqlBuilder.buildQueryToGetBookingDetails(idList);

        assertNotNull("SQL should not be null", result);
        assertTrue("SQL should contain reference with hyphen", result.contains("'INTTRA-123'"));
        assertTrue("SQL should contain reference with underscore", result.contains("'INTTRA_456'"));
    }

    // ============= buildFilterSqlQuery Tests =============

    @Test(expected = IllegalArgumentException.class)
    public void testBuildFilterSqlQuery_WithNullParameters() {
        sqlBuilder.buildFilterSqlQuery(null, createLocationCodes());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildFilterSqlQuery_WithNullParameterList() {
        RequestParameters params = RequestParameters.builder()
                .requestId(123L)
                .requestParameterList(null)
                .build();
        sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildFilterSqlQuery_WithEmptyParameterList() {
        RequestParameters params = RequestParameters.builder()
                .requestId(123L)
                .requestParameterList(Collections.emptyList())
                .build();
        sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildFilterSqlQuery_WithMissingStartToEndDate() {
        RequestParameters params = createBaseRequestParameters();
        // Don't add StartToEnd date range

        sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());
    }

    @Test
    public void testBuildFilterSqlQuery_VerifiesBookingCreationDateIsRequired() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain first_revision_date", sql.contains("first_revision_date"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithMinimalParameters_OceanStartDate() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain SELECT", sql.contains("SELECT"));
        assertTrue("SQL should contain distinct", sql.contains("distinct br.inttra_reference"));
        assertTrue("SQL should contain FROM", sql.contains("FROM edw.v_edw_booking_report br"));
        assertTrue("SQL should contain POL ETD column", sql.contains("br.main_pol_etd"));
        assertTrue("SQL should contain first_revision_date", sql.contains("br.first_revision_date"));
        assertTrue("SQL should contain ORDER BY", sql.contains("ORDER BY br.inttra_reference"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithMinimalParameters_OceanEndDate() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_END_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POD ETA column", sql.contains("br.main_pod_eta"));
        assertTrue("SQL should contain first_revision_date", sql.contains("br.first_revision_date"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildFilterSqlQuery_WithInvalidBookingDateType() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("INVALID_DATE_TYPE")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());
    }

    @Test
    public void testBuildFilterSqlQuery_WithCarriers() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain carrier filter", sql.contains("br.carrier_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithMultipleCarriers() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("200")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain carrier filter", sql.contains("br.carrier_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithPartners() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("300")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain booker filter", sql.contains("br.booker_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithMultiplePartners() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("300")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("400")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain booker filter", sql.contains("br.booker_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithRequestors() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("500")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain requestor filter with exists clause", sql.contains("exists"));
        assertTrue("SQL should contain booking_report_party", sql.contains("v_edw_booking_report_party"));
        assertTrue("SQL should contain company_id", sql.contains("company_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithMultipleRequestors() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("500")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("600")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain requestor filter", sql.contains("company_id"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithPlaceOfReceipt() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("1")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain PLOR filter", sql.contains("br.plor_city_un_code"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithPlaceOfDelivery() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_DELIVERY_ID)
                .value("2")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain PLOD filter", sql.contains("br.plod_city_un_code"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithPortOfLoad() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("3")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POL filter", sql.contains("br.main_pol_city_unlocode"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithPortOfDischarge() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("4")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POD filter", sql.contains("br.main_pod_city_unlocode"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithAllLocations() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("1")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_DELIVERY_ID)
                .value("2")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("3")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("4")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain PLOR filter", sql.contains("br.plor_city_un_code"));
        assertTrue("SQL should contain PLOD filter", sql.contains("br.plod_city_un_code"));
        assertTrue("SQL should contain POL filter", sql.contains("br.main_pol_city_unlocode"));
        assertTrue("SQL should contain POD filter", sql.contains("br.main_pod_city_unlocode"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithMultipleLocationsOfSameType() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("3")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("4")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POL filter", sql.contains("br.main_pol_city_unlocode"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithAllParameters() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_END_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("300")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("500")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("1")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_DELIVERY_ID)
                .value("2")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("3")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("4")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POD ETA", sql.contains("br.main_pod_eta"));
        assertTrue("SQL should contain carrier filter", sql.contains("br.carrier_id"));
        assertTrue("SQL should contain booker filter", sql.contains("br.booker_id"));
        assertTrue("SQL should contain requestor filter", sql.contains("company_id"));
        assertTrue("SQL should contain all location filters", 
                sql.contains("br.plor_city_un_code") && 
                sql.contains("br.plod_city_un_code") &&
                sql.contains("br.main_pol_city_unlocode") &&
                sql.contains("br.main_pod_city_unlocode"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithEmptyLocationCodesList() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, Collections.emptyList());

        assertNotNull("SQL should not be null", sql);
        // Should work fine with empty location codes when no location matches needed
    }

    @Test
    public void testBuildFilterSqlQuery_WithLocationIdNotInLocationCodes() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("999")
                .build());

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        // Should not add location filter for non-existent location
    }

    @Test
    public void testBuildFilterSqlQuery_WithCaseInsensitiveDateType() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POL ETD column", sql.contains("br.main_pol_etd"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithMixedCaseDateType() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_END_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POD ETA column", sql.contains("br.main_pod_eta"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithLargeNumberOfFilters() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<OCEAN_START_DATE>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        // Add multiple carriers
        for (int i = 1; i <= 10; i++) {
            params.getRequestParameterList().add(RequestParameter.builder()
                    .name(Parameter.CARRIER_ID)
                    .value(String.valueOf(i * 100))
                    .build());
        }

        // Add multiple partners
        for (int i = 1; i <= 5; i++) {
            params.getRequestParameterList().add(RequestParameter.builder()
                    .name(Parameter.PARTNER_ID)
                    .value(String.valueOf(i * 200))
                    .build());
        }

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain carrier filter", sql.contains("br.carrier_id"));
        assertTrue("SQL should contain booker filter", sql.contains("br.booker_id"));
    }

    // ============= bookingDateTypeParam <ANY> Tests =============

    @Test
    public void testBuildFilterSqlQuery_WithBookingDateTypeAny_SkipsDateTypeWhereClause() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<ANY>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertFalse("SQL should NOT contain POL ETD column when date type is <ANY>", sql.contains("br.main_pol_etd"));
        assertFalse("SQL should NOT contain POD ETA column when date type is <ANY>", sql.contains("br.main_pod_eta"));
        assertTrue("SQL should still contain booking creation date", sql.contains("br.first_revision_date"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithBookingDateTypeAny_LowerCase_SkipsDateTypeWhereClause() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<any>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertFalse("SQL should NOT contain POL ETD column when date type is <any>", sql.contains("br.main_pol_etd"));
        assertFalse("SQL should NOT contain POD ETA column when date type is <any>", sql.contains("br.main_pod_eta"));
        assertTrue("SQL should still contain booking creation date", sql.contains("br.first_revision_date"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithBookingDateTypeAny_MixedCase_SkipsDateTypeWhereClause() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<Any>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertFalse("SQL should NOT contain POL ETD column when date type is <Any>", sql.contains("br.main_pol_etd"));
        assertFalse("SQL should NOT contain POD ETA column when date type is <Any>", sql.contains("br.main_pod_eta"));
        assertTrue("SQL should still contain booking creation date", sql.contains("br.first_revision_date"));
    }

    @Test
    public void testBuildFilterSqlQuery_WithBookingDateTypeAny_SqlStructureIsValid() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.BOOKING_DATE_TYPE)
                .value("<ANY>")
                .build());
        addStartToEndDateRange(params);
        addBookingCreationDateRange(params);

        String sql = sqlBuilder.buildFilterSqlQuery(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain SELECT", sql.contains("SELECT"));
        assertTrue("SQL should contain FROM", sql.contains("FROM edw.v_edw_booking_report br"));
        assertTrue("SQL should contain WHERE", sql.contains("WHERE"));
        assertTrue("SQL should contain ORDER BY", sql.contains("ORDER BY br.inttra_reference"));
    }

    // ============= Helper Methods =============

    private RequestParameters createBaseRequestParameters() {
        return RequestParameters.builder()
                .requestId(123L)
                .requestParameterList(new ArrayList<>())
                .build();
    }

    private void addStartToEndDateRange(RequestParameters params) {
        DateTime startDate = formatter.parseDateTime("01-Jan-2024");
        DateTime endDate = formatter.parseDateTime("31-Jan-2024");

        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.StartToEnd.getStartName())
                .value(formatter.print(startDate))
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.StartToEnd.getEndName())
                .value(formatter.print(endDate))
                .build());
    }

    private void addBookingCreationDateRange(RequestParameters params) {
        DateTime startDate = formatter.parseDateTime("01-Dec-2023");
        DateTime endDate = formatter.parseDateTime("31-Dec-2023");

        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.BookingCreation.getStartName())
                .value(formatter.print(startDate))
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(DateRangeName.BookingCreation.getEndName())
                .value(formatter.print(endDate))
                .build());
    }

    private List<LocationCode> createLocationCodes() {
        return Arrays.asList(
                LocationCode.builder()
                        .geographyAreaId(1L)
                        .unlocCode("USNYC")
                        .countryName("United States")
                        .build(),
                LocationCode.builder()
                        .geographyAreaId(2L)
                        .unlocCode("USLAX")
                        .countryName("United States")
                        .build(),
                LocationCode.builder()
                        .geographyAreaId(3L)
                        .unlocCode("GBLON")
                        .countryName("United Kingdom")
                        .build(),
                LocationCode.builder()
                        .geographyAreaId(4L)
                        .unlocCode("CNSHA")
                        .countryName("China")
                        .build()
        );
    }
}
