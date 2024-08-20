package com.inttra.mercury.menus.persistance;

import com.google.inject.Inject;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public class CountryConfigurationDao {
    private CountryConfigurationMapper mapper;

    @Inject
    public CountryConfigurationDao(CountryConfigurationMapper mapper) {
        this.mapper = mapper;
    }

    public List<String> getCountryConfigurations(@NotNull int providerNetworkParticipantId) {
        return mapper.getCountriesConfigurations(providerNetworkParticipantId);
    }



}
