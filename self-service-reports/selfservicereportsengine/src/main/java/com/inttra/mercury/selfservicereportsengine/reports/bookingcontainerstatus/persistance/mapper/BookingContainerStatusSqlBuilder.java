package com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.reports.common.service.SqlBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARMATER_PLACE_HOLDER_INTTRA_REF_NUM;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REDSHIFT_DATETIME_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_LOG_FORMAT;

@Slf4j
public class BookingContainerStatusSqlBuilder extends SqlBuilder {

    private static final String REQUESTOR_FILTER_CLAUSE = " exists (select 1 from edw.v_edw_booking_report_party brp where brp.inttra_reference = br.inttra_reference and brp.company_id in (%s))";
    private static final String BK_CONTAINER_SUMMARY_QUERY_PATH = "templates/sql/bk_container_status/getbookingcontainersummary.sql";
    private static final String BK_CONTAINER_DETAIL_QUERY_PATH = "templates/sql/bk_container_status/getbookingcontainerdetail.sql";

    @Override
    public String buildFilterSqlQuery(@Param("requestParameters") RequestParameters requestParameters, @Param("additionalParameters") AdditionalParameters additionalParameters, @Param("requestId") long requestId) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }

        SQL filterSql = new SQL() {{

            SELECT("distinct br.inttra_reference").FROM("edw.v_edw_booking_report br");

            //Add Ocean Start Date Range
            DateRange oceanStartDateRange = requestParameters.getDateRange(DateRangeName.OceanStartDate);
            if(oceanStartDateRange == null || !oceanStartDateRange.hasBoth()) {
                throw new IllegalArgumentException("Missing Ocean Start date values");
            }
            WHERE(SqlUtils.buildDateClause("br.main_pol_etd", oceanStartDateRange, REDSHIFT_DATETIME_FORMAT));

            // add CarrierID
            List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
            if(carrierIdList != null && !carrierIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause("br.carrier_id", carrierIdList));
            }

            // Add requestor Clause
            addPartyClause(this, requestParameters, Parameter.REQUESTOR_ID, null, REQUESTOR_FILTER_CLAUSE);

            // Add Booker Party
            addPartyClause(this, requestParameters, Parameter.PARTNER_ID, "br.booker_id", null);

            // add location filter
            addCountryOfOrigin(this, requestParameters);
            addCountryOfDestination(this, requestParameters);
            addPOLCondition(this, requestParameters, additionalParameters.getLocationCodeList());
            addPODCondition(this, requestParameters, additionalParameters.getLocationCodeList());
            ORDER_BY("br.inttra_reference");


        }};
        log.info(String.format(REQUEST_LOG_FORMAT, requestId, "Filter Query: " + filterSql.toString()));
        return filterSql.toString();
    }

    @Override
    public String buildGetSummarySqlQuery(@Param("idList") List<String> idList, @Param("requestId") long requestId) {
        return buildSqlQueryFromResource(idList, BK_CONTAINER_SUMMARY_QUERY_PATH, PARMATER_PLACE_HOLDER_INTTRA_REF_NUM);
    }

    @Override
    public String buildGetDetailSqlQuery(@Param("idList") List<String> idList, @Param("requestId") long requestId) {
        return buildSqlQueryFromResource(idList, BK_CONTAINER_DETAIL_QUERY_PATH, PARMATER_PLACE_HOLDER_INTTRA_REF_NUM);
    }

    private void addCountryOfOrigin(SQL sql, RequestParameters requestParameters) {
        addCountryFilter(sql, requestParameters, Parameter.ORIGIN_COUNTRY_ID, "br.plor_country_name", null);
    }

    private void addCountryOfDestination(SQL sql, RequestParameters requestParameters) {
        addCountryFilter(sql, requestParameters, Parameter.DESTINATION_COUNTRY_ID, "br.plod_country_name", null);
    }

    private void addPOLCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PORT_OF_LOAD_ID, "br.main_pol_city_unlocode", null);
    }

    private void addPODCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PORT_OF_DISCHARGE_ID, "br.main_pod_city_unlocode", null);
    }
}
