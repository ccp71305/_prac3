package com.inttra.mercury.booking.inbound;

import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.outbound.services.DummyOutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationPlan;
import lombok.extern.slf4j.Slf4j;
import org.testng.annotations.Test;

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
    private MigrationLogic migrationLogic;
    private BookingConfig bookingConfig;
    private NonInttraBookingValidator nonInttraBookingValidator;
    private SQSClient sqsClient;

    @Test(groups = {"integration"})
    public void testConfirmBooking() {
        try {
            s3WorkspaceService = mock(S3WorkspaceService.class);
            partyLocator = mock(PartyLocator.class);
            service = getInstance(BookingService.class);
            outboundService = getInstance(DummyOutboundService.class);
            migrationLogic = mock(MigrationLogic.class);
            bookingConfig = mock(BookingConfig.class);
            sqsClient = mock(SQSClient.class);
            when(migrationLogic.isRACMigrated(any())).thenReturn(true);
            when(bookingConfig.getNonInttraEnabled()).thenReturn("true");

            processor = new BookingProcessorTask(s3WorkspaceService, service, partyLocator, outboundService,
                mock(EventLogger.class), migrationLogic, bookingConfig, nonInttraBookingValidator,sqsClient);

            //Given
            Map<String, String> projections = new HashMap<>();
            projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

            MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();
            ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_ca2000.json", ConfirmPendingMessage.class);

            //When
            QueueMessage<String> message = mock(QueueMessage.class);
            when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

            log.error(Json.toJsonString(confirm));
            when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(confirm));
            when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
            processor.process(Collections.singletonList(message), (m) -> {});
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
            migrationLogic = mock(MigrationLogic.class);
            when(migrationLogic.isRACMigrated(any())).thenReturn(true);
            outboundService = getInstance(DummyOutboundService.class);
            
            processor = new BookingProcessorTask(s3WorkspaceService, service, partyLocator, outboundService, mock(EventLogger.class), migrationLogic, bookingConfig, nonInttraBookingValidator,sqsClient);

            ValidationPlan<ConfirmPendingMessage> plan = spy(ValidationPlan.class);
            
            doThrow(new InternalException("Error occurred validating context!")).when(plan).execute(any(), any());
            
            //Given
            Map<String, String> projections = new HashMap<>();
            projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

            MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();
            ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_ca2000.json", ConfirmPendingMessage.class);

            //When
            QueueMessage<String> message = mock(QueueMessage.class);
            when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

            when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(confirm));
            when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
            processor.process(Collections.singletonList(message), (m) -> {});
            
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
            migrationLogic = mock(MigrationLogic.class);
            when(migrationLogic.isRACMigrated(any())).thenReturn(true);
            outboundService = getInstance(DummyOutboundService.class);

            processor = new BookingProcessorTask(s3WorkspaceService, service, partyLocator,
                outboundService, mock(EventLogger.class), migrationLogic, bookingConfig, nonInttraBookingValidator,sqsClient);
            
            //Given
            Map<String, String> projections = new HashMap<>();
            projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);
            projections.put(MetaData.Projection.FORMAT_ID, "124");
            projections.put(MetaData.Projection.INTEGRATION_PROFILE_FORMAT_ID, "8");
            projections.put(MetaData.Projection.INTEGRATION_PROFILE_ID, "2");


            MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();
            ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_missingunloc.json", ConfirmPendingMessage.class);

            //When
            QueueMessage<String> message = mock(QueueMessage.class);
            when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

            when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(confirm));
            when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
            processor.process(Collections.singletonList(message), (m) -> {});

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
            migrationLogic = mock(MigrationLogic.class);
            when(migrationLogic.isRACMigrated(any())).thenReturn(true);
            outboundService = getInstance(DummyOutboundService.class);

            processor = new BookingProcessorTask(s3WorkspaceService, service, partyLocator,
                outboundService, mock(EventLogger.class), migrationLogic, bookingConfig, nonInttraBookingValidator,sqsClient);

            //Given
            Map<String, String> projections = new HashMap<>();
            projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);
            projections.put(MetaData.Projection.FORMAT_ID, "124");
            projections.put(MetaData.Projection.INTEGRATION_PROFILE_FORMAT_ID, "8");
            projections.put(MetaData.Projection.INTEGRATION_PROFILE_ID, "2");


            MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();
            ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_mastersupplement.json", ConfirmPendingMessage.class);

            //When
            QueueMessage<String> message = mock(QueueMessage.class);
            when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

            when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(confirm));
            when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
            processor.process(Collections.singletonList(message), (m) -> {});

        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

}
