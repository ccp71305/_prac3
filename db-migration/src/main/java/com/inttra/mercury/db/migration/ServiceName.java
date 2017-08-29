package com.inttra.mercury.db.migration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Arrays.asList;

public final class ServiceName {

    private static final String OS = "os";
    private static final String ALIASES = "aliases";
    private static final String AUTH = "auth";
    private static final String CONFIG_SERVICE = "configuration_service";
    private static final String GEOGRAPHY = "geography";
    private static final String INTEGRATION_PROFILE = "integration_profile";
    private static final String NETWORK_PARTICIPANT = "network_participant";
    private static final String SUBSCRIPTIONS = "subscriptions";

    public static final String ALL_SERVICES_ALIAS = "all";
    public static final String NETWORK_SERVICES_ALIAS = "network";

    public static final List<String> ALL_SERVICES = asList(
            OS, ALIASES, AUTH, CONFIG_SERVICE, GEOGRAPHY, INTEGRATION_PROFILE, NETWORK_PARTICIPANT, SUBSCRIPTIONS);

    public static final List<String> NETWORK_SERVICES = asList(
            ALIASES, AUTH, CONFIG_SERVICE, GEOGRAPHY, INTEGRATION_PROFILE, NETWORK_PARTICIPANT, SUBSCRIPTIONS);

    public static final Map<String, String> NAME_MAPPINGS;

    static {
        NAME_MAPPINGS = new HashMap<>();
        NAME_MAPPINGS.put("OSNG", OS);
        NAME_MAPPINGS.put("Network-Services", NETWORK_SERVICES_ALIAS);
    }
}
