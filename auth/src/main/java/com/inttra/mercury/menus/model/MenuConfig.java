package com.inttra.mercury.menus.model;

import com.inttra.mercury.auth.config.EnvironmentConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuConfig {
    private String userName;
    private String companyName;
    private String companyLocation;
    private String inttraCompanyId;
    private EnvironmentConfig environmentConfig;
    private String roles;
    private String migratedModules;
    private String entitlements;
    private String companyFunction;
    private Map<String, String> langBundle;
    private Boolean showSwitchCompanyLink;
    private Boolean switchedContext;
    private Boolean showIntransitvisibilityLink;
    private String intransitvisibilityLink;
    private Boolean showBlumeVisibilityLink;
    private String blumeVisibilityLink;
    private Boolean showPaycargoPaymentLink;
    private Boolean showMyAccountLink;
    private Boolean carrierConnectionsV2Enabled;
    private Map<String, Boolean> uiConfigurationFlags;
    /**
     * Controls visibility of the CargoSphere Rates link in the menu.
     * True if company has WT Enterprise Code assigned.
     */
    private Boolean ratesLinkEnabled;
}
