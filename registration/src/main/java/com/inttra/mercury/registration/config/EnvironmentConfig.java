package com.inttra.mercury.registration.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnvironmentConfig {

    private String shipmentPortalURL;
    private String myAdminPortalURL;
    private String myAdminHarmonizedPortalURL; // endpoint for new My Admin Harmonized url.
}
