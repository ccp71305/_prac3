package com.inttra.mercury.oceanschedules.collector.client.external.maersk.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScheduleFacilities {
    private Location collectionOrigin;
    private Location deliveryDestination;
}
