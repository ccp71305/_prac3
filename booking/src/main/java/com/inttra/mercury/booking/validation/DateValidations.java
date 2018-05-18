package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@NoArgsConstructor
public class DateValidations {

    private static final Logger logger = LoggerFactory.getLogger(DateValidations.class);
    private static int MAX_DATE_RANGE = 400;
    private static final String DATE_FORMAT = "dd-MMM-yyyy";

    protected boolean isValidDateValue(LocationDate locationDate) {
        LocalDateTime localDateTime = null;
        try{
            localDateTime = locationDate.toLocalDateTime();
        }
        catch (DateTimeParseException ex){
            logger.error("DateTimeParseException: {}", ex.getLocalizedMessage());
        }
        return localDateTime != null;
    }

    public boolean isValidDateValue(Date date) {
        LocalDateTime localDateTime = null;
        try{
            localDateTime = date.toLocalDateTime();
        }
        catch (DateTimeParseException ex){
            logger.error("DateTimeParseException: {}", ex.getLocalizedMessage());
        }
        return localDateTime != null;
    }

    protected boolean isDateWithinRange(LocationDate locationDate) {
        try
        {
            // Round off to date part.
            LocalDateTime locationDateTime = locationDate.toLocalDateTime().toLocalDate().atTime(0,0,0);
            return isDateWithinRange(locationDateTime);
        }
        catch (DateTimeParseException ex){
            logger.error("DateTimeParseException: {}", ex.getLocalizedMessage());
        }

        return  false;
    }

    private boolean isDateWithinRange(LocalDateTime varDateTime) {
        try {
            LocalDateTime currentLocalDateTime = LocalDate.now().atTime(0,0,0);
            return (Math.abs(ChronoUnit.DAYS.between(varDateTime, currentLocalDateTime)) <= MAX_DATE_RANGE );
        }
        catch (Exception ex) {
            logger.error("Exception: {}", ex.getLocalizedMessage());
        }
        return false;
    }

    public boolean isDateWithinRange(Date date) {
        try
        {
            return isDateWithinRange(date.toLocalDateTime());
        }
        catch (DateTimeParseException ex) {
            logger.error("DateTimeParseException: {}", ex.getLocalizedMessage());
        }

        return false;
    }

    public String getSystemDate() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT));
    }
}
