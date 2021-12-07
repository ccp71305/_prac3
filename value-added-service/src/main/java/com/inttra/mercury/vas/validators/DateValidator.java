package com.inttra.mercury.vas.validators;

import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class DateValidator {

    public final static DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String DATE_VALUE_IS_INVALID = "Date value '%s' is invalid due to - %s";
    private static final String INVALID_DATE = "Date value '%s' for field '%s' is invalid due to - %s";
    private static final String PAST_DATE = "Date value '%s' for field '%s' cannot be in past";




    public void validateDate(String date, List<String> errorMessages) {
        if (StringUtils.isNotBlank(date)) {
            try {
                LocalDate.parse(date, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                errorMessages.add(String.format(DATE_VALUE_IS_INVALID, date, e.getMessage()));
            }
        }
    }

    public void validateDate(String date, String fieldName, List<String> errorMessages) {
        if (StringUtils.isNotBlank(date)) {
            try {
                LocalDate localDate = LocalDate.parse(date, DATE_FORMAT);
                if (null != localDate && localDate.isBefore(LocalDate.now())) {
                    errorMessages.add(String.format(PAST_DATE, date, fieldName));
                }
            } catch (DateTimeParseException e) {
                errorMessages.add(String.format(INVALID_DATE, date, fieldName, e.getMessage()));
            }
        }
    }
}
