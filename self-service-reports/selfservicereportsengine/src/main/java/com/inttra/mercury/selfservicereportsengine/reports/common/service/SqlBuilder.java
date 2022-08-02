package com.inttra.mercury.selfservicereportsengine.reports.common.service;

import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.util.ResourceHelper;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public abstract class SqlBuilder {

    public abstract String buildFilterSqlQuery(RequestParameters requestParameters, AdditionalParameters additionalParameters, long requestId);

    public abstract String buildGetSummarySqlQuery(List<String> idList, long requestId);

    public abstract String buildGetDetailSqlQuery(List<String> idList, long requestId);

    public static String buildSqlQueryFromResource(List<String> idList, String sqlResourcePath, String parameterPlaceHolder) {
        try {
            if(idList == null || idList.isEmpty()) {
                throw new IllegalArgumentException("IDList to the query cannot be empty.");
            }
            String sqlQuery = ResourceHelper.getResourceAsString(sqlResourcePath);
            String parameterStr = idList.stream().map(ir -> String.format("'%s'", ir)).collect(Collectors.joining(", "));
            return sqlQuery.replace(parameterPlaceHolder, parameterStr);
        }catch (Exception ex) {
            throw new RuntimeException("Error while building query from resource: " + sqlResourcePath, ex);
        }
    }


    protected void addLocationFilter(SQL sql,
                                   RequestParameters requestParameters,
                                   List<LocationCode> locationCodeList,
                                   String parameterName,
                                   String columnName,
                                   String clauseFormat) {
        List<Long> locationIdList = requestParameters.getLongCollection(parameterName);
        List<String> unlocCodeList = getUnlocCodesForIds(locationIdList, locationCodeList);
        if(unlocCodeList != null && !unlocCodeList.isEmpty()) {
            sql.WHERE(SqlUtils.buildClause(columnName, unlocCodeList, clauseFormat));
        }
    }

    protected void addPartyClause(SQL sql, RequestParameters requestParameters, String partyKey, String partyColumnName, String filterClause) {
        List<Long> partyIdList = requestParameters.getLongCollection(partyKey);
        if(partyIdList != null && !partyIdList.isEmpty()) {
            sql.WHERE(SqlUtils.buildClause(partyColumnName, partyIdList, filterClause));
        }
    }

    protected void addCountryFilter(SQL sql,
                                     RequestParameters requestParameters,
                                     String parameterName,
                                     String columnName,
                                     String clauseFormat) {

        // Country Name are stored directly as the parameter value
        List<String> countryValueList = requestParameters.getStringCollection(parameterName);
        if(countryValueList != null && !countryValueList.isEmpty()) {
            sql.WHERE(SqlUtils.buildClause(columnName, countryValueList, clauseFormat));
        }
    }

    private static List<String> getUnlocCodesForIds(List<Long> locationIdList, List<LocationCode> locationCodeList) {
        if(locationIdList != null && !locationCodeList.isEmpty()) {
            return locationIdList.stream().map(locationId ->
                    locationCodeList.stream().filter(locationCode -> locationId.equals(locationCode.getGeographyAreaId()))
                            .map(LocationCode::getUnlocCode).findFirst().orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    /**
     * Generic method. Can be used where parameters need to be replaced in a query
     * @param sqlResourcePath
     * @param params
     * @return
     */
    public static String buildSqlQueryFromParams(String sqlResourcePath, Map<String, Object> params) {
        try {
            String sqlQuery = ResourceHelper.getResourceAsString(sqlResourcePath);
            for (Map.Entry<String,Object> entry:params.entrySet()){
                //for in-clause
                if(entry.getValue() instanceof List){
                    List<String> idList = (List<String>) entry.getValue();
                    String param = "";
                    if(entry.getKey().toUpperCase().contains("STRING")||entry.getKey().toUpperCase().contains("DATE")){

                         param = idList.stream()
                                .map(s -> StringUtils.wrap(s, "'"))
                                .collect(Collectors.joining(", "));
                    }else{
                         param = String.join(",",idList);
                    }
                    sqlQuery = sqlQuery.replace(entry.getKey(), param);
                }else {
                    //for others
                    sqlQuery = sqlQuery.replace(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
            return sqlQuery;
        }catch (Exception ex) {
            throw new RuntimeException("Error while building query from resource: " + sqlResourcePath, ex);
        }
    }

}
