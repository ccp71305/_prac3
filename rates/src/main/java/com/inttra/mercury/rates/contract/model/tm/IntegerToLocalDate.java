package com.inttra.mercury.rates.contract.model.tm;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Convenience method for converting an Integer value into a LocalDate
 */
public interface IntegerToLocalDate {
    DateTimeFormatter yyyyYMdd_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Convert an Integer into a LocalDate
     * @param dateValueAsInteger Integer in the format of YYYYMMDD
     * @return Null if value is 0 or null, otherwise LocalDate
     * @throws java.time.DateTimeException - if the Integer cannot be parsed
     */
    default LocalDate integerToLocalDate(Integer dateValueAsInteger) {
        if (dateValueAsInteger == null || dateValueAsInteger.equals(0)) {
            return null;
        }
        return LocalDate.parse(dateValueAsInteger.toString(), yyyyYMdd_FORMAT);
    }

}
