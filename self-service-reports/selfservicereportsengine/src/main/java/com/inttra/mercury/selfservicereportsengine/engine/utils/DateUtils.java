package com.inttra.mercury.selfservicereportsengine.engine.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtils {

    public static String convertDateFormat(String fromPattern,String toPattern,String dateStr) {

        SimpleDateFormat from = new SimpleDateFormat(fromPattern);
        SimpleDateFormat to = new SimpleDateFormat(toPattern);
        Date date;
        try {
            date = from.parse(dateStr);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        return to.format(date);
    }

    public static String convertDateFormat(String toPattern,Date date) {
        SimpleDateFormat to = new SimpleDateFormat(toPattern);
        return to.format(date);
    }
}
