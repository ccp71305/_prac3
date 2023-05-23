package com.inttra.mercury.geography.resources;

import com.inttra.mercury.geography.services.GeographyManagementService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.Response;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GeographyManagementResourceTest {

    @Mock
    private GeographyManagementService geographyManagementService;

    private GeographyManagementResource geographyManagementResource;

    private Response expectedResponse;

    @Before
    public void setUp() {
        geographyManagementService = mock(GeographyManagementService.class);
        geographyManagementResource = new GeographyManagementResource(geographyManagementService);

        expectedResponse = Response.ok().build();
        when(geographyManagementService.getGeographyDataToExport()).thenReturn(expectedResponse);
        when(geographyManagementResource.exportGeographyData()).thenReturn(expectedResponse);

    }

    @Test
    public void testExportGeographyData() {
        Response actualResponse = geographyManagementResource.exportGeographyData();
        assertEquals(expectedResponse, actualResponse);
    }
}
