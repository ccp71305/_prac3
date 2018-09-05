package com.inttra.mercury.cam.forecast.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeeklyQuantity {
    @ValidYearAndWeek
    private Integer yearAndWeek;

    @ContainerQuantity
    private int quantity;
}
