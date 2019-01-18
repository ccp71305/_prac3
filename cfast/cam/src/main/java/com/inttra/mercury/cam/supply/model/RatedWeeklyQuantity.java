package com.inttra.mercury.cam.supply.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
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
