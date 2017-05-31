package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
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
    private DateType defaultDateType;

    @JsonProperty(value = "defaultWeeksOut")
    private Integer defaultWeeksOut;

    @JsonProperty(value = "defaultViewForRecentSearches")
    private ViewType defaultViewForRecentSearches;

    @JsonProperty(value = "defaultViewForSearchResults")
    private ViewType defaultViewForSearchResults;

    @Data
    public static class CarrierPreferences {

        @JsonProperty(value = "scacs")
        private List<String> scacs;
    }

    @Data
    public static class DaysOfWeekPreferences {

        @JsonProperty(value = "departureDays")
        private PreferenceDays departureDays;

        @JsonProperty(value = "arrivalDays")
        private PreferenceDays arrivalDays;

        @JsonProperty(value = "cutOffDays")
        private PreferenceDays cutOffDays;
    }

    @Data
    public static class PreferenceDays {
        private boolean mondays;
        private boolean tuesdays;
        private boolean wednesdays;
        private boolean thursdays;
        private boolean fridays;
        private boolean saturdays;
        private boolean sundays;
    }

    public enum DateType {
        ByDeparture, ByArrival, ByCutOff;
    }

    public enum ViewType {
        Panel, Grid
    }
}

