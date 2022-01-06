package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.Utils.OracleSqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.Utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;
import java.util.List;

@Slf4j
public class BookingDetailSqlBuilder {

    private static final String PARTNER_WHERE_CLAUSE_FORMAT = " %s IN " +
            "(SELECT bcd.SECURITY_KEY FROM IWH.BOOKING_SECURITY_DETAIL bcd WHERE bcd.company_id IN (%s) )";

    public String buildLegacyBookingDetailQuery(RequestParameters requestParameters) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }

        return new SQL() {{
            // Add select
            SELECT("bcr.LAST_REVISION_ID ").FROM("IWH.BOOKING_CURRENT bcr")
            .INNER_JOIN("IWH.BOOKING b ON bcr.LAST_REVISION_ID = b.REVISION_ID ")
                    .INNER_JOIN("IWH.BOOKING_CONTAINER bc ON bcr.LAST_REVISION_ID = bc.REVISION_ID");

            // add Ocean Start Or Ocean End Where clause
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
                WHERE(SqlUtils.buildClause("b.CARRIER_COMPANY_ID", carrierIdList));
            }

            // add requestorID
            List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
            if(requestorIdList != null && !requestorIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause("bcr.last_security_key", requestorIdList, PARTNER_WHERE_CLAUSE_FORMAT));
            }

            // add PartnerId
            List<Long> partnerIdList = requestParameters.getLongCollection(Parameter.PARTNER_ID);
            if(partnerIdList != null && !partnerIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause("bcr.last_security_key", partnerIdList, PARTNER_WHERE_CLAUSE_FORMAT));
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
}
