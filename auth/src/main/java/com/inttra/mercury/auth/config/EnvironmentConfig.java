package com.inttra.mercury.auth.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EnvironmentConfig {

    private String shipmentPortalURL;

    private String cfastPortalURL;

    private String osPortalURL;

    private String bookingPortalURL;

    private String myAdminPortalURL;

    private String myAccountPortalURL;
}
