package com.inttra.mercury.cam.forecast.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeeklyQuantity {
    @ValidYearAndWeek
    private Integer yearAndWeek;

    @Min(1)
    private int quantity;
}
