package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.ResourceHelper;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARAM_VALUE_OCEAN_END_DATE;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARAM_VALUE_OCEAN_START_DATE;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REDSHIFT_DATETIME_FORMAT;

public class BookingDetailRSSqlBuilder {

    private static final String POL_ETD_COLUMN_NAME = "pol.pol_etd";
    private static final String POD_ETA_COLUMN_NAME = "pod.pol_etd";

    private static final String POL_CTE = "pol as " +
            " (select bv.original_booking_id, bt.start_city_unlocode pol_location, bt.start_etd_date pol_etd," +
            " row_number() over(partition by bv.original_booking_id order by bt.stage_sequence) as rownumber" +
            " from  udl.v_udl_booking_transportation bt inner join udl.v_udl_booking bv " +
            " on bt.udl_booking_id = bv.udl_booking_id where bt.transport_stage_type_desc = 'Main Carriage' )";

    private static final String POD_CTE = "pod as " +
            " (select bv.original_booking_id, bt.end_city_unlocode pod_location, bt.end_eta_date pod_eta," +
            " row_number() over(partition by bv.original_booking_id order by bt.stage_sequence desc) as rownumber" +
            " from  udl.v_udl_booking_transportation bt inner join udl.v_udl_booking bv " +
            " on bt.udl_booking_id = bv.udl_booking_id where bt.transport_stage_type_desc = 'Main Carriage' )";

    private static final String POL_JOIN = "pol on pol.original_booking_id = bv.original_booking_id and pol.rownumber = 1";
    private static final String POD_JOIN = "pod on pod.original_booking_id = bv.original_booking_id and pod.rownumber = 1";

    private static final String REQUESTOR_CTE = "b_parties as (" +
            " select bv3.original_booking_id, bp.company_id from udl.v_udl_booking_party bp " +
            " inner join udl.v_udl_booking bv3 on bp.udl_booking_id = bv3.udl_booking_id )";

    private static final String REQUESTOR_FILTER_CLAUSE = " exists (select 1 from b_parties bp where bp.original_booking_id = bcr.original_booking_id and bp.company_id in (%s))";

    private static final String BOOKER_FILTER_CLAUSE = " exists (select 1 from udl.v_udl_booking bv2 where bv2.udl_booking_id = bcr.first_revision_id and bv2.booker_company_id in (%s) )";

    private static final String POL_LOCATION_FILTER_CLAUSE = " exists (select 1 from pol where pol.original_booking_id = bcr.original_booking_id and pol.rownumber = 1 and pol_location in (%s))";
    private static final String POD_LOCATION_FILTER_CLAUSE = " exists (select 1 from pod where pod.original_booking_id = bcr.original_booking_id and pod.rownumber = 1 and pod_location in (%s))";


    private static final String BOOKING_DETAIL_SQL = "templates/sql/bk_detail/redshift/getbookingdetails.sql";


    public String buildQueryToGetBookingDetails(@Param("revisionIdList") List<BigInteger> revisionIdList) {
        try {
            String bookingdetailSql = ResourceHelper.getResourceAsString(BOOKING_DETAIL_SQL);
            return bookingdetailSql.replace("$REVISION_ID_LIST",
                    String.join(", ", revisionIdList.stream().map(BigInteger::toString).collect(Collectors.toList())));
        }catch (Exception ex) {
            throw new RuntimeException("Booking Detail Sql not found in location: " + BOOKING_DETAIL_SQL, ex);
        }
    }



    public String buildGetBookingDetailsQuery(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }

