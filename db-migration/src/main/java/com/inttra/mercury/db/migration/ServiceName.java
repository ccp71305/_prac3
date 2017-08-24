package com.inttra.mercury.db.migration;

import java.util.List;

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
    public static final String TRANSACTION_TRACKING = "transaction_tracking";

    public static final List<String> ALL_SERVICES = asList(
            OS, ALIASES, AUTH, CONFIG_SERVICE, GEOGRAPHY, INTEGRATION_PROFILE, NETWORK_PARTICIPANT, SUBSCRIPTIONS, TRANSACTION_TRACKING);

    public static final List<String> NETWORK_SERVICES = asList(
            ALIASES, AUTH, CONFIG_SERVICE, GEOGRAPHY, INTEGRATION_PROFILE, NETWORK_PARTICIPANT, SUBSCRIPTIONS, TRANSACTION_TRACKING);
}
