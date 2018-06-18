package com.inttra.mercury.auth.config;

import lombok.Data;

@Data
public class EnvironmentConfig {

    private String shipmentPortalURL;

    private String cfastPortalURL;

    private String osPortalURL;

    private String bookingPortalURL;

    private String myAdminPortalURL;

    private String myAccountPortalURL;
}
