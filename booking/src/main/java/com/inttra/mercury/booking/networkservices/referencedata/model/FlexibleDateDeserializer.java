package com.inttra.mercury.booking.networkservices.referencedata.model;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Deserializer that handles multiple date formats for backward compatibility.
 * Existing DynamoDB records may contain dates in ISO 8601 format (e.g., "2020-12-08T18:07:00.000Z")
 * while the canonical format is "yyyy-MM-dd HH:mm:ss".
 */
public class FlexibleDateDeserializer extends JsonDeserializer<Date> {

    private static final String[] FORMATS = {
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssZ"
    };

    @Override
    public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String dateStr = p.getText().trim();

        // Handle epoch milliseconds (e.g. "1528891200000" returned by network API)
        if (dateStr.matches("\\d+")) {
            return new Date(Long.parseLong(dateStr));
        }

        for (String format : FORMATS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                sdf.setLenient(false);
                return sdf.parse(dateStr);
            } catch (ParseException e) {
                // try next format
            }
        }
        throw new IOException("Cannot parse date: \"" + dateStr
                + "\". Supported formats: epoch millis, yyyy-MM-dd HH:mm:ss, yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
    }
}
