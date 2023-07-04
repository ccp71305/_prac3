package com.inttra.mercury.manage.geography.services;

import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import org.apache.commons.io.FileUtils;
import org.apache.ibatis.io.Resources;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.ProcessingException;
import javax.ws.rs.core.StreamingOutput;
import java.io.File;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static junit.framework.TestCase.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GeographyManagementServiceTest {

    @Mock
    private GeographyMasterService geographyMasterService;

    @Mock
    private GeographyStagingDetailDao geographyStagingDetailDao;

    @Mock
    private ImportValidationService importValidationService;

    private GeographyManagementService geographyManagementService;

    @Mock
    private GeographyStagingAuditService auditService;

    @Mock
    private AmazonS3 amazonS3;

    @Before
    public void setUp() {
      geographyManagementService = new GeographyManagementService(geographyMasterService, auditService, geographyStagingDetailDao,
                                                                    amazonS3, importValidationService, "");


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
    @Test(expected = IllegalArgumentException.class)
    public void uploadInvalidFileFormat() throws Exception {
        InputStream fileInputStream = Resources.getResourceAsStream("com/inttra/mercury/manage/geography/GeoMasterInvalidFile.json");
        File file = Resources.getResourceAsFile("com/inttra/mercury/manage/geography/GeoMasterInvalidFile.json");
        String fileName = "GeoMasterInvalidFile.json";

        geographyManagementService.uploadGeographyData(fileInputStream, fileName, FileUtils.sizeOf(file));

        verify(geographyManagementService, times(1)).validateFile(fileName, FileUtils.sizeOf(file));
        verify(geographyManagementService, never()).uploadFileInAmazonS3(any(File.class), fileName);
        verify(geographyManagementService, never()).processImports(any(), any(File.class));
        verify(geographyManagementService, never()).initiateImportValidations();
    }

    /**
     * Test GeographyData file upload with invalid file size
     * expect IllegalArgumentException
     */
    @Test(expected = IllegalArgumentException.class)
    public void uploadHugeFile() throws Exception {
        InputStream fileInputStream = Resources.getResourceAsStream("com/inttra/mercury/manage/geography/GeoMasterUploadEmptyFile.xlsx");
        File file = Resources.getResourceAsFile("com/inttra/mercury/manage/geography/GeoMasterUploadEmptyFile.xlsx");
        String fileName = "GeoMasterUploadEmptyFile.xlsx";

        geographyManagementService.uploadGeographyData(fileInputStream, fileName, 21 * 1024 * 1024);

        verify(geographyManagementService, times(1)).validateFile(fileName, FileUtils.sizeOf(file));
        verify(geographyManagementService, never()).uploadFileInAmazonS3(any(File.class), fileName);
        verify(geographyManagementService, never()).processImports(any(), any(File.class));
        verify(geographyManagementService, never()).initiateImportValidations();
    }

    /**
     * Test GeographyData file upload with invalid file content.
     * File extension is .xlsx but file content is not in xlsx format
     * expect IllegalArgumentException
     */
    @Test(expected = ProcessingException.class)
    public void uploadInvalidFileData() throws Exception {
        InputStream fileInputStream = Resources.getResourceAsStream("com/inttra/mercury/manage/geography/GeoMasterInvalidFileFormat.xlsx");
        File file = Resources.getResourceAsFile("com/inttra/mercury/manage/geography/GeoMasterInvalidFileFormat.xlsx");
        String fileName = "GeoMasterInvalidFileFormat.xlsx";

        geographyManagementService.uploadGeographyData(fileInputStream, fileName, FileUtils.sizeOf(file));

        verify(geographyManagementService, times(1)).validateFile(fileName, FileUtils.sizeOf(file));
        verify(geographyManagementService, never()).uploadFileInAmazonS3(any(File.class), fileName);
        verify(geographyManagementService, never()).processImports(any(), any(File.class));
        verify(geographyManagementService, never()).initiateImportValidations();
    }

    @Test(expected = ProcessingException.class)
    public void uploadFile() throws Exception {
        InputStream fileInputStream = Resources.getResourceAsStream("com/inttra/mercury/manage/geography/GeoMasterInvalidFileFormat.xlsx");
        File file = Resources.getResourceAsFile("com/inttra/mercury/manage/geography/GeoMasterInvalidFileFormat.xlsx");
        String fileName = "GeoMasterInvalidFileFormat.xlsx";

        geographyManagementService.uploadGeographyData(fileInputStream, fileName, FileUtils.sizeOf(file));

        verify(geographyManagementService, times(1)).validateFile(fileName, FileUtils.sizeOf(file));
        verify(geographyManagementService, never()).uploadFileInAmazonS3(any(File.class), fileName);
        verify(geographyManagementService, never()).processImports(any(), any(File.class));
        verify(geographyManagementService, never()).initiateImportValidations();
    }


    @Test
    public void initiateImportValidations() {
        geographyManagementService.initiateImportValidations();
        verify(importValidationService, times(1)).initiateValidation();
    }
}
