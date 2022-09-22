package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.reports.common.service.SqlBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_LOG_FORMAT;

@Slf4j
public abstract class DetentionAndDemurrageSqlBuilder extends SqlBuilder{

    private static final String REQUESTOR_FILTER_CLAUSE = " exists (select 1 from edw.v_edw_booking_report_party brp where brp.inttra_reference = br.inttra_reference and brp.company_id in (%s))";

    private static final String DnD_QUERY_PATH = "templates/sql/detention_demurrage/detention_demurrage.sql";

    public String buildDnDSqlQuery(RequestParameters requestParameters, List<LocationCode> locationCodeList,long requestId) {
            if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
                throw new IllegalArgumentException("Request Parameters cannot be empty.");
            }

            SQL filterSql = new SQL() {{

                SELECT("distinct br.inttra_reference").FROM("edw.v_edw_booking_report br");

                //Add Event Date Range
                DateRange eventDateRange = requestParameters.getDateRange(DateRangeName.StartToEnd);
                if(eventDateRange == null || !eventDateRange.hasBoth()) {
                    throw new IllegalArgumentException("Missing Range date values");
                }

                // Add requestor Clause
                addPartyClause(this, requestParameters, Parameter.REQUESTOR_ID, null, REQUESTOR_FILTER_CLAUSE);

                // Add Booker Party
                addPartyClause(this, requestParameters, Parameter.PARTNER_ID, "br.booker_id", null);

                // add location filter
                addCountryOfOrigin(this, requestParameters);
                addCountryOfDestination(this, requestParameters);
                addPOLCondition(this, requestParameters, locationCodeList);
                addPODCondition(this, requestParameters, locationCodeList);
                ORDER_BY("br.inttra_reference");


            }};
            log.info(String.format(REQUEST_LOG_FORMAT, requestId, "Filter Query: " + filterSql.toString()));
            return filterSql.toString();
        }

    protected void addPartyClause(SQL sql, RequestParameters requestParameters, String partyKey, String partyColumnName, String filterClause) {
        List<Long> partyIdList = requestParameters.getLongCollection(partyKey);
        if(partyIdList != null && !partyIdList.isEmpty()) {
            sql.WHERE(SqlUtils.buildClause(partyColumnName, partyIdList, filterClause));
        }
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
