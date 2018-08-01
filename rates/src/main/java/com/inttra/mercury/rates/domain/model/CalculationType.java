package com.inttra.mercury.rates.domain.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CalculationType {
    @JsonProperty(value="Unitary")
    UNITARY("Unitary"),
    @JsonProperty(value="Percentage")
    PERCENTAGE("Percentage"),
    @JsonProperty(value="Fixed")
    FIXED("Fixed"),
    @JsonProperty(value="Teu")
    TEU("Teu"),
    @JsonProperty(value="MetricTon")
    METRICTON("MetricTon");

    private String description;

    CalculationType(String description) {
        this.description = description;
    }
}
