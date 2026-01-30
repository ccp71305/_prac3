package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.util.ResourceHelper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARAM_VALUE_OCEAN_END_DATE;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARAM_VALUE_OCEAN_START_DATE;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REDSHIFT_DATETIME_FORMAT;

public class BookingDetailRSSqlBuilder {

    private static final String POL_ETD_COLUMN_NAME = "br.main_pol_etd";
    private static final String POD_ETA_COLUMN_NAME = "br.main_pod_eta";

    private static final String REQUESTOR_FILTER_CLAUSE = " exists (select 1 from edw.v_edw_booking_report_party brp where brp.inttra_reference = br.inttra_reference and brp.company_id in (%s))";

    private static final String BOOKING_DETAIL_SQL = "templates/sql/bk_detail/redshift/getbookingdetails.sql";


    public String buildQueryToGetBookingDetails(@Param("inttraReferenceList") List<String> idList) {
        try {
            if(idList == null || idList.isEmpty()) {
                throw new IllegalArgumentException("IDList to the query cannot be empty.");
            }
            String bookingdetailSql = ResourceHelper.getResourceAsString(BOOKING_DETAIL_SQL);
            String parameterStr = idList.stream().map(ir -> String.format("'%s'", ir)).collect(Collectors.joining(", "));
            return bookingdetailSql.replace("$INTTRA_REFERENCE_LIST", parameterStr);
        }catch (Exception ex) {
            throw new RuntimeException("Error while building GetBookingDetails Sql : " + BOOKING_DETAIL_SQL, ex);
        }
    }


    public String buildFilterSqlQuery(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }

        SQL sql = new SQL() {{
            // Add select
            SELECT("distinct br.inttra_reference").FROM("edw.v_edw_booking_report br");

            // add Ocean Start Or Ocean End Where clause
            String bookingDateTypeParam = requestParameters.getString(Parameter.BOOKING_DATE_TYPE);


            DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.StartToEnd);
            if(startToEndRange == null || !startToEndRange.hasBoth()) {
                throw new IllegalArgumentException("Missing Start - to - end date values");
            }

            if(!"<ANY>".equals(bookingDateTypeParam)){
                WHERE(SqlUtils.buildDateClause(getBookingDateTypeColumnName(bookingDateTypeParam), startToEndRange, REDSHIFT_DATETIME_FORMAT));

            }
//            WHERE(SqlUtils.buildDateClause(getBookingDateTypeColumnName(bookingDateTypeParam), startToEndRange, REDSHIFT_DATETIME_FORMAT));


            // add booking creation date where clause
            DateRange bookingCreationDateRange = requestParameters.getDateRange(DateRangeName.BookingCreation);
            if(bookingCreationDateRange == null || !bookingCreationDateRange.hasBoth()) {
                throw new IllegalArgumentException("Missing BookingCreation date values");
            }
            WHERE(SqlUtils.buildDateClause("br.first_revision_date", bookingCreationDateRange, REDSHIFT_DATETIME_FORMAT));

            // add CarrierID
            List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
            if(carrierIdList != null && !carrierIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause("br.carrier_id", carrierIdList));
            }

            // add partnerid (BOOKER)
            List<Long> partnerIdList = requestParameters.getLongCollection(Parameter.PARTNER_ID);
            if(partnerIdList != null && !partnerIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause("br.booker_id", partnerIdList));
            }

            // add requestorID
            List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
            if(requestorIdList != null && !requestorIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause(null, requestorIdList, REQUESTOR_FILTER_CLAUSE));
            }


            // location filter
            addPLORCondition(this, requestParameters, locationCodeList);
            addPLODCondition(this, requestParameters, locationCodeList);
            addPOLCondition(this, requestParameters, locationCodeList);
            addPODCondition(this, requestParameters, locationCodeList);
            ORDER_BY("br.inttra_reference");

        }};

        return sql.toString();
    }

    private void addPLORCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PLACE_OF_RECEIPT_ID, "br.plor_city_un_code", null);
    }

    private void addPLODCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PLACE_OF_DELIVERY_ID, "br.plod_city_un_code", null);
    }

    private void addPOLCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PORT_OF_LOAD_ID, "br.main_pol_city_unlocode", null);
    }

    private void addPODCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PORT_OF_DISCHARGE_ID, "br.main_pod_city_unlocode", null);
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

            case "<ANY>":
                return "";

            default:
                throw new IllegalArgumentException(String.format("%s datetype is not supported", value));
        }
    }
}
