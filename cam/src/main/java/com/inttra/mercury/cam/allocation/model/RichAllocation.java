package com.inttra.mercury.cam.allocation.model;

import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@AllArgsConstructor
@Data
public class RichAllocation {
    private final Allocation allocation;
    private final Forecast forecast;
    private final Supply supply;
}
