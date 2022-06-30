package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import lombok.extern.slf4j.Slf4j;
import java.io.IOException;

@Slf4j
public class GeographyService {

    private GeographyDao geographyDao;
    private SubdivisionDao subdivisionDao;
    private CountryDao countryDao;

    @Inject
    public GeographyService(GeographyDao geographyDao, SubdivisionDao subdivisionDao, CountryDao countryDao) {
        this.geographyDao = geographyDao;
        this.subdivisionDao = subdivisionDao;
        this.countryDao = countryDao;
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
}
