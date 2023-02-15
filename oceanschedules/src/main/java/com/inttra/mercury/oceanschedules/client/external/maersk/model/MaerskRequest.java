package com.inttra.mercury.oceanschedules.client.external.maersk.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class MaerskRequest {
    private String collectionOriginUNLocationCode;
    private String collectionOriginCityName;
    private String collectionOriginCountryCode;
    private String deliveryDestinationUNLocationCode;
    private String deliveryDestinationCityName;
    private String deliveryDestinationCountryCode;
    private String vesselOperatorCarrierCode;
    private String dateRange;
}
