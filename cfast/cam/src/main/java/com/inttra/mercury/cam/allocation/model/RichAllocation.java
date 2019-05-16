package com.inttra.mercury.cam.allocation.model;

import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class RichAllocation {
    private Allocation allocation;
    private Forecast forecast;
    private Supply supply;
}
