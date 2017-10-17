package com.inttra.mercury.cam.forecast.service;

import com.inttra.mercury.cam.forecast.model.MultiForecast;
import lombok.Data;

import java.util.Collections;
import java.util.List;

@Data
class ProcessedMultiforecast {

    private final Integer rowIndex;

    private final MultiForecast multiForecast;

    private List<String> errors = Collections.emptyList();

    public boolean isValid() {
        return errors.isEmpty();
    }
}