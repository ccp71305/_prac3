package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Set;

import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"updateTimestamp", "origin", "destination"})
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
    
    @JsonProperty(value = "updateTimestamp")
    private Date updateTimestamp;

    /**
     * search date type
     * Do not change enum type name, front end use string and mapping to enum implicitly by jersey
     **/
    public enum SearchDateType {
        ByDepartureDate, ByArrivalDate, ByCutOffDate
    }

}
