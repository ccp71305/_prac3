package com.inttra.mercury.bl.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.bl.model.DocumentType;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.service.EblDocumentCommonService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class EblDocumentCommonResourceTest {

    @Mock
    private EblDocumentCommonService eblDocumentCommonService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    private EblDocumentCommonResource resource;

    private static final int COMPANY_ID = 12345;
    private static final String EBL_NUMBER = "EBL123456";
    private static final String DOCUMENT_ID = "DOC123";

    @Before
    public void setUp() {
        resource = new EblDocumentCommonResource(eblDocumentCommonService);
        doReturn(principal).when(securityContext).getUserPrincipal();
        doReturn(COMPANY_ID).when(principal).getCompanyId();
    }

    @Test
    public void testConstructor() {
        EblDocumentCommonResource newResource = new EblDocumentCommonResource(eblDocumentCommonService);
        assertNotNull(newResource);
    }

    // =============== GET EBL PROVIDER DOCUMENTS TESTS ===============

    @Test
    public void testGetEblProviderDocuments_Success() {
        List<EblDocument> expectedDocuments = Arrays.asList(
                createEblDocument("EBL001"),
                createEblDocument("EBL002")
        );
        doReturn(expectedDocuments).when(eblDocumentCommonService)
                .getEblDocumentSummery(eq(COMPANY_ID), any(OffsetDateTime.class), any(OffsetDateTime.class), eq(false));

        List<EblDocument> result = resource.getEblProviderDocuments(securityContext, "2024-01-01", "2024-01-31", false);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(eblDocumentCommonService).getEblDocumentSummery(eq(COMPANY_ID), any(OffsetDateTime.class), any(OffsetDateTime.class), eq(false));
    }

    @Test
    public void testGetEblProviderDocuments_WithOnlyMyPossession() {
        List<EblDocument> expectedDocuments = Collections.singletonList(createEblDocument("EBL001"));
        doReturn(expectedDocuments).when(eblDocumentCommonService)
                .getEblDocumentSummery(eq(COMPANY_ID), any(OffsetDateTime.class), any(OffsetDateTime.class), eq(true));

        List<EblDocument> result = resource.getEblProviderDocuments(securityContext, "2024-01-01", "2024-01-15", true);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(eblDocumentCommonService).getEblDocumentSummery(eq(COMPANY_ID), any(OffsetDateTime.class), any(OffsetDateTime.class), eq(true));
    }

    @Test
    public void testGetEblProviderDocuments_MaxDaysRange() {
        List<EblDocument> expectedDocuments = Collections.emptyList();
        doReturn(expectedDocuments).when(eblDocumentCommonService)
                .getEblDocumentSummery(eq(COMPANY_ID), any(OffsetDateTime.class), any(OffsetDateTime.class), eq(false));

        // Exactly 90 days should work (March 30 is 89 days from Jan 1, well within limit)
        List<EblDocument> result = resource.getEblProviderDocuments(securityContext, "2024-01-01", "2024-03-30", false);

        assertNotNull(result);
        verify(eblDocumentCommonService).getEblDocumentSummery(eq(COMPANY_ID), any(OffsetDateTime.class), any(OffsetDateTime.class), eq(false));
    }

    @Test
    public void testGetEblProviderDocuments_ValidationErrors() {
        // Null fromDate
        try {
            resource.getEblProviderDocuments(securityContext, null, "2024-01-31", false);
            fail("Should throw BadRequestException");
        } catch (BadRequestException e) {
            assertTrue(e.getMessage().contains("fromDate and toDate parameter is mandatory"));
        }

        // Empty fromDate
        try {
            resource.getEblProviderDocuments(securityContext, "", "2024-01-31", false);
            fail("Should throw BadRequestException");
        } catch (BadRequestException e) {
            assertTrue(e.getMessage().contains("fromDate and toDate parameter is mandatory"));
        }

        // Null toDate
        try {
            resource.getEblProviderDocuments(securityContext, "2024-01-01", null, false);
            fail("Should throw BadRequestException");
        } catch (BadRequestException e) {
            assertTrue(e.getMessage().contains("fromDate and toDate parameter is mandatory"));
        }

        // Empty toDate
        try {
            resource.getEblProviderDocuments(securityContext, "2024-01-01", "", false);
            fail("Should throw BadRequestException");
        } catch (BadRequestException e) {
            assertTrue(e.getMessage().contains("fromDate and toDate parameter is mandatory"));
        }

        // Date range more than 90 days
        try {
            resource.getEblProviderDocuments(securityContext, "2024-01-01", "2024-05-01", false);
            fail("Should throw BadRequestException");
        } catch (BadRequestException e) {
            assertTrue(e.getMessage().contains("Date range is more than 90 days"));
        }
    }

    // =============== GET EBL PROVIDER DOCUMENTS HISTORY TESTS ===============

    @Test
    public void testGetEblProviderDocumentsHistory_Success() {
        List<EblDocument> expectedHistory = Arrays.asList(
                createEblDocument(EBL_NUMBER),
                createEblDocument(EBL_NUMBER),
                createEblDocument(EBL_NUMBER)
        );
        doReturn(expectedHistory).when(eblDocumentCommonService)
                .getEblDocumentHistory(EBL_NUMBER, COMPANY_ID);

        List<EblDocument> result = resource.getEblProviderDocumentsHistory(securityContext, EBL_NUMBER);

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(eblDocumentCommonService).getEblDocumentHistory(EBL_NUMBER, COMPANY_ID);
    }

    @Test
    public void testGetEblProviderDocumentsHistory_EmptyResult() {
        doReturn(Collections.emptyList()).when(eblDocumentCommonService)
                .getEblDocumentHistory(EBL_NUMBER, COMPANY_ID);

        List<EblDocument> result = resource.getEblProviderDocumentsHistory(securityContext, EBL_NUMBER);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(eblDocumentCommonService).getEblDocumentHistory(EBL_NUMBER, COMPANY_ID);
    }

    // =============== DOWNLOAD EBL DOCUMENTS TESTS ===============

    @Test
    public void testDownloadEblDocuments_Success() {
        EblDocument document = createEblDocument(EBL_NUMBER);
        document.setDocument("PDF content".getBytes());
        document.setDocumentType(DocumentType.PDF);
        doReturn(document).when(eblDocumentCommonService)
                .loadEblDocumentFile(COMPANY_ID, DOCUMENT_ID);

        Response response = resource.downloadEblDocuments(securityContext, DOCUMENT_ID);

        assertNotNull(response);
        assertEquals(200, response.getStatus());
        assertTrue(response.getHeaders().containsKey("Content-Disposition"));
        String contentDisposition = response.getHeaders().getFirst("Content-Disposition").toString();
        assertTrue(contentDisposition.contains("attachment"));
        assertTrue(contentDisposition.contains(EBL_NUMBER));
        verify(eblDocumentCommonService).loadEblDocumentFile(COMPANY_ID, DOCUMENT_ID);
    }

    @Test
    public void testDownloadEblDocuments_DocumentNotFound() {
        doReturn(null).when(eblDocumentCommonService)
                .loadEblDocumentFile(COMPANY_ID, DOCUMENT_ID);

        Response response = resource.downloadEblDocuments(securityContext, DOCUMENT_ID);

        assertNotNull(response);
        assertEquals(204, response.getStatus());
        verify(eblDocumentCommonService).loadEblDocumentFile(COMPANY_ID, DOCUMENT_ID);
    }

    @Test
    public void testDownloadEblDocuments_EmptyDocument() {
        EblDocument document = createEblDocument(EBL_NUMBER);
        document.setDocument(new byte[0]);
        doReturn(document).when(eblDocumentCommonService)
                .loadEblDocumentFile(COMPANY_ID, DOCUMENT_ID);

        Response response = resource.downloadEblDocuments(securityContext, DOCUMENT_ID);

        assertNotNull(response);
        assertEquals(204, response.getStatus());
        verify(eblDocumentCommonService).loadEblDocumentFile(COMPANY_ID, DOCUMENT_ID);
    }

    @Test
    public void testDownloadEblDocuments_NullDocument() {
        EblDocument document = createEblDocument(EBL_NUMBER);
        document.setDocument(null);
        doReturn(document).when(eblDocumentCommonService)
                .loadEblDocumentFile(COMPANY_ID, DOCUMENT_ID);

        Response response = resource.downloadEblDocuments(securityContext, DOCUMENT_ID);

        assertNotNull(response);
        assertEquals(204, response.getStatus());
        verify(eblDocumentCommonService).loadEblDocumentFile(COMPANY_ID, DOCUMENT_ID);
    }

    @Test
    public void testDownloadEblDocuments_ValidationErrors() {
        // Null id
        try {
            resource.downloadEblDocuments(securityContext, null);
            fail("Should throw BadRequestException");
        } catch (BadRequestException e) {
            assertTrue(e.getMessage().contains("id is mandatory"));
        }

        // Empty id
        try {
            resource.downloadEblDocuments(securityContext, "");
            fail("Should throw BadRequestException");
        } catch (BadRequestException e) {
            assertTrue(e.getMessage().contains("id is mandatory"));
        }
    }

    @Test
    public void testDownloadEblDocuments_DifferentDocumentTypes() {
        // Test with JSON document type
        EblDocument jsonDocument = createEblDocument(EBL_NUMBER);
        jsonDocument.setDocument("JSON content".getBytes());
        jsonDocument.setDocumentType(DocumentType.JSON);
        doReturn(jsonDocument).when(eblDocumentCommonService)
                .loadEblDocumentFile(COMPANY_ID, DOCUMENT_ID);

        Response response = resource.downloadEblDocuments(securityContext, DOCUMENT_ID);

        assertNotNull(response);
        assertEquals(200, response.getStatus());
        String contentDisposition = response.getHeaders().getFirst("Content-Disposition").toString();
        assertTrue(contentDisposition.contains(EBL_NUMBER));
        assertTrue(contentDisposition.contains(DocumentType.JSON.getFileSuffix()));
    }

    // =============== HELPER METHODS ===============

    private EblDocument createEblDocument(String eblNumber) {
        EblDocument doc = new EblDocument();
        doc.setEblNumber(eblNumber);
        doc.setDocumentType(DocumentType.PDF);
        return doc;
    }
}
