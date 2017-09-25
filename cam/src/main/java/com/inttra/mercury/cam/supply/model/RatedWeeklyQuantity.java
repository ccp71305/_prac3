package com.inttra.mercury.cam.supply.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import io.dropwizard.validation.ValidationMethod;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class RatedWeeklyQuantity {
    @NotNull
    private RateType rateType;

    @Min(1)
    private int teuQuantity;

    @NotNull
    private Integer yearAndWeek;

    private Integer portLocationId;


    @JsonIgnore
    @ValidationMethod(message = "yearAndWeek is invalid. Required format is YYYYWW, e.g. 201735")
    public boolean isYearAndWeekValid() {
        return yearAndWeek != null && YearAndWeek.isValid(yearAndWeek);
    }
}
