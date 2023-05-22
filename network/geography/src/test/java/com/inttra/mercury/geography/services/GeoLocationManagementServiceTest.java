package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.services.GeoLocationManagementService;
import com.inttra.mercury.geography.model.CountryDetail;
import com.inttra.mercury.geography.model.LocationDetail;
import com.inttra.mercury.geography.model.SubdivisionDetail;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.excel.ExcelWriter;
import com.inttra.mercury.geography.excel.ResultSheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.StreamingOutput;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class GeoLocationManagementServiceTest {

    @Mock
    private CountryDao countryDao;

    @Mock
    private SubdivisionDao subdivisionDao;

    @Mock
    private LocationDao locationDao;

    @Mock
    private ExcelWriter excelWriter;

    private GeoLocationManagementService geoLocationManagementService;

    @Before
    public void setUp() {
        countryDao = mock(CountryDao.class);
        subdivisionDao = mock(SubdivisionDao.class);
        locationDao = mock(LocationDao.class);
        excelWriter = mock(ExcelWriter.class);

        geoLocationManagementService = new GeoLocationManagementService(countryDao, subdivisionDao, locationDao, excelWriter);
    }

    @Test
    public void testGetGeographyDataToExportInChunks() throws IOException {
        List<CountryDetail> countryData = new ArrayList<>();
        when(countryDao.getAllCountryToExportWithLimit(anyInt(), anyInt())).thenReturn(countryData);

        List<SubdivisionDetail> subdivisionData = new ArrayList<>();
        when(subdivisionDao.getAllSubDivisionToExportWithLimit(anyInt(), anyInt())).thenReturn(subdivisionData);

        List<LocationDetail> locationData = new ArrayList<>();
        when(locationDao.getAllLocationsToExportWithLimit(anyInt(), anyInt())).thenReturn(locationData);

        Workbook workbook = mock(Workbook.class);
        when(excelWriter.createWorkbook()).thenReturn(workbook);

        ResultSheet countrySheet = mock(ResultSheet.class);
        ResultSheet subDivisionSheet = mock(ResultSheet.class);
        ResultSheet locationSheet = mock(ResultSheet.class);

        when(geoLocationManagementService.getResultSheet("Country", 1, countryData, CountryDetail.class))
                .thenReturn(countrySheet);
        when(geoLocationManagementService.getResultSheet("Sub-Division", 1, subdivisionData, SubdivisionDetail.class))
                .thenReturn(subDivisionSheet);
        when(geoLocationManagementService.getResultSheet("Locations", 1, locationData, LocationDetail.class))
                .thenReturn(locationSheet);

        OutputStream outputStream = mock(OutputStream.class);
        doNothing().when(workbook).write(outputStream);

        Response expectedResponse = Response.ok().build();

        Response actualResponse = geoLocationManagementService.getGeographyDataToExport(true);
        assertEquals(expectedResponse.getStatus(), actualResponse.getStatus());

        verify(excelWriter).writeToSheet(workbook, countrySheet);
        verify(excelWriter).writeToSheet(workbook, subDivisionSheet);
        verify(excelWriter).writeToSheet(workbook, locationSheet);
        verify(outputStream).flush();
        verify(workbook).close();
    }

    @Test
    public void testGetAllCountryToExportInChunks() {
        List<CountryDetail> countryData = new ArrayList<>();
        when(countryDao.getAllCountryToExportWithLimit(anyInt(), anyInt())).thenReturn(countryData);
        List<CountryDetail> actualData = geoLocationManagementService.getAllCountryToExportInChunks();
        assertEquals(countryData, actualData);
    }

    @Test
    public void testGetAllSubDivisionToExportInChunks() {
        List<SubdivisionDetail> subdivisionData = new ArrayList<>();
        when(subdivisionDao.getAllSubDivisionToExportWithLimit(anyInt(), anyInt())).thenReturn(subdivisionData);
        List<SubdivisionDetail> actualData = geoLocationManagementService.getAllSubDivisionToExportInChunks();
        assertEquals(subdivisionData, actualData);
    }

    @Test
    public void testGetAllLocationsToExportInChunks() {
        List<LocationDetail> locationData = new ArrayList<>();
        when(locationDao.getAllLocationsToExportWithLimit(anyInt(), anyInt())).thenReturn(locationData);
        List<LocationDetail> actualData = geoLocationManagementService.getAllLocationsToExportInChunks();
        assertEquals(locationData, actualData);
    }

    @Test
    public void testGetAllCountryToExport() {
        List<CountryDetail> countryData = new ArrayList<>();
        when(countryDao.getAllCountryToExport()).thenReturn(countryData);
        List<CountryDetail> actualData = geoLocationManagementService.getAllCountryToExport();
        assertEquals(countryData, actualData);
    }

    @Test
    public void testGetAllSubDivisionToExport() {
        List<SubdivisionDetail> subdivisionData = new ArrayList<>();
        when(subdivisionDao.getAllSubDivisionToExport()).thenReturn(subdivisionData);
        List<SubdivisionDetail> actualData = geoLocationManagementService.getAllSubDivisionToExport();
        assertEquals(subdivisionData, actualData);
    }

    @Test
    public void testGetAllLocationsToExport() {
        List<LocationDetail> locationData = new ArrayList<>();
        when(locationDao.getAllLocationsToExport()).thenReturn(locationData);
        List<LocationDetail> actualData = geoLocationManagementService.getAllLocationsToExport();
        assertEquals(locationData, actualData);
    }

    @Test
    public void testGetResultSheet() {
        String sheetName = "Sheet";
        int rowsOffSet = 1;
        List<Object> results = new ArrayList<>();
        Class<?> headerClass = Object.class;

        ResultSheet expectedSheet = ResultSheet.builder()
                .name(sheetName)
                .rowsOffSet(rowsOffSet)
                .results(results)
                .headerClass(headerClass)
                .build();

        ResultSheet actualSheet = geoLocationManagementService.getResultSheet(sheetName, rowsOffSet, results, headerClass);

        assertEquals(expectedSheet, actualSheet);
    }
}
