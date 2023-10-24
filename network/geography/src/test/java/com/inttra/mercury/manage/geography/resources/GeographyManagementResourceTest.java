package com.inttra.mercury.manage.geography.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.manage.geography.model.ComparedGeographyDetail;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.services.GeographyManagementService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;

import static com.inttra.mercury.manage.geography.resources.GeographyManagementResource.GEO_MASTER_DATA_FILE_EXTENSION;
import static com.inttra.mercury.manage.geography.resources.GeographyManagementResource.GEO_MASTER_DATA_FILE_NAME;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class GeographyManagementResourceTest {

    @Mock
    private GeographyManagementService geographyManagementService;

    private GeographyManagementResource geographyManagementResource;
    private static SecurityContext securityContext = null;

    @Before
    public void setUp() {
        geographyManagementService = mock(GeographyManagementService.class);
        geographyManagementResource = new GeographyManagementResource(geographyManagementService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(
                User.builder().userId(123).companyId(1000).companyName("Inttra")
                        .firstName("Test").surName("User")
                        .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                        .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                        .build());
    }

    @Test
    public void testExportGeographyData() {
        StreamingOutput streamingOutput = mock(StreamingOutput.class);
        when(geographyManagementService.getGeographyDataToExport()).thenReturn(streamingOutput);
        String fileName = GEO_MASTER_DATA_FILE_NAME +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                GEO_MASTER_DATA_FILE_EXTENSION;

        Response response = geographyManagementResource.exportGeographyData(securityContext);

        assertNotNull(response);
        assertEquals("application/vnd.ms-excel", response.getHeaderString("Content-Type"));
        assertEquals("attachment; filename=" + fileName, response.getHeaderString("Content-Disposition"));
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(geographyManagementService, times(1)).getGeographyDataToExport();
        verifyNoMoreInteractions(geographyManagementService);
    }


    @Test
    public void testGetGeographyData() {
        GeographyType geographyType = GeographyType.Country ;
        String filename = null;
        GeographyImportStatus importStatus = GeographyImportStatus.STAGED;
        int batchSize = 10;
        int offset = 0;

        GeographyStagingDetails expectedDetails = GeographyStagingDetails.builder().build();

        when(geographyManagementService.getGeographyData(geographyType, filename, importStatus, batchSize, offset))
                .thenReturn(expectedDetails);

        GeographyStagingDetails actualDetails = geographyManagementResource.getGeographyData(
                geographyType, filename, importStatus, batchSize, offset);

        assertEquals(expectedDetails, actualDetails);
        verify(geographyManagementService, times(1)).getGeographyData(geographyType, filename, importStatus, batchSize, offset);
        verifyNoMoreInteractions(geographyManagementService);
    }

    @Test
    public void testInitiateImportValidations() {
        geographyManagementResource.initiateImportValidations();
        verify(geographyManagementService, times(1)).initiateImportValidations();
        verifyNoMoreInteractions(geographyManagementService);
    }

    @Test
    public void testGetComparedGeographyData() throws IOException {
        int stagingId = 1;
        ComparedGeographyDetail comparedDetail = ComparedGeographyDetail.builder().build();

        when(geographyManagementService.getComparedGeographyData(stagingId)).thenReturn(comparedDetail);

        ComparedGeographyDetail result = geographyManagementResource.getComparedGeographyData(stagingId);

        assertEquals(result, comparedDetail);
        verify(geographyManagementService, times(1)).getComparedGeographyData(stagingId);
        verifyNoMoreInteractions(geographyManagementService);
    }

    @Test
    public void testGetUploadedFile() throws URISyntaxException {
        int stagingId = 1;
        int auditId = 1;
        String url = "dummyURL";
        when(geographyManagementService.getUploadFilePresignedUrl(stagingId, auditId)).thenReturn(url);
        Response result = geographyManagementResource.getUploadedFile(stagingId, auditId);
        verify(geographyManagementService, times(1)).getUploadFilePresignedUrl(stagingId, auditId);
        verifyNoMoreInteractions(geographyManagementService);
    }
}
