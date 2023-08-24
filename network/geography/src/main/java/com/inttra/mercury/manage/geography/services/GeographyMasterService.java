package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.GeoMasterDataBuilder;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Slf4j
public class GeographyMasterService {

    private final CountryDao countryDao;

    private final SubdivisionDao subdivisionDao;

    private final LocationDao locationDao;

    private final GeographyManagementDao managementDao;


    @Inject
    public GeographyMasterService(CountryDao countryDao, SubdivisionDao subdivisionDao, LocationDao locationDao, GeographyManagementDao managementDao) {
        this.countryDao = countryDao;
        this.locationDao = locationDao;
        this.subdivisionDao = subdivisionDao;
        this.managementDao = managementDao;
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


    /**
     * To import geography file details.
     *
     * @param detail - GeographyStagingDetail which need to reflect in master Geography tables (Country, SubDivision, Location)
     * @return boolean
     * */
    public boolean importGeographyStagingDetail(GeographyStagingDetail detail) {
        /*
         * write switch case for GeographyActionType ADD, UPDATE, DELETE
         * write switch case for GeographyType Country, SubDivision, Location
         * call relevant method
         * */
        switch(detail.getGeographyType()) {
            case Country:     return this.importCountry(detail);
            case Subdivision: return this.importSubdivision(detail);
            case Location:    return this.importLocation(detail);
            default:
                throw new IllegalArgumentException("Invalid Geography Type");
        }
    }

    private boolean importCountry(GeographyStagingDetail detail) {
        Country country = GeoMasterDataBuilder.buildCountry(detail);
        switch (detail.getGeographyActionType()) {
            case ADD:    return this.createCountry(country);
            case UPDATE: return this.updateCountry(country);
            case DELETE: return this.deleteCountry(country);
            default:
                throw new IllegalArgumentException("Invalid action type");
        }
    }


    private boolean importSubdivision(GeographyStagingDetail detail) {
        Subdivision subdivision = GeoMasterDataBuilder.buildSubdivision(detail);

        switch (detail.getGeographyActionType()) {
            case ADD:    return this.createSubDivision(subdivision);
            case UPDATE: return this.updateSubDivision(subdivision);
            case DELETE: return this.deleteSubDivision(subdivision);
            default:
                throw new IllegalArgumentException("Invalid action type");
        }
    }


    private boolean importLocation(GeographyStagingDetail detail) {
        Location location = GeoMasterDataBuilder.buildLocation(detail);

        switch (detail.getGeographyActionType()) {
            case ADD:    return this.createLocation(location);
            case UPDATE: return this.updateLocation(location);
            case DELETE: return this.deleteLocation(location);
            default:
                throw new IllegalArgumentException("Invalid action type");
        }
    }

    /**
     * To create country
     *
     * @param country - object of county class buildWithGeographyStagingDetail
     * @return boolean
     * */
    private boolean createCountry(Country country) {
        /*
         * call countryDao.addNewCountry() to create country
         * */

        Country newCountry;
        try {
            newCountry = countryDao.addNewCountry(country);
        } catch (IOException e) {
            log.error("Error in Create Country " + e);
            return false;
        }
        return newCountry != null;
    }

    /**
     * To update country
     *
     * @param country - object of county class buildWithGeographyStagingDetail
     * @return boolean
     * */
    private boolean updateCountry(Country country) {
        /*
         * call countryDao.upsertCountry to update country
         * */
        Country updatedCountry;
        try {
            updatedCountry = countryDao.upsertCountry(country);
        } catch (IOException e) {
            log.error("Error in Update Country " + e);
            return false;
        }
        return updatedCountry != null;
    }

    /**
     * To delete country
     *
     * @param country - object of county class buildWithGeographyStagingDetail
     * @return boolean
     * */
    private boolean deleteCountry(Country country) {
        /*
         * call service api to delete country
         * */

        /*
        * Note: if any country have dependent data than need to decide.
        *   --> SubDivision Location
        *   --> CurrencyCode --> not null
				ConnectionRule_Country --> not null
				CountryRegionMapping --> not null
				EmbargoedCountry --> null
				CustomLocation --> null
				LocationAlias --> refType --> null
				Address -> not having any id but country name. --> GeolocationId (legacy id)
        * */

        int isCountryDeleted;
        try {
            List<Subdivision> subdivisionList = subdivisionDao.getSubdivision(Subdivision.builder().countryReference(country.getId()).build());
            subdivisionList.forEach(this::deleteSubDivision);

            List<Location> locationList = locationDao.getLocation(Location.builder().countryReference(country.getId()).build());
            locationList.forEach(this::deleteLocation);

            isCountryDeleted = countryDao.deleteCountry(country.getId());
        } catch (IOException e) {
            log.error("Error in Delete Country " + e);
            return false;
        }

        return isCountryDeleted != 0;
    }

    /**
     * To create subdivision
     *
     * @param subdivision - object of Subdivision class buildWithGeographyStagingDetail
     * @return boolean
     * */
    private boolean createSubDivision(Subdivision subdivision) {
        /*
         * call subdivisionDao.addNewSubdivision() to create subdivision
         * */

        Subdivision newSubdivision;
        try {
            newSubdivision = subdivisionDao.addNewSubdivision(subdivision);
        } catch (IOException e) {
            log.error("Error in Create Subdivision " + e);
            return false;
        }
        return newSubdivision != null;
    }

    /**
     * To update subdivision
     *
     * @param subdivision - object of Subdivision class buildWithGeographyStagingDetail
     * @return boolean
     * */
    private boolean updateSubDivision(Subdivision subdivision) {
        /*
         * call service api to update subdivision
         * */

        Subdivision updatedSubdivision;
        try {
            updatedSubdivision = subdivisionDao.upsertSubdivision(subdivision);
        } catch (IOException e) {
            log.error("Error in Update Subdivision" + e);
            return false;
        }
        return updatedSubdivision != null;
    }


    /**
     * To delete subdivision
     *
     * @param subdivision - object of Subdivision class buildWithGeographyStagingDetail
     * @return boolean
     * */
    private boolean deleteSubDivision(Subdivision subdivision) {
        /*
         * call service api to delete subdivision
         * */

        /*
         * Note: if any subdivision have dependent data than need to decide.
         *   --> Location
         */

        int isSubdivisionDeleted;
        try {
            List<Location> locationList = locationDao.getLocation(Location.builder().subdivisionReference(subdivision.getId()).build());
            locationList.forEach(this::deleteLocation);
            isSubdivisionDeleted = subdivisionDao.deleteSubdivision(subdivision.getId());
        } catch (IOException e) {
            log.error("Error in Delete Subdivision " + e);
            return false;
        }

        return isSubdivisionDeleted != 0;
    }

    /**
     * To create location
     *
     * @param location - object of Location class buildWithGeographyStagingDetail
     * @return boolean
     * */
    private boolean createLocation(Location location) {
        /*
         * call locationDao.addNewLocation() to create location
         * */

        Location newLocation;
        try {
            newLocation = locationDao.addNewLocation(location);
        } catch (IOException e) {
            log.error("Error in Create Location " + e);
            return false;
        }
        return newLocation != null;
    }

    /**
     * To update location
     *
     * @param location - object of Location class buildWithGeographyStagingDetail
     * @return boolean
     * */
    private boolean updateLocation(Location location) {
        /*
         * call locationDao.upsertLocation() to update location
         * */

        Location updatedLocation;
        try {
            updatedLocation = locationDao.upsertLocation(location);
        } catch (IOException e) {
            log.error("Error in Update Location " + e);
            return false;
        }
        return updatedLocation != null;
    }


    /**
     * To delete location
     *
     * @param location - object of Location class buildWithGeographyStagingDetail
     * @return boolean
     * */
    private boolean deleteLocation(Location location) {
        /*
         * call service api to delete location
         * */

        int isLocationDeleted;
        isLocationDeleted = locationDao.deleteLocation(location.getId());

        return isLocationDeleted != 0;
    }
}
