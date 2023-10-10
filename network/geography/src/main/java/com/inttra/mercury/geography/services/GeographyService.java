package com.inttra.mercury.geography.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryBasics;
import com.inttra.mercury.geography.model.CurrencyCode;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.Region;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyService {

    private static final String DEFAULT_PROVIDER_INTTRA = "INTTRA";

    private GeographyDao geographyDao;
    private SubdivisionDao subdivisionDao;
    private CountryDao countryDao;
    private CountrySearchService countrySearchService;
    private LocationDao locationDao;
    @Inject
    public GeographyService(GeographyDao geographyDao, SubdivisionDao subdivisionDao, CountryDao countryDao, CountrySearchService countrySearchService, LocationDao locationDao) {
        this.geographyDao = geographyDao;
        this.subdivisionDao = subdivisionDao;
        this.countryDao = countryDao;
        this.countrySearchService =  countrySearchService;
        this.locationDao = locationDao;
    }

    public Subdivision getSubdivision(Subdivision subdivision) {
        try {
            return subdivisionDao.getSubdivision(subdivision).stream().findFirst().orElse(null);
        } catch (IOException e) {
            return null;
        }
    }

    public Country getCountry(Country country) {
        try {
            return countryDao.getCountry(country).stream().findFirst().orElse(null);
        } catch (IOException e) {
            return null;
        }
    }

    public Optional<Country> getCountryByName(String countryName) {
        try {
            return countryDao.getCountry(Country.builder().standardName(countryName).build()).stream().findFirst();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    /**
     * Get Currency Code with INTTRA as default provider
     * @param countryId
     * @return
     */
    public Optional<CurrencyCode> getCurrencyCodeForCountry(int countryId) {
        return getCurrencyCodeForCountry(countryId, DEFAULT_PROVIDER_INTTRA);
    }

    /**
     * Get Currency code for a specified Provider.
     * If no currency is associated with the provider, default currency code (if present) will be returned.
     * @param countryId
     * @param providerName
     * @return
     */
    public Optional<CurrencyCode> getCurrencyCodeForCountry(int countryId, String providerName) {
       return getCurrencyCode(countryId, providerName);
    }

    private Optional<CurrencyCode> getCurrencyCode(int countryId, String providerName) {
        if(Strings.isNullOrEmpty(providerName)) {
            throw new IllegalArgumentException("ProviderName cannot be empty");
        }
        List<CurrencyCode> currencyCodeList = countryDao.getCurrencyCodesForCountry(countryId);
        Optional<CurrencyCode> providerCurrencyCode = currencyCodeList.stream().filter(cc -> providerName.equalsIgnoreCase(cc.getProvider())).findFirst();
        return providerCurrencyCode.isPresent() ? providerCurrencyCode :
                currencyCodeList.stream().filter(cc -> DEFAULT_PROVIDER_INTTRA.equalsIgnoreCase(cc.getProvider())).findFirst();
    }


    /**
     * Get Region with INTTRA as default provider
     * @param countryId
     * @return
     */
    public Optional<Region> getRegionForCountry(int countryId) {
        return getRegion(countryId, DEFAULT_PROVIDER_INTTRA);
    }

    /**
     * Get Region for a specified Provider.
     * If no region is associated with the provider, default region (if present) will be returned.
     * @param countryId
     * @param providerName
     * @return
     */
    public Optional<Region> getRegionForCountry(int countryId, String providerName) {
        return getRegion(countryId, providerName);
    }

    /**
     * Country Search.
     * @param input
     * @return
     */
    public List<Country> countrySearch(String input) {
        return countrySearchService.search(input);
    }

    public List<CountryBasics> getAllCountryBasics() {
        return countryDao.getAllCountryBasics();
    }

    private Optional<Region> getRegion(int countryId, String providerName) {
        if(Strings.isNullOrEmpty(providerName)) {
            throw new IllegalArgumentException("ProviderName cannot be empty");
        }
        return Optional.ofNullable(countryDao.getRegion(countryId, providerName));
    }

    public Optional<CountryBasics> getCountryByCode(String countryCode) {
        return countryDao.getCountryByCode(countryCode);
    }

    public Location getLocationById(int id) throws IOException {
        return locationDao.getLocationById(id);
    }

    public boolean isValidGeolocationId(String geoLocationId) {
        if(Strings.isNullOrEmpty(geoLocationId)){
            //geolocationId is optional and can be empty
            return true;
        }
        try {
            int geolocationId = Integer.parseInt(geoLocationId);
            Location location = getLocationById(geolocationId);
            return location != null;
        }catch (NumberFormatException | IOException e) {
            return false;
        }
    }
}
