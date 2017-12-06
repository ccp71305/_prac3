package com.inttra.mercury.cam.core.model;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class RichAllocation {
    private final Allocation allocation;
    private final Forecast forecast;
    private final Supply supply;
}
