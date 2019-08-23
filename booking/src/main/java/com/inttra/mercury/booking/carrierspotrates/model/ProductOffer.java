package com.inttra.mercury.booking.carrierspotrates.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor


public class ProductOffer {
    private long offerId;
    private String productCode;
    private String brandScac;
    private String routeCode;
    private String originRkstCode;
    private String originGeoId;
    private String originDisplayName;
    private String originCityName;
    private String originCountryName;
    private String originRegionName;
    private String originUnLocCode;
    private String destinationRkstCode;
    private String destinationGeoId;
    private String destinationDisplayName;
    private String destinationCityName;
    private String destinationCountryName;
    private String destinationRegionName;
    private String destinationUnLocCode;
    private String validFromDate;
    private String validToDate;
    private List<Container> containers;

}
