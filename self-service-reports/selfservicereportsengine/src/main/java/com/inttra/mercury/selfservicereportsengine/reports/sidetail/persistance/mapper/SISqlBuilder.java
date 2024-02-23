package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.*;

@Slf4j
public class SISqlBuilder{
    private static final String SI_DETAIL_SQL = "templates/sql/si_detail/getsidetail.sql";
    private static final String SI_SUMMARY_SQL = "templates/sql/si_detail/getsisummary.sql";


    //    BUILD DETAILS
    public String buildQueryToGetSiDetails(@Param("originalSiIdList") List<String> idList) {
        try {
            if (idList == null || idList.isEmpty()) {
                throw new IllegalArgumentException("IDList to the query cannot be empty.");
            }
            String siDetailSql = ResourceHelper.getResourceAsString(SI_DETAIL_SQL);
            String parameterStr = idList.stream().map(osi -> String.format("'%s'", osi)).collect(Collectors.joining(", "));
            if(!siDetailSql.isEmpty() && siDetailSql != null)
                return siDetailSql.replace("$ORIGINAL_SI_ID_LIST", parameterStr);
            else
                throw new IllegalArgumentException("Parameters are empty");

        } catch (Exception ex) {
            throw new RuntimeException("Error while building GetSiDetails Sql : " + SI_DETAIL_SQL, ex);
        }
    }

//BUILD SUMMARY

    public String buildQueryToGetSiSummary(@Param("originalSiIdList") List<String> idList) {
        try {
            if (idList == null || idList.isEmpty()) {
                throw new IllegalArgumentException("IDList to the query cannot be empty.");
            }
            String siDetailSql = ResourceHelper.getResourceAsString(SI_SUMMARY_SQL);
            String parameterStr = idList.stream().map(osi -> String.format("'%s'", osi)).collect(Collectors.joining(", "));
            if(!siDetailSql.isEmpty() && siDetailSql != null)
                return siDetailSql.replace("$ORIGINAL_SI_ID_LIST", parameterStr);
            else
                throw new IllegalArgumentException("Parameters are empty");

        } catch (Exception ex) {
            throw new RuntimeException("Error while building GetSiDetails Sql : " + SI_SUMMARY_SQL, ex);
        }
    }
    //    BUILD FILTERED QUERY
    public String buildFiltredSqlQuery(RequestParameters requestParameters) {
        if (requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }
        SQL sql = new SQL() {
            {

                SELECT("distinct vesmd.original_si_id").FROM("edw.v_edw_si_management_detail vesmd");
                //getting the start and end date with the date format
                String siDateTypeParam = requestParameters.getString(Parameter.SI_DATE_TYPE);

                DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.SiCreation);
                if (startToEndRange == null || !startToEndRange.hasBoth()) {
                    throw new IllegalArgumentException("Missing start - to end date values");
                }
                if (siDateTypeParam.equals("REQUESTED_DATE")) {

                    WHERE(SqlUtils.buildDateClause("vesmd.first_revision_date", startToEndRange, REDSHIFT_DATETIME_FORMAT));

                } else if (siDateTypeParam.equals("ACK_DATE")) {

                    WHERE(SqlUtils.buildDateClause("vesmd.si_ack_datetime", startToEndRange, REDSHIFT_DATETIME_FORMAT));

                } else {

                    throw new IllegalArgumentException(String.format("%s datetype is not supported"));

                }

//                carrier ids


                if (requestParameters.getReportShortName().toString().equals("SI_MGMT_WITH_CONTAINER")) {
//                        CUSTOMER
                    //carrier IDs
                    List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
                    if (carrierIdList != null && !carrierIdList.isEmpty()) {
                        WHERE(SqlUtils.buildClause("vesmd.carrier_id", carrierIdList));
                    }
                    //add requestorID
                    List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
                    if (requestorIdList != null && !requestorIdList.isEmpty()) {
                        WHERE(SqlUtils.buildClause("vesmd.requester_id", requestorIdList));
                        log.info("Requestparameters requester Id " + requestParameters.getLongCollection(Parameter.REQUESTOR_ID).toString());

                    }
                }
                else
                {
                    boolean isReportRequestedByCarrier =  requestParameters.getRequestParameterList().stream().anyMatch( requestParameter -> "P_REQUESTOR_ACTIVITIES".equals(requestParameter.getName()) && "CARRIER".equals(requestParameter.getValue()));

                    //CARRIER
                    //requester as carrier IDs
                    if (isReportRequestedByCarrier) {
                        List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
                        if (carrierIdList != null && !carrierIdList.isEmpty()) {
                            WHERE(SqlUtils.buildClause("vesmd.carrier_id", carrierIdList));
                        }
                    } else
                    //requester as requester IDs
                    {
                        List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
                        if (carrierIdList != null && !carrierIdList.isEmpty()) {
                            WHERE(SqlUtils.buildClause("vesmd.requester_id", carrierIdList));
                        }
                    }
                }


//              Vovage and vessel

                boolean isVesselNameNotEmpty = requestParameters.getRequestParameterList().stream().anymatch(param -> param.getName().toString().equals("P_VESSEL") && !param.getValue().toString().equals("<ANY>"));
                boolean isVoyageNameNotEmpty = requestParameters.getRequestParameterList().stream().anymatch(param -> param.getName().toString().equals("P_VOYAGE") && !param.getValue().toString().equals("<ANY>"));
                if (isVesselNameNotEmpty) {
                        List<String> vessesl = new ArrayList<String>();
                        vessesl.add(requestParameters.getRequestParameterList().stream().filter(requestParameter -> requestParameter.getValue()).collect(Collectors.toList()));
                        WHERE(SqlUtils.buildClause("vesmd.main_vessel_name", vessesl));
                    }
                    if (isVoyageNameNotEmpty) {
                        List<String> vovage = new ArrayList<String>();
                        vovage.add(requestParameters.getRequestParameterList().stream().filter(requestParameter -> requestParameter.getValue()).collect(Collectors.toList()));
                        WHERE(SqlUtils.buildClause("vesmd.main_conveyance_number", vovage));
                    }

            }};

        log.info(sql.toString());
        return sql.toString();
    }


}


