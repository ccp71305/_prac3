package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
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
import org.mockito.Mock;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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
    private List<Integer> stagingDetailsIds = null;

    @Mock
    InttraPrincipal inttraPrincipal;

    GeographyFileDetails fileDetails;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(GeographyStagingMapper.class, GeographyFileDetailsMapper.class,
                          GeographyManagementMapper.class,
                          CountryMapper.class, CountryMapperReadOnly.class,
                          SubdivisionMapper.class, LocationMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );

    /*@AfterClass
    public void after() {
        for (Integer countryId : countryIds) {
            geographyStagingDetailDao.deleteCountry(countryId);
        }
    }*/

    @Before
    public void setUp() throws Exception {
        stagingDetailsIds = new ArrayList<>();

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

        fileDetails = GeographyFileDetails.builder()
                                            .fileId(1)
                                            .fileName("ImportGeographyFile.xlsx")
                                            .fileDisplayName("importFiles/2023/ImportGeographyFile-2023061790506.xlsx")
                                            .fileS3Path("importFiles/2023/ImportGeographyFile-2023061790506.xlsx")
                                            .status(GeographyFileStatus.SUBMITTED)
                                            .importUser("admin")
                                            .build();

    }

    @Test
    public void testAddNewCountry() throws IOException, InterruptedException {
        File file = Resources.getResourceAsFile("com/inttra/mercury/manage/geography/ImportGeographyFile.xlsx");
        geographyFileDetailsDao.insertGeographyFileDetails(fileDetails);

        fileProcessService.initiateProcessFile(inttraPrincipal, fileDetails, file);
        Thread.sleep(100 * 100 );

        assertEquals(fileDetails.getStatus(), GeographyFileStatus.COMPLETED_WITH_FAILURES);
        /*
        * before merge. changed to
        * assertEquals(fileDetails.getStatus(), GeographyFileStatus.COMPLETED);
        * */
        
    }
}