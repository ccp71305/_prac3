package com.inttra.mercury.oceanschedules.client.external.hapagLloyd.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.Date;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlaceOfDelivery {
    private String facilityTypeCode;
    private Location location;
    private String dateTime;
}
