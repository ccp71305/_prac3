package com.inttra.mercury.oceanschedules.persistence.userData.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import lombok.Data;

import java.util.List;

/**
 * <p>JsonIgnoreProperties annotation will ignore any non declared property in JSON.
 * Very useful when you are adding new property and want it to be compatible with old JSON.
 * More info at Jackson's website. https://github.com/FasterXML/jackson-annotations</p>
 *
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserPreference {

    @JsonProperty(value = "carrierPreferences")
    private CarrierPreferences carrierPreferences;

    @JsonProperty(value = "daysOfWeekPreferences")
    private DaysOfWeekPreferences daysOfWeekPreferences;

    @JsonProperty(value = "includeNearbyOriginPorts")
    private Boolean includeNearbyOriginPorts;

    @JsonProperty(value = "includeNearbyDestinationPorts")
    private Boolean includeNearbyDestinationPorts;

    @JsonProperty(value = "defaultDateType")
    private SearchDateType defaultDateType;

    @JsonProperty(value = "defaultWeeksOut")
    private Integer defaultWeeksOut;

    @JsonProperty(value = "defaultViewForRecentSearches")
    private ViewType defaultViewForRecentSearches;

    @JsonProperty(value = "defaultViewForSearchResults")
    private ViewType defaultViewForSearchResults;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CarrierPreferences {

        @JsonProperty(value = "scacs")
        private List<String> scacs;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DaysOfWeekPreferences {

        @JsonProperty(value = "departureDays")
        private PreferenceDays departureDays;

        @JsonProperty(value = "arrivalDays")
        private PreferenceDays arrivalDays;

        @JsonProperty(value = "cutOffDays")
        private PreferenceDays cutOffDays;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PreferenceDays {
        private boolean mondays;
        private boolean tuesdays;
        private boolean wednesdays;
        private boolean thursdays;
        private boolean fridays;
        private boolean saturdays;
        private boolean sundays;
    }

    public enum ViewType {
        Panel, Grid
    }
}

