package com.inttra.mercury.country.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.country.model.Country;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@inheritDoc}
 */
public class CountryDao {

    private ITransact<Country> transact = null;

    @Inject
    public CountryDao(@TransactXMLImpl ITransact<Country> transact) {
        this.transact = transact;
    }


    /**
     * {@inheritDoc}
     */
    public Country addNewCountry(Country country) throws IOException {
        transact.insert(country);
        return transact.select(country);
    }

    /**
     * {@inheritDoc}
     */
    public Country getCountryById(String id) throws IOException {
        final Country country = Country.builder().id(id).build();
        return transact.select(country);
    }

    /**
     * {@inheritDoc}
     */
    public List<Country> getCountry(String standardName) throws IOException {
        final Country country = Country.builder().standardName(standardName).build();

        Map<String, String> keyConditionMap = new HashMap<String, String>();
        keyConditionMap.put("standardName", standardName);

        Map<String, String> filterConditionMap = new HashMap<String, String>();
        keyConditionMap.put("standardName", standardName);

        return transact.select(country, keyConditionMap, filterConditionMap, "standardName-index");
    }

}
