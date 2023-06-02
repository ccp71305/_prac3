package com.inttra.mercury.manage.geography.resources;

import com.inttra.mercury.manage.geography.services.GeographyManagementService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.inttra.mercury.manage.geography.resources.GeographyManagementResource.GEO_MASTER_DATA_FILE_EXTENSION;
import static com.inttra.mercury.manage.geography.resources.GeographyManagementResource.GEO_MASTER_DATA_FILE_NAME;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.StreamingOutput;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RunWith(MockitoJUnitRunner.class)
public class GeographyManagementResourceTest {

    @Mock
    private GeographyManagementService geographyManagementService;

    private GeographyManagementResource geographyManagementResource;

    @Before
    public void setUp() {
        geographyManagementService = mock(GeographyManagementService.class);
        geographyManagementResource = new GeographyManagementResource(geographyManagementService);
    }

    @Test
    public void testExportGeographyData() {
        StreamingOutput streamingOutput = mock(StreamingOutput.class);
        when(geographyManagementService.getGeographyDataToExport()).thenReturn(streamingOutput);
        String fileName = GEO_MASTER_DATA_FILE_NAME +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                GEO_MASTER_DATA_FILE_EXTENSION;

        Response response = geographyManagementResource.exportGeographyData();

        assertNotNull(response);
        assertEquals("application/vnd.ms-excel", response.getHeaderString("Content-Type"));
        assertEquals("attachment; filename=" + fileName, response.getHeaderString("Content-Disposition"));
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(geographyManagementService).getGeographyDataToExport();
    }

}
