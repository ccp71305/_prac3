package com.inttra.mercury.cam.forecast.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WeeklyQuantity {
    private int yearAndWeek;

    @Min(1)
    private int quantity;

    @JsonIgnore
    @ValidationMethod(message = "yearAndWeek is invalid. Required format is YYYYWW, e.g. 201735")
    public boolean isYearAndWeekValid() {
        return YearAndWeek.isValid(yearAndWeek);
    }
}
