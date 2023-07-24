package com.inttra.mercury.storedconfiguration.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.storedconfiguration.model.UIConfigurationEntry;
import com.inttra.mercury.storedconfiguration.persistence.aurora.UIConfigurationReadMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class UIConfigurationService {

    private UIConfigurationReadMapper mapper;

    private static final String CARRIER_CONNECTIONS_V2_ENABLED = "carrierConnectionsV2Enabled";

    @Inject
    public UIConfigurationService(UIConfigurationReadMapper mapper) {
        this.mapper = mapper;
    }

    public boolean getCarrierConnectionsV2Config() {
        UIConfigurationEntry uiConfigurationEntry = mapper.selectSingleConfigurationNamedEntry(CARRIER_CONNECTIONS_V2_ENABLED);
        return (uiConfigurationEntry != null && !Strings.isNullOrEmpty(uiConfigurationEntry.getValue()))
                ? Boolean.parseBoolean(uiConfigurationEntry.getValue()) : false;
    }

    public List<UIConfigurationEntry> fetchAllUIConfigurations(User loggedInUser) {
        List<UIConfigurationEntry> results = new ArrayList<>();
        results.addAll(mapper.selectAll());
        getPremiumVisibilityFlag(loggedInUser.getNetworkParticipantId())
                .ifPresent(config -> results.add(config));
        return results;
    }

    private Optional<UIConfigurationEntry> getPremiumVisibilityFlag(int networkParticipantId) {
        UIConfigurationEntry result = mapper.getPremiumVisibilityFlag(networkParticipantId);
        if(result == null) {
            result = UIConfigurationEntry.builder().name("premiumVisibilityEnabled").value("false").build(); // default value
        }
        return Optional.ofNullable(result);
    }
}
