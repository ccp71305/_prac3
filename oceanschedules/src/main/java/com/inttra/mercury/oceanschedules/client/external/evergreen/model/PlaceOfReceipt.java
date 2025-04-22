package com.inttra.mercury.oceanschedules.client.external.evergreen.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PlaceOfReceipt {
    @JsonProperty("placeofreceiptLoc")
    private String placeofreceiptLoc;
    @JsonProperty("placeofreceiptDate")
    private String placeofreceiptDate;
    @JsonProperty("placeofreceiptType")
    private String placeofreceiptType;
}
