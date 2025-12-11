package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.DateUtils;
import com.inttra.mercury.selfservicereportsengine.reports.common.service.SqlBuilder;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARMATER_PLACE_HOLDER_INTTRA_REF_NUM;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REDSHIFT_DATETIME_FORMAT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AutoBookingReminderDetailsSqlBuilderTest {

    private static final String ABR_QUERY_PATH = "templates/sql/auto_bk_reminder/getAutoBkReminderDetails.sql";
    private static final String ABR_FILTER_QUERY_PATH = "templates/sql/auto_bk_reminder/getFilteredIdList.sql";
    
    private AutoBookingReminderDetailsSqlBuilder sqlBuilder;

    @Mock
    private RequestParameters mockRequestParameters;

    @Before
    public void setUp() {
        sqlBuilder = new AutoBookingReminderDetailsSqlBuilder();
    }

    @Test
    public void testBuildFilterSqlQuery_WithValidParameters_ShouldReturnSqlQuery() {
        // Arrange
        String expectedCarrierId = "12345";
        String expectedStartDate = "01-Jan-2023";
        String expectedFromCreationDate = "15-Dec-2022";
        String expectedToCreationDate = "31-Dec-2022";
        String expectedConvertedStartDate = "2023-01-01 00:00:00";
        String expectedConvertedFromDate = "2022-12-15 00:00:00";
        String expectedConvertedToDate = "2022-12-31 00:00:00";
        String expectedSqlQuery = "SELECT * FROM booking WHERE carrier_id = 12345";

        when(mockRequestParameters.getString(Parameter.CARRIER_ID)).thenReturn(expectedCarrierId);
        when(mockRequestParameters.getString(Parameter.START_DATE)).thenReturn(expectedStartDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_FROM_DATE)).thenReturn(expectedFromCreationDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_TO_DATE)).thenReturn(expectedToCreationDate);

        List<LocationCode> locationCodeList = createLocationCodeList();

        try (MockedStatic<DateUtils> mockedDateUtils = Mockito.mockStatic(DateUtils.class);
             MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {

            mockedDateUtils.when(() -> DateUtils.convertDateFormat("dd-MMM-yyyy", REDSHIFT_DATETIME_FORMAT, expectedStartDate))
                    .thenReturn(expectedConvertedStartDate);
            mockedDateUtils.when(() -> DateUtils.convertDateFormat("dd-MMM-yyyy", REDSHIFT_DATETIME_FORMAT, expectedFromCreationDate))
                    .thenReturn(expectedConvertedFromDate);
            mockedDateUtils.when(() -> DateUtils.convertDateFormat("dd-MMM-yyyy", REDSHIFT_DATETIME_FORMAT, expectedToCreationDate))
                    .thenReturn(expectedConvertedToDate);

            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromParams(eq(ABR_FILTER_QUERY_PATH), anyMap()))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildFilterSqlQuery(mockRequestParameters, locationCodeList);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);

            // Verify parameter mapping
            mockedSqlBuilder.verify(() -> SqlBuilder.buildSqlQueryFromParams(eq(ABR_FILTER_QUERY_PATH), any(Map.class)));
        }
    }

    @Test
    public void testBuildFilterSqlQuery_WithEmptyLocationCodeList_ShouldHandleEmptyList() {
        // Arrange
        String expectedCarrierId = "67890";
        String expectedStartDate = "01-Feb-2023";
        String expectedFromCreationDate = "01-Jan-2023";
        String expectedToCreationDate = "31-Jan-2023";
        String expectedSqlQuery = "SELECT * FROM booking WHERE carrier_id = 67890";

        when(mockRequestParameters.getString(Parameter.CARRIER_ID)).thenReturn(expectedCarrierId);
        when(mockRequestParameters.getString(Parameter.START_DATE)).thenReturn(expectedStartDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_FROM_DATE)).thenReturn(expectedFromCreationDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_TO_DATE)).thenReturn(expectedToCreationDate);

        List<LocationCode> emptyLocationCodeList = new ArrayList<>();

        try (MockedStatic<DateUtils> mockedDateUtils = Mockito.mockStatic(DateUtils.class);
             MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {

            mockedDateUtils.when(() -> DateUtils.convertDateFormat(anyString(), anyString(), anyString()))
                    .thenReturn("2023-02-01 00:00:00");

            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromParams(eq(ABR_FILTER_QUERY_PATH), anyMap()))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildFilterSqlQuery(mockRequestParameters, emptyLocationCodeList);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);
        }
    }

    @Test
    public void testBuildFilterSqlQuery_WithNullLocationCodes_ShouldHandleNullValues() {
        // Arrange
        String expectedCarrierId = "11111";
        String expectedStartDate = "15-Mar-2023";
        String expectedFromCreationDate = "01-Mar-2023";
        String expectedToCreationDate = "14-Mar-2023";
        String expectedSqlQuery = "SELECT * FROM booking";

        when(mockRequestParameters.getString(Parameter.CARRIER_ID)).thenReturn(expectedCarrierId);
        when(mockRequestParameters.getString(Parameter.START_DATE)).thenReturn(expectedStartDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_FROM_DATE)).thenReturn(expectedFromCreationDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_TO_DATE)).thenReturn(expectedToCreationDate);

        List<LocationCode> locationCodeListWithNulls = Arrays.asList(
                LocationCode.builder().unlocCode("USNYC").build(),
                LocationCode.builder().unlocCode(null).build(),
                LocationCode.builder().unlocCode("GBLON").build()
        );

        try (MockedStatic<DateUtils> mockedDateUtils = Mockito.mockStatic(DateUtils.class);
             MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {

            mockedDateUtils.when(() -> DateUtils.convertDateFormat(anyString(), anyString(), anyString()))
                    .thenReturn("2023-03-15 00:00:00");

            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromParams(eq(ABR_FILTER_QUERY_PATH), anyMap()))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildFilterSqlQuery(mockRequestParameters, locationCodeListWithNulls);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);
        }
    }

    @Test
    public void testBuildFilterSqlQuery_VerifyParameterMapping_ShouldMapAllParameters() {
        // Arrange
        String expectedCarrierId = "99999";
        String expectedStartDate = "01-Apr-2023";
        String expectedFromCreationDate = "01-Mar-2023";
        String expectedToCreationDate = "31-Mar-2023";
        String expectedConvertedStartDate = "2023-04-01 00:00:00";
        String expectedConvertedFromDate = "2023-03-01 00:00:00";
        String expectedConvertedToDate = "2023-03-31 00:00:00";

        when(mockRequestParameters.getString(Parameter.CARRIER_ID)).thenReturn(expectedCarrierId);
        when(mockRequestParameters.getString(Parameter.START_DATE)).thenReturn(expectedStartDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_FROM_DATE)).thenReturn(expectedFromCreationDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_TO_DATE)).thenReturn(expectedToCreationDate);

        List<LocationCode> locationCodeList = createLocationCodeList();

        try (MockedStatic<DateUtils> mockedDateUtils = Mockito.mockStatic(DateUtils.class);
             MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {

            mockedDateUtils.when(() -> DateUtils.convertDateFormat("dd-MMM-yyyy", REDSHIFT_DATETIME_FORMAT, expectedStartDate))
                    .thenReturn(expectedConvertedStartDate);
            mockedDateUtils.when(() -> DateUtils.convertDateFormat("dd-MMM-yyyy", REDSHIFT_DATETIME_FORMAT, expectedFromCreationDate))
                    .thenReturn(expectedConvertedFromDate);
            mockedDateUtils.when(() -> DateUtils.convertDateFormat("dd-MMM-yyyy", REDSHIFT_DATETIME_FORMAT, expectedToCreationDate))
                    .thenReturn(expectedConvertedToDate);

            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromParams(eq(ABR_FILTER_QUERY_PATH), anyMap()))
                    .thenAnswer(invocation -> {
                        Map<String, Object> params = invocation.getArgument(1);
                        
                        // Verify all expected parameters are present
                        assertEquals(expectedCarrierId, params.get("$CARRIER_ID"));
                        assertEquals(expectedConvertedStartDate, params.get("$START_DATE"));
                        assertEquals(expectedConvertedFromDate, params.get("$FROM_CREATION_DATE"));
                        assertEquals(expectedConvertedToDate, params.get("$TO_CREATION_DATE"));
                        
                        List<String> locCodes = (List<String>) params.get("$COUNTRY_CODE_STRING_LIST");
                        assertNotNull(locCodes);
                        assertEquals(3, locCodes.size());
                        assertEquals(Arrays.asList("USNYC", "GBLHR", "SGSIN"), locCodes);
                        
                        return "SELECT * FROM filtered_booking";
                    });

            // Act
            String actualQuery = sqlBuilder.buildFilterSqlQuery(mockRequestParameters, locationCodeList);

            // Assert
            assertNotNull(actualQuery);
            assertEquals("SELECT * FROM filtered_booking", actualQuery);
        }
    }

    @Test
    public void testBuildABRGetDetailSqlQuery_WithValidInttraRefList_ShouldReturnSqlQuery() {
        // Arrange
        List<String> inttraRefList = Arrays.asList("INTTRA123", "INTTRA456", "INTTRA789");
        String expectedSqlQuery = "SELECT * FROM booking_details WHERE inttra_ref IN ('INTTRA123','INTTRA456','INTTRA789')";

        try (MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {
            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromResource(
                    eq(inttraRefList), 
                    eq(ABR_QUERY_PATH), 
                    eq(PARMATER_PLACE_HOLDER_INTTRA_REF_NUM)))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildABRGetDetailSqlQuery(inttraRefList);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);

            mockedSqlBuilder.verify(() -> SqlBuilder.buildSqlQueryFromResource(
                    eq(inttraRefList), 
                    eq(ABR_QUERY_PATH), 
                    eq(PARMATER_PLACE_HOLDER_INTTRA_REF_NUM)));
        }
    }

    @Test
    public void testBuildABRGetDetailSqlQuery_WithEmptyInttraRefList_ShouldHandleEmptyList() {
        // Arrange
        List<String> emptyInttraRefList = new ArrayList<>();
        String expectedSqlQuery = "SELECT * FROM booking_details WHERE 1=0";

        try (MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {
            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromResource(
                    eq(emptyInttraRefList), 
                    eq(ABR_QUERY_PATH), 
                    eq(PARMATER_PLACE_HOLDER_INTTRA_REF_NUM)))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildABRGetDetailSqlQuery(emptyInttraRefList);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);
        }
    }

    @Test
    public void testBuildABRGetDetailSqlQuery_WithNullInttraRefList_ShouldHandleNull() {
        // Arrange
        List<String> nullInttraRefList = null;
        String expectedSqlQuery = "SELECT * FROM booking_details WHERE 1=0";

        try (MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {
            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromResource(
                    eq(nullInttraRefList), 
                    eq(ABR_QUERY_PATH), 
                    eq(PARMATER_PLACE_HOLDER_INTTRA_REF_NUM)))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildABRGetDetailSqlQuery(nullInttraRefList);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);
        }
    }

    @Test
    public void testBuildABRGetDetailSqlQuery_WithSingleInttraRef_ShouldReturnSqlQuery() {
        // Arrange
        List<String> singleInttraRefList = Arrays.asList("INTTRA999");
        String expectedSqlQuery = "SELECT * FROM booking_details WHERE inttra_ref = 'INTTRA999'";

        try (MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {
            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromResource(
                    eq(singleInttraRefList), 
                    eq(ABR_QUERY_PATH), 
                    eq(PARMATER_PLACE_HOLDER_INTTRA_REF_NUM)))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildABRGetDetailSqlQuery(singleInttraRefList);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);
        }
    }

    @Test
    public void testBuildFilterSqlQuery_WithSpecialCharactersInParameters_ShouldHandleSpecialCharacters() {
        // Arrange
        String carrierIdWithSpecialChars = "CARR-123!@#";
        String specialStartDate = "01-Jan-2023";
        String specialFromDate = "15-Dec-2022";
        String specialToDate = "31-Dec-2022";
        String expectedSqlQuery = "SELECT * FROM booking WHERE carrier_id = 'CARR-123!@#'";

        when(mockRequestParameters.getString(Parameter.CARRIER_ID)).thenReturn(carrierIdWithSpecialChars);
        when(mockRequestParameters.getString(Parameter.START_DATE)).thenReturn(specialStartDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_FROM_DATE)).thenReturn(specialFromDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_TO_DATE)).thenReturn(specialToDate);

        List<LocationCode> locationCodeList = createLocationCodeList();

        try (MockedStatic<DateUtils> mockedDateUtils = Mockito.mockStatic(DateUtils.class);
             MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {

            mockedDateUtils.when(() -> DateUtils.convertDateFormat(anyString(), anyString(), anyString()))
                    .thenReturn("2023-01-01 00:00:00");

            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromParams(eq(ABR_FILTER_QUERY_PATH), anyMap()))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildFilterSqlQuery(mockRequestParameters, locationCodeList);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);
        }
    }

    @Test
    public void testBuildFilterSqlQuery_WithLocationCodesContainingSpecialCharacters_ShouldHandleSpecialChars() {
        // Arrange
        String expectedCarrierId = "12345";
        String expectedStartDate = "01-Jan-2023";
        String expectedFromDate = "15-Dec-2022";
        String expectedToDate = "31-Dec-2022";
        String expectedSqlQuery = "SELECT * FROM booking";

        when(mockRequestParameters.getString(Parameter.CARRIER_ID)).thenReturn(expectedCarrierId);
        when(mockRequestParameters.getString(Parameter.START_DATE)).thenReturn(expectedStartDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_FROM_DATE)).thenReturn(expectedFromDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_TO_DATE)).thenReturn(expectedToDate);

        List<LocationCode> locationCodeListWithSpecialChars = Arrays.asList(
                LocationCode.builder().unlocCode("US@NYC").build(),
                LocationCode.builder().unlocCode("GB-LON").build(),
                LocationCode.builder().unlocCode("SG_SIN").build()
        );

        try (MockedStatic<DateUtils> mockedDateUtils = Mockito.mockStatic(DateUtils.class);
             MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {

            mockedDateUtils.when(() -> DateUtils.convertDateFormat(anyString(), anyString(), anyString()))
                    .thenReturn("2023-01-01 00:00:00");

            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromParams(eq(ABR_FILTER_QUERY_PATH), anyMap()))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildFilterSqlQuery(mockRequestParameters, locationCodeListWithSpecialChars);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);
        }
    }

    @Test
    public void testBuildABRGetDetailSqlQuery_WithInttraRefContainingSpecialCharacters_ShouldHandleSpecialChars() {
        // Arrange
        List<String> inttraRefListWithSpecialChars = Arrays.asList("INTTRA@123", "INTTRA-456", "INTTRA_789");
        String expectedSqlQuery = "SELECT * FROM booking_details WHERE inttra_ref IN ('INTTRA@123','INTTRA-456','INTTRA_789')";

        try (MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {
            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromResource(
                    eq(inttraRefListWithSpecialChars), 
                    eq(ABR_QUERY_PATH), 
                    eq(PARMATER_PLACE_HOLDER_INTTRA_REF_NUM)))
                    .thenReturn(expectedSqlQuery);

            // Act
            String actualQuery = sqlBuilder.buildABRGetDetailSqlQuery(inttraRefListWithSpecialChars);

            // Assert
            assertNotNull(actualQuery);
            assertEquals(expectedSqlQuery, actualQuery);
        }
    }

    @Test
    public void testBuildFilterSqlQuery_VerifyDateConversionCalls_ShouldCallDateUtilsCorrectly() {
        // Arrange
        String expectedCarrierId = "54321";
        String expectedStartDate = "10-Jun-2023";
        String expectedFromDate = "01-Jun-2023";
        String expectedToDate = "09-Jun-2023";

        when(mockRequestParameters.getString(Parameter.CARRIER_ID)).thenReturn(expectedCarrierId);
        when(mockRequestParameters.getString(Parameter.START_DATE)).thenReturn(expectedStartDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_FROM_DATE)).thenReturn(expectedFromDate);
        when(mockRequestParameters.getString(Parameter.BOOKING_CREATION_TO_DATE)).thenReturn(expectedToDate);

        List<LocationCode> locationCodeList = createLocationCodeList();

        try (MockedStatic<DateUtils> mockedDateUtils = Mockito.mockStatic(DateUtils.class);
             MockedStatic<SqlBuilder> mockedSqlBuilder = Mockito.mockStatic(SqlBuilder.class)) {

            mockedDateUtils.when(() -> DateUtils.convertDateFormat(anyString(), anyString(), anyString()))
                    .thenReturn("2023-06-10 00:00:00");

            mockedSqlBuilder.when(() -> SqlBuilder.buildSqlQueryFromParams(anyString(), anyMap()))
                    .thenReturn("SELECT * FROM booking");

            // Act
            sqlBuilder.buildFilterSqlQuery(mockRequestParameters, locationCodeList);

            // Assert - Verify DateUtils.convertDateFormat was called exactly 3 times with correct parameters
            mockedDateUtils.verify(() -> DateUtils.convertDateFormat("dd-MMM-yyyy", REDSHIFT_DATETIME_FORMAT, expectedStartDate));
            mockedDateUtils.verify(() -> DateUtils.convertDateFormat("dd-MMM-yyyy", REDSHIFT_DATETIME_FORMAT, expectedFromDate));
            mockedDateUtils.verify(() -> DateUtils.convertDateFormat("dd-MMM-yyyy", REDSHIFT_DATETIME_FORMAT, expectedToDate));
        }
    }

    /**
     * Helper method to create a list of LocationCode objects for testing
     */
    private List<LocationCode> createLocationCodeList() {
        return Arrays.asList(
                LocationCode.builder()
                        .geographyAreaId(1L)
                        .unlocCode("USNYC")
                        .countryName("United States")
                        .build(),
                LocationCode.builder()
                        .geographyAreaId(2L)
                        .unlocCode("GBLHR")
                        .countryName("United Kingdom")
                        .build(),
                LocationCode.builder()
                        .geographyAreaId(3L)
                        .unlocCode("SGSIN")
                        .countryName("Singapore")
                        .build()
        );
    }
}