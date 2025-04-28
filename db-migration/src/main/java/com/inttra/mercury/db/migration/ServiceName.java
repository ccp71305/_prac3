package com.inttra.mercury.db.migration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Arrays.asList;

public final class ServiceName {

    public static final String OS = "os";
    public static final String ALIASES = "aliases";
    public static final String AUTH = "auth";
    public static final String CONFIG_SERVICE = "configuration_service";
    public static final String GEOGRAPHY = "geography";
    public static final String INTEGRATION_PROFILE = "integration_profile";
    public static final String NETWORK_PARTICIPANT = "network_participant";
    public static final String SUBSCRIPTIONS = "subscriptions";
    public static final String REFERENCE_DATA = "reference_data";
    public static final String STATUS_EVENTS = "status_events";
    public static final String REDSHIFT = "redshift";
    public static final String BILL_OF_LADING = "bl";


    public static final String ALL_SERVICES_ALIAS = "all";
    public static final String NETWORK_SERVICES_ALIAS = "network";

    public static final List<String> ALL_SERVICES = asList(
            OS, NETWORK_PARTICIPANT, AUTH, CONFIG_SERVICE, GEOGRAPHY, INTEGRATION_PROFILE, SUBSCRIPTIONS, ALIASES, REFERENCE_DATA, STATUS_EVENTS,BILL_OF_LADING, REDSHIFT);

    public static final List<String> NETWORK_SERVICES = asList(
            NETWORK_PARTICIPANT, AUTH, CONFIG_SERVICE, GEOGRAPHY, INTEGRATION_PROFILE, SUBSCRIPTIONS, ALIASES, REFERENCE_DATA, STATUS_EVENTS,BILL_OF_LADING);

    public static final Map<String, String> NAME_MAPPINGS;

    static {
        NAME_MAPPINGS = new HashMap<>();
        NAME_MAPPINGS.put("OSNG", OS);
        NAME_MAPPINGS.put("Network-Services", NETWORK_SERVICES_ALIAS);
        NAME_MAPPINGS.put("Redshift", REDSHIFT);
    }
}
