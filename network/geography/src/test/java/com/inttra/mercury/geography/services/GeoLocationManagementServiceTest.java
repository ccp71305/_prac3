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
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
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
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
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
    public void testGetAllLocationsToExportInChunks() {
        List<LocationDetail> locationData = new ArrayList<>();
        when(locationDao.getAllLocationsToExportWithLimit(anyInt(), anyInt())).thenReturn(locationData);
        List<LocationDetail> actualData = geoLocationManagementService.getAllLocationsToExport();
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
