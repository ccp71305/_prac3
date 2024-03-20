package com.inttra.mercury.txtracking.report;

import com.google.inject.Singleton;

import jakarta.ws.rs.core.MultivaluedMap;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;

@Singleton
public class PreviousDayStartDateTimeTokenResolver implements TokenResolver {

    @Override
    public String getToken() {
        return "[previous_day_start_date_time]";
    }

    @Override
    public void resolveToken(MultivaluedMap<String, String> params) {
        for (String key : params.keySet()) {
            String value = params.getFirst(key);
            if (getToken().equals(value)) {
                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                final Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DATE, -1);
                params.put(key, Collections.singletonList(dateFormat.format(cal.getTime()) + " 00:00:00.00"));
            }
        }
    }
}
