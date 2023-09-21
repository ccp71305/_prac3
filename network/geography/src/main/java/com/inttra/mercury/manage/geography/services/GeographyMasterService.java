package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.CustomLocationDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.GeoMasterDataBuilder;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
public class GeographyMasterService {

    private final CountryDao countryDao;

    private final SubdivisionDao subdivisionDao;

    private final LocationDao locationDao;

    private final GeographyManagementDao managementDao;

    private final CustomLocationDao customLocationDao;

    private final PartnerCustomLocationDao partnerCustomLocationDao;


    @Inject
    public GeographyMasterService(CountryDao countryDao,
                                  SubdivisionDao subdivisionDao,
                                  LocationDao locationDao,
                                  GeographyManagementDao managementDao,
                                  CustomLocationDao customLocationDao,
                                  PartnerCustomLocationDao partnerCustomLocationDao) {
        this.countryDao = countryDao;
        this.locationDao = locationDao;
        this.subdivisionDao = subdivisionDao;
        this.managementDao = managementDao;
        this.customLocationDao = customLocationDao;
        this.partnerCustomLocationDao = partnerCustomLocationDao;
    }

    public List<CountryDetail> getAllCountry() {
        return managementDao.getAllCountry();
    }

    public List<LocationDetail> getBatchedLocations(int limit, int offset) {
        return managementDao.getBatchedLocations(limit, offset);
    }

    public List<SubdivisionDetail> getAllSubDivision() {
        return managementDao.getAllSubDivision();
    }

    public Optional<Country> getCountryById(Integer countryId) throws IOException {
        return Optional.ofNullable(countryDao.getCountryById(countryId));
    }

    public Optional<Subdivision> getSubdivisionById(Integer subdivisionId) throws IOException {
        return Optional.ofNullable(subdivisionDao.getSubdivisionById(subdivisionId));
    }

    public Optional<Location> getLocationById(Integer locationID) throws IOException {
        return Optional.ofNullable(locationDao.getLocationById(locationID));
    }

    public Optional<Country> getCountryByCode(String countryCode) throws IOException {
        Country searchRequestByCode = Country.builder()
                .identifiers(Collections.singletonList(GeographyIdentifier.<CountryIdentifierType>builder()
                        .type(CountryIdentifierType.ISOAlpha2).value(countryCode).build()))
                .build();
        return countryDao.getCountry(searchRequestByCode).stream().findFirst();
    }

    public Optional<Subdivision> getSubdivisionByCode(String subdivisionCode) throws IOException {
        Subdivision searchRequestByCode = Subdivision.builder()
                .identifiers(Collections.singletonList(GeographyIdentifier.<SubdivisionIdentifierType>builder()
                        .type(SubdivisionIdentifierType.ISO3166_2).value(subdivisionCode).build()))
                .build();
        return subdivisionDao.getSubdivision(searchRequestByCode).stream().findFirst();
    }

    public Optional<Location> getLocationByCode(String locationCode) throws IOException {
        Location searchRequestByCode = Location.builder()
                .identifiers(Collections.singletonList(GeographyIdentifier.<LocationIdentifierType>builder()
                        .type(LocationIdentifierType.UNLOCODE).value(locationCode).build()))
                .build();
        return locationDao.getLocation(searchRequestByCode).stream().findFirst();
    }


    /**
     * To import geography file details.
     *
     * @param detail - GeographyStagingDetail which need to reflect in master Geography tables (Country, SubDivision, Location)
     * */
    public void importGeographyStagingDetail(GeographyStagingDetail detail) throws Exception {
        /*
         * write switch case for GeographyActionType ADD, UPDATE, DELETE
         * write switch case for GeographyType Country, SubDivision, Location
         * call relevant method
         * */
        switch(detail.getGeographyType()) {
            case Country:
                this.importCountry(detail);
                break;

            case Subdivision:
                this.importSubdivision(detail);
                break;

            case Location:
                this.importLocation(detail);
                break;

            default:
                throw new IllegalArgumentException("Invalid Geography Type");
        }
        detail.setImportStatus(GeographyImportStatus.SUCCEED);
    }

