package com.inttra.mercury.menus.persistance;
import com.inttra.mercury.menus.model.Country;

import com.google.inject.Inject;

import javax.validation.constraints.NotNull;
import java.util.List;

public class CountryConfigurationDao {
    private CountryConfigurationMapper mapper;

    @Inject
    public CountryConfigurationDao(CountryConfigurationMapper mapper) {
        this.mapper = mapper;
    }

    public List<String> getProviderConfigurations(@NotNull int networkNPId) {
        List<String> tosend = mapper.getProviderConfigurations(networkNPId);
        System.out.println("from DAO "+tosend);
        return tosend;
    }



}
