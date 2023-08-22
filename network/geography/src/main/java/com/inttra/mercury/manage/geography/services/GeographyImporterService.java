package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GeographyImporterService {

    private CountryDao countryDao;
    private SubdivisionDao subdivisionDao;
    private LocationDao locationDao;

    @Inject
    public GeographyImporterService(CountryDao countryDao, SubdivisionDao subdivisionDao, LocationDao locationDao) {
        this.countryDao = countryDao;
        this.locationDao = locationDao;
        this.subdivisionDao = subdivisionDao;
    }

    /**
     * To import geography file details.
     *
     * @param geographyStagingDetail
     * @return boolean
     * */
    public boolean importGeographyStagingDetail(GeographyStagingDetail geographyStagingDetail) {
        // to call import method of relevant importer based on GeographyType
        // return countryImporter.importGeographyStagingDetail(geographyStagingDetail);
        // return subDivisionImporter.importGeographyStagingDetail(geographyStagingDetail);
        // return locationImporter.importGeographyStagingDetail(geographyStagingDetail);
        return false;
    }
}
