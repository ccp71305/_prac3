package com.inttra.mercury.storedconfiguration.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.storedconfiguration.model.UIConfigurationEntry;
import com.inttra.mercury.storedconfiguration.persistence.aurora.UIConfigurationReadMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
public class UIConfigurationService {

    private UIConfigurationReadMapper mapper;

    private static final String CARRIER_CONNECTIONS_V2_ENABLED = "carrierConnectionsV2Enabled";
    private static final String DOMAIN_SWITCH_FLAG = "domain_switch";

    private static final String E2_PROXY_ENABLED = "e2ProxyEnabled";

    @Inject
    public UIConfigurationService(UIConfigurationReadMapper mapper) {
        this.mapper = mapper;
    }

    public boolean getCarrierConnectionsV2Config() {
        return getNamedConfigValueAsBoolean(CARRIER_CONNECTIONS_V2_ENABLED);
    }

    public List<UIConfigurationEntry> fetchAllUIConfigurations() {
        return mapper.selectAll();
    }

    public Optional<UIConfigurationEntry> getPremiumVisibilityFlag(User loggedInUser) {
        UIConfigurationEntry result = mapper.getPremiumVisibilityFlag(loggedInUser.getNetworkParticipantId());
        if(result == null) {
            result = UIConfigurationEntry.builder().name("premiumVisibilityEnabled").value("false").build(); // default value
        }
        return Optional.ofNullable(result);
    }

    public boolean getDomainSwitchFlag() {
        return getNamedConfigValueAsBoolean(DOMAIN_SWITCH_FLAG);
    }

    public boolean getE2ProxyEnabled() {
        return getNamedConfigValueAsBoolean(E2_PROXY_ENABLED);
    }

    private boolean getNamedConfigValueAsBoolean(String name) {
        UIConfigurationEntry uiConfigurationEntry = mapper.selectSingleConfigurationNamedEntry(name);
        return (uiConfigurationEntry != null && !Strings.isNullOrEmpty(uiConfigurationEntry.getValue()))
                ? Boolean.parseBoolean(uiConfigurationEntry.getValue()) : false;
    }
}
