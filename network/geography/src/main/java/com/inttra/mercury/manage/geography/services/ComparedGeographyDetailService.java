package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.ComparedGeographyDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class ComparedGeographyDetailService {

    private final CountryDao countryDao;
    private final SubdivisionDao subdivisionDao;
    private final LocationDao locationDao;

    @Inject
    public ComparedGeographyDetailService(CountryDao countryDao,
                                          SubdivisionDao subdivisionDao,
                                          LocationDao locationDao) {
        this.countryDao = countryDao;
        this.subdivisionDao = subdivisionDao;
        this.locationDao = locationDao;
    }

    public ComparedGeographyDetail getComparedGeographyDetail(GeographyStagingDetail stagingDetail) throws IOException {
        switch (stagingDetail.getGeographyActionType()) {
            case ADD:
                return ComparedGeographyDetail.builder()
                        .stagingDetail(stagingDetail)
                        .build();

            case UPDATE:
                return ComparedGeographyDetail.builder()
                        .stagingDetail(stagingDetail)
                        .masterDetail(getMasterDetail(stagingDetail))
                        .build();

            case DELETE:
                return ComparedGeographyDetail.builder()
                        .masterDetail(getMasterDetail(stagingDetail))
                        .build();
            default:
                throw new IllegalArgumentException("Invalid Geography Action Type");
        }
    }

    private GeographyStagingDetail getMasterDetail(GeographyStagingDetail stagingDetail) throws IOException {
        switch (stagingDetail.getGeographyType()) {
            case Country:
                return getMasterDetail(countryDao.getCountryById(stagingDetail.getCountryId()));

            case Subdivision:
                return getMasterDetail(subdivisionDao.getSubdivisionById(stagingDetail.getSubdivisionId()));

            case Location:
                return getMasterDetail(locationDao.getLocationById(stagingDetail.getLocationId()));

            default:
                throw new IllegalArgumentException("Invalid Geography Type");
        }
    }

    private GeographyStagingDetail getMasterDetail(Country country) {
        return GeographyStagingDetail.builder()
                .countryId(country.getId())
                .standardName(country.getStandardName())
                .build();
    }

    private GeographyStagingDetail getMasterDetail(Subdivision subdivision) {
        return GeographyStagingDetail.builder()
                .countryId(subdivision.getCountryReference())
                .subdivisionId(subdivision.getId())
                .standardName(subdivision.getStandardName())
                .build();
    }

    private GeographyStagingDetail getMasterDetail(Location location) {
        return GeographyStagingDetail.builder()
                .countryId(location.getCountryReference())
                .subdivisionId(location.getSubdivisionReference())
                .locationId(location.getId())
                .standardName(location.getStandardName())
                .build();
    }
}