    private void importCountry(GeographyStagingDetail detail) throws Exception {
        Country country = GeoMasterDataBuilder.buildCountry(detail);
        switch (detail.getGeographyActionType()) {
            case ADD:
                Country newCountry = this.createCountry(country);
                detail.setCountryId(newCountry.getId());
                break;

            case UPDATE:
                this.updateCountry(country);
                break;

            case DELETE:
                this.deleteCountry(country);
                break;

            default:
                throw new IllegalArgumentException("Invalid action type");
        }
    }


    private void importSubdivision(GeographyStagingDetail detail) throws Exception {
        Subdivision subdivision = GeoMasterDataBuilder.buildSubdivision(detail);

        switch (detail.getGeographyActionType()) {
            case ADD:
                Subdivision newSubdivision = this.createSubDivision(subdivision);
                detail.setSubdivisionId(newSubdivision.getId());
                break;

            case UPDATE:
                this.updateSubDivision(subdivision);
                break;

            case DELETE:
                this.deleteSubDivision(subdivision);
                break;

            default:
                throw new IllegalArgumentException("Invalid action type");
        }
    }


    private void importLocation(GeographyStagingDetail detail) throws Exception {
        Location location = GeoMasterDataBuilder.buildLocation(detail);

        switch (detail.getGeographyActionType()) {
            case ADD:
                Location newLocation = this.createLocation(location);
                detail.setLocationId(newLocation.getId());
                break;

            case UPDATE:
                this.updateLocation(location);
                break;

            case DELETE:
                this.deleteLocation(location);
                break;

            default:
                throw new IllegalArgumentException("Invalid action type");
        }
    }

    /**
     * To create country
     *
     * @param country - object of county class buildWithGeographyStagingDetail
     * */
    private Country createCountry(Country country) throws Exception {
        /*
         * call countryDao.addNewCountry() to create country
         * */

        Country newCountry = countryDao.addNewCountry(country);
        if (newCountry == null) {
            throw new Exception("Not able to add new country");
        }
        return newCountry;
    }

    /**
     * To update country
     *
     * @param country - object of county class buildWithGeographyStagingDetail
     * */
    private void updateCountry(Country country) throws Exception {
        /*
         * call countryDao.upsertCountry to update country
         * */
        Country updatedCountry = countryDao.updateCountry(country);
        if (updatedCountry == null) {
            throw new Exception("Not able to update country");
        }
    }

    /**
     * To delete country
     *
     * @param country - object of county class buildWithGeographyStagingDetail
     * */
    @Transactional
    private void deleteCountry(Country country) throws Exception {
        /*
         * call service api to delete country
         * */

        /*
        * Note: if any country have dependent data, then all data will be hard deleted.
        *   --> CurrencyCode
        *   --> CountryRegionMapping
        *   --> EmbargoedCountry
        *   --> ConnectionRule_Country
        *   --> CustomLocation
        *   --> Location
        *   --> SubDivision
        * */

        countryDao.deleteCountryCurrencyCode(country.getId());

        countryDao.deleteCountryRegionMapping(country.getId());

        countryDao.deleteEmbargoedCountry(country.getId());

        countryDao.deleteConnectionRuleCountryByCountryId(country.getId());

        List<Integer> customLocationIds = customLocationDao.getByCountryId(country.getId());
        List<Integer> partnerCustomLocationIds = partnerCustomLocationDao.getPartnerLocationByCustomLocationIds(customLocationIds);
        partnerCustomLocationDao.deletePartnerCustomLocations(partnerCustomLocationIds);
        customLocationDao.deleteCustomLocations(customLocationIds);

        List<Location> locationList = locationDao.getLocation(Location.builder().countryReference(country.getId()).build());
        for (Location location : locationList) {
            deleteLocation(location);
        }

        List<Subdivision> subdivisionList = subdivisionDao.getSubdivision(Subdivision.builder().countryReference(country.getId()).build());
        for (Subdivision subdivision : subdivisionList) {
            deleteSubDivision(subdivision);
        }

        int isCountryDeleted = countryDao.deleteCountry(country.getId());
        if (isCountryDeleted == 0) {
            throw new Exception("Not able to delete country");
        }
    }

