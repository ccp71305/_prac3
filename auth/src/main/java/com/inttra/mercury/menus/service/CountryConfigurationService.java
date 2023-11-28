package com.inttra.mercury.menus.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.menus.persistance.CountryConfigurationDao;


import java.util.List;





public class CountryConfigurationService {
    private CountryConfigurationDao countryConfigurationDao;



    @Inject
    public CountryConfigurationService(CountryConfigurationDao countryConfigurationDao) {
        this.countryConfigurationDao = countryConfigurationDao;
    }

    public List<String> getProviderConfigurations(int providerNPId) {

        List<String> providerCountriesFromDB = countryConfigurationDao.getProviderConfigurations(providerNPId);
        System.out.println("from service "+providerCountriesFromDB);
    return  providerCountriesFromDB;

    }
}



