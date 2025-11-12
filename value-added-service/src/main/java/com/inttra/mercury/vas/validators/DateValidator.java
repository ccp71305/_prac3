package com.inttra.mercury.vas.validators;

import org.apache.commons.lang3.StringUtils;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Slf4j
public class DateValidator {

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final String DATE_VALUE_IS_INVALID = "Date value '%s' is invalid due to - %s";
    public static final String INVALID_DATE = "Date value '%s' for field '%s' is invalid due to - %s";

    public void validateDate(String date, List<String> errorMessages) {
        if (StringUtils.isNotBlank(date)) {
            try {
                LocalDate.parse(date, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                log.error("Error parsing date: {}", date, e);
                errorMessages.add(String.format(DATE_VALUE_IS_INVALID, date, e.getMessage()));
            }
        }
    }

    public void validateDate(String date, String fieldName, List<String> errorMessages) {
        if (StringUtils.isNotBlank(date)) {
            try {
                LocalDate.parse(date, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                log.error("Error parsing date: {} for field: {}", date, fieldName, e);
                errorMessages.add(String.format(INVALID_DATE, date, fieldName, e.getMessage()));
            }
        }
    }
}
