package com.inttra.mercury.geography.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.excel.ExcelWriter;
import com.inttra.mercury.geography.excel.ResultSheet;
import com.inttra.mercury.geography.model.*;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.Arrays;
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
    private ExcelWriter excelWriter;

    @Inject
    public GeographyService(GeographyDao geographyDao, SubdivisionDao subdivisionDao, CountryDao countryDao, CountrySearchService countrySearchService, ExcelWriter excelWriter) {
        this.geographyDao = geographyDao;
        this.subdivisionDao = subdivisionDao;
        this.countryDao = countryDao;
        this.countrySearchService =  countrySearchService;
        this.excelWriter = excelWriter;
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

    public List<Country> getAllCountryToExport() throws IOException {
         return countryDao.getAllCountryToExport();
    }

    public List<Subdivision> getAllSubDivisionToExport() throws IOException {
        return subdivisionDao.getAllSubDivisionToExport();
    }

    public List<Geography> getAllGeographyToExport() throws IOException {
        return geographyDao.getAllGeographyToExport();
    }

    public byte[] getGeographyDataToExport() {

        try {
            List<Country> countryData = this.getAllCountryToExport();
            ResultSheet countrySheet = ResultSheet.builder()
                    .name("Country")
                    .rowsOffSet(1)
                    .results(Arrays.asList(countryData.toArray()))
                    .headerClass(Country.class)
                    .build();

            List<Subdivision> subDivisionData =  this.getAllSubDivisionToExport();
            ResultSheet subDivisionSheet = ResultSheet.builder()
                    .name("Sub-Division")
                    .rowsOffSet(1)
                    .results(Arrays.asList(subDivisionData.toArray()))
                    .headerClass(Subdivision.class)
                    .build();

            List<Geography> locationData =  this.getAllGeographyToExport();
            ResultSheet locationsSheet = ResultSheet.builder()
                    .name("Locations")
                    .rowsOffSet(1)
                    .results(Arrays.asList(locationData.toArray()))
                    .headerClass(Geography.class)
                    .build();

            return excelWriter.write(Arrays.asList(countrySheet, subDivisionSheet, locationsSheet));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
