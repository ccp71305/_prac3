package com.inttra.mercury.selfservicereportsengine.reports.common.service;

import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.ResourceHelper;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import org.apache.ibatis.jdbc.SQL;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public abstract class SqlBuilder {

    public abstract String buildFilterSqlQuery(RequestParameters requestParameters, AdditionalParameters additionalParameters, long requestId);

    public String buildGetSummarySqlQuery(List<String> idList, String sqlResourcePath, String parameterPlaceHolder, long requestId) {
       String summarySql = buildSqlQueryFromResource(idList, sqlResourcePath, parameterPlaceHolder);
       return summarySql;
    }

    public String buildGetDetailSqlQuery(List<String> idList, String sqlResourcePath, String parameterPlaceHolder, long requestId) {
        String detailQuery = buildSqlQueryFromResource(idList, sqlResourcePath, parameterPlaceHolder);
        return detailQuery;
    }

    private String buildSqlQueryFromResource(List<String> idList, String sqlResourcePath, String parameterPlaceHolder) {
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
}
