package com.inttra.mercury.booking.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.outbound.services.DummyOutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationPlan;
import lombok.extern.slf4j.Slf4j;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;
import static org.testng.Assert.fail;

/**
 *
 */
@Slf4j
public class BookingProcessorTaskIntegrationTest extends AbstractIntegrationTest {


    private BookingService service;
    private BookingProcessorTask processor;
    private S3WorkspaceService s3WorkspaceService;
    private PartyLocator partyLocator;
    private OutboundService outboundService;

    @Test(groups = {"integration"})
    public void testConfirmBooking() {
        try {
            s3WorkspaceService = mock(S3WorkspaceService.class);
            partyLocator = mock(PartyLocator.class);
            service = getInstance(BookingService.class);
            outboundService = getInstance(DummyOutboundService.class);

            processor = new BookingProcessorTask(s3WorkspaceService, service, partyLocator, outboundService, mock(EventLogger.class));

            //Given
            Map<String, String> projections = new HashMap<>();
            projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

            MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();
            ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_ca2000.json", ConfirmPendingMessage.class);

            //When
            Message message = mock(Message.class);
            when(message.getBody()).thenReturn(Json.toJsonString(metaData));

            log.error(Json.toJsonString(confirm));
            when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(confirm));
            when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
            processor.process(Collections.singletonList(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }
    
    @Test(groups = {"integration"}) 
    public void testInvalidBookingConfirm() {
        try {
            s3WorkspaceService = mock(S3WorkspaceService.class);
            partyLocator = mock(PartyLocator.class);
            service = getInstance(BookingService.class);
            
            outboundService = getInstance(OutboundServiceImpl.class);
            
            processor = new BookingProcessorTask(s3WorkspaceService, service, partyLocator, outboundService, mock(EventLogger.class));

            ValidationPlan<ConfirmPendingMessage> plan = spy(ValidationPlan.class);
            
            doThrow(new InternalException("Error occurred validating context!")).when(plan).execute(any(), any());
            
            //Given
            Map<String, String> projections = new HashMap<>();
            projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

            MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();
            ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_ca2000.json", ConfirmPendingMessage.class);

            //When
            Message message = mock(Message.class);
            when(message.getBody()).thenReturn(Json.toJsonString(metaData));

            when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(confirm));
            when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
            processor.process(Collections.singletonList(message));
            
        } catch (Exception e) {
            log.error(e.getMessage());
            log.error(e.getLocalizedMessage());
            log.error(e.toString());
            e.printStackTrace();
            fail();
        }
    }

    @Test(groups = {"integration"})
    public void testInvalidLocation() {
        try {
            s3WorkspaceService = mock(S3WorkspaceService.class);
            partyLocator = mock(PartyLocator.class);
            service = getInstance(BookingService.class);

            outboundService = getInstance(OutboundServiceImpl.class);

            processor = new BookingProcessorTask(s3WorkspaceService, service, partyLocator, outboundService, mock(EventLogger.class));
            
            //Given
            Map<String, String> projections = new HashMap<>();
            projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);
            projections.put(MetaData.Projection.FORMAT_ID, "124");
            projections.put(MetaData.Projection.INTEGRATION_PROFILE_FORMAT_ID, "8");
            projections.put(MetaData.Projection.INTEGRATION_PROFILE_ID, "2");


            MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();
            ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_missingunloc.json", ConfirmPendingMessage.class);

            //When
            Message message = mock(Message.class);
            when(message.getBody()).thenReturn(Json.toJsonString(metaData));

            when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(confirm));
            when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
            processor.process(Collections.singletonList(message));

        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }
    
    @Test(groups = {"integration"})
    public void testNonInttraBooking() {
        try {
            s3WorkspaceService = mock(S3WorkspaceService.class);
            partyLocator = mock(PartyLocator.class);
            service = getInstance(BookingService.class);

            outboundService = getInstance(OutboundServiceImpl.class);

            processor = new BookingProcessorTask(s3WorkspaceService, service, partyLocator, outboundService, mock(EventLogger.class));

            //Given
            Map<String, String> projections = new HashMap<>();
            projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);
            projections.put(MetaData.Projection.FORMAT_ID, "124");
            projections.put(MetaData.Projection.INTEGRATION_PROFILE_FORMAT_ID, "8");
            projections.put(MetaData.Projection.INTEGRATION_PROFILE_ID, "2");


            MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();
            ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_mastersupplement.json", ConfirmPendingMessage.class);

            //When
            Message message = mock(Message.class);
            when(message.getBody()).thenReturn(Json.toJsonString(metaData));

            when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(confirm));
            when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
            processor.process(Collections.singletonList(message));

        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test(groups = {"integration"})
    public void testInvalidEnumConfirmBooking() {
        try {
            s3WorkspaceService = mock(S3WorkspaceService.class);
            partyLocator = mock(PartyLocator.class);
            service = getInstance(BookingService.class);
            outboundService = getInstance(DummyOutboundService.class);

            processor = new BookingProcessorTask(s3WorkspaceService, service, partyLocator, outboundService, mock(EventLogger.class));

            //Given
            Map<String, String> projections = new HashMap<>();
            projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

            MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();
            String filename = "src\\test\\resources\\confirmBad.json";
            Path pathToFile = Paths.get(filename);
            Path absolutePath = pathToFile.toAbsolutePath();
            String responseString = new String(Files.readAllBytes(absolutePath), Charset.forName("UTF-8"));

            //When
            Message message = mock(Message.class);
            when(message.getBody()).thenReturn(Json.toJsonString(metaData));

            log.error(responseString);
            when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(responseString);
            when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
            processor.process(Collections.singletonList(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

}
