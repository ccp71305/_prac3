package com.inttra.mercury.manage.geography.services;

import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.StreamingOutput;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static junit.framework.TestCase.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GeographyManagementServiceTest {

    @Mock
    private CountryValidator countryValidator;

    @Mock
    private SubdivisionValidator subdivisionValidator;

    @Mock
    private LocationValidator locationValidator;

    @Mock
    private GeographyManagementDao geographyManagementDao;

    @Mock
    private GeographyStagingDetailDao geographyStagingDetailDao;

    private GeographyManagementService geographyManagementService;

    @Mock
    private AmazonS3 amazonS3;

    @Before
    public void setUp() {
        geographyManagementService = new GeographyManagementService(countryValidator, subdivisionValidator, locationValidator,
                                                                    geographyManagementDao, geographyStagingDetailDao,
                                                                    amazonS3, "");
    }

    @Test
    public void testGetGeographyDataToExport() {
        List<CountryDetail> countryData = Arrays.asList(new CountryDetail(), new CountryDetail());
        List<SubdivisionDetail> subdivisionData = Arrays.asList(new SubdivisionDetail(), new SubdivisionDetail());
        List<LocationDetail> locationData1 = Arrays.asList(new LocationDetail(), new LocationDetail());
        List<LocationDetail> locationData2 = Arrays.asList(new LocationDetail());
        when(geographyManagementDao.getAllCountry()).thenReturn(countryData);
        when(geographyManagementDao.getAllSubDivision()).thenReturn(subdivisionData);
        when(geographyManagementDao.getBatchedLocations(5000, 0)).thenReturn(locationData1);
        when(geographyManagementDao.getBatchedLocations(5000, 2)).thenReturn(locationData2);
        when(geographyManagementDao.getBatchedLocations(5000, 3)).thenReturn(Collections.emptyList());

        StreamingOutput streamingOutput = geographyManagementService.getGeographyDataToExport();

        assertNotNull(streamingOutput);
        verify(geographyManagementDao).getAllCountry();
        verify(geographyManagementDao).getAllSubDivision();
        verify(geographyManagementDao).getBatchedLocations(5000, 0);
        verify(geographyManagementDao).getBatchedLocations(5000, 2);
        verify(geographyManagementDao).getBatchedLocations(5000, 3);
    }
}