    /**
     * To create subdivision
     *
     * @param subdivision - object of Subdivision class buildWithGeographyStagingDetail
     * */
    private Subdivision createSubDivision(Subdivision subdivision) throws Exception {
        /*
         * call subdivisionDao.addNewSubdivision() to create subdivision
         * */

        Subdivision newSubdivision = subdivisionDao.addNewSubdivision(subdivision);
        if (newSubdivision == null) {
            throw new Exception("Not able to add new subdivision");
        }

        return newSubdivision;
    }

    /**
     * To update subdivision
     *
     * @param subdivision - object of Subdivision class buildWithGeographyStagingDetail
     * */
    private void updateSubDivision(Subdivision subdivision) throws Exception {
        /*
         * call service api to update subdivision
         * */

        Subdivision updatedSubdivision = subdivisionDao.updateSubdivision(subdivision);
        if (updatedSubdivision == null) {
            throw new Exception("Not able to update subdivision");
        }
    }


    /**
     * To delete subdivision
     *
     * @param subdivision - object of Subdivision class buildWithGeographyStagingDetail
     * */
    @Transactional
    private void deleteSubDivision(Subdivision subdivision) throws Exception {
        /*
         * call service api to delete subdivision
         * */

        /*
         * Note: if any subdivision have dependent data, then all data will be hard deleted.
         *   --> CustomLocation
         *   --> Location
         */

        List<Integer> customLocationIds = customLocationDao.getBySubDivisionId(subdivision.getId());
        List<Integer> partnerCustomLocationIds = partnerCustomLocationDao.getPartnerLocationByCustomLocationIds(customLocationIds);
        partnerCustomLocationDao.deletePartnerCustomLocations(partnerCustomLocationIds);
        customLocationDao.deleteCustomLocations(customLocationIds);

        List<Location> locationList = locationDao.getLocation(Location.builder().subdivisionReference(subdivision.getId()).build());
        for (Location location : locationList) {
            deleteLocation(location);
        }

        int isSubdivisionDeleted = subdivisionDao.deleteSubdivision(subdivision.getId());
        if (isSubdivisionDeleted == 0) {
            throw new Exception("Not able to delete subdivision");
        }
    }

    /**
     * To create location
     *
     * @param location - object of Location class buildWithGeographyStagingDetail
     * */
    private Location createLocation(Location location) throws Exception {
        /*
         * call locationDao.addNewLocation() to create location
         * */

        Location newLocation = locationDao.addNewLocation(location);
        if (newLocation == null) {
            throw new Exception("Not able to add new location");
        }
        return newLocation;
    }

    /**
     * To update location
     *
     * @param location - object of Location class buildWithGeographyStagingDetail
     * */
    private void updateLocation(Location location) throws Exception {
        /*
         * call locationDao.upsertLocation() to update location
         * */

        Location updatedLocation = locationDao.updateLocation(location);
        if (updatedLocation == null) {
            throw new Exception("Not able to update location");
        }
    }


    /**
     * To delete location
     *
     * @param location - object of Location class buildWithGeographyStagingDetail
     * */
    @Transactional
    private void deleteLocation(Location location) throws Exception {
        /*
         * call service api to delete location
         * */

        /*
        * NOT IMPLEMENTED
        * LocationAlias --> refId is Location Id. not as Foreign key.
        * but while loading location Alias location will be fetched for standard name
         * */
        int isLocationDeleted;
        isLocationDeleted = locationDao.deleteLocation(location.getId());
        if (isLocationDeleted == 0) {
            throw new Exception("Not able to delete location");
        }
    }
}
