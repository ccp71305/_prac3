package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle;

import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.utils.OracleSqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.utils.ResourceHelper;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class BookingDetailLegacySqlBuilder {

    private static final String PARTNER_WHERE_CLAUSE_FORMAT = " %s IN " +
            "(SELECT bcd.SECURITY_KEY FROM IWH.BOOKING_SECURITY_DETAIL bcd WHERE bcd.company_id IN (%s) )";

    private static final String VERSION_ID_REPLACE_FORMAT = "$REVISION_ID_LIST";
    private static final String BK2_BOOKING_DETAIL_SQL = "templates/sql/bk_detail/oracle/getbk2bookingdetails.sql";

    public String buildBookingDetailQuery(RequestParameters requestParameters) {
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

            // Location filter
            for (String locationFieldName : Arrays.asList(Parameter.PLACE_OF_RECEIPT_ID,
                                                          Parameter.PORT_OF_LOAD_ID,
                                                          Parameter.PORT_OF_DISCHARGE_ID,
                                                          Parameter.PLACE_OF_DELIVERY_ID)) {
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
            return SqlUtils.buildClause(getLocationField(locationFieldName), locationIdList);
        }
        return null;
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

    private String getLocationField(String locationParam)
    {
        switch (locationParam)
        {
            case Parameter.PLACE_OF_DELIVERY_ID: return "b.plod_geo.geography_area_id";
            case Parameter.PLACE_OF_RECEIPT_ID:  return "b.plor_geo.geography_area_id";
            case Parameter.PORT_OF_LOAD_ID:      return "bcr.last_main_pol_geo.geography_area_id";
            case Parameter.PORT_OF_DISCHARGE_ID: return "bcr.last_main_pod_geo.geography_area_id";
            default:
                throw new IllegalArgumentException("Not supported Location name");
        }
    }

    public String getBk2GetBookingDetails(@Param("revisionIdList") List<Long> lastVersionIds) throws IOException {
        if(lastVersionIds == null || lastVersionIds.isEmpty()) {
            throw new IllegalArgumentException("versionId list cannot be empty");
        }
        String joinStr = String.join(", ", lastVersionIds.stream().map(val -> String.valueOf(val)).collect(Collectors.toList()));
        return ResourceHelper.getResourceAsString(BK2_BOOKING_DETAIL_SQL).replace(VERSION_ID_REPLACE_FORMAT, joinStr);
    }
}
