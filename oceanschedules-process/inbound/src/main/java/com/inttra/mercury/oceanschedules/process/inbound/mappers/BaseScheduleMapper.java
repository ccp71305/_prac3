package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/*
 * This class is a base class containing common mapping methods
 */
@Slf4j
abstract class BaseScheduleMapper {
    protected final ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    private List<String> warningList = new ArrayList<>();

    LocalDateTime convertInterchangeTimestamp(String datetimeString) {
        if (Strings.isNullOrEmpty(datetimeString)) {
            addWarning("Interchange date/time value is null or missing");
        } else {
            String format = DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute();
            try {
                return LocalDateTime.parse(datetimeString, DateTimeFormatter.ofPattern(format));
            } catch (DateTimeParseException e) {
                addWarning(String.format("Could not transform interchange date/time value %s using format %s", datetimeString, format));
            }
        }
        return null;
    }

    LocalDateTime convertLocationDatetime(String datetimeString) {
        if (Strings.isNullOrEmpty(datetimeString)) {
            addWarning("Location date/time value is null or missing");
            return null;
        }

        int upperLimit = Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute());
        int lowerLimit = Integer.parseInt(DateResolver.DATE_LENGTH_LOWER_LIMIT.getAttribute());
        int dateLength = datetimeString.length();
        String fixedDatetimeString;
        if ( dateLength >= upperLimit) {
            fixedDatetimeString = datetimeString.substring(0, upperLimit);
        } else if (dateLength == lowerLimit) {
            fixedDatetimeString = datetimeString.concat(DateResolver.APPEND_TIME.getAttribute());
        } else {
            addWarning(String.format("Location date/time %s has invalid length %d", datetimeString, dateLength));
            return null;
        }

        String format = DateResolver.DATE_TIME_PATTERN.getAttribute();
        try {
            return LocalDateTime.parse(fixedDatetimeString, DateTimeFormatter.ofPattern(format));
        } catch (DateTimeParseException e) {
            addWarning(String.format("Could not transform location date/time value %s using format %s", datetimeString, format));
        }

        return null;
    }

    protected void addWarning(String message) {
        warningList.add(message);
        log.warn(message);
    }

    /**
     * Get list of warnings generated during mapping inbound schedule to Canonical schedule
     * @return
     */
    public List<String> getWarningList() {
        return warningList;
    }

}