        try {
            String selectQuery = ResourceHelper.getResourceAsString(BOOKING_DETAIL_SQL);

            SQL sql = new SQL() {{
                // Add select
                SELECT("bcr.last_revision_id").FROM("udl.v_udl_booking_current bcr")
                        .INNER_JOIN("udl.v_udl_booking bv on bcr.last_revision_id  = bv.udl_booking_id");

                // add Ocean Start Or Ocean End Where clause
                String bookingDateTypeParam = requestParameters.getString(Parameter.BOOKING_DATE_TYPE);
                DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.StartToEnd);
                if(startToEndRange == null || !startToEndRange.hasBoth()) {
                    throw new IllegalArgumentException("Missing Start - to - end date values");
                }
                INNER_JOIN(getBookingDateJOIN(bookingDateTypeParam));
                WHERE(SqlUtils.buildDateClause(getBookingDateTypeColumnName(bookingDateTypeParam), startToEndRange, REDSHIFT_DATETIME_FORMAT));


                // add booking creation date where clause
                DateRange bookingCreationDateRange = requestParameters.getDateRange(DateRangeName.BookingCreation);
                if(bookingCreationDateRange == null || !bookingCreationDateRange.hasBoth()) {
                    throw new IllegalArgumentException("Missing BookingCreation date values");
                }
                WHERE(SqlUtils.buildDateClause("bcr.partition_date", bookingCreationDateRange, REDSHIFT_DATETIME_FORMAT));

                // add CarrierID
                List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
                if(carrierIdList != null && !carrierIdList.isEmpty()) {
                    WHERE(SqlUtils.buildClause("bcr.last_carrier_company_id", carrierIdList));
                }

                // add partnerid (BOOKER)
                List<Long> partnerIdList = requestParameters.getLongCollection(Parameter.PARTNER_ID);
                if(partnerIdList != null && !partnerIdList.isEmpty()) {
                    WHERE(SqlUtils.buildClause(null, partnerIdList, BOOKER_FILTER_CLAUSE));
                }

                // add requestorID
                List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
                if(requestorIdList != null && !requestorIdList.isEmpty()) {
                    cteParts.add(REQUESTOR_CTE);
                    //WHERE(SqlUtils.buildClause(null, requestorIdList, REQUESTOR_FILTER_CLAUSE));
                }


                // location filter
                addPLORCondition(this, requestParameters, locationCodeList);
                addPLODCondition(this, requestParameters, locationCodeList);
                addPOLCondition(this, requestParameters, locationCodeList);
                addPODCondition(this, requestParameters, locationCodeList);

            }};

            return (cteParts  == null || cteParts.isEmpty()) ? sql.toString() :
                    "With " + String.join(", ", cteParts) + System.lineSeparator() + sql.toString();
        }
        catch (Exception ex) {

        }


    }

    private void addPLORCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PLACE_OF_RECEIPT_ID, "bv.plor_city_un_code", null);
    }

    private void addPLODCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PLACE_OF_DELIVERY_ID, "bv.plod_city_un_code", null);
    }

    private void addPOLCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PORT_OF_LOAD_ID, null, POL_LOCATION_FILTER_CLAUSE);
    }

    private void addPODCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PORT_OF_DISCHARGE_ID, null, POD_LOCATION_FILTER_CLAUSE);
    }

    private void addLocationFilter(SQL sql,
                                   RequestParameters requestParameters,
                                   List<LocationCode> locationCodeList,
                                   String parameterName,
                                   String columnName,
                                   String clauseFormat) {
        List<Long> locationIdList = requestParameters.getLongCollection(parameterName);
        List<String> unlocCodeList = SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
        if(unlocCodeList != null && !unlocCodeList.isEmpty()) {
            sql.WHERE(SqlUtils.buildClause(columnName, unlocCodeList, clauseFormat));
        }
    }

    private String getBookingDateTypeColumnName(String value) {
        switch (value.toUpperCase()) {
            case PARAM_VALUE_OCEAN_START_DATE:
                return POL_ETD_COLUMN_NAME;

            case PARAM_VALUE_OCEAN_END_DATE:
                return POD_ETA_COLUMN_NAME;

            default:
                throw new IllegalArgumentException(String.format("%s datetype is not supported", value));
        }
    }

    private String getBookingDateJOIN(String value) {
        switch (value.toUpperCase()) {
            case PARAM_VALUE_OCEAN_START_DATE:
                return POL_JOIN;

            case PARAM_VALUE_OCEAN_END_DATE:
                return POD_JOIN;

            default:
                throw new IllegalArgumentException(String.format("%s datetype is not supported", value));
        }
    }
}
