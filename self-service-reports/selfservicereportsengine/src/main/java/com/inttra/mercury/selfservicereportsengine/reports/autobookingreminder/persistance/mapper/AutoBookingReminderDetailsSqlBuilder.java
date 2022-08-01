package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARMATER_PLACE_HOLDER_INTTRA_REF_NUM;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REDSHIFT_DATETIME_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.reports.common.service.SqlBuilder.buildSqlQueryFromParams;
import static com.inttra.mercury.selfservicereportsengine.reports.common.service.SqlBuilder.buildSqlQueryFromResource;

@Slf4j
public class AutoBookingReminderDetailsSqlBuilder {

    private static final String ABR_QUERY_PATH = "templates/sql/auto_bk_reminder/getAutoBkReminderDetails.sql";
    private static final String ABR_FILTER_QUERY_PATH = "templates/sql/auto_bk_reminder/getFilteredIdList.sql";

    /**
     * @param requestParameters
     * @param locationCodeList
     * @return Query to be executed for getting itrra ref Ids with all input filters
     */
    public String buildFilterSqlQuery(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        Map<String,Object> params = new HashMap<>();
        //inout param carrier
        params.put("$CARRIER_ID",requestParameters.getString(Parameter.CARRIER_ID));
        List<String> locCodeList = locationCodeList.stream()
                .map(LocationCode::getUnlocCode)
                .collect(Collectors.toList());
        //un loc codes belonging to inout region (fetched in preexecute)
        params.put("$COUNTRY_CODE_STRING_LIST",locCodeList);
        //input pram - date from which to start checking for unconfirmed bookings (revision date)
        params.put("$START_DATE", DateUtils.convertDateFormat("dd-MMM-yyyy",REDSHIFT_DATETIME_FORMAT,requestParameters.getString(Parameter.START_DATE)));
        //input param - date on which booking was created - creation date range start
        params.put("$FROM_CREATION_DATE",  DateUtils.convertDateFormat("dd-MMM-yyyy",REDSHIFT_DATETIME_FORMAT,requestParameters.getString(Parameter.BOOKING_CREATION_FROM_DATE)));
        //input param - date on which booking was created - creation date range end
        params.put("$TO_CREATION_DATE",  DateUtils.convertDateFormat("dd-MMM-yyyy",REDSHIFT_DATETIME_FORMAT,requestParameters.getString(Parameter.BOOKING_CREATION_TO_DATE)));
        return buildSqlQueryFromParams(ABR_FILTER_QUERY_PATH, params);
    }

    /**
     * @param inttraRefIds
     * @return details to create the report
     */
    public String buildABRGetDetailSqlQuery(@Param("inttraRefIds") List<String> inttraRefList) {
        return buildSqlQueryFromResource(inttraRefList, ABR_QUERY_PATH, PARMATER_PLACE_HOLDER_INTTRA_REF_NUM);
    }



}
