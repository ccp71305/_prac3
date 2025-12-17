package com.inttra.mercury.auth.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnvironmentConfig {

    private String shipmentPortalURL;

    private String osPortalURL;

    private String bookingPortalURL;

    private String myAdminPortalURL;

    private String myAdminHarmonizedPortalURL; // endpoint for new My Admin Harmonized url.

    private String myAccountPortalURL;

    private String authApiURL;

    private String visibilityPortalUrl;

    private String loginPortalUrl;

    private String ssoErrorUrl;

    private String paycargoShipAndPayUrl;

    private String paycargoPayNowUrl;

    private String paycargoLinkEnabled;

    private int paycargoNetworkParticipantId;

    private String eblDashboardUrl;

    private String shippeoUrl;

    /**
     * URL for the CargoSphere Rates dashboard, environment-specific.
     */
    private String ratesUrl;
}
