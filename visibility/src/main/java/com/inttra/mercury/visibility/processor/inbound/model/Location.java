package com.inttra.mercury.visibility.processor.inbound.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Location {
    private Identifier locationIdentifier;
    private String locationName;
    private String locationType;
    private String countryCode;
    private List<Date> locationDates;
}
