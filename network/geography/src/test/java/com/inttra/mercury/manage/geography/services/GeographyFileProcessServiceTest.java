package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.Country;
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
import com.inttra.mercury.manage.geography.model.GeographyType;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

public class GeographyFileProcessServiceTest {

    // Approach : 1
    private GeographyStagingDetailDao geographyStagingDetailDao;
    private GeographyFileDetailsDao geographyFileDetailsDao;
    private ImportValidator validatorService;
    private GeographyMasterService masterService;

    private GeographyFileProcessService fileProcessService;


    @Before
    public void setUp() throws Exception {
        geographyFileDetailsDao = mock(GeographyFileDetailsDao.class);
        geographyStagingDetailDao = mock(GeographyStagingDetailDao.class);
        validatorService = mock(ImportValidator.class);
        masterService = mock(GeographyMasterService.class);

        fileProcessService = new GeographyFileProcessService(geographyFileDetailsDao, geographyStagingDetailDao, validatorService, masterService);
    }

    @Test
    public void testProcessFileImports() throws Exception {
        File file = Resources.getResourceAsFile("com/inttra/mercury/manage/geography/ImportGeographyFile.xlsx");
        GeographyFileDetails fileDetails = GeographyFileDetails.builder()
                .fileId(1)
                .fileName("ImportGeographyFile.xlsx")
                .fileDisplayName("importFiles/2023/ImportGeographyFile-2023061790506.xlsx")
                .fileS3Path("importFiles/2023/ImportGeographyFile-2023061790506.xlsx")
                .status(GeographyFileStatus.SUBMITTED)
                .importUser("admin")
                .build();

        when(validatorService.validate(any(GeographyStagingDetail.class))).thenReturn(true);

        fileProcessService.processFileImports("admin", fileDetails.getFileId(), file);

        verify(geographyFileDetailsDao, times(2)).updateGeographyFileStatus(any(Integer.class), any(GeographyFileStatus.class));

        verify(geographyStagingDetailDao, times(10)).insertGeographyStagingDetail(any(GeographyStagingDetail.class));
        verify(geographyStagingDetailDao, times(10)).getLatestGeographyStagingDetail(any(GeographyType.class), any(String.class));

        verify(validatorService, times(10)).validate(any(GeographyStagingDetail.class));
        verify(masterService, times(10)).importGeographyStagingDetail(any(GeographyStagingDetail.class));

        verifyNoMoreInteractions(geographyFileDetailsDao);
    }

    /*
    // Approach : 2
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

        fileProcessService.processFileImports("admin", savedFileDetails.get().getFileId(), file);

        GeographyFileDetails updatedFileDetails = geographyFileDetailsDao.getGeographyFileDetailsById(savedFileDetails.get().getFileId());
        List<GeographyStagingDetail> geographyStagingDetailList = geographyStagingDetailDao.getStagedGeographyStagingDetail(25);

        geographyStagingDetailList.forEach(details -> System.out.println(details));

        assertEquals(10, geographyStagingDetailList.size());
        assertEquals(GeographyFileStatus.COMPLETED, updatedFileDetails.getStatus());
    }
    */

    /*
    // Approach : 3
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

        fileProcessService.processFileImports("admin", savedFileDetails.get().getFileId(), file);

        GeographyFileDetails updatedFileDetails = geographyFileDetailsDao.getGeographyFileDetailsById(savedFileDetails.get().getFileId());
        List<GeographyStagingDetail> geographyStagingDetailList = geographyStagingDetailDao.getStagedGeographyStagingDetail(25);

        geographyStagingDetailList.forEach(details -> System.out.println(details));

        assertEquals(10, geographyStagingDetailList.size());
        assertEquals(GeographyFileStatus.COMPLETED, updatedFileDetails.getStatus());
    }*/
}

