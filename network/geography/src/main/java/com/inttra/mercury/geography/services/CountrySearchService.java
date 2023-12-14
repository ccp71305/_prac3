package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.search.SearchIndex;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;

@Slf4j
@Singleton
public class CountrySearchService {
    private static final int MAX_RESULTS = 20;

    private final CountryDao countryDao;
    private SearchIndex<Country> allCountryIndex;

    @Inject
    public CountrySearchService(CountryDao countryDao) {
        this.countryDao = countryDao;
        initIndexes();
    }

    public List<Country> search(String input) {
        final String searchBy = "|" + input.toUpperCase();

        return allCountryIndex.search(searchBy, MAX_RESULTS);
    }

    private void initIndexes() {
        try {
            long start = System.currentTimeMillis();
            log.info("Start indexing all countries");
            List<Country> allCountries = countryDao.getAllCountry();
            allCountryIndex = new SearchIndex<>(allCountries);
            log.info("Finished indexing all countries (" + (System.currentTimeMillis() - start) + " ms)");
        } catch (Exception e) {
            log.error("Country Load Failed -> Exception: ", e);
            throw new RuntimeException("Failed to start the application", e);
        }
    }
}
