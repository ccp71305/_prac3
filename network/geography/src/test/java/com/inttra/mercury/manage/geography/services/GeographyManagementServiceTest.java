package com.inttra.mercury.manage.geography.services;

import ch.qos.logback.core.util.FileUtil;
import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.manage.geography.model.ComparedGeographyDetail;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.model.ImportedFileDetails;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyFileDetailsDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import com.inttra.mercury.util.ResourceHelper;
import org.apache.commons.io.FileUtils;
import org.apache.ibatis.io.Resources;
import org.apache.poi.util.TempFile;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.core.StreamingOutput;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GeographyManagementServiceTest {

    @Mock
    private GeographyMasterService geographyMasterService;

    @Mock
    private GeographyStagingDetailDao geographyStagingDetailDao;

    @Mock
    private GeographyFileDetailsDao geographyFileDetailsDao;

    @Mock
    private ImportValidationService importValidationService;

    @Mock
    private GeographyFileProcessService geographyFileProcessService;

    private GeographyManagementService geographyManagementService;

    @Mock
    private GeographyStagingAuditService auditService;

    @Mock
    private AmazonS3 amazonS3;

    @Mock
    InttraPrincipal inttraPrincipal;

    @Before
    public void setUp() {
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        geographyManagementService = new GeographyManagementService(geographyMasterService, auditService,
                geographyStagingDetailDao,
                geographyFileDetailsDao,
                geographyFileProcessService, amazonS3, importValidationService,
                "s3-bucket");
    }

    @Test
    public void testGetGeographyDataToExport() {
        List<CountryDetail> countryData = Arrays.asList(new CountryDetail(), new CountryDetail());
        List<SubdivisionDetail> subdivisionData = Arrays.asList(new SubdivisionDetail(), new SubdivisionDetail());
        List<LocationDetail> locationData1 = Arrays.asList(new LocationDetail(), new LocationDetail());
        List<LocationDetail> locationData2 = Arrays.asList(new LocationDetail());
        when(geographyMasterService.getAllCountry()).thenReturn(countryData);
        when(geographyMasterService.getAllSubDivision()).thenReturn(subdivisionData);
        when(geographyMasterService.getBatchedLocations(5000, 0)).thenReturn(locationData1);
        when(geographyMasterService.getBatchedLocations(5000, 2)).thenReturn(locationData2);
        when(geographyMasterService.getBatchedLocations(5000, 3)).thenReturn(Collections.emptyList());

        StreamingOutput streamingOutput = geographyManagementService.getGeographyDataToExport();

        assertNotNull(streamingOutput);
        verify(geographyMasterService).getAllCountry();
        verify(geographyMasterService).getAllSubDivision();
        verify(geographyMasterService).getBatchedLocations(5000, 0);
        verify(geographyMasterService).getBatchedLocations(5000, 2);
        verify(geographyMasterService).getBatchedLocations(5000, 2);
        verify(geographyMasterService).getBatchedLocations(5000, 3);
    }

    /**
     * Test GeographyData file upload with invalid file format
     * expect IllegalArgumentException
     */
    @Test
    public void uploadInvalidFileFormat() {
        try {
            uploadGeographyData("importfiles/geoMasterinvalidfile.json");
            Assert.fail("Expected IllegalArgumentException but got none");
        } catch (Exception e) {
            if (e instanceof IllegalArgumentException) {
                assertTrue(true);
            } else {
                Assert.fail("Expected IllegalArgumentException but got " + e.getClass().getSimpleName());
            }
        }
    }

    /**
     * Test GeographyData file upload with invalid file size
     * expect IllegalArgumentException
     */
    @Test
    public void uploadEmptyFile() {
        try {
            uploadGeographyData("importfiles/geomasteruploademptyfile.xlsx");
            Assert.fail("Expected IllegalArgumentException but got none");
        } catch (Exception e) {
            if (e instanceof IllegalArgumentException) {
                assertTrue(true);
            } else {
                Assert.fail("Expected IllegalArgumentException but got " + e.getClass().getSimpleName());
            }
        }
    }

    /**
     * Test GeographyData file upload with invalid file content.
     * File extension is .xlsx but file content is not in xlsx format
     * expect IllegalArgumentException
     */
    @Test
    public void uploadInvalidFileData() {
        try {
            uploadGeographyData("importfiles/geomasterinvalidfileformat.xlsx");
            Assert.fail("Expected IllegalArgumentException but got none");
        } catch (Exception e) {
            if (e instanceof IllegalArgumentException) {
                assertTrue(true);
            } else {
                Assert.fail("Expected IllegalArgumentException but got " + e.getClass().getSimpleName());
            }
        }
    }

    /**
     * Test GeographyData file upload with valid file.
     * expect file upload without any error
     */
    @Test
    public void uploadValidFile() throws Exception {
        uploadGeographyData("importfiles/geographyvalidfile.xlsx");
        verify(amazonS3, times(1)).putObject(anyString(), anyString(), any(File.class));
        verify(auditService, times(2)).addGeographyStagingAudit(eq(inttraPrincipal), any(ImportedFileDetails.class),
                anyString());
        verify(importValidationService, times(1)).initiateValidation();
        verifyNoMoreInteractions(amazonS3, auditService, importValidationService);
    }

    private void uploadGeographyData(String resourceFilePath) throws Exception {
        String fileName = Paths.get(resourceFilePath).getFileName().toString();
        geographyManagementService.uploadGeographyData(inttraPrincipal, ResourceHelper.getResource(resourceFilePath),
                fileName, 1024);
    }

    @Test
    public void initiateImportValidations() {
        geographyManagementService.initiateImportValidations();
        verify(importValidationService, times(1)).initiateValidation();
    }

    /**
     * Test to get compared staging & master table value.
     * expect test case passed
     */
    @Test
    public void getComparedGeographyData1() throws IOException {
        int stagingId = 1;
        GeographyStagingDetail stagingDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        when(geographyStagingDetailDao.getGeographyStagingDetail(stagingId)).thenReturn(Optional.of(stagingDetail));

        ComparedGeographyDetail detail = geographyManagementService.getComparedGeographyData(stagingId);

        assertEquals(detail.getStagingDetail(), stagingDetail);
        verify(geographyStagingDetailDao, times(1)).getGeographyStagingDetail(stagingId);
    }

    /**
     * Test to get compared staging & master table value.
     * expect test case passed
     */
    @Test
    public void getComparedGeographyData2() throws IOException {
        int stagingId = 1;
        GeographyStagingDetail stagingDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();
        GeographyStagingDetail masterDetail = GeographyStagingDetail.builder()
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .identifiers(Arrays.asList())
                .alternateNames(Arrays.asList())
                .build();

        Subdivision subdivision = Subdivision.builder()
                .id(1)
                .countryReference(1)
                .standardName("Subdivision 1")
                .identifiers(Arrays.asList())
                .aka(Arrays.asList())
                .build();

        when(geographyStagingDetailDao.getGeographyStagingDetail(stagingId)).thenReturn(Optional.of(stagingDetail));
        when(geographyMasterService.getSubdivisionById(stagingDetail.getSubdivisionId()))
                .thenReturn(Optional.of(subdivision));

        ComparedGeographyDetail detail = geographyManagementService.getComparedGeographyData(stagingId);

        assertEquals(detail.getStagingDetail(), stagingDetail);
        assertEquals(detail.getMasterDetail(), masterDetail);
        verify(geographyStagingDetailDao, times(1)).getGeographyStagingDetail(stagingId);
        verify(geographyMasterService, times(1)).getSubdivisionById(stagingDetail.getSubdivisionId());
    }

    /**
     * Test to get compared staging & master table value.
     * expect test case passed
     */
    @Test
    public void getComparedGeographyData3() throws IOException {
        int stagingId = 1;
        GeographyStagingDetail stagingDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .functionCodes(Arrays.asList())
                .geographyActionType(GeographyActionType.DELETE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();
        GeographyStagingDetail masterDetail = GeographyStagingDetail.builder()
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .functionCodes(Arrays.asList())
                .build();

        Location location = Location.builder()
                .id(1)
                .subdivisionReference(1)
                .countryReference(1)
                .standardName("Location 1")
                .identifiers(Arrays
                        .asList(com.inttra.mercury.geography.model.GeographyIdentifier.<LocationIdentifierType>builder()
                                .type(LocationIdentifierType.ISO3166Alpha3).value("784").build()))
                .aka(Arrays.asList())
                .build();

        when(geographyStagingDetailDao.getGeographyStagingDetail(stagingId)).thenReturn(Optional.of(stagingDetail));
        when(geographyMasterService.getLocationById(stagingDetail.getLocationId())).thenReturn(Optional.of(location));

        ComparedGeographyDetail detail = geographyManagementService.getComparedGeographyData(stagingId);

        assertEquals(detail.getStagingDetail(), stagingDetail);
        assertEquals(detail.getMasterDetail(), masterDetail);
        verify(geographyStagingDetailDao, times(1)).getGeographyStagingDetail(stagingId);
        verify(geographyMasterService, times(1)).getLocationById(stagingDetail.getLocationId());
    }

    @Test
    public void getGeographyData() {
        GeographyType geographyType = GeographyType.Country;
        String fileName = null;
        GeographyImportStatus importStatus = GeographyImportStatus.STAGED;
        int batchSize = 10;
        int offset = 0;

        GeographyStagingDetails expectedDetails = GeographyStagingDetails.builder().build();

        when(geographyStagingDetailDao.getGeographyStagingDetails(geographyType, fileName, importStatus, batchSize,
                offset))
                .thenReturn(expectedDetails);

        GeographyStagingDetails actualDetails = geographyManagementService.getGeographyData(geographyType, fileName,
                importStatus, batchSize, offset);

        assertEquals(expectedDetails, actualDetails);
        verify(geographyStagingDetailDao, times(1)).getGeographyStagingDetails(geographyType, fileName, importStatus,
                batchSize, offset);
        verifyNoMoreInteractions(geographyStagingDetailDao);
    }

    /**
     * Test GeographyData file upload with valid file.
     * expect file upload without any error
     */
    @Test
    public void uploadValidFileTest() throws Exception {

        String fileName = "geographyvalidfile.xlsx";

        File tempFile = TempFile.createTempFile(UUID.randomUUID().toString(), ".xlsx");
        FileUtils.copyInputStreamToFile(ResourceHelper.getResource("importfiles/geographyvalidfile.xlsx"), tempFile);
        InputStream fileInputStream = new FileInputStream(tempFile);

        GeographyFileDetails fileDetails = GeographyFileDetails.builder()
                .fileName(fileName)
                .importUser(inttraPrincipal.calcFullName())
                .status(GeographyFileStatus.SUBMITTED)
                .build();
        // when(geographyFileProcessService.insertGeographyFileDetails(fileDetails)).thenReturn(Optional.ofNullable(fileDetails));

        geographyManagementService.uploadGeographyFile(inttraPrincipal, fileInputStream, fileName,
                FileUtils.sizeOf(tempFile));

        verify(amazonS3, times(1)).putObject(anyString(), anyString(), any(File.class));
        verify(geographyFileDetailsDao, times(1)).insertGeographyFileDetails(any(GeographyFileDetails.class));
        verify(geographyFileProcessService, timeout(1000)).processFileImports(anyString(), nullable(Integer.class),
                any(File.class));

        verifyNoMoreInteractions(amazonS3, geographyFileProcessService);
    }

}
