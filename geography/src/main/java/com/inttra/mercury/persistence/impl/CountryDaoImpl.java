package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.persistence.ICountryDao;

import java.io.IOException;
import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@inheritDoc}
 */
public class CountryDaoImpl implements ICountryDao {

    private ITransact<Country> transact = null;

    @Inject
    public CountryDaoImpl(@TransactXMLImpl ITransact<Country> transact) {
        this.transact = transact;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public Country addNewCountry(Country country) throws IOException {
        transact.insert(country);
        return transact.select(country);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Country getCountryById(String id) throws IOException {
        final Country country = new Country().setId(id);
        return transact.select(country);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Country> getCountry(String standardName) throws IOException {
        final Country country = new Country().setStandardName(standardName);

        Map<String, String> keyConditionMap = new HashMap<String, String>();
        keyConditionMap.put("standardName", standardName);

        Map<String, String> filterConditionMap = new HashMap<String, String>();
        keyConditionMap.put("standardName", standardName);

        return transact.select(country, keyConditionMap, filterConditionMap, "standardName-index");
    }

}
