package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryBasics;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.CountryRegionMapping;
import com.inttra.mercury.geography.model.CurrencyCode;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Region;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.model.Aka;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * {@inheritDoc}
 */
public class CountryDao {

    @Inject
    private CountryMapper mapper;

    @Inject
    private CountryMapperReadOnly mapperReadOnly;

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Country addNewCountry(Country country) throws IOException {
        mapper.insert(country);

        if (country.getIdentifiers() != null) {
            for (GeographyIdentifier<CountryIdentifierType> identifier : country.getIdentifiers()) {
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

        return getCountryById(country.getId());
    }

    @Transactional
    public Country updateCountry(Country country) throws IOException {
        country.setLastModifiedDateUtc(new Date());
        mapper.update(country);

        if (country.getIdentifiers() != null) {
            mapper.deleteIdentifiers(country.getId());
            for (GeographyIdentifier<CountryIdentifierType> identifier : country.getIdentifiers()) {
                identifier.setParentId(country.getId());
                mapper.insertIdentifiers(identifier);
            }
        }

        if (country.getAka() != null) {
            mapper.deleteAka(country.getId());
            for (Aka aka : country.getAka()) {
                aka.setParentId(country.getId());
                mapper.insertAka(aka);
            }
        }

        return getCountryById(country.getId());
    }

    @Transactional
    public Country upsertCountry(Country country) throws IOException {
        country.setLastModifiedDateUtc(new Date());
        mapper.update(country);

        if (country.getIdentifiers() != null) {
            for (GeographyIdentifier<CountryIdentifierType> identifier : country.getIdentifiers()) {
                identifier.setParentId(country.getId());
                if (identifier.getId() == 0) {
                    mapper.insertIdentifiers(identifier);
                } else {
                    identifier.setLastModifiedDateUtc(new Date());
                    mapper.updateIdentifiers(identifier);
                }
            }
        }

        if (country.getAka() != null) {
            for (Aka aka : country.getAka()) {
                aka.setParentId(country.getId());
                if (aka.getId() == 0) {
                    mapper.insertAka(aka);
                } else {
                    aka.setLastModifiedDateUtc(new Date());
                    mapper.updateAka(aka);
                }
            }
        }

        return getCountryById(country.getId());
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

    public List<CountryBasics> getAllCountryBasics() {
        return mapperReadOnly.selectAllCountryBasics();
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

    @Transactional
    public int deleteAllCountry(){
        mapper.deleteAllIdentifiers();
        mapper.deleteAllAka();
        return mapper.deleteAll();
    }

    @Transactional
    public int deleteCurrencyCode(int countryId) {
        return mapper.deleteCurrencyCode(countryId);
    }

    @Transactional
    public int deleteEmbargoedCountry(int countryId) {
        return mapper.deleteEmbargoedCountry(countryId);
    }

    @Transactional
    public int deleteCountryRegionMapping(int countryId) {
        return mapper.deleteCountryRegionMapping(countryId);
    }

    @Transactional
    public int deleteConnectionRuleCountry(Integer countryId) {
        return mapper.deleteConnectionRuleCountry(countryId);
    }

    public List<CurrencyCode> getCurrencyCodesForCountry(int countryId) {
        return mapperReadOnly.getCurrencyCodesForCountry(countryId);
    }

    public List<CountryRegionMapping> getCountryRegionMapping(int countryId) {
        return mapperReadOnly.getCountryRegionMapping(countryId);
    }

    public Region getRegion(int countryId, String provider) {
        return mapperReadOnly.getRegion(countryId, provider);
    }

    public Optional<CountryBasics> getCountryByCode(String countryCode) {
        return Optional.ofNullable(mapperReadOnly.getCountryBasicsFromCode(countryCode));
    }
}
