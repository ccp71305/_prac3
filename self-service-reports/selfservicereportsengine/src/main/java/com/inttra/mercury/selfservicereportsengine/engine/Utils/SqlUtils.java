package com.inttra.mercury.selfservicereportsengine.engine.Utils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.MULTI_VALUE_CLAUSE_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.SINGLE_VALUE_CLAUSE_FORMAT;

public class SqlUtils {

    public static <T> String buildClause(String fieldName, List<T> valueList) {
        if(valueList == null || valueList.isEmpty()) {
            return "";
        }
        String format = valueList.size() == 1 ? SINGLE_VALUE_CLAUSE_FORMAT : MULTI_VALUE_CLAUSE_FORMAT;
        return String.format(format, fieldName, getValueStr(valueList));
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
