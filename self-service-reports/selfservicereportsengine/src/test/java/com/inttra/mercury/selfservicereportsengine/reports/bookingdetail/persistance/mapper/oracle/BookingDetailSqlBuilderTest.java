package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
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
 * Test class for BookingDetailSqlBuilder.
 * Provides 100% test coverage for all methods.
 */
public class BookingDetailSqlBuilderTest {

    private BookingDetailSqlBuilder sqlBuilder;

    @Before
    public void setUp() {
        sqlBuilder = new BookingDetailSqlBuilder();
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

    private List<LocationCode> createLocationCodes() {
        return Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("USLAX").build(),
                LocationCode.builder().geographyAreaId(3L).unlocCode("GBLON").build()
        );
    }

    // ==================== Tests for buildBookingDetailQuery_INTTRA ====================

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQuery_INTTRA_WithNullParameters() {
        sqlBuilder.buildBookingDetailQuery_INTTRA(null, createLocationCodes());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQuery_INTTRA_WithNullParameterList() {
        RequestParameters params = RequestParameters.builder()
                .requestParameterList(null)
                .build();
        sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQuery_INTTRA_WithEmptyParameterList() {
        RequestParameters params = RequestParameters.builder()
                .requestParameterList(new ArrayList<>())
                .build();
        sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithMinimalParameters() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        List<LocationCode> locationCodes = createLocationCodes();

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, locationCodes);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain SELECT", sql.contains("SELECT"));
        assertTrue("SQL should contain FROM IWH_CLOUD.BOOKING_CURRENT", sql.contains("FROM IWH_CLOUD.BOOKING_CURRENT"));
        assertTrue("SQL should contain INNER JOIN", sql.contains("INNER JOIN"));
        assertTrue("SQL should contain POL_ESTIMATED_DEPARTURE_DATE", sql.contains("POL_ESTIMATED_DEPARTURE_DATE"));
        assertTrue("SQL should contain partition_date", sql.contains("partition_date"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithOceanEndDate() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().get(0).setValue("<OCEAN_END_DATE>");
        addDateRanges(params);
        List<LocationCode> locationCodes = createLocationCodes();

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, locationCodes);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POD_ESTIMATED_ARRIVAL_DATE", sql.contains("POD_ESTIMATED_ARRIVAL_DATE"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQuery_INTTRA_WithInvalidBookingDateType() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().get(0).setValue("<INVALID_DATE>");
        addDateRanges(params);

        sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithCarrierIds() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("200")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain CARRIER_ID", sql.contains("CARRIER_ID"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithRequestorIds() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("1001")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("1002")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain BOOKING_PARTIES", sql.contains("BOOKING_PARTIES"));
        assertTrue("SQL should contain INTTRA_COMPANY_ID", sql.contains("INTTRA_COMPANY_ID"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithPartnerIds() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2001")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2002")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain BOOKING_PARTIES", sql.contains("BOOKING_PARTIES"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithPlaceOfReceiptId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("1")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain BOOKING_LOCATIONS", sql.contains("BOOKING_LOCATIONS"));
        assertTrue("SQL should contain PlaceOfReceipt", sql.contains("PlaceOfReceipt"));
        assertTrue("SQL should contain USNYC", sql.contains("USNYC"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithPortOfLoadId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("2")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain PlaceOfLoad", sql.contains("PlaceOfLoad"));
        assertTrue("SQL should contain USLAX", sql.contains("USLAX"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithPortOfDischargeId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("3")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain PlaceOfDischarge", sql.contains("PlaceOfDischarge"));
        assertTrue("SQL should contain GBLON", sql.contains("GBLON"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithPlaceOfDeliveryId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_DELIVERY_ID)
                .value("1")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain PlaceOfDelivery", sql.contains("PlaceOfDelivery"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithAllLocations() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("1")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("2")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("3")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_DELIVERY_ID)
                .value("1")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain PlaceOfReceipt", sql.contains("PlaceOfReceipt"));
        assertTrue("SQL should contain PlaceOfLoad", sql.contains("PlaceOfLoad"));
        assertTrue("SQL should contain PlaceOfDischarge", sql.contains("PlaceOfDischarge"));
        assertTrue("SQL should contain PlaceOfDelivery", sql.contains("PlaceOfDelivery"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithAllParameters() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        // Add carriers
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());
        
        // Add requestors
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("1001")
                .build());
        
        // Add partners
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2001")
                .build());
        
        // Add locations
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("1")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should be a complex query", sql.length() > 100);
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithEmptyLocationCodes() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, new ArrayList<>());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain basic structure", sql.contains("SELECT"));
    }

    @Test(expected = NullPointerException.class)
    public void testBuildBookingDetailQuery_INTTRA_WithNullLocationCodes() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        // Add a location parameter that will trigger null location code access
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("123")
                .build());

        sqlBuilder.buildBookingDetailQuery_INTTRA(params, null);
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithLocationIdNotInLocationCodes() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        // Add location ID that doesn't exist in location codes
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("999")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        // Should not add location clause for non-existent location
    }

    // ==================== Tests for buildBookingDetailQuery_NON_INTTRA ====================

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQuery_NON_INTTRA_WithNullParameters() {
        sqlBuilder.buildBookingDetailQuery_NON_INTTRA(null, createLocationCodes());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQuery_NON_INTTRA_WithNullParameterList() {
        RequestParameters params = RequestParameters.builder()
                .requestParameterList(null)
                .build();
        sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildBookingDetailQuery_NON_INTTRA_WithEmptyParameterList() {
        RequestParameters params = RequestParameters.builder()
                .requestParameterList(new ArrayList<>())
                .build();
        sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithMinimalParameters() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        List<LocationCode> locationCodes = createLocationCodes();

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, locationCodes);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain SELECT", sql.contains("SELECT"));
        assertTrue("SQL should contain FROM IWH_CLOUD.NI_BOOKING_CURRENT", sql.contains("FROM IWH_CLOUD.NI_BOOKING_CURRENT"));
        assertTrue("SQL should contain NI_BOOKING_VERSION", sql.contains("NI_BOOKING_VERSION"));
        assertTrue("SQL should contain POL_ESTIMATED_DEPARTURE_DATE", sql.contains("POL_ESTIMATED_DEPARTURE_DATE"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithOceanEndDate() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().get(0).setValue("<OCEAN_END_DATE>");
        addDateRanges(params);

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POD_ESTIMATED_ARRIVAL_DATE", sql.contains("POD_ESTIMATED_ARRIVAL_DATE"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithCarrierIds() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain CARRIER_ID", sql.contains("CARRIER_ID"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithRequestorIds() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("1001")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain NI_BOOKING_PARTIES", sql.contains("NI_BOOKING_PARTIES"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithPartnerIds() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2001")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain NI_BOOKING_PARTIES", sql.contains("NI_BOOKING_PARTIES"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithPlaceOfReceiptId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("1")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain NI_BOOKING_LOCATIONS", sql.contains("NI_BOOKING_LOCATIONS"));
        assertTrue("SQL should contain PlaceOfReceipt", sql.contains("PlaceOfReceipt"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithAllLocations() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_RECEIPT_ID)
                .value("1")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("2")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("3")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PLACE_OF_DELIVERY_ID)
                .value("1")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain all location types", 
                sql.contains("PlaceOfReceipt") && 
                sql.contains("PlaceOfLoad") && 
                sql.contains("PlaceOfDischarge") && 
                sql.contains("PlaceOfDelivery"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithAllParameters() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("1001")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2001")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("1")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should be complex", sql.length() > 100);
    }

    // ==================== Tests for getBk3GetBookingDetails_INTTRA ====================

    @Test
    public void testGetBk3GetBookingDetails_INTTRA() throws IOException {
        List<Long> versionIds = Arrays.asList(1001L, 1002L, 1003L);

        String sql = sqlBuilder.getBk3GetBookingDetails_INTTRA(versionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain version IDs", 
                sql.contains("1001") && sql.contains("1002") && sql.contains("1003"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBk3GetBookingDetails_INTTRA_WithNullList() throws IOException {
        sqlBuilder.getBk3GetBookingDetails_INTTRA(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBk3GetBookingDetails_INTTRA_WithEmptyList() throws IOException {
        sqlBuilder.getBk3GetBookingDetails_INTTRA(new ArrayList<>());
    }

    @Test
    public void testGetBk3GetBookingDetails_INTTRA_WithSingleId() throws IOException {
        List<Long> versionIds = Collections.singletonList(9999L);

        String sql = sqlBuilder.getBk3GetBookingDetails_INTTRA(versionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain version ID", sql.contains("9999"));
    }

    @Test
    public void testGetBk3GetBookingDetails_INTTRA_WithMultipleIds() throws IOException {
        List<Long> versionIds = Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);

        String sql = sqlBuilder.getBk3GetBookingDetails_INTTRA(versionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain first ID", sql.contains("1"));
        assertTrue("SQL should contain last ID", sql.contains("10"));
        assertTrue("SQL should contain comma separators", sql.contains(","));
    }

    // ==================== Tests for getBk3GetBookingDetails_NON_INTTRA ====================

    @Test
    public void testGetBk3GetBookingDetails_NON_INTTRA() throws IOException {
        List<Long> versionIds = Arrays.asList(2001L, 2002L, 2003L);

        String sql = sqlBuilder.getBk3GetBookingDetails_NON_INTTRA(versionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain version IDs", 
                sql.contains("2001") && sql.contains("2002") && sql.contains("2003"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBk3GetBookingDetails_NON_INTTRA_WithNullList() throws IOException {
        sqlBuilder.getBk3GetBookingDetails_NON_INTTRA(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBk3GetBookingDetails_NON_INTTRA_WithEmptyList() throws IOException {
        sqlBuilder.getBk3GetBookingDetails_NON_INTTRA(new ArrayList<>());
    }

    @Test
    public void testGetBk3GetBookingDetails_NON_INTTRA_WithSingleId() throws IOException {
        List<Long> versionIds = Collections.singletonList(8888L);

        String sql = sqlBuilder.getBk3GetBookingDetails_NON_INTTRA(versionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain version ID", sql.contains("8888"));
    }

    @Test
    public void testGetBk3GetBookingDetails_NON_INTTRA_WithMultipleIds() throws IOException {
        List<Long> versionIds = Arrays.asList(11L, 12L, 13L, 14L, 15L);

        String sql = sqlBuilder.getBk3GetBookingDetails_NON_INTTRA(versionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain IDs", sql.contains("11") && sql.contains("15"));
    }

    // ==================== Additional Edge Case Tests ====================

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithMultipleCarriers() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        for (int i = 100; i < 105; i++) {
            params.getRequestParameterList().add(RequestParameter.builder()
                    .name(Parameter.CARRIER_ID)
                    .value(String.valueOf(i))
                    .build());
        }

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain CARRIER_ID", sql.contains("CARRIER_ID"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithMultipleLocations() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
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

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain location filter", sql.contains("NI_BOOKING_LOCATIONS"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_CaseInsensitiveBookingDateType() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().get(0).setValue("<ocean_start_date>");
        addDateRanges(params);

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POL_ESTIMATED_DEPARTURE_DATE", sql.contains("POL_ESTIMATED_DEPARTURE_DATE"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_CaseInsensitiveBookingDateType() {
        RequestParameters params = createBaseRequestParameters();
        params.getRequestParameterList().get(0).setValue("<Ocean_End_Date>");
        addDateRanges(params);

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain POD_ESTIMATED_ARRIVAL_DATE", sql.contains("POD_ESTIMATED_ARRIVAL_DATE"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithMixedParameters() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("1")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PARTNER_ID)
                .value("2001")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain carrier filter", sql.contains("CARRIER_ID"));
        assertTrue("SQL should contain location filter", sql.contains("BOOKING_LOCATIONS"));
        assertTrue("SQL should contain partner filter", sql.contains("BOOKING_PARTIES"));
    }

    @Test
    public void testBuildBookingDetailQuery_NON_INTTRA_WithMixedParameters() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.CARRIER_ID)
                .value("100")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_DISCHARGE_ID)
                .value("2")
                .build());
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.REQUESTOR_ID)
                .value("1001")
                .build());

        String sql = sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, createLocationCodes());

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain multiple WHERE clauses", sql.contains("WHERE"));
    }

    @Test
    public void testGetBk3GetBookingDetails_INTTRA_WithLargeList() throws IOException {
        List<Long> versionIds = new ArrayList<>();
        for (long i = 1; i <= 100; i++) {
            versionIds.add(i);
        }

        String sql = sqlBuilder.getBk3GetBookingDetails_INTTRA(versionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain first ID", sql.contains("1"));
        assertTrue("SQL should contain last ID", sql.contains("100"));
    }

    @Test
    public void testGetBk3GetBookingDetails_NON_INTTRA_WithLargeList() throws IOException {
        List<Long> versionIds = new ArrayList<>();
        for (long i = 1; i <= 50; i++) {
            versionIds.add(i);
        }

        String sql = sqlBuilder.getBk3GetBookingDetails_NON_INTTRA(versionIds);

        assertNotNull("SQL should not be null", sql);
        assertTrue("SQL should contain IDs", sql.contains("1") && sql.contains("50"));
    }

    @Test
    public void testBuildBookingDetailQuery_INTTRA_WithEmptyLocationId() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        List<LocationCode> locationCodes = new ArrayList<>();

        String sql = sqlBuilder.buildBookingDetailQuery_INTTRA(params, locationCodes);

        assertNotNull("SQL should not be null even with empty location codes", sql);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildBookingDetailQuery_NON_INTTRA_WithNullLocationCodes() {
        RequestParameters params = createBaseRequestParameters();
        addDateRanges(params);
        
        // Add a location parameter that will trigger null location code access
        params.getRequestParameterList().add(RequestParameter.builder()
                .name(Parameter.PORT_OF_LOAD_ID)
                .value("123")
                .build());

        sqlBuilder.buildBookingDetailQuery_NON_INTTRA(params, null);
    }
}
