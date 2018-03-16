package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/*
 * This class is a bse class containing common mapping methods
 * TODO: include generic types so that more methods can be common
 */
abstract class BaseScheduleMapper {
    final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
          .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
          .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);


    LocalDateTime convertInterchangeTimestamp(String datetimeString) {
        if (Strings.isNullOrEmpty(datetimeString)) {
            // TODO log warning
        } else {
            try {
                return LocalDateTime.parse(datetimeString, DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute()));
            } catch (DateTimeParseException e) {
                // TODO log warning
            }
        }
        return null;
    }


    LocalDateTime convertLocationDatetime(String datetimeString) {
        if (Strings.isNullOrEmpty(datetimeString)) {
            //TODO Log Warning
            return null;
        }

        int upperLimit = Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute());
        int lowerLimit = Integer.parseInt(DateResolver.DATE_LENGTH_LOWER_LIMIT.getAttribute());
        String fixedDatetimeString;
        if (datetimeString.length() >= upperLimit) {
            fixedDatetimeString = datetimeString.substring(0, upperLimit);
        } else if (datetimeString.length() == lowerLimit) {
            fixedDatetimeString = datetimeString.concat(DateResolver.APPEND_TIME.getAttribute());
        } else {
            //TODO Log Warning
            return null;
        }

        try {
            return LocalDateTime.parse(fixedDatetimeString, DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute()));
        } catch (DateTimeParseException e) {
            //TODO Log Warning
        }

        return null;
    }

}
