package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper;

import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.Utils.OracleSqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.Utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.util.ResourceHelper;
import org.apache.ibatis.jdbc.SQL;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BookingDetailSqlBuilder {

    private static final String PARTNER_FILTER_CLAUSE_FORMAT = "EXISTS (SELECT 1 FROM IWH_CLOUD.BOOKING_PARTIES BP " +
                            "WHERE BP.BOOKING_ID = BCR.BOOKING_ID AND BP.INTTRA_COMPANY_ID IN (%s))";

    private static final String LOCATION_FILTER_CLAUSE_FORMAT = "EXISTS ( SELECT 1 FROM IWH_CLOUD.BOOKING_LOCATIONS bl " +
            "INNER JOIN IWH_CLOUD.BOOKING_VERSION bv2 ON bl.VERSION_ID = bv2.VERSION_ID " +
            "WHERE bv2.BOOKING_ID = bcr.BOOKING_ID AND bl.LOCATION_TYPE = '%s' AND bl.UNLOCCODE = '%s' )";

    private static final String BK3_GET_BOOKING_DETAIL_SQL_INTTRA = "/reports/bookingdetail/sql/bk3getbookingdetails_INTTRA.sql";
    private static final String VERSION_ID_REPLACE_FORMAT = "$VERSION_ID_LIST";

    public String buildBookingDetailQuery_INTTRA(RequestParameters requestParameters) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }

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
            List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
            if(carrierIdList != null && !carrierIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause("BV.CARRIER_ID", carrierIdList));
            }

            // add requestorID
            List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
            if(requestorIdList != null && !requestorIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause(null, requestorIdList, PARTNER_FILTER_CLAUSE_FORMAT));
            }

            // add PartnerId
            List<Long> partnerIdList = requestParameters.getLongCollection(Parameter.PARTNER_ID);
            if(partnerIdList != null && !partnerIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause(null, partnerIdList, PARTNER_FILTER_CLAUSE_FORMAT));
            }

            // Location filter
            for (String locationFieldName : Arrays.asList(Parameter.PLACE_OF_RECEIPT_ID,
                    Parameter.PORT_OF_LOAD_ID, Parameter.PORT_OF_DISCHARGE_ID, Parameter.PLACE_OF_DELIVERY_ID)) {
                String locationClause = getLocationClause(locationFieldName, requestParameters);
                if(!Strings.isNullOrEmpty(locationClause)) {
                    WHERE(locationClause);
                }
            }

        }}.toString();
    }

    private String getLocationClause(String locationFieldName, RequestParameters requestParameters) {
        List<Integer> locationIdList = requestParameters.getIntegerCollection(locationFieldName);
        if(locationIdList != null && !locationIdList.isEmpty()) {
            return SqlUtils.buildClause(getLocationTypeValue(locationFieldName), locationIdList);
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

    public String getBk3GetBookingDetails_INTTRA(List<Long> lastVersionIds) {
        if(lastVersionIds == null || lastVersionIds.isEmpty()) {
            throw new IllegalArgumentException("VersionId list cannot be empty.");
        }
        String joinStr = String.join(", ", lastVersionIds.stream().map(val -> String.valueOf(val)).collect(Collectors.toList()));
        return getSQLString(BK3_GET_BOOKING_DETAIL_SQL_INTTRA).replace(VERSION_ID_REPLACE_FORMAT, joinStr);
    }

    private String getSQLString(String resourcePath) {
        try {
            return ResourceHelper.getResourceAsString(resourcePath);
        } catch (IOException e) {
            throw new RuntimeException("Error while fetching sql scripts", e);
        }
    }
}
