package com.inttra.mercury.menus.service;

import com.google.inject.Inject;
import com.inttra.mercury.menus.persistance.CountryConfigurationDao;

import java.util.List;

public class CountryConfigurationService {
    private CountryConfigurationDao countryConfigurationDao;

    @Inject
    public CountryConfigurationService(CountryConfigurationDao countryConfigurationDao) {
        this.countryConfigurationDao = countryConfigurationDao;
    }

    public List<String> getCountryConfig(int providerNetworkParticipantId) {
    return  countryConfigurationDao.getCountryConfigurations(providerNetworkParticipantId);

    }
}



