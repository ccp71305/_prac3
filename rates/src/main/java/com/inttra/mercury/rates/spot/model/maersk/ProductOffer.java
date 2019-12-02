package com.inttra.mercury.rates.spot.model.maersk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductOffer {
    @JsonProperty
    private long offerId;

    @JsonProperty
    private String productCode;

    @JsonProperty
    private String brandScac;

    @JsonProperty
    private String routeCode;

    @JsonProperty
    private String originRkstCode;

    @JsonProperty
    private String originGeoId;

    @JsonProperty
    private String originDisplayName;

    @JsonProperty
    private String originCityName;

    @JsonProperty
    private String originCountryName;

    @JsonProperty
    private String originRegionName;

    @JsonProperty
    private String originUnLocCode;

    @JsonProperty
    private String destinationRkstCode;

    @JsonProperty
    private String destinationGeoId;

    @JsonProperty
    private String destinationDisplayName;

    @JsonProperty
    private String destinationCityName;

    @JsonProperty
    private String destinationCountryName;

    @JsonProperty
    private String destinationRegionName;

    @JsonProperty
    private String destinationUnLocCode;

    // "yyyy-MM-dd" format
    @JsonProperty
    private String validFromDate;

    // "yyyy-MM-dd" format
    @JsonProperty
    private String validToDate;

    @JsonProperty
    private List<Container> containers;
}

