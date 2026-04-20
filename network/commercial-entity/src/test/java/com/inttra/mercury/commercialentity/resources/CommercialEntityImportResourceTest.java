package com.inttra.mercury.commercialentity.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.util.Collections;
import java.util.Map;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetails;
import com.inttra.mercury.commercialentity.services.CommercialEntityImportService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;

@ExtendWith(MockitoExtension.class)
class CommercialEntityImportResourceTest {

    @Mock
    private CommercialEntityImportService commercialEntityImportService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private HttpServletRequest request;

    @Mock
    private FormDataContentDisposition fileDetail;

    private CommercialEntityImportResource resource;

    @BeforeEach
    void setUp() {
        resource = new CommercialEntityImportResource(commercialEntityImportService);
    }

    @Test
    void importCommercialEntityData_returnsAcceptedWithFileId_whenAuthorized() throws Exception {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        when(request.getHeader("Content-Length")).thenReturn("128");
        when(fileDetail.getFileName()).thenReturn("commercial-entity.xlsx");
        when(commercialEntityImportService.uploadImportFile(any(), any(), eq("commercial-entity.xlsx"), eq(128L)))
                .thenReturn(42);

        Response response = resource.importCommercialEntityData(
                securityContext,
                request,
                new ByteArrayInputStream("demo".getBytes()),
                fileDetail);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getEntity();
        assertEquals(42, body.get("fileId"));
        verify(commercialEntityImportService).uploadImportFile(any(), any(), eq("commercial-entity.xlsx"), eq(128L));
    }

    @Test
    void importCommercialEntityData_throwsForbidden_whenPrincipalIsNotInttraCompany() throws Exception {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(2000));

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> resource.importCommercialEntityData(
                        securityContext,
                        request,
                        new ByteArrayInputStream("demo".getBytes()),
                        fileDetail));

        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
        verify(commercialEntityImportService, never()).uploadImportFile(any(), any(), any(), any(Long.class));
    }

    @Test
    void getImportFiles_returnsServicePayload_whenAuthorized() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        when(commercialEntityImportService.getImportFilesTotalCount()).thenReturn(5);
        when(commercialEntityImportService.getImportFiles(25, 0)).thenReturn(Collections.emptyList());

        Response response = resource.getImportFiles(securityContext, 25, 0);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getEntity();
        assertEquals(5, body.get("totalCount"));
        assertNotNull(body.get("results"));
    }

    @Test
    void getStagingDetails_delegatesToService_whenAuthorized() {
        CommercialEntityStagingDetails expected = CommercialEntityStagingDetails.builder().totalCount(1).build();
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        when(commercialEntityImportService.getStagingDetails(10, null, 50, 0)).thenReturn(expected);

        CommercialEntityStagingDetails actual = resource.getStagingDetails(securityContext, 10, null, 50, 0);

        assertEquals(expected, actual);
        verify(commercialEntityImportService).getStagingDetails(10, null, 50, 0);
    }

    @Test
    void getImportResult_returnsExcelResponse_whenAuthorized() {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        when(commercialEntityImportService.getResultExcel(7)).thenReturn(outputStream -> {
        });

        Response response = resource.getImportResult(securityContext, 7);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getHeaderString("Content-Disposition"));
        assertEquals("application/vnd.ms-excel", response.getHeaderString("Content-Type"));
    }

    @Test
    void getImportFileDownloadUrl_returnsTemporaryRedirect_whenAuthorized() throws Exception {
        when(securityContext.getUserPrincipal()).thenReturn(principalWithCompanyId(1000));
        when(commercialEntityImportService.getImportFilePresignedUrl(9)).thenReturn("https://example.com/signed");

        Response response = resource.getImportFileDownloadUrl(securityContext, 9);

        assertEquals(Response.Status.TEMPORARY_REDIRECT.getStatusCode(), response.getStatus());
        assertEquals(new URI("https://example.com/signed"), response.getLocation());
    }

    private InttraPrincipal principalWithCompanyId(int companyId) {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setCompanyId(companyId);
        return principal;
    }
}
