package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.CountryDetail;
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
}
