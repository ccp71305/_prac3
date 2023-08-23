package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.CountryDetail;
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

    private CountryDao countryDao;

    private SubdivisionDao subdivisionDao;

    private LocationDao locationDao;

    private GeographyManagementDao managementDao;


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
     * @param detail
     * @return boolean
     * */
    public boolean importGeographyStagingDetail(GeographyStagingDetail detail) {
        /*
         * write switch case for GeographyActionType ADD, UPDATE, DELETE
         * write switch case for GeographyType Country, SubDivision, Location
         * call relevant method
         * */

        return false;
    }


    /**
     * To create country
     *
     * @param country
     * @return
     * */
    private void createCountry(Country country) {
        /*
         * call countryDao. to create country
         * */
    }

    /**
     * To update country
     *
     * @param country
     * @return
     * */
    private void updateCountry(Country country) {
        /*
         * call service api to update country
         * */
    }

    /**
     * To delete country
     *
     * @param country
     * @return
     * */
    private void deleteCountry(Country country) {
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
				LocationAlias --> reftype --> null
				Address -> not having any id but country name. --> GeolocationId (legacy id)
        * */
    }

    /**
     * To create subdivision
     *
     * @param subdivision
     * @return
     * */
    private void createSubDivision(Subdivision subdivision) {
        /*
         * call service api to create subdivision
         * */
    }

    /**
     * To update subdivision
     *
     * @param subdivision
     * @return
     * */
    private void UpdateSubDivision(Subdivision subdivision) {
        /*
         * call service api to update subdivision
         * */
    }


    /**
     * To delete subdivision
     *
     * @param subdivision
     * @return
     * */
    private void deleteSubDivision(Subdivision subdivision) {
        /*
         * call service api to delete subdivision
         * */

        /*
         * Note: if any country have dependent data than need to decide.
         *   --> Location
         */
    }

    /**
     * To create location
     *
     * @param location
     * @return
     * */
    private void createLocation(Location location) {
        /*
         * call service api to create location
         * */
    }

    /**
     * To update location
     *
     * @param location
     * @return
     * */
    private void UpdateLocation(Location location) {
        /*
         * call service api to update location
         * */
    }


    /**
     * To delete location
     *
     * @param location
     * @return
     * */
    private void deleteLocation(Location location) {
        /*
         * call service api to delete location
         * */
    }
}
