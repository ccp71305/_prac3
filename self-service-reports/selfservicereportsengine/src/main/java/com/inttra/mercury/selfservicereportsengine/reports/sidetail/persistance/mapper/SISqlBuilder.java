package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.util.ResourceHelper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARAM_VALUE_OCEAN_END_DATE;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARAM_VALUE_OCEAN_START_DATE;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REDSHIFT_DATETIME_FORMAT;



public class SISqlBuilder {
    private static final String POL_ETD_COLUMN_NAME = "vesmd.first_revision_date";
    private static final String POD_ETA_COLUMN_NAME = "vesmd.revision_date";

    private static final String REQUESTOR_FILTER_CLAUSE = " exists (select 1 from edw.v_edw_si_management_detail vesmd where brp.inttra_reference = vesmd.inttra_reference and brp.company_id in (%s))";

    private static final String SI_DETAIL_SQL = "templates/sql/si_detail/getsidetail.sql";
    
    public String buildQueryToGetSiDetails(@Param("OriginalSiIdList") List<String> idList) {
        try {
            if (idList == null || idList.isEmpty()) {
                throw new IllegalArgumentException("IDList to the query cannot be empty.");
            }
            String siDetailSql = ResourceHelper.getResourceAsString(SI_DETAIL_SQL);
            String parameterStr = idList.stream().map(osi -> String.format("'%s'", osi)).collect(Collectors.joining(", "));
            return siDetailSql.replace("$ORIGINAL_SI_ID_LIST", parameterStr);
        } catch (Exception ex) {
            throw new RuntimeException("Error while building GetBookingDetails Sql : " + SI_DETAIL_SQL, ex);
        }
    }

    public String buildFiltredSqlQuery(RequestParameters requestParameters) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }
        SQL sql = new SQL() {
            {

                SELECT("distinct vesmd.original_si_id").FROM("edw.v_edw_si_management_detail vesmd");

                //getting the start and end date with the date format
                String siDateTypeParam = requestParameters.getString(Parameter.SI_DATE_TYPE);
                DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.StartToEnd);
                if (startToEndRange == null || !startToEndRange.hasBoth()) {
                    throw new IllegalArgumentException("Missing start - to end date values");
                }

                WHERE(SqlUtils.buildDateClause(getSIDateTypeColumnName(siDateTypeParam), startToEndRange, REDSHIFT_DATETIME_FORMAT));

                //add si creation date range
                DateRange siCreationDateRange = requestParameters.getDateRange(DateRangeName.SiCreation);
                if (siCreationDateRange == null || !siCreationDateRange.hasBoth()) {
                    throw new IllegalArgumentException("Missing SI Creation date values");
                }
                WHERE(SqlUtils.buildDateClause("vesmd.first_revision_date", siCreationDateRange, REDSHIFT_DATETIME_FORMAT));

                //carrier IDs
                List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
                if (carrierIdList != null && !carrierIdList.isEmpty()) {
                    WHERE(SqlUtils.buildClause("vesmd.carrier_id", carrierIdList));
                }

                //add requestorID
                List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
                if(requestorIdList != null && !requestorIdList.isEmpty()) {
                    WHERE(SqlUtils.buildClause(null, requestorIdList, REQUESTOR_FILTER_CLAUSE));
                }

            }
        };
        return sql.toString();
    }
    private String getSIDateTypeColumnName(String value) {
        switch (value.toUpperCase()) {
            case PARAM_VALUE_OCEAN_START_DATE:
                return POL_ETD_COLUMN_NAME;

            case PARAM_VALUE_OCEAN_END_DATE:
                return POD_ETA_COLUMN_NAME;

            default:
                throw new IllegalArgumentException(String.format("%s datetype is not supported", value));
        }
    }

}
