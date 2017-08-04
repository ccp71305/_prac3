package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Set;

import lombok.Builder;

/**
 * @origin {String} origin in the format of "location, subdivision, country"
 * @destination {String} destination in the format of "location, subdivision, country"
 * @originWithoutSubdivision {String} origin without subdivision ex. "location, country"
 * @destinationWithoutSubdivision {String} destination without subdivision ex. "location, country"
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(exclude = {"updateTimestamp", "origin", "destination", "originWithoutSubdivision", "destinationWithoutSubdivision"})
public class LocationSearch {
    
    /**
     * search criteria
     **/
    @JsonProperty(value = "weeksOut")
    private Integer weeksOut;

    @JsonProperty(value = "searchDate")
    private Date searchDate;

    @JsonProperty(value = "searchDateType")
    private SearchDateType searchDateType;

    @JsonProperty(value = "originPort")
    private String originPort;

    @JsonProperty(value = "destinationPort")
    private String destinationPort;

    @JsonProperty(value = "scacs")
    private Set<String> scacs;

    @JsonProperty(value = "services")
    private List<String> services;

    @JsonProperty(value = "directOnly")
    private boolean directOnly;

    @JsonProperty(value = "includeNearbyOriginPorts")
    private boolean includeNearbyOriginPorts;

    @JsonProperty(value = "includeNearbyDestinationPorts")
    private boolean includeNearbyDestinationPorts;

    /**
     * for display
     **/
    @JsonProperty(value = "origin")
    private String origin;

    @JsonProperty(value = "destination")
    private String destination;

    @JsonProperty(value = "originWithoutSubdivision")
    private String originWithoutSubdivision;

    @JsonProperty(value = "destinationWithoutSubdivision")
    private String destinationWithoutSubdivision;
    
    @JsonProperty(value = "updateTimestamp")
    private Date updateTimestamp;

}
