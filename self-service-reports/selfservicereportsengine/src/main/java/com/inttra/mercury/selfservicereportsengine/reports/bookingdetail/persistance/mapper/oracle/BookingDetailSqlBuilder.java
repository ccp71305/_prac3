package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle;

import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.utils.OracleSqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.utils.ResourceHelper;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class BookingDetailSqlBuilder {

    private static final String PARTNER_FILTER_CLAUSE_FORMAT_INTTRA = "EXISTS (SELECT 1 FROM IWH_CLOUD.BOOKING_PARTIES BP " +
                            "WHERE BP.BOOKING_ID = BCR.BOOKING_ID AND BP.INTTRA_COMPANY_ID IN (%s))";

    private static final String LOCATION_FILTER_CLAUSE_FORMAT_INTTRA = "EXISTS ( SELECT 1 FROM IWH_CLOUD.BOOKING_LOCATIONS bl " +
            "INNER JOIN IWH_CLOUD.BOOKING_VERSION bv2 ON bl.VERSION_ID = bv2.VERSION_ID " +
            "WHERE bv2.BOOKING_ID = bcr.BOOKING_ID AND bl.LOCATION_TYPE = '%s' AND bl.UNLOCCODE IN (%s) )";

    private static final String PARTNER_FILTER_CLAUSE_FORMAT_NON_INTTRA = "EXISTS (SELECT 1 FROM IWH_CLOUD.NI_BOOKING_PARTIES BP " +
            "WHERE BP.BOOKING_ID = BCR.BOOKING_ID AND BP.INTTRA_COMPANY_ID IN (%s))";

    private static final String LOCATION_FILTER_CLAUSE_FORMAT_NON_INTTRA = "EXISTS ( SELECT 1 FROM IWH_CLOUD.NI_BOOKING_LOCATIONS bl " +
            "INNER JOIN IWH_CLOUD.NI_BOOKING_VERSION bv2 ON bl.VERSION_ID = bv2.VERSION_ID " +
            "WHERE bv2.BOOKING_ID = bcr.BOOKING_ID AND bl.LOCATION_TYPE = '%s' AND bl.UNLOCCODE IN (%s) )";

    private static final String VERSION_ID_REPLACE_FORMAT = "$VERSION_ID_LIST";
    private static final String BK3_BOOKING_DETAIL_INTTRA_SQL = "templates/sql/bk_detail/oracle/getbk3bookingdetails_inttra.sql";
    private static final String BK3_BOOKING_DETAIL_NON_INTTRA_SQL = "templates/sql/bk_detail/oracle/getbk3bookingdetails_non_inttra.sql";



    public String buildBookingDetailQuery_INTTRA(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        validate(requestParameters);

        return new SQL() {{

            SELECT("bcr.LAST_VERSION_ID")
                    .FROM("IWH_CLOUD.BOOKING_CURRENT bcr")
                    .INNER_JOIN("IWH_CLOUD.BOOKING_VERSION bv ON bcr.LAST_VERSION_ID = bv.VERSION_ID");

            String bookingDateTypeColumnName = getBookingDateTypeColumnName(requestParameters.getString(Parameter.BOOKING_DATE_TYPE));
            DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.StartToEnd);
            if(startToEndRange == null || !startToEndRange.hasBoth()) {
                throw new IllegalArgumentException("Missing Start - to - end date values");
            }
            WHERE(OracleSqlUtils.buildDateClause(bookingDateTypeColumnName, startToEndRange));

            // add booking creation date where clause
            DateRange bookingCreationDateRange = requestParameters.getDateRange(DateRangeName.BookingCreation);
            if(bookingCreationDateRange == null || !bookingCreationDateRange.hasBoth()) {
                throw new IllegalArgumentException("Missing BookingCreation date values");
            }
            WHERE(OracleSqlUtils.buildDateClause("bcr.partition_date", bookingCreationDateRange));

            // add CarrierID
            addPartyClause(this, requestParameters.getLongCollection(Parameter.CARRIER_ID), "BV.CARRIER_ID", null);

            // add requestorID
            addPartyClause(this, requestParameters.getStringCollection(Parameter.REQUESTOR_ID), null, PARTNER_FILTER_CLAUSE_FORMAT_INTTRA);

            // add PartnerId
            addPartyClause(this, requestParameters.getStringCollection(Parameter.PARTNER_ID), null, PARTNER_FILTER_CLAUSE_FORMAT_INTTRA);

            // Location filter
            for (String locationFieldName : Arrays.asList(Parameter.PLACE_OF_RECEIPT_ID,
                    Parameter.PORT_OF_LOAD_ID, Parameter.PORT_OF_DISCHARGE_ID, Parameter.PLACE_OF_DELIVERY_ID)) {
                String locationClause = getLocationClause(locationFieldName, requestParameters, locationCodeList, LOCATION_FILTER_CLAUSE_FORMAT_INTTRA);
                if(!Strings.isNullOrEmpty(locationClause)) {
                    WHERE(locationClause);
                }
            }

        }}.toString();
    }

    private <T> void addPartyClause(SQL sql, List<T> partyIdList, String fieldName, String partyFilterClause) {
        if(partyIdList != null && !partyIdList.isEmpty()) {
            sql.WHERE(SqlUtils.buildClause(fieldName, partyIdList, partyFilterClause));
        }
    }

    public String buildBookingDetailQuery_NON_INTTRA(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        validate(requestParameters);

        return new SQL() {{

            SELECT("bcr.LAST_VERSION_ID")
                    .FROM("IWH_CLOUD.NI_BOOKING_CURRENT bcr")
                    .INNER_JOIN("IWH_CLOUD.NI_BOOKING_VERSION bv ON bcr.LAST_VERSION_ID = bv.VERSION_ID");

            String bookingDateTypeColumnName = getBookingDateTypeColumnName(requestParameters.getString(Parameter.BOOKING_DATE_TYPE));
            DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.StartToEnd);
            if(startToEndRange == null || !startToEndRange.hasBoth()) {
                throw new IllegalArgumentException("Missing Start - to - end date values");
            }
            WHERE(OracleSqlUtils.buildDateClause(bookingDateTypeColumnName, startToEndRange));

            // add booking creation date where clause
            DateRange bookingCreationDateRange = requestParameters.getDateRange(DateRangeName.BookingCreation);
            if(bookingCreationDateRange == null || !bookingCreationDateRange.hasBoth()) {
                throw new IllegalArgumentException("Missing BookingCreation date values");
            }
            WHERE(OracleSqlUtils.buildDateClause("bcr.partition_date", bookingCreationDateRange));

            // add CarrierID
            addPartyClause(this, requestParameters.getLongCollection(Parameter.CARRIER_ID), "BV.CARRIER_ID", null);

            // add requestorID
            addPartyClause(this, requestParameters.getStringCollection(Parameter.REQUESTOR_ID), null, PARTNER_FILTER_CLAUSE_FORMAT_NON_INTTRA);

            // add PartnerId
            addPartyClause(this, requestParameters.getStringCollection(Parameter.PARTNER_ID), null, PARTNER_FILTER_CLAUSE_FORMAT_NON_INTTRA);

            // Location filter
            for (String locationFieldName : Arrays.asList(Parameter.PLACE_OF_RECEIPT_ID,
                    Parameter.PORT_OF_LOAD_ID, Parameter.PORT_OF_DISCHARGE_ID, Parameter.PLACE_OF_DELIVERY_ID)) {
                String locationClause = getLocationClause(locationFieldName, requestParameters, locationCodeList, LOCATION_FILTER_CLAUSE_FORMAT_NON_INTTRA);
                if(!Strings.isNullOrEmpty(locationClause)) {
                    WHERE(locationClause);
                }
            }

        }}.toString();
    }

    private void validate(RequestParameters requestParameters) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null
                || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }
    }

    private String getLocationClause(String locationFieldName, RequestParameters requestParameters, List<LocationCode> locationCodeList, String locationFileClause) {
        List<Long> locationIdList = requestParameters.getLongCollection(locationFieldName);
        List<String> unlocCodeList = getUnlocCodesForIds(locationIdList, locationCodeList);
        if(unlocCodeList != null && !unlocCodeList.isEmpty()) {
            return SqlUtils.buildClause(getLocationTypeValue(locationFieldName), unlocCodeList, locationFileClause);
        }
        return null;
    }

    private String getBookingDateTypeColumnName(String value) {
        switch (value.toUpperCase()) {
            case "<OCEAN_START_DATE>":
                return "BV.POL_ESTIMATED_DEPARTURE_DATE";

            case "<OCEAN_END_DATE>":
                return "BV.POD_ESTIMATED_ARRIVAL_DATE";

            default:
                throw new IllegalArgumentException(String.format("%s datetype is not supported", value));
        }
    }

    private String getLocationTypeValue(String locationParam)
    {
        switch (locationParam)
        {
            case Parameter.PLACE_OF_DELIVERY_ID: return "bl.PlaceOfDelivery";
            case Parameter.PLACE_OF_RECEIPT_ID:  return "bl.PlaceOfReceipt";
            case Parameter.PORT_OF_LOAD_ID:      return "bl.PlaceOfLoad";
            case Parameter.PORT_OF_DISCHARGE_ID: return "bl.PlaceOfDischarge";
            default:
                throw new IllegalArgumentException("Not supported Location name");
        }
    }

    public String getBk3GetBookingDetails_INTTRA(@Param("versionIdList") List<Long> lastVersionIds) throws IOException {
        if(lastVersionIds == null || lastVersionIds.isEmpty()) {
            throw new IllegalArgumentException("VersionId list cannot be empty.");
        }
        String joinStr = String.join(", ", lastVersionIds.stream().map(val -> String.valueOf(val)).collect(Collectors.toList()));
        return ResourceHelper.getResourceAsString(BK3_BOOKING_DETAIL_INTTRA_SQL)
                .replace(VERSION_ID_REPLACE_FORMAT, joinStr)
                .replace(System.lineSeparator(), "");
    }

    public String getBk3GetBookingDetails_NON_INTTRA(@Param("versionIdList") List<Long> lastVersionIds) throws IOException {
        if(lastVersionIds == null || lastVersionIds.isEmpty()) {
            throw new IllegalArgumentException("VersionId list cannot be empty.");
        }
        String joinStr = String.join(", ", lastVersionIds.stream().map(val -> String.valueOf(val)).collect(Collectors.toList()));
        return ResourceHelper.getResourceAsString(BK3_BOOKING_DETAIL_NON_INTTRA_SQL)
                .replace(VERSION_ID_REPLACE_FORMAT, joinStr)
                .replace(System.lineSeparator(), "");
    }


    private List<String> getUnlocCodesForIds(List<Long> locationIdList, List<LocationCode> locationCodeList) {
        if(locationIdList != null && !locationCodeList.isEmpty()) {
            return locationIdList.stream().map(locationId ->
                    locationCodeList.stream().filter(locationCode -> locationId.equals(locationCode.getGeographyAreaId()))
                    .map(LocationCode::getUnlocCode).findFirst().orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
