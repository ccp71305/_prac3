package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.oracle;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.OracleSqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.util.ResourceHelper;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;




@Slf4j
public class SIDetailIIWHSQLBuilder {
    private static final String SI_IWH_DETAIL_SQL = "templates/sql/si_detail/oracle/getiwhsidetail.sql";
    private static final String SI_IWH_SUMMARY_SQL = "templates/sql/si_detail/oracle/getiwhsisummary.sql";
    private static final String SI_IWH_DASHBOARD_SQL = "templates/sql/si_detail/oracle/sidashboard.sql";
    private static final String SI_IWH_DASHBOARD_CARRIER_SQL = "templates/sql/si_detail/oracle/carriersidashboard.sql";
    private static final String REQUESTOR_FILTER_CLAUSE = " exists (select 1 from IWH.si_company sco where sco.REVISION_ID = si.REVISION_ID and sco.ES_COMPANY_ID in (%s))";


    //    BUILD DETAILS
    public String buildQueryToGetIWHSiDetails(@Param("originalSiIdList") List<String> idList) {
        return getSIIWHDetails(idList, SI_IWH_DETAIL_SQL);
    }

    @NotNull
    private String getSIIWHDetails(@Param("originalSiIdList") List<String> idList, String siDetailSql2) {
        String query = null;
        try {
            if (idList == null || idList.isEmpty()) {
                throw new IllegalArgumentException("IDList to the query cannot be empty.");
            }
            String siDetailSql = ResourceHelper.getResourceAsString(siDetailSql2);
            String parameterStr = idList.stream().map(osi -> String.format("'%s'", osi)).collect(Collectors.joining(", "));

            if (siDetailSql.isEmpty()) {
                throw new IllegalArgumentException("Query cannot be empty");
            }
            query = siDetailSql.replace("$ORIGINAL_SI_ID_LIST", parameterStr);
            log.info("SQL Query SI DETAILS: {}", query);
            return query;

        } catch (Exception ex) {
            throw new RuntimeException("Error while building GetSiDetails Sql : " + siDetailSql2, ex);
        }
    }

    @NotNull
    private String getSIIWHDashboardDetails(String whereClause, String siDetailSql2) {
        try {
            String siDetailSql = ResourceHelper.getResourceAsString(siDetailSql2);

            if(!siDetailSql.isEmpty())
                return siDetailSql.replace("$CONDITION", whereClause);
            else
                throw new IllegalArgumentException("Parameters are empty");

        } catch (Exception ex) {
            throw new RuntimeException("Error while building SIDashboard Sql : " + siDetailSql2, ex);
        }
    }

    //BUILD SUMMARY
    public String buildQueryToGetIWHSiSummary(@Param("originalSiIdList") List<String> idList) {
        return getSIIWHDetails(idList, SI_IWH_SUMMARY_SQL);
    }

    //    BUILD SI-DASHBOARD
    @NotNull
    public String buildQueryToGetIWHSiDashBoard(String  whereClause) {
        return getSIIWHDashboardDetails(whereClause, SI_IWH_DASHBOARD_SQL);
    }

    // BUILD Carrier-SI_DASHBOARD
    @NotNull
    public String buildQueryToGetIWHSiDashBoardForCarrier(String whereClause) {
        return getSIIWHDashboardDetails(whereClause, SI_IWH_DASHBOARD_CARRIER_SQL);
    }

    //    BUILD FILTERED QUERY
    public String buildFiltredSqlQuery(RequestParameters requestParameters) {
//        log.info(String.format("RequestParameters = %s ",requestParameters));
        if (requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }
        SQL sql = new SQL() {
            {

                SELECT("distinct si.ORIGINAL_SI_ID").FROM("iwh.si si");
                //getting the start and end date with the date format
                String siDateTypeParam = requestParameters.getString(Parameter.SI_DATE_TYPE);



                DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.SiCreation);
                if (startToEndRange == null || !startToEndRange.hasBoth()) {
                    throw new IllegalArgumentException("Missing start - to end date values");
                }
                if (siDateTypeParam.equals("REQUESTED_DATE")) {

                    WHERE(OracleSqlUtils.buildDateClause("si.REVISION_DATE", startToEndRange));

                } else if (siDateTypeParam.equals("ACK_DATE")) {

                    WHERE(OracleSqlUtils.buildDateClause("si.ACKNOWLEDGEMENT_DATE", startToEndRange));

                } else {

                    throw new IllegalArgumentException("%s datetype is not supported");

                }

//                carrier ids


                if (requestParameters.getReportShortName().equals("SI_MGMT_WITH_CONTAINER")) {
//                        CUSTOMER
                    //carrier IDs
                    List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
                    if (carrierIdList != null && !carrierIdList.isEmpty()) {
                        WHERE(SqlUtils.buildClause("si.CARRIER_COMPANY_ID", carrierIdList));
                    }
                    //add requestorID
                    List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
                    if (requestorIdList != null && !requestorIdList.isEmpty()) {
                        WHERE(SqlUtils.buildClause(null, requestorIdList,REQUESTOR_FILTER_CLAUSE));
                        log.info("Requestparameters requester Id " + requestParameters.getLongCollection(Parameter.REQUESTOR_ID).toString());

                    }
                } else {
                    boolean isReportRequestedByCarrier = requestParameters.getRequestParameterList().stream().anyMatch(requestParameter -> "P_REQUESTOR_ACTIVITIES".equals(requestParameter.getName()) && "CARRIER".equals(requestParameter.getValue()));

                    //CARRIER
                    //requester as carrier IDs
                    List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
                    if (isReportRequestedByCarrier) {
                        if (carrierIdList != null && !carrierIdList.isEmpty()) {
                            WHERE(SqlUtils.buildClause("si.CARRIER_COMPANY_ID", carrierIdList));
                        }
                    } else
                    //requester as requester IDs
                    {
                        if (carrierIdList != null && !carrierIdList.isEmpty()) {
                            WHERE(SqlUtils.buildClause("si.REQUESTOR_COMPANY_ID", carrierIdList));
                        }
                    }
                }


//              Vovage and vessel

                boolean isVesselNameNotEmpty = requestParameters.getRequestParameterList().stream().anyMatch(param -> "P_VESSEL".equals(param.getName()) && !"<ANY>".equals(param.getValue()));
                boolean isVoyageNameNotEmpty = requestParameters.getRequestParameterList().stream().anyMatch(param -> "P_VOYAGE".equals(param.getName()) && !"<ANY>".equals(param.getValue()));
                if (isVesselNameNotEmpty) {
                    List<String> vessesl = new ArrayList<>();
                    vessesl.add(requestParameters.getRequestParameterList().stream().filter(parameter -> "P_VESSEL".equals(parameter.getName()) && !"<ANY>".equals(parameter.getValue())).map(RequestParameter::getValue).findFirst().orElse(""));
                    WHERE(SqlUtils.buildClause("si.MAIN_TRANSPORT_NAME", vessesl));
                }
                if (isVoyageNameNotEmpty) {
                    List<String> vovage = new ArrayList<>();
                    vovage.add(requestParameters.getRequestParameterList().stream().filter(parameter -> "P_VOYAGE".equals(parameter.getName()) && !"<ANY>".equals(parameter.getValue())).map(RequestParameter::getValue).findFirst().orElse(""));
                    WHERE(SqlUtils.buildClause("si.MAIN_CONVEYANCE_NUMBER", vovage));
                }

            }
        };
        log.info(String.format("sql output = %s ",sql));
        return sql.toString();
    }

}
