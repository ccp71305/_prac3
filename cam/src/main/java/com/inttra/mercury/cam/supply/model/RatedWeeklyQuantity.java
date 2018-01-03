package com.inttra.mercury.cam.supply.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RatedWeeklyQuantity {
    @NotNull
    private RateType rateType;

    @ContainerQuantity
    private int teuQuantity;

    @ValidYearAndWeek
    private Integer yearAndWeek;

    private Integer portLocationId;
}
