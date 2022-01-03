package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.DEFAULT_DB_DATETIME_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.DEFAULT_PARAM_DATETIME_FORMAT;

@Slf4j
public class BookingDetailSqlBuilder {

    public String buildLegacyBookingDetailQuery(RequestParameters requestParameters) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }

        return new SQL() {{
            SELECT("bcr.LAST_REVISION_ID ").FROM("IWH.BOOKING_CURRENT bcr")
            .INNER_JOIN("IWH.BOOKING b ON bcr.LAST_REVISION_ID = b.REVISION_ID ")
                    .INNER_JOIN("IWH.BOOKING_CONTAINER bc ON bcr.LAST_REVISION_ID = bc.REVISION_ID");

            DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.StartToEnd);
            if(startToEndRange != null && startToEndRange.hasBoth()) {
                String bookingDateTypeColumnName = getBookingDateTypeColumnName(requestParameters.getString(Parameter.BOOKING_DATE_TYPE));
                DateTime endDate = new DateTime(startToEndRange.getEndDate());
                if(endDate.millisOfDay().get() == 0) {
                    endDate = endDate.plusHours(23).plusMinutes(59).plusSeconds(59);
                }

                WHERE(String.format("%s BETWEEN %s AND %S", bookingDateTypeColumnName,
                        getDateStr(startToEndRange.getStartDate(), DEFAULT_PARAM_DATETIME_FORMAT),
                        getDateStr(endDate, DEFAULT_PARAM_DATETIME_FORMAT)));

            }

        }}.toString();
    }

    private String getBookingDateTypeColumnName(String value) {
        switch (value.toUpperCase()) {
            case "<OCEAN_START_DATE>":
                return "bcr.last_main_pol_etd";

            case "<OCEAN_END_DATE>":
                return "bcr.last_main_pod_eta";

            default:
                throw new IllegalArgumentException(String.format("%s datetype is not supported", value));
        }
    }

    private String getDateStr(DateTime date, String dateFormat) {
        return String.format("to_date('%s', '%s')", DateTimeFormat.forPattern(dateFormat).print(date), DEFAULT_DB_DATETIME_FORMAT);
    }
}
