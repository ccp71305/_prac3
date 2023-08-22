package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.services.Importer.CountryImporter;
import com.inttra.mercury.manage.geography.services.Importer.LocationImporter;
import com.inttra.mercury.manage.geography.services.Importer.SubDivisionImporter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GeographyStagingDetailImporterService {

    private CountryImporter countryImporter;
    private SubDivisionImporter subDivisionImporter;
    private LocationImporter locationImporter;

    @Inject
    GeographyStagingDetailImporterService(CountryImporter countryImporter,
                                          SubDivisionImporter subDivisionImporter,
                                          LocationImporter locationImporter) {

        this.countryImporter = countryImporter;
        this.subDivisionImporter = subDivisionImporter;
        this.locationImporter = locationImporter;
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
