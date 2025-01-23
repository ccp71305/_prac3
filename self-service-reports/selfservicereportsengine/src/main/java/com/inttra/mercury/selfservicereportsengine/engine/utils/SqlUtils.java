package com.inttra.mercury.selfservicereportsengine.engine.utils;

import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.*;

public class SqlUtils {

    public static <T> String buildClause(String fieldName, List<T> valueList) {
        return buildClause(fieldName, valueList, null);
    }

    public static <T> String buildClause(String fieldName, List<T> valueList, String queryFormat) {
        if(valueList == null || valueList.isEmpty()) {
            return "";
        }

        if(Strings.isNullOrEmpty(queryFormat)) {
            // default query format
            queryFormat = valueList.size() == 1 ? SINGLE_VALUE_CLAUSE_FORMAT : MULTI_VALUE_CLAUSE_FORMAT;

        }
        return !Strings.isNullOrEmpty(fieldName) ? String.format(queryFormat, fieldName, getValueStr(valueList)) :
                String.format(queryFormat, getValueStr(valueList));
    }

    private static <T> String getValueStr(List<T> valueList) {
        List<String> tempValues = valueList.stream().map(val -> val.toString())
                .filter(Objects::nonNull).collect(Collectors.toList());
       if(valueList.get(0) instanceof String) {
           tempValues = tempValues.stream().map(val -> String.format("'%s'", val)).collect(Collectors.toList());
       }
       return String.join(", ", tempValues);
    }

    public static String buildDateClause(String columnName, DateRange dateRange, String dateFormat) {
        DateTime endDate = new DateTime(dateRange.getEndDate());
        if(endDate.millisOfDay().get() == 0) {
            endDate = endDate.plusHours(23).plusMinutes(59).plusSeconds(59);
        }

        return String.format("%s BETWEEN %s AND %S", columnName,
                getDateStr(dateRange.getStartDate(), dateFormat),
                getDateStr(endDate, dateFormat));

    }
    public static String buildDateClauseIWH(String columnName, DateRange dateRange, String dateFormat) {
        DateTime endDate = new DateTime(dateRange.getEndDate());
        if(endDate.millisOfDay().get() == 0) {
            endDate = endDate.plusHours(23).plusMinutes(59).plusSeconds(59);
        }

        return String.format("%s BETWEEN TO_TIMESTAMP(%s, 'YYYY-MM-DD HH24:MI:SS.FF3') AND TO_TIMESTAMP(%S, 'YYYY-MM-DD HH24:MI:SS.FF3')", columnName,
                getDateStr(dateRange.getStartDate(), dateFormat),
                getDateStr(endDate, dateFormat));

    }


    private static String getDateStr(DateTime date, String dateFormat) {
        return String.format("'%s'", DateTimeFormat.forPattern(dateFormat).print(date));
    }

    public static List<String> getUnlocCodesForIds(List<Long> locationIdList, List<LocationCode> locationCodeList) {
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
