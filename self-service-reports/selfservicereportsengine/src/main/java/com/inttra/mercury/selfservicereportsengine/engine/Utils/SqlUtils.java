package com.inttra.mercury.selfservicereportsengine.engine.Utils;

import com.google.common.base.Strings;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.MULTI_VALUE_CLAUSE_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.SINGLE_VALUE_CLAUSE_FORMAT;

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
}
