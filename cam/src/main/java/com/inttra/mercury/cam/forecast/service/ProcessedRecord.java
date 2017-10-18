package com.inttra.mercury.cam.forecast.service;

import com.inttra.mercury.cam.forecast.model.MultiForecast;
import lombok.Data;

import java.util.Collections;
import java.util.List;

@Data
class ProcessedRecord {

    private final Integer rowIndex;

    private MultiForecast multiForecast;

    private List<String> errors = Collections.emptyList();

    public boolean isValid() {
        return errors.isEmpty();
    }

    public ProcessedRecord(Integer rowIndex, MultiForecast multiForecast) {
        this.rowIndex = rowIndex;
        this.multiForecast = multiForecast;
    }

    public ProcessedRecord(Integer rowIndex, List<String> errors) {
        this.rowIndex = rowIndex;
        this.errors = errors;
    }
}