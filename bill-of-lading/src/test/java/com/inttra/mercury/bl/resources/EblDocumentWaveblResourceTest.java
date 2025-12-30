package com.inttra.mercury.bl.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import com.inttra.mercury.bl.service.providers.WaveblDocumentService;
import com.inttra.mercury.util.JsonSupport;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Base64;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class EblDocumentWaveblResourceTest {

    private static final int COMPANY_ID = 12345;
    private static final String LOGIN_NAME = "test@example.com";
    private static final String DOCUMENT_ID = "doc-123";
    private static final String ACTION_PAGE_URL = "https://wavebl.example.com/action/123";
    private static final String EBL_NUMBER = "EBL123456";
    private static final Integer THIRD_PARTY_ID = 12345;
    private static final Long TIMESTAMP = System.currentTimeMillis();
    private static final String STATUS = "ACTIVE";
    private static final String ACCESS_TOKEN = "token123";

    @Mock private WaveblDocumentService waveblDocumentService;
    @Mock private SecurityContext securityContext;
    @Mock private User user;
    @Mock private InttraPrincipal principal;

    private EblDocumentWaveblResource resource;

    @Before
    public void setUp() {
        resource = new EblDocumentWaveblResource(waveblDocumentService);
    }

    @Test
    public void testConstructor() {
        assertNotNull(resource);
    }

    @Test
    public void testGetLightWaveUrl_Success() {
        doReturn(user).when(securityContext).getUserPrincipal();
        doReturn(COMPANY_ID).when(user).getCompanyId();
        doReturn(LOGIN_NAME).when(user).getLoginName();
        doReturn(ACTION_PAGE_URL).when(waveblDocumentService).generateActionPageUrl(COMPANY_ID, LOGIN_NAME, DOCUMENT_ID);

        String result = resource.getLightWaveUrl(securityContext, DOCUMENT_ID);

        assertEquals(ACTION_PAGE_URL, result);
        verify(waveblDocumentService).generateActionPageUrl(COMPANY_ID, LOGIN_NAME, DOCUMENT_ID);
    }

    @Test(expected = BadRequestException.class)
    public void testGetLightWaveUrl_NullId() {
        doReturn(user).when(securityContext).getUserPrincipal();

        resource.getLightWaveUrl(securityContext, null);
    }

    @Test(expected = BadRequestException.class)
    public void testGetLightWaveUrl_EmptyId() {
        doReturn(user).when(securityContext).getUserPrincipal();

        resource.getLightWaveUrl(securityContext, "");
    }

    @Test
    public void testIncomingTitleDocument_Success() {
        TitleDocumentSummaryADto dto = createValidDto();
        String json = JsonSupport.toJson(dto);
        EblDocument savedDocument = EblDocument.builder().hashKey("hash-123").build();

        doReturn(principal).when(securityContext).getUserPrincipal();
        doReturn(savedDocument).when(waveblDocumentService).saveIncomingDocument(any(TitleDocumentSummaryADto.class), any());

        Response response = resource.incomingTitleDocument(securityContext, json);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(waveblDocumentService).saveIncomingDocument(any(TitleDocumentSummaryADto.class), any());
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyDocumentAndMachineData() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocument(null);
        dto.setDocumentMachineData(null);
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_InvalidBase64Document() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocument("invalid-base64".getBytes());
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_InvalidBase64MachineData() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocument(null);
        dto.setDocumentMachineData("invalid-base64".getBytes());
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_NullThirdPartyId() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setThirdPartyId(null);
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyDocumentId() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocumentId("");
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyEblNumber() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setEblNumber("");
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_NullTimestamp() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setTimestamp(null);
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyStatus() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setStatus("");
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyConsigneeName() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setConsigneeName("");
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyShipperName() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setShipperName("");
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyIssuerName() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setIssuerName("");
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyFrom() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setFrom("");
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyTo() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setTo("");
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testIncomingTitleDocument_EmptyAccessToken() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setAccessToken("");
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.incomingTitleDocument(securityContext, json);
    }

    @Test
    public void testOutgoingTitleDocument_Success() {
        TitleDocumentSummaryADto dto = createValidDto();
        String json = JsonSupport.toJson(dto);
        EblDocument savedDocument = EblDocument.builder().hashKey("hash-123").build();

        doReturn(principal).when(securityContext).getUserPrincipal();
        doReturn(savedDocument).when(waveblDocumentService).saveOutgoingDocument(any(TitleDocumentSummaryADto.class), any());

        Response response = resource.outgoingTitleDocument(securityContext, json);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(waveblDocumentService).saveOutgoingDocument(any(TitleDocumentSummaryADto.class), any());
    }

    @Test(expected = BadRequestException.class)
    public void testOutgoingTitleDocument_EmptyDocumentAndMachineData() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocument(null);
        dto.setDocumentMachineData(null);
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.outgoingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testOutgoingTitleDocument_InvalidBase64Document() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocument("invalid-base64".getBytes());
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.outgoingTitleDocument(securityContext, json);
    }

    @Test(expected = BadRequestException.class)
    public void testOutgoingTitleDocument_NullThirdPartyId() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setThirdPartyId(null);
        String json = JsonSupport.toJson(dto);

        doReturn(principal).when(securityContext).getUserPrincipal();

        resource.outgoingTitleDocument(securityContext, json);
    }

    @Test
    public void testIncomingTitleDocument_WithDocumentMachineDataOnly() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocument(null);
        dto.setDocumentMachineData(Base64.getEncoder().encode("machine-data".getBytes()));
        String json = JsonSupport.toJson(dto);
        EblDocument savedDocument = EblDocument.builder().hashKey("hash-123").build();

        doReturn(principal).when(securityContext).getUserPrincipal();
        doReturn(savedDocument).when(waveblDocumentService).saveIncomingDocument(any(TitleDocumentSummaryADto.class), any());

        Response response = resource.incomingTitleDocument(securityContext, json);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    public void testOutgoingTitleDocument_WithDocumentMachineDataOnly() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocument(null);
        dto.setDocumentMachineData(Base64.getEncoder().encode("machine-data".getBytes()));
        String json = JsonSupport.toJson(dto);
        EblDocument savedDocument = EblDocument.builder().hashKey("hash-123").build();

        doReturn(principal).when(securityContext).getUserPrincipal();
        doReturn(savedDocument).when(waveblDocumentService).saveOutgoingDocument(any(TitleDocumentSummaryADto.class), any());

        Response response = resource.outgoingTitleDocument(securityContext, json);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    public void testIncomingTitleDocument_WithBothDocumentAndMachineData() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocument(Base64.getEncoder().encode("document-data".getBytes()));
        dto.setDocumentMachineData(Base64.getEncoder().encode("machine-data".getBytes()));
        String json = JsonSupport.toJson(dto);
        EblDocument savedDocument = EblDocument.builder().hashKey("hash-123").build();

        doReturn(principal).when(securityContext).getUserPrincipal();
        doReturn(savedDocument).when(waveblDocumentService).saveIncomingDocument(any(TitleDocumentSummaryADto.class), any());

        Response response = resource.incomingTitleDocument(securityContext, json);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    public void testOutgoingTitleDocument_WithBothDocumentAndMachineData() {
        TitleDocumentSummaryADto dto = createValidDto();
        dto.setDocument(Base64.getEncoder().encode("document-data".getBytes()));
        dto.setDocumentMachineData(Base64.getEncoder().encode("machine-data".getBytes()));
        String json = JsonSupport.toJson(dto);
        EblDocument savedDocument = EblDocument.builder().hashKey("hash-123").build();

        doReturn(principal).when(securityContext).getUserPrincipal();
        doReturn(savedDocument).when(waveblDocumentService).saveOutgoingDocument(any(TitleDocumentSummaryADto.class), any());

        Response response = resource.outgoingTitleDocument(securityContext, json);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    private TitleDocumentSummaryADto createValidDto() {
        return TitleDocumentSummaryADto.builder()
                .document(Base64.getEncoder().encode("test-document".getBytes()))
                .documentMachineData(null)
                .thirdPartyId(THIRD_PARTY_ID)
                .documentId(DOCUMENT_ID)
                .eblNumber(EBL_NUMBER)
                .timestamp(TIMESTAMP)
                .status(STATUS)
                .consigneeName("Consignee Company")
                .shipperName("Shipper Company")
                .issuerName("Issuer Company")
                .from("FromCompany")
                .to("ToCompany")
                .accessToken(ACCESS_TOKEN)
                .build();
    }
}
