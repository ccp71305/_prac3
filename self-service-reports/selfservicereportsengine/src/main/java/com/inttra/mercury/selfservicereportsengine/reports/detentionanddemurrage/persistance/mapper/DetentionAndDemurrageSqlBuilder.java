package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.reports.common.service.SqlBuilder;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;

import java.io.IOException;
import java.util.List;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REDSHIFT_DATETIME_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_LOG_FORMAT;


@Slf4j
public class DetentionAndDemurrageSqlBuilder extends SqlBuilder{

    private static final String REQUESTOR_FILTER_CLAUSE = " exists (select 1 from edw.v_edw_booking_report_party brp where brp.inttra_reference = cr.inttra_reference and brp.company_id in (%s))";

    private static final String DEMURRAGE_FIELD_PATH = "templates/sql/detention_demurrage/demurrage_fields.txt";

    private static final String DETENTION_FIELD_PATH = "templates/sql/detention_demurrage/detention_fields.txt";

    public String buildDnDSqlQuery(RequestParameters requestParameters, List<LocationCode> locationCodes,long requestId,boolean isDemurrage) throws IOException {

           if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
                throw new IllegalArgumentException("Request Parameters cannot be empty.");
            }

            SQL filterSql = new SQL() {{
                String fields = "*";//fallback
                if(isDemurrage) {
                    //demurrage field names to be added in select clause
                     fields = ResourceHelper.getResourceAsString(DEMURRAGE_FIELD_PATH);
                }else{
                    //detention field names to be added in select clause
                    fields = ResourceHelper.getResourceAsString(DETENTION_FIELD_PATH);
                }
                //common select from clause with category specific fields
                SELECT(fields).FROM("edw.EDW_DND_CONTAINER_REPORT cr");

                //Add Event Date Range
                DateRange eventDateRange = requestParameters.getDateRange(DateRangeName.StartToEnd);
                if(eventDateRange == null || !eventDateRange.hasBoth()) {
                    throw new IllegalArgumentException("Missing Range date values");
                }

                //for demurrage either vessel unload or vessel arrive date can be considered as start event date
                //vessel unload takes priority
                if(isDemurrage) {
                    WHERE(SqlUtils.buildDateClause("COALESCE(cr.vessel_unload_event_date,cr.vsl_arrive_event_date)", eventDateRange, REDSHIFT_DATETIME_FORMAT));
                    WHERE("is_demurrage = 'Y'");
                }else{
                    //for detention date out full is the start event
                    WHERE(SqlUtils.buildDateClause("cr.gate_out_full_event_date", eventDateRange, REDSHIFT_DATETIME_FORMAT));
                    WHERE("is_detention = 'Y'");
                }

                // add CarrierID
                List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
                if(carrierIdList != null && !carrierIdList.isEmpty()) {
                    WHERE(SqlUtils.buildClause("cr.carrier_id", carrierIdList));
                }

                // Add requestor Clause
                addPartyClause(this, requestParameters, Parameter.REQUESTOR_ID, null, REQUESTOR_FILTER_CLAUSE);

                // Add Booker Party
                addPartyClause(this, requestParameters, Parameter.PARTNER_ID, "cr.booker_id", null);

                // add location filters
                addCountryOfOrigin(this, requestParameters);
                addCountryOfDestination(this, requestParameters);
                addPOLCondition(this, requestParameters, locationCodes);
                addPODCondition(this, requestParameters, locationCodes);

            }};
            log.info(String.format(REQUEST_LOG_FORMAT, requestId, "Filter Query for : "+(isDemurrage?"Demurrage":"Detention")+" details" + filterSql.toString()));
            return filterSql.toString();
        }

    @Override
    public String buildFilterSqlQuery(RequestParameters requestParameters, AdditionalParameters additionalParameters, long requestId) {
        return null;
    }

    @Override
    public String buildGetSummarySqlQuery(List<String> idList, long requestId) {
        return null;
    }

    @Override
    public String buildGetDetailSqlQuery(List<String> idList, long requestId) {
        return null;
    }

    protected void addPartyClause(SQL sql, RequestParameters requestParameters, String partyKey, String partyColumnName, String filterClause) {
        List<Long> partyIdList = requestParameters.getLongCollection(partyKey);
        if(partyIdList != null && !partyIdList.isEmpty()) {
            sql.WHERE(SqlUtils.buildClause(partyColumnName, partyIdList, filterClause));
        }
    }

    private void addCountryOfOrigin(SQL sql, RequestParameters requestParameters) {
        addCountryFilter(sql, requestParameters, Parameter.ORIGIN_COUNTRY_ID, "cr.plor_country_name", null);
    }

    private void addCountryOfDestination(SQL sql, RequestParameters requestParameters) {
        addCountryFilter(sql, requestParameters, Parameter.DESTINATION_COUNTRY_ID, "cr.plod_country_name", null);
    }

    private void addPOLCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PORT_OF_LOAD_ID, "cr.main_pol_city_unlocode", null);
    }

    private void addPODCondition(SQL sql, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        addLocationFilter(sql, requestParameters, locationCodeList, Parameter.PORT_OF_DISCHARGE_ID, "cr.main_pod_city_unlocode", null);
    }


}
