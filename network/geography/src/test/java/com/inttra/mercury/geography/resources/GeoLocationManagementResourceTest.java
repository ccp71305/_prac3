package com.inttra.mercury.geography.resources;

import com.inttra.mercury.geography.services.GeoLocationManagementService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.Response;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GeoLocationManagementResourceTest {

    @Mock
    private GeoLocationManagementService geoLocationManagementService;

    private GeoLocationManagementResource geoLocationManagementResource;

    private Response expectedResponse;

    @Before
    public void setUp() {
        geoLocationManagementService = mock(GeoLocationManagementService.class);
        geoLocationManagementResource = new GeoLocationManagementResource(geoLocationManagementService);

        expectedResponse = Response.ok().build();
        when(geoLocationManagementService.getGeographyDataToExport()).thenReturn(expectedResponse);
        when(geoLocationManagementResource.exportGeographyData()).thenReturn(expectedResponse);

    }

    @Test
    public void testExportGeographyData() {
        Response actualResponse = geoLocationManagementResource.exportGeographyData();
        assertEquals(expectedResponse, actualResponse);
    }
}
