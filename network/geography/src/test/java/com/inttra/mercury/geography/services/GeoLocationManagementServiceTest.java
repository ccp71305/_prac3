package com.inttra.mercury.geography.services;

import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.geography.services.GeoLocationManagementService;
import com.inttra.mercury.geography.model.CountryDetail;
import com.inttra.mercury.geography.model.LocationDetail;
import com.inttra.mercury.geography.model.SubdivisionDetail;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static junit.framework.TestCase.assertNotNull;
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
    public void testGetGeographyDataToExport() {
        List<CountryDetail> countryList = new ArrayList<>();
        List<SubdivisionDetail> subdivisionList = new ArrayList<>();
        List<LocationDetail> locationList = new ArrayList<>();

        when(countryDao.getAllCountryToExport()).thenReturn(countryList);
        when(subdivisionDao.getAllSubDivisionToExport()).thenReturn(subdivisionList);
        when(locationDao.getAllLocationsToExportWithLimit(anyInt(), anyInt())).thenReturn(locationList);

        Response response = geoLocationManagementService.getGeographyDataToExport();

        assertNotNull(response);
        assertEquals("application/vnd.ms-excel", response.getHeaderString("Content-Type"));
        assertEquals("attachment; filename=geomasterdata.xlsx", response.getHeaderString("Content-Disposition"));

        verify(excelWriter, times(2)).writeToSheet(any(ResultSheet.class));
        verify(excelWriter).getWorkBookAsStreaming();
    }

    @Test
    public void testGetAllCountryToExport() {
        List<CountryDetail> countryList = Arrays.asList(new CountryDetail(), new CountryDetail());
        when(countryDao.getAllCountryToExport()).thenReturn(countryList);

        List<CountryDetail> result = geoLocationManagementService.getAllCountryToExport();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void testGetAllSubDivisionToExport() {
        List<SubdivisionDetail> subdivisionList = Collections.singletonList(new SubdivisionDetail());
        when(subdivisionDao.getAllSubDivisionToExport()).thenReturn(subdivisionList);

        List<SubdivisionDetail> result = geoLocationManagementService.getAllSubDivisionToExport();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetAllLocationsToExport() {
        List<LocationDetail> locationList = Arrays.asList(new LocationDetail(), new LocationDetail());
        when(locationDao.getAllLocationsToExportWithLimit(anyInt(), anyInt())).thenReturn(locationList);

        List<LocationDetail> result = geoLocationManagementService.getAllLocationsToExport(0);

        assertNotNull(result);
        assertEquals(2, result.size());
    }
}
