package com.inttra.mercury.oceanschedules.persistence.userData.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * {@link LocationSearch#origin} {String} origin in the format of "location, subdivision, country"<br/>
 * {@link LocationSearch#destination} {String} destination in the format of "location, subdivision, country"<br/>
 * {@link LocationSearch#originWithoutSubdivision} {String} origin without subdivision ex. "location, country<br/>
 * {@link LocationSearch#destinationWithoutSubdivision} {String} destination without subdivision ex. "location, country"<br/>
 *
 * <p>JsonIgnoreProperties annotation will ignore any non declared property in JSON.
 * Very useful when you are adding new property and want it to be compatible with old JSON.
 * More info at Jackson's website. https://github.com/FasterXML/jackson-annotations</p>
 *
 * <p>EqualsAndHashCode annotation will compile your code with hashcode and equals method using Lambok plugin. More info
 * can be found in Lambok website. https://projectlombok.org/features/EqualsAndHashCode
 * LocationSearch should exclude all the properties just for display and using the properties that are part of search
 * criteria as the key of hashcode and equals method.</p>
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
    // TODO: Remove origin once confirmed it is no longer needed
    @JsonProperty(value = "origin")
    private String origin;

    // TODO: Remove destination once confirmed it is no longer needed
    @JsonProperty(value = "destination")
    private String destination;

    // TODO: Remove originWithoutSubdivision nonce confirmed it is no longer needed
    @JsonProperty(value = "originWithoutSubdivision")
    private String originWithoutSubdivision;

    // TODO: Remove destinationWithoutSubdivision nonce confirmed it is no longer needed
    @JsonProperty(value = "destinationWithoutSubdivision")
    private String destinationWithoutSubdivision;
    
    @JsonProperty(value = "updateTimestamp")
    private Date updateTimestamp;

    /**
     *  for UI
     **/
    @JsonProperty(value = "originDetails")
    private Geography originDetails;

    @JsonProperty(value = "destinationDetails")
    private Geography destinationDetails;
}
