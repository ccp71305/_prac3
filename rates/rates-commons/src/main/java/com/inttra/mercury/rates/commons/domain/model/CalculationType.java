package com.inttra.mercury.rates.commons.domain.model;

import lombok.Getter;

@Getter
public enum CalculationType {
    UNITARY("Unitary"),
    PERCENTAGE("Percentage"),
    FIXED("Fixed"),
    TEU("Teu"),
    METRICTON("MetricTon");

    private final String description;

    CalculationType(String description) {
        this.description = description;
    }
}
