package com.inttra.mercury.selfservicereportsengine.engine.Utils;

import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.DEFAULT_PARAM_DATETIME_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.ORACLE_DB_DATETIME_FORMAT;

public class OracleSqlUtils {

    public static String buildDateClause(String columnName, DateRange dateRange) {
        DateTime endDate = new DateTime(dateRange.getEndDate());
        if(endDate.millisOfDay().get() == 0) {
            endDate = endDate.plusHours(23).plusMinutes(59).plusSeconds(59);
        }

        return String.format("%s BETWEEN %s AND %S", columnName,
                getDateStr(dateRange.getStartDate(), DEFAULT_PARAM_DATETIME_FORMAT),
                getDateStr(endDate, DEFAULT_PARAM_DATETIME_FORMAT));

    }

    private static String getDateStr(DateTime date, String dateFormat) {
        return String.format("to_date('%s', '%s')", DateTimeFormat.forPattern(dateFormat).print(date), ORACLE_DB_DATETIME_FORMAT);
    }
}
