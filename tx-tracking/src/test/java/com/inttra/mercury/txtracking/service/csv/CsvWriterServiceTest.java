package com.inttra.mercury.txtracking.service.csv;

import com.inttra.mercury.txtracking.exception.TxTrackingException;
import com.inttra.mercury.txtracking.model.ContextForDownload;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CsvWriterServiceTest {

    private CsvWriterService csvWriterService;

    @Mock
    private HttpServletResponse response;

    private StringWriter stringWriter;
    private PrintWriter printWriter;

    @Before
    public void setUp() {
        csvWriterService = new CsvWriterService();
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }

    @Test
    public void testCsvWriter_RequestBooking_Success() throws IOException {
        // given
        when(response.getWriter()).thenReturn(printWriter);

        Map<String, Object> workflow = new HashMap<>();
        workflow.put("workflowId", "WF001");
        workflow.put("xlogId", "XLOG001");
        workflow.put("ediId", "EDI001");
        workflow.put("mftId", "MFT001");
        workflow.put("inttraReferenceNumber", "IRN001");
        workflow.put("bookerId", "BOOKER001");
        workflow.put("bookerName", "Test Booker");
        workflow.put("carrierId", "CARRIER001");
        workflow.put("carrierName", "Test Carrier");
        workflow.put("carrierReferenceNumber", "CRN001");
        workflow.put("channel", "WEB");
        workflow.put("state", "CONFIRMED");
        workflow.put("user", "testuser");
        workflow.put("shipmentId", "SHIP001");
        workflow.put("shipperReferenceNumber", "SRN001");
        workflow.put("forwardersReferenceNumber", "FRN001");
        workflow.put("startTimestamp", "2023-01-01 10:00:00");
        workflow.put("inboundS3FileName", "inbound.xml");
        workflow.put("inftpfilepickuptime", "2023-01-01 09:00:00");
        workflow.put("format", "XML");
        workflow.put("ftpCarrierDeliveryFileName", "delivery.xml");
        workflow.put("ftpCarrierArchiveFileName", "archive.xml");
        workflow.put("ftpCarrierDeliveryDropOff", "2023-01-01 11:00:00");
        workflow.put("endTimestamp", "2023-01-01 12:00:00");
        workflow.put("notifyMeEmails", "test@example.com");
        workflow.put("subscription", "ACTIVE");
        workflow.put("subscriptionEmails", "sub@example.com");
        workflow.put("pushNotificationEmails", "push@example.com");
        workflow.put("tokenErrors", "");
        workflow.put("businessErrorEmails", "");

        List<Map<String, Object>> workflows = Collections.singletonList(workflow);
        GetWorkflowsResult result = new GetWorkflowsResult(1L, workflows);

        // when
        csvWriterService.csvWriter(response, ContextForDownload.requestBooking.toString(), result);

        // then
        String output = stringWriter.toString();
        assertNotNull(output);
        assertTrue(output.contains("Workflow ID"));
        assertTrue(output.contains("WF001"));
        assertTrue(output.contains("XLOG001"));
        assertTrue(output.contains("Test Booker"));
        verify(response, times(1)).getWriter();
    }

    @Test
    public void testCsvWriter_ConfirmBooking_Success() throws IOException {
        // given
        when(response.getWriter()).thenReturn(printWriter);

        Map<String, Object> workflow = new HashMap<>();
        workflow.put("workflowId", "WF002");
        workflow.put("xlogId", "XLOG002");
        workflow.put("ediId", "EDI002");
        workflow.put("inttraReferenceNumber", "IRN002");
        workflow.put("bookerId", "BOOKER002");
        workflow.put("bookerName", "Test Booker 2");
        workflow.put("carrierId", "CARRIER002");
        workflow.put("carrierName", "Test Carrier 2");
        workflow.put("startTimestamp", "2023-01-02 10:00:00");
        workflow.put("endTimestamp", "2023-01-02 12:00:00");

        List<Map<String, Object>> workflows = Collections.singletonList(workflow);
        GetWorkflowsResult result = new GetWorkflowsResult(1L, workflows);

        // when
        csvWriterService.csvWriter(response, ContextForDownload.confirmBooking.toString(), result);

        // then
        String output = stringWriter.toString();
        assertNotNull(output);
        assertTrue(output.contains("Workflow ID"));
        assertTrue(output.contains("WF002"));
        assertTrue(output.contains("Test Booker 2"));
        verify(response, times(1)).getWriter();
    }

    @Test
    public void testCsvWriter_ContainerEvent_Success() throws IOException {
        // given
        when(response.getWriter()).thenReturn(printWriter);

        Map<String, Object> workflow = new HashMap<>();
        workflow.put("workflowId", "WF003");
        workflow.put("xlogId", "XLOG003");
        workflow.put("scac", "MSCU");
        workflow.put("statusEventCode", "LOADED");
        workflow.put("statusEventDate", "2023-01-03");
        workflow.put("statusEventLocation", "USNYC");
        workflow.put("equipmentIdentifier", "CONTAINER001");
        workflow.put("carrierBookingReference", "CBR001");
        workflow.put("billOfLadingReferences", "BOL001");
        workflow.put("mftId", "MFT003");
        workflow.put("inftpfilepickuptime", "2023-01-03 09:00:00");
        workflow.put("originalFileName", "container.xml");
        workflow.put("ediId", "EDI003");
        workflow.put("integrationProfileId", "IP001");
        workflow.put("interchangeControlReferenceNumber", "ICN001");
        workflow.put("documentControlNumber", "DCN001");
        workflow.put("containerEventId", "CE001");
        workflow.put("recipients", "recipient@example.com");
        workflow.put("matchedSI", "SI001");
        workflow.put("matchedBL", "BL001");
        workflow.put("matchedBK", "BK001");
        workflow.put("foundMatchingTransactions", "true");
        workflow.put("ce-splitter", "success");
        workflow.put("visibility-matcher", "success");

        Map<String, String> visibilityInbound = new HashMap<>();
        visibilityInbound.put("status", "completed");
        workflow.put("visibility-inbound", visibilityInbound);

        Map<String, String> ceTransformer = new HashMap<>();
        ceTransformer.put("status", "success");
        workflow.put("ce-transformer", ceTransformer);

        Map<String, String> visibilityOutbound = new HashMap<>();
        visibilityOutbound.put("containerEventOutboundEdiId", "OUTEDI001");
        visibilityOutbound.put("containerEventOutboundCustomer", "CUSTOMER001");
        visibilityOutbound.put("subscriptionHashKey", "HASH001");
        visibilityOutbound.put("containerEventOutboundS3FileName", "outbound.xml");
        visibilityOutbound.put("containerEventOutboundCreateDate", "2023-01-03 10:00:00");
        visibilityOutbound.put("status", "sent");

        List<Map<String, String>> visibilityOutboundList = Collections.singletonList(visibilityOutbound);
        workflow.put("visibility-outbound", visibilityOutboundList);

        List<Map<String, Object>> workflows = Collections.singletonList(workflow);
        GetWorkflowsResult result = new GetWorkflowsResult(1L, workflows);

        // when
        csvWriterService.csvWriter(response, ContextForDownload.containerEvent.toString(), result);

        // then
        String output = stringWriter.toString();
        assertNotNull(output);
        assertTrue(output.contains("Workflow ID"));
        assertTrue(output.contains("WF003"));
        assertTrue(output.contains("CONTAINER001"));
        assertTrue(output.contains("OUTEDI001"));
        assertTrue(output.contains("completed"));
        verify(response, times(1)).getWriter();
    }

    @Test
    public void testCsvWriter_NullWorkflows() throws IOException {
        // given
        when(response.getWriter()).thenReturn(printWriter);

        GetWorkflowsResult result = new GetWorkflowsResult(0L, null);

        // when
        csvWriterService.csvWriter(response, ContextForDownload.requestBooking.toString(), result);

        // then
        String output = stringWriter.toString();
        assertNotNull(output);
        assertTrue(output.contains("Workflow ID"));
        verify(response, times(1)).getWriter();
    }

    @Test
    public void testCsvWriter_NullResult() throws IOException {
        // given
        when(response.getWriter()).thenReturn(printWriter);

        // when
        csvWriterService.csvWriter(response, ContextForDownload.requestBooking.toString(), null);

        // then
        String output = stringWriter.toString();
        assertNotNull(output);
        assertTrue(output.contains("Workflow ID"));
        verify(response, times(1)).getWriter();
    }

    @Test
    public void testCsvWriter_ConfirmBooking_AllFields() throws IOException {
        // given
        when(response.getWriter()).thenReturn(printWriter);

        Map<String, Object> workflow = new HashMap<>();
        workflow.put("workflowId", "WF013");
        workflow.put("xlogId", "XLOG013");
        workflow.put("ediId", "EDI013");
        workflow.put("mftId", "MFT013");
        workflow.put("inttraReferenceNumber", "IRN013");
        workflow.put("bookerId", "BOOKER013");
        workflow.put("bookerName", "Confirm Booker");
        workflow.put("carrierId", "CARRIER013");
        workflow.put("carrierName", "Confirm Carrier");
        workflow.put("carrierReferenceNumber", "CRN013");
        workflow.put("channel", "EDI");
        workflow.put("state", "PENDING");
        workflow.put("shipmentId", "SHIP013");
        workflow.put("shipperReferenceNumber", "SRN013");
        workflow.put("forwardersReferenceNumber", "FRN013");
        workflow.put("startTimestamp", "2023-01-13 10:00:00");
        workflow.put("inboundS3FileName", "confirm_inbound.xml");
        workflow.put("inftpfilepickuptime", "2023-01-13 09:00:00");
        workflow.put("format", "EDI");
        workflow.put("ftpCustomerDeliveryFileName", "customer_delivery.xml");
        workflow.put("ftpCustomerArchiveFileName", "customer_archive.xml");
        workflow.put("ftpCustomerDeliveryDropOff", "2023-01-13 11:00:00");
        workflow.put("endTimestamp", "2023-01-13 12:00:00");
        workflow.put("notifyMeEmails", "notify@example.com");
        workflow.put("subscription", "ACTIVE");
        workflow.put("subscriptionEmails", "subscription@example.com");
        workflow.put("tokenErrors", "error1");
        workflow.put("businessErrorEmails", "error@example.com");

        List<Map<String, Object>> workflows = Collections.singletonList(workflow);
        GetWorkflowsResult result = new GetWorkflowsResult(1L, workflows);

        // when
        csvWriterService.csvWriter(response, ContextForDownload.confirmBooking.toString(), result);

        // then
        String output = stringWriter.toString();
        assertNotNull(output);
        assertTrue(output.contains("WF013"));
        assertTrue(output.contains("Confirm Booker"));
        assertTrue(output.contains("Confirm Carrier"));
        assertTrue(output.contains("customer_delivery.xml"));
        verify(response, times(1)).getWriter();
    }

    @Test
    public void testCsvWriter_ContainerEvent_AllFields() throws IOException {
        // given
        when(response.getWriter()).thenReturn(printWriter);

        Map<String, Object> workflow = new HashMap<>();
        workflow.put("workflowId", "WF014");
        workflow.put("xlogId", "XLOG014");
        workflow.put("scac", "CMDU");
        workflow.put("statusEventCode", "DISCHARGED");
        workflow.put("statusEventDate", "2023-01-14");
        workflow.put("statusEventLocation", "USOAK");
        workflow.put("equipmentIdentifier", "CONTAINER014");
        workflow.put("carrierBookingReference", "CBR014");
        workflow.put("billOfLadingReferences", "BOL014");
        workflow.put("mftId", "MFT014");
        workflow.put("inftpfilepickuptime", "2023-01-14 09:00:00");
        workflow.put("originalFileName", "container014.xml");
        workflow.put("ediId", "EDI014");
        workflow.put("integrationProfileId", "IP014");
        workflow.put("interchangeControlReferenceNumber", "ICN014");
        workflow.put("documentControlNumber", "DCN014");
        workflow.put("containerEventId", "CE014");
        workflow.put("recipients", "recipient014@example.com");
        workflow.put("matchedSI", "SI014");
        workflow.put("matchedBL", "BL014");
        workflow.put("matchedBK", "BK014");
        workflow.put("foundMatchingTransactions", "true");
        workflow.put("ce-splitter", "success");
        workflow.put("visibility-matcher", "completed");

        Map<String, String> visibilityInbound = new HashMap<>();
        visibilityInbound.put("status", "finished");
        workflow.put("visibility-inbound", visibilityInbound);

        Map<String, String> ceTransformer = new HashMap<>();
        ceTransformer.put("status", "transformed");
        workflow.put("ce-transformer", ceTransformer);

        List<Map<String, Object>> workflows = Collections.singletonList(workflow);
        GetWorkflowsResult result = new GetWorkflowsResult(1L, workflows);

        // when
        csvWriterService.csvWriter(response, ContextForDownload.containerEvent.toString(), result);

        // then
        String output = stringWriter.toString();
        assertNotNull(output);
        assertTrue(output.contains("WF014"));
        assertTrue(output.contains("DISCHARGED"));
        assertTrue(output.contains("finished"));
        assertTrue(output.contains("transformed"));
        verify(response, times(1)).getWriter();
    }

}

