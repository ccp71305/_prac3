package com.inttra.mercury.selfservicereportsengine.engine.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.text.ParseException;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.*;

@Slf4j
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class DateRange {

    private DateTime startDate;
    private DateTime endDate;

    public boolean hasStartValue() {
        return this.startDate != null;
    }

    public boolean hasEndValue() {
        return this.endDate != null;
    }

    public boolean hasBoth() {
        return hasStartValue() && hasEndValue();
    }

    public boolean isEmpty() {
        return !hasStartValue() && !hasEndValue();
    }

    public int daysInRange() {
        if(hasBoth()) {
            return Days.daysBetween(endDate, startDate).getDays();
        }
        return 0;
    }
}
