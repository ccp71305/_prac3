package com.inttra.mercury.country.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.country.model.CountryIdentifierType;
import com.inttra.mercury.country.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@inheritDoc}
 */
public class CountryDao {

    @Inject
    private CountryMapper mapper;

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Country addNewCountry(Country country) throws IOException {
        mapper.insert(country);

        if (country.getIdentifiers() != null) {
            for (Identifier<CountryIdentifierType> identifier : country.getIdentifiers()) {
                identifier.setParentId(country.getId());
                mapper.insertIdentifiers(identifier);
            }
        }

        if (country.getAka() != null) {
            for (Aka aka : country.getAka()) {
                aka.setParentId(country.getId());
                mapper.insertAka(aka);
            }
        }

        return country;
    }

    @Transactional
    public Country upsertCountry(Country country) throws IOException {
        mapper.update(country);

        if (country.getIdentifiers() != null) {
            for (Identifier<CountryIdentifierType> identifier : country.getIdentifiers()) {
                if (identifier.getId() == 0) {
                    mapper.insertIdentifiers(identifier);
                } else {
                    mapper.updateIdentifiers(identifier);
                }
            }
        }

        if (country.getAka() != null) {
            for (Aka aka : country.getAka()) {
                if (aka.getId() == 0) {
                    mapper.insertAka(aka);
                } else {
                    mapper.updateAka(aka);
                }
            }
        }

        return country;
    }

    /**
     * {@inheritDoc}
     */
    public Country getCountryById(int id) throws IOException {
        return mapper.selectById(id);
    }

    public List<Country> getAllCountry() throws IOException {
        return mapper.selectAll();
    }

    @Transactional
    public int deleteCountry(int id){
        mapper.deleteIdentifiers(id);
        mapper.deleteAka(id);
        return mapper.delete(id);
    }

    /**
     * {@inheritDoc}
     */
    public List<Country> getCountry(Country country) throws IOException {
        return mapper.select(country);
    }
}
