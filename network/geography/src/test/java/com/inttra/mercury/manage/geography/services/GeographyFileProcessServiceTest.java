package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyFileDetailsDao;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyFileDetailsMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyManagementMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyStagingMapper;
import org.apache.ibatis.io.Resources;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;

public class GeographyFileProcessServiceTest {

    private GeographyStagingDetailDao geographyStagingDetailDao;
    private GeographyFileDetailsDao geographyFileDetailsDao;
    private ImportValidator validatorService;
    private GeographyMasterService importerService;

    private CountryValidator countryValidator;
    private SubdivisionValidator subdivisionValidator;
    private LocationValidator locationValidator;
    private CountryDao countryDao;
    private SubdivisionDao subdivisionDao;
    private LocationDao locationDao;
    private GeographyManagementDao managementDao;

    private GeographyFileProcessService fileProcessService;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(GeographyStagingMapper.class, GeographyFileDetailsMapper.class,
                          GeographyManagementMapper.class,
                          CountryMapper.class, CountryMapperReadOnly.class,
                          SubdivisionMapper.class, LocationMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );

    @Before
    public void setUp() throws Exception {

        geographyFileDetailsDao = databaseRule.getInstance(GeographyFileDetailsDao.class);
        geographyStagingDetailDao = databaseRule.getInstance(GeographyStagingDetailDao.class);

        countryDao = databaseRule.getInstance(CountryDao.class);
        subdivisionDao = databaseRule.getInstance(SubdivisionDao.class);
        locationDao = databaseRule.getInstance(LocationDao.class);
        managementDao = databaseRule.getInstance(GeographyManagementDao.class);

        countryValidator = new CountryValidator(countryDao, geographyStagingDetailDao);
        subdivisionValidator = new SubdivisionValidator(subdivisionDao, geographyStagingDetailDao);
        locationValidator = new LocationValidator(locationDao, geographyStagingDetailDao);

        validatorService = new ImportValidator(countryValidator, subdivisionValidator, locationValidator);
        importerService = new GeographyMasterService(countryDao, subdivisionDao, locationDao, managementDao);

        fileProcessService = new GeographyFileProcessService(geographyFileDetailsDao, geographyStagingDetailDao, validatorService, importerService);
    }

    /*
    * Test GeographyData file upload with ImportGeographyFile file which test ADD, UPDATE, DELETE of Country, Sub-Division, Location
    * Total 9 GeographyStagingDetail record will be created.
    * */
    @Test
    public void testProcessFileImports() throws IOException {
        File file = Resources.getResourceAsFile("com/inttra/mercury/manage/geography/ImportGeographyFile.xlsx");
        GeographyFileDetails fileDetails = GeographyFileDetails.builder()
                .fileId(1)
                .fileName("ImportGeographyFile.xlsx")
                .fileDisplayName("importFiles/2023/ImportGeographyFile-2023061790506.xlsx")
                .fileS3Path("importFiles/2023/ImportGeographyFile-2023061790506.xlsx")
                .status(GeographyFileStatus.SUBMITTED)
                .importUser("admin")
                .build();
        Optional<GeographyFileDetails> savedFileDetails = geographyFileDetailsDao.insertGeographyFileDetails(fileDetails);

        List<GeographyStagingDetail> beforeGeographyStagingDetailList = geographyStagingDetailDao.getAllGeographyStagingDetails();
        List<Country> beforeCountryList = countryDao.getAllCountry();
        List<Subdivision> beforeSubdivisionList = subdivisionDao.getAllSubdivision();
        List<Location> beforeLocationList = locationDao.getAllLocation();

        fileProcessService.processFileImports("admin", savedFileDetails.get().getFileId(), file);

        GeographyFileDetails updatedFileDetails = geographyFileDetailsDao.getGeographyFileDetailsById(savedFileDetails.get().getFileId());
        List<GeographyStagingDetail> afterGeographyStagingDetailList = geographyStagingDetailDao.getAllGeographyStagingDetails();
        List<Country> afterCountryList = countryDao.getAllCountry();
        List<Subdivision> afterSubdivisionList = subdivisionDao.getAllSubdivision();
        List<Location> afterLocationList = locationDao.getAllLocation();

        assertEquals(beforeGeographyStagingDetailList.size() + 9, afterGeographyStagingDetailList.size());
        assertEquals(beforeCountryList.size() + 1, afterCountryList.size());
        assertEquals(beforeSubdivisionList.size() + 1, afterSubdivisionList.size());
        assertEquals(beforeLocationList.size() + 1, afterLocationList.size());
        assertEquals(GeographyFileStatus.COMPLETED, updatedFileDetails.getStatus());
    }
}

