package com.inttra.mercury.configurationservice.persistence.aurora;

import com.google.inject.Inject;
import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;

import java.util.List;

public class UIConfigurationDao {

    private UIConfigurationMapper mapper;

    @Inject
    public UIConfigurationDao(UIConfigurationMapper mapper) {
        this.mapper = mapper;
    }

    public List<UIConfigurationEntry> selectAll() {
        return mapper.selectAll();
    }

    public List<UIConfigurationEntry> selectChatbotConfig() {
        return mapper.selectChatbotConfig();
    }

    public UIConfigurationEntry selectSingleConfigurationNamedEntry(String name) {
        return mapper.selectSingleConfigurationNamedEntry(name);
    }

    public void updateUIConfigurationEntry(UIConfigurationEntry uiConfigurationEntry) {
        mapper.updateUIConfigurationEntry(uiConfigurationEntry);
    }
}
