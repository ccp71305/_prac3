package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public enum TransportMode {
    SEA,
    AIR,
    RAIL,
    ROAD,
    INLAND_WATERWAY,
    MULTIMODAL
}
