package com.inttra.mercury.cam.forecast.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeeklyQuantity {

    public static final int MIN_VALUE = 1;
    public static final int MAX_VALUE = 9999;

    @ValidYearAndWeek
    private Integer yearAndWeek;

    @Min(value = MIN_VALUE, message = ErrorMessages.CONTAINER_QUANTITY_INVALID)
    @Max(value = MAX_VALUE, message = ErrorMessages.CONTAINER_QUANTITY_INVALID)
    private int quantity;
}
