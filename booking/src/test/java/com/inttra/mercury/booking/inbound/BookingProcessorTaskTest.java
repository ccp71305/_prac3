package com.inttra.mercury.booking.inbound;

import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.ModuleType;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.ParticipantModule;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.PartyValidations;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.util.CollectionSupport;
import io.searchbox.client.JestClient;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateUtils;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 *
 */
@Slf4j
public class BookingProcessorTaskTest {

    private S3WorkspaceService s3WorkspaceService;
    private BookingService bookingService;
    private PartyLocator partyLocator;
    private BookingProcessorTask processor;
    private OutboundService outboundService;
    private MigrationLogic migrationLogic;
    private BookingConfig bookingConfig;
    private EventLogger eventLogger;
    private NonInttraBookingValidator nonInttraBookingValidator;
    private OptionalValidationsService optionalValidationService;
    private JestClient jestClient;
    private static final String STAND_ALONE_BOOKING_MIGRATED = "standAloneBookingMigrated";
    private SQSClient sqsClient;
    private PartyValidations partyValidations;
    private BookingLocator bookingLocator;
    private MigrationLogic migrationLogicRouting;
    private BookingProcessorTask processorRouting;
    private SQSClient sqsClientRouting;
    // AmazonSQS removed - now using MessagingClient<String> via SQSClient


    @BeforeClass
    public void setup() {
        s3WorkspaceService = mock(S3WorkspaceService.class);
        bookingService = mock(BookingService.class);
        partyLocator = mock(PartyLocator.class);
        outboundService = mock(OutboundService.class);
        migrationLogic = mock(MigrationLogic.class);
        bookingConfig = mock(BookingConfig.class);
        eventLogger = mock(EventLogger.class);
        jestClient = mock(JestClient.class);
        sqsClient = mock(SQSClient.class);
        partyValidations = mock(PartyValidations.class);
        bookingLocator = mock(BookingLocator.class);
        when(migrationLogic.isRACMigrated(any())).thenReturn(true);
        when(bookingConfig.getNonInttraEnabled()).thenReturn("true");
        optionalValidationService = mock(OptionalValidationsService.class);
        nonInttraBookingValidator = new NonInttraBookingValidator(bookingConfig, optionalValidationService, partyLocator, jestClient);

        processor = new BookingProcessorTask(s3WorkspaceService, bookingService,
                partyLocator,outboundService, eventLogger, migrationLogic, bookingConfig, nonInttraBookingValidator,sqsClient);
    }

    @BeforeMethod
    public void reset() {
        Mockito.reset(s3WorkspaceService);
        Mockito.reset(bookingService);
        Mockito.reset(partyLocator);
        Mockito.reset(outboundService);
        Mockito.reset(eventLogger);
    }

    @Test
    public void testValidRequest() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);
        contract.setChannel(Channel.EDI);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(bookingService.request(any(), eq(contract), any())).thenReturn(new BookingResult(null, null, BookingDisposition.APPLIED));

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);


        //Then
        try {
            f.get();
            verify(bookingService).request(any(), eq(contract), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testValidAmend() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);

        MetaData metaData = MetaData.builder().bucket("bucket").
                fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();

        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.AMEND);
        contract.setChannel(Channel.EDI);
        contract.setInttraReference("123456789123456");

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(bookingService.amend(any(), eq(contract), any())).thenReturn(new BookingResult(null, null, BookingDisposition.APPLIED));

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);


        //Then
        try {
            f.get();
            verify(bookingService).amend(any(), eq(contract), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testValidCancel() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);

        MetaData metaData = MetaData.builder().bucket("bucket").
                fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        CancelMessage contract = new CancelMessage();

        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").partyRole(PartyRole.Booker.toString()).build());
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("6789").partyRole(PartyRole.Carrier.toString()).build());
        contract.setChannel(Channel.EDI);
        contract.setInttraReference("123456789123456");

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(bookingService.cancel(any(), eq(contract), any())).thenReturn(new BookingResult(null, null, BookingDisposition.APPLIED));

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);


        //Then
        try {
            f.get();
            verify(bookingService).cancel(any(), eq(contract), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testValidConfirm() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.getParties().add(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.CONFIRM);
        contract.setInttraReference("123456789123456");
        contract.setSplit(false);


        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(partyLocator.resolveCarrier(any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        //Then
        try {
            f.get();
            contract.setChannel(Channel.EDI);
            verify(bookingService).confirm(any(), eq(contract), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testValidPending() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.getParties().add(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.PENDING);
        contract.setInttraReference("123456789123456");
        contract.setSplit(false);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(partyLocator.resolveCarrier(any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        //Then
        try {
            f.get();
            contract.setChannel(Channel.EDI);
            verify(bookingService).pending(any(), eq(contract), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testInvalidRequestExternalError() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        BookingValidationException ex = new BookingValidationException("Error", Collections.emptyList(), contract, new EnrichedAttributes());

        //External Error call Outbound Service process validation errors test.
        when(bookingService.request(any(), any(), any())).thenThrow(ex);

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        //Then
        try {
            f.get();
            verify(outboundService).processBusinessErrors(eq(contract), any(),
                    any(), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));

        } catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }

    }

    @Test
    public void testInvalidStateTransitionExternalError() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.getParties().add(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("12345").build());
        confirm.setInttraReference("123456789123456");
        confirm.setSplit(false);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(confirm));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(confirm));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(partyLocator.resolveCarrier(any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        StateTransitionException ex = new StateTransitionException(BookingState.ERROR_213001, "Message", confirm, enrichedAttributes);

        //External Error call Outbound Service process validation errors test.
        when(bookingService.confirm(any(), any(), any())).thenThrow(ex);

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        //Then
        try {
            f.get();
            verify(outboundService).processBusinessErrors(eq(confirm), eq(enrichedAttributes),
                    any(), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));

        } catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }


    }


    @Test
    public void testNoValidContextProvided() {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, "INVALID");
        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        //Internal error no outbound service calls.
        Consumer<QueueMessage<String>> successCallback = Mockito.mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        try {
            f.get();
            verify(outboundService).processInternalError(any(), any(), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(false), any());
            verify(successCallback).accept(eq(message));
        } catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testInvalidMessageOnContext() {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        //Internal error no outbound service calls.
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        try {
            f.get();
            verify(outboundService).processInternalError(any(), any(), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(false), any());
            verify(successCallback).accept(eq(message));
        } catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testInvalidMessage() {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn("Not a valid Json");
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        //Internal error no outbound service calls.
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        try {
            f.get();
            verify(outboundService).processInternalError(any(), any(), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(false), any());
            verify(successCallback).accept(eq(message));
        } catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testInvalidMessage_NoFile() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder()
                .bucket("bucket")
                .fileName("filename")
                .exitStatus(MetaData.EXIT_STATUS_FAILURE)
                .projections(projections)
                .notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        String jsonString = "{\"error1\":\"blahblahblah\",\"error2\":\"mehmehmeh\"}";

        ObjectMapper mapper = new ObjectMapper();
        JsonNode errors = mapper.readTree(jsonString);

        Map<String, JsonNode> annotations = new HashMap<>();
        annotations.put("Annotations", errors);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        System.out.println(mapper.writeValueAsString(annotations));

        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(mapper.writeValueAsString(annotations));

        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        //Internal error no outbound service calls.
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        try {
            f.get();
            verify(outboundService).processTransformationErrors(any(), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        } catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testBookingServiceBookingNotFound() throws Exception {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.getParties().add(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("12345").build());
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setChannel(Channel.EDI);
        confirm.setInttraReference(TestSupport.genRandomLong(2000000000L).toString()); //needs to be greater than seed value or will be silently dropped

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        String expectedCode = TestSupport.genRandomString("CODE_");
        String expectedMessage = TestSupport.genRandomString("MESSAGE_");

        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(confirm));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(partyLocator.resolveCarrier(any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(bookingService.confirm(any(), eq(confirm), eq(metaData)))
                .thenThrow(new BookingNotFoundException(expectedCode, expectedMessage, confirm, null));

        MultivaluedHashMap<String, ValidationMessage> expectedError = new MultivaluedHashMap<>(1);
        ValidationMessage validationMessage = ValidationMessage.builder().message(expectedMessage).messageCode(expectedCode).messageType(ValidationType.ERROR.getValidationType()).build();
        expectedError.putSingle(expectedCode, validationMessage);

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        processor.process(Collections.singletonList(message), successCallback).get();

        verify(outboundService).processBusinessErrors(eq(confirm), eq(null), eq(expectedError), eq(metaData));
        verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
        verify(successCallback).accept(eq(message));

    }

    @Test
    public void testBookingServiceUnCaughtError() {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        //Internal error no outbound service calls.
        when(bookingService.request(any(), any(), any())).thenThrow(NumberFormatException.class);

        //Internal error no outbound service calls.
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        try {
            f.get();
            verify(outboundService).processInternalError(any(), any(), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), any(MetaData.class), Mockito.eq(false), any());
            verify(successCallback).accept(eq(message));
        } catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }

    }

    @Test
    public void testShouldProcessCarrierWithLegacyInttraRef() {
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setInttraReference("0123456789"); // less than 14 digits
        SQSClient sqsClient = mock(SQSClient.class);
        Assert.assertFalse(processor.shouldProcess(confirm));
    }

    @Test
    public void testShouldProcessNoInttraRef() {
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyINTTRACompanyId("888999")
                .partyName1("Test Carrier")
                .partyRole(PartyRole.Carrier.toString())
                .build();

        confirm.setParties(Arrays.asList(carrier));

        when(partyLocator.resolveCarrier(carrier)).thenReturn(carrier);

        when(optionalValidationService.getOptionalValidations("888999"))
                .thenReturn(Arrays.asList(OptionalValidation.builder()
                        .moduleType(ModuleType.Booking)
                        .ruleName(STAND_ALONE_BOOKING_MIGRATED)
                        .build()));

        when(bookingConfig.getNonInttraEnabled()).thenReturn("true");
        Assert.assertTrue(processor.shouldProcessNonInttraBooking(confirm, null));
        verifyNoMoreInteractions(bookingService);
    }

    @Test
    public void testNIBProcessingWithCoreBookingExist() {
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyINTTRACompanyId("888999")
                .partyName1("Test Carrier")
                .partyRole(PartyRole.Carrier.toString())
                .build();

        confirm.setParties(Arrays.asList(carrier));

        when(partyLocator.resolveCarrier(carrier)).thenReturn(carrier);

        when(optionalValidationService.getOptionalValidations("888999"))
                .thenReturn(Arrays.asList(OptionalValidation.builder()
                        .moduleType(ModuleType.Booking)
                        .ruleName(STAND_ALONE_BOOKING_MIGRATED)
                        .build()));

        when(bookingConfig.getNonInttraEnabled()).thenReturn("true");

        IndexedBooking indexedBooking = new IndexedBooking();
        indexedBooking.setCoreBooking(true);

        Assert.assertFalse(processor.shouldProcessNonInttraBooking(confirm, CollectionSupport.list(indexedBooking)));

        verifyNoMoreInteractions(bookingService);
    }

    @Test(enabled = true)
    public void testShouldNotProcessNIB() {
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyINTTRACompanyId("888999")
                .partyName1("Test Carrier")
                .partyRole(PartyRole.Carrier.toString())
                .build();

        confirm.setParties(Arrays.asList(carrier));

        when(partyLocator.resolveCarrier(carrier)).thenReturn(carrier);
        // Carrier not enabled 
        when(optionalValidationService.getOptionalValidations("888999"))
                .thenReturn(Collections.emptyList());

        ParameterStoreLookup parameterStoreLookup = mock(ParameterStoreLookup.class);
        Assert.assertFalse(processor.shouldProcessNonInttraBooking(confirm, null));
        verifyNoMoreInteractions(bookingService);
    }

    @Test(expectedExceptions = RuntimeException.class,
            expectedExceptionsMessageRegExp = "Carrier party could not be resolved.")
    public void testShouldNotProcessNIB_carrier_not_resolved() throws RuntimeException{
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyINTTRACompanyId("888999")
                .partyName1("Test Carrier")
                .partyRole(PartyRole.Carrier.toString())
                .build();

        confirm.setParties(Arrays.asList(carrier));

        when(optionalValidationService.getOptionalValidations("888999"))
                .thenReturn(Arrays.asList(OptionalValidation.builder()
                        .moduleType(ModuleType.Booking)
                        .ruleName(STAND_ALONE_BOOKING_MIGRATED)
                        .build()));

        // fail carrier resolution
        when(partyLocator.resolveCarrier(carrier)).thenReturn(null);

        processor.shouldProcessNonInttraBooking(confirm, null);
    }

    @Test
    public void testShouldNotProcessNIB_With_BookingResponseType_Pending() throws Exception{

        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        ConfirmPendingMessage carrierContract = new ConfirmPendingMessage();
        carrierContract.getParties().add(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("12345").build());
        carrierContract.setInttraReference(null); // NIB
        carrierContract.setChannel(Channel.EDI);
        carrierContract.setBookingResponseType(BookingResponseType.Pending);
        carrierContract.setBookingState(BookingState.PENDING);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.info(Json.toJsonString(carrierContract));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(carrierContract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(partyLocator.resolveCarrier(any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        when(bookingConfig.getNonInttraEnabled()).thenReturn("true");
        List<OptionalValidation> ovList = Arrays.asList(OptionalValidation.builder().ruleName(STAND_ALONE_BOOKING_MIGRATED).build());
        when(optionalValidationService.getOptionalValidations("12345")).thenReturn(ovList);

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        StateTransitionException expected = new StateTransitionException(BookingProcessorTask.ERROR_213002,
                BookingProcessorTask.messages.resolveMessage(BookingProcessorTask.ERROR_213002, MessageSupport.newELContext("toState", BookingResponseType.Pending)),
                carrierContract, null);
        //Then
        try {

            f.get();
            // verify that the OB.processBusinessErrors is called with the expected Expection messages.
            verify(outboundService).processBusinessErrors(eq(carrierContract), eq(null), eq(BookingProcessorTask.codedToResponse(expected)), eq(metaData));
            verifyNoMoreInteractions(bookingService); // service is not called
            verify(successCallback).accept(eq(message));
        }catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testShouldNotProcessConfirm_WhenCarrierNotPresent() throws Exception {
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        ConfirmPendingMessage confirmMessage = new ConfirmPendingMessage();
        confirmMessage.setInttraReference(null); // NIB
        confirmMessage.setChannel(Channel.EDI);
        confirmMessage.setBookingState(BookingState.CONFIRM);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.info(Json.toJsonString(confirmMessage));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(confirmMessage));
        when(partyLocator.resolveCarrier(any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId(null).build());

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        ResolutionException expected = new ResolutionException(BookingProcessorTask.ERROR_215053,
                BookingProcessorTask.messages.resolveMessage(BookingProcessorTask.ERROR_215053, MessageSupport.newELContext()),
                null, null);
        //Then
        try {

            f.get();
            // verify that the OB.processBusinessErrors is called with the expected Expection messages.
            verify(outboundService).processBusinessErrors(eq(null), eq(null), eq(BookingProcessorTask.codedToResponse(expected)), eq(metaData));
            verifyNoMoreInteractions(bookingService); // service is not called
            verify(successCallback).accept(eq(message));
        }catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testShouldNotProcessConfirm_WhenCarrierNotResolved() throws Exception {
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        ConfirmPendingMessage confirmMessage = new ConfirmPendingMessage();
        // carrier company id or alias is invalid 
        confirmMessage.getParties().add(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("DEMO1234").build());
        confirmMessage.setInttraReference(null); // NIB
        confirmMessage.setChannel(Channel.EDI);
        confirmMessage.setBookingState(BookingState.CONFIRM);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.info(Json.toJsonString(confirmMessage));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(confirmMessage));
        when(partyLocator.resolveCarrier(any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId(null).build()); // carrier resolution did not find a party id

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        ResolutionException expected = new ResolutionException(BookingProcessorTask.ERROR_215053,
                BookingProcessorTask.messages.resolveMessage(BookingProcessorTask.ERROR_215053, MessageSupport.newELContext()),
                null, null);
        //Then
        try {

            f.get();
            // verify that the OB.processBusinessErrors is called with the expected Expection messages.
            verify(outboundService).processBusinessErrors(eq(null), eq(null), eq(BookingProcessorTask.codedToResponse(expected)), eq(metaData));
            verifyNoMoreInteractions(bookingService); // service is not called
            verify(successCallback).accept(eq(message));
        }catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testShouldNotProcessConfirm_WhenCarrierisNotCodedParty() throws Exception {
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        ConfirmPendingMessage confirmMessage = new ConfirmPendingMessage();
        confirmMessage.getParties().add(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).build()); // un-coded carrier party
        confirmMessage.setInttraReference(null); // NIB
        confirmMessage.setChannel(Channel.EDI);
        confirmMessage.setBookingState(BookingState.CONFIRM);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.info(Json.toJsonString(confirmMessage));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(confirmMessage));
        when(partyLocator.resolveCarrier(any())).thenReturn(null);

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        ResolutionException expected = new ResolutionException(BookingProcessorTask.ERROR_215053,
                BookingProcessorTask.messages.resolveMessage(BookingProcessorTask.ERROR_215053, MessageSupport.newELContext()),
                null, null);
        //Then
        try {

            f.get();
            // verify that the OB.processBusinessErrors is called with the expected Expection messages.
            verify(outboundService).processBusinessErrors(eq(null), eq(null), eq(BookingProcessorTask.codedToResponse(expected)), eq(metaData));
            verifyNoMoreInteractions(bookingService); // service is not called
            verify(successCallback).accept(eq(message));
        }catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        } catch (ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testShouldProcessInttraRef() {

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setInttraReference(TestSupport.genRandomLong(2000000000L).toString()); // needs to be greater than 2 bn seed value

        Assert.assertTrue(processor.shouldProcess(confirm));

    }

    @Test
    public void testShouldNotProcessNonNumberInttraRef() {

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setInttraReference(TestSupport.genRandomString("INTTRAREF_")); // needs to be greater than 2 bn seed value
        Assert.assertFalse(processor.shouldProcess(confirm));
    }

    @Test
    public void testMissingOrInvalidBookingStateForRequestMessage() throws IOException {
        String requestMessage = TestSupport.getResourceAsString("request_min_missingstate.json");
        List<ValidationError> errorList = new ArrayList<>();
        BookingRequestContract requestContract = processor.customDeserialize(BookingRequestContract.class, requestMessage, errorList);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 1);
    }

    @Test
    public void testInvalidEnumRequest() throws IOException {
        String requestMessage = TestSupport.getResourceAsString("request_invalidEnum.json");
        List<ValidationError> errorList = new ArrayList<>();
        BookingRequestContract requestContract = processor.customDeserialize(BookingRequestContract.class, requestMessage, errorList);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 1);
        Assert.assertEquals("333333", errorList.get(0).getKey());
        Assert.assertEquals("Invalid AtmosphereSettingType 'HMD_' provided.", errorList.get(0).getMessage());
    }

    @Test
    public void testErrorInLogCloseRunEvent() throws Exception {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.CONFIRM);
        contract.setInttraReference("123456789123456");
        contract.setSplit(false);


        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        Mockito.doThrow(RuntimeException.class).when(eventLogger).logCloseRunEvent(any(), eq(metaData), anyBoolean(), any());

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        //Then
        try {
            f.get();
        } catch (Exception e) {
            // processing completed successfully, but the eventLogger raised an exception.
            // verify that the callback is still invoked
            contract.setChannel(Channel.EDI);
            verify(bookingService).confirm(any(), eq(contract), any(MetaData.class));
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        }
    }

    @Test
    public void testExecuteMultipleMessages() throws Exception {

        // verify that processing of all received messages occurs, even
        // if there are exceptions

        // first one is bad

        QueueMessage<String> badMessage = mock(QueueMessage.class);
        when(badMessage.getPayload()).thenThrow(new RuntimeException());

        // second one is OK
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.getParties().add(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.CONFIRM);
        contract.setInttraReference("123456789123456");
        contract.setSplit(false);


        //When
        QueueMessage<String> goodMessage = mock(QueueMessage.class);
        when(goodMessage.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(partyLocator.resolveCarrier(any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(CollectionSupport.list(badMessage, goodMessage), successCallback);

        f.get();

        verify(eventLogger).logCloseRunEvent(any(), any(), eq(false), any());
        verify(successCallback).accept(eq(badMessage));

        verify(eventLogger).logCloseRunEvent(any(), any(), eq(true), any());
        verify(successCallback).accept(eq(goodMessage));

    }

    @Test
    public void testInvalidSegEnumRequest() throws IOException {
        String requestMessage = TestSupport.getResourceAsString("request_invalidEnum_Seg.json");
        List<ValidationError> errorList = new ArrayList<>();
        BookingRequestContract requestContract = processor.customDeserialize(BookingRequestContract.class, requestMessage, errorList);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 1);
        Assert.assertEquals("333333", errorList.get(0).getKey());
        Assert.assertEquals("Invalid SegregationGroup 'S0G11' provided.", errorList.get(0).getMessage());
    }

    @Test
    public void testValidSegEnumRequest() throws IOException {
        String requestMessage = TestSupport.getResourceAsString("request_ValidEnum_Seg.json");
        List<ValidationError> errorList = new ArrayList<>();
        BookingRequestContract requestContract = processor.customDeserialize(BookingRequestContract.class, requestMessage, errorList);
        Assert.assertEquals(errorList.size(),0);
        Assert.assertEquals(requestContract.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups().size(), 4);
    }

    @Test
    public void testBookingRequestWithoutBookingState_BusinessErrorsOBServiceCalled() throws Exception {
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract request = new BookingRequestContract();
        request.setChannel(Channel.EDI); // no other stubbing needed 

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.info(Json.toJsonString(request));

        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(request));

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        ResolutionException expected = new ResolutionException(BookingProcessorTask.ERROR_000304,
                BookingProcessorTask.messages.resolveMessage(BookingProcessorTask.ERROR_000304, MessageSupport.newELContext()),
                null, null);
        //Then
        try {

            f.get();
            // verify that the OB.processBusinessErrors is called with the expected Exception messages.
            verify(outboundService).processBusinessErrors(eq(null), eq(null), eq(BookingProcessorTask.codedToResponse(expected)), eq(metaData));
            verifyNoMoreInteractions(bookingService); // service is not called
            verify(successCallback).accept(eq(message));
        }catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testBooking_Confirm_WithoutBookingState_BusinessErrorsOBServiceCalled() throws Exception {
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.CPD);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setChannel(Channel.EDI); // no other stubbing needed 

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.info(Json.toJsonString(confirm));

        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(confirm));

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);

        ResolutionException expected = new ResolutionException(BookingProcessorTask.ERROR_000304,
                BookingProcessorTask.messages.resolveMessage(BookingProcessorTask.ERROR_000304, MessageSupport.newELContext()),
                null, null);
        //Then
        try {

            f.get();
            // verify that the OB.processBusinessErrors is called with the expected Exception messages.
            verify(outboundService).processBusinessErrors(eq(null), eq(null), eq(BookingProcessorTask.codedToResponse(expected)), eq(metaData));
            verifyNoMoreInteractions(bookingService); // service is not called
            verify(successCallback).accept(eq(message));
        }catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            fail();
        }
    }


    @Test
    public void testUnmigratedAmendWithIPF() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);
        projections.put(MetaData.Projection.XLOG_ID,"34567890");

        MetaData metaData = MetaData.builder().bucket("bucket")
                .fileName("filename").projections(projections)
                .notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setInttraReference("12345");
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.AMEND);
        contract.setChannel(Channel.EDI);

        MessagingClient<String> messagingClientRouting = mock(MessagingClient.class);
        sqsClientRouting = new SQSClient(messagingClientRouting);
        migrationLogicRouting = new MigrationLogic(bookingLocator,partyLocator,partyValidations);
        processorRouting = new BookingProcessorTask(s3WorkspaceService, bookingService,
                partyLocator,outboundService, eventLogger, migrationLogicRouting, bookingConfig, nonInttraBookingValidator,sqsClientRouting);


        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(bookingService.request(any(), eq(contract), any())).thenReturn(new BookingResult(null, null, BookingDisposition.APPLIED));
        doNothing().when(partyValidations).verifyBooker(any(),any(),any());
        // doCallRealMethod().when(sqsClientRouting).sendMessage(anyString(),anyString());
        when(bookingConfig.getBookingBridgeSQS()).thenReturn("junit_test_bk_bridge_sqs");
        when(partyLocator.findNetworkParticipant(any())).thenReturn(Optional.ofNullable(NetworkParticipant.builder()
                .moduleStatus(Collections.singletonList(ParticipantModule.builder()
                        .module("Booking").migrated(1).migratedDate(DateUtils.addDays(new Date(), -1)).build())).build()));

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processorRouting.process(Collections.singletonList(message), successCallback);


        //Then
        try {
            f.get();
            verifyNoInteractions(bookingService);
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }


    @Test
    public void testUnmigratedAmendWithIPF1() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);
        projections.put(MetaData.Projection.XLOG_ID,"34567890");

        MetaData metaData = MetaData.builder().bucket("bucket")
                .fileName("filename").projections(projections)
                .notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setInttraReference("12345");
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.AMEND);
        contract.setChannel(Channel.EDI);

        MessagingClient<String> messagingClientRouting = mock(MessagingClient.class);
        sqsClientRouting = new SQSClient(messagingClientRouting);
        migrationLogicRouting = new MigrationLogic(bookingLocator,partyLocator,partyValidations);
        processorRouting = new BookingProcessorTask(s3WorkspaceService, bookingService,
                partyLocator,outboundService, eventLogger, migrationLogicRouting, bookingConfig, nonInttraBookingValidator,sqsClientRouting);


        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(bookingService.request(any(), eq(contract), any())).thenReturn(new BookingResult(null, null, BookingDisposition.APPLIED));
        doNothing().when(partyValidations).verifyBooker(any(),any(),any());
        // doCallRealMethod().when(sqsClientRouting).sendMessage(anyString(),anyString());
        when(bookingConfig.getBookingBridgeSQS()).thenReturn("junit_test_bk_bridge_sqs");
        when(partyLocator.findNetworkParticipant(any())).thenReturn(Optional.ofNullable(NetworkParticipant.builder()
                .moduleStatus(Collections.singletonList(ParticipantModule.builder()
                        .module("Booking").migrated(1).migratedDate(DateUtils.addDays(new Date(), -1)).build())).build()));

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processorRouting.process(Collections.singletonList(message), successCallback);


        //Then
        try {
            f.get();
            verifyNoInteractions(bookingService);
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testStructuralValidationException_Request() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);
        projections.put(MetaData.Projection.CANONICAL_JSON,"test");

        MetaData metaData = MetaData.builder().bucket("bucket").exitStatus(MetaData.EXIT_STATUS_FAILURE).fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);
        contract.setChannel(Channel.EDI);
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        doNothing().when(outboundService).processBusinessErrors(any(),any(),any(),any());

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        BookingResult result = processor.execute(message,successCallback,Collections.emptyList());


        //Then
        try {
            assertNotNull(result);
            assertTrue(result.getDisposition()==BookingDisposition.REJECTED);
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testAuthorizationException() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);
        contract.setChannel(Channel.EDI);
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        doNothing().when(outboundService).processBusinessErrors(any(),any(),any(),any());
        doThrow(new AuthorizationException("test","test",contract,null)).when(bookingService).request(any(), eq(contract), any());
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        BookingResult result = processor.execute(message,successCallback,Collections.emptyList());


        //Then
        try {
            assertNotNull(result);
            assertTrue(result.getDisposition()==BookingDisposition.REJECTED);
            assertTrue(result.getErrors()!=null && result.getErrors().get(0).getCode().equals("test"));
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testValidRequestWithIR() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setInttraReference("123456789123456");
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);
        contract.setChannel(Channel.EDI);

        //When
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(bookingService.request(any(), eq(contract), any())).thenReturn(new BookingResult(null, null, BookingDisposition.APPLIED));

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        Future<?> f = processor.process(Collections.singletonList(message), successCallback);


        //Then
        try {
            f.get();
            verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testStructuralValidationException_Amend() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);
        projections.put(MetaData.Projection.CANONICAL_JSON,"test");

        MetaData metaData = MetaData.builder().bucket("bucket").exitStatus(MetaData.EXIT_STATUS_FAILURE).fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.AMEND);
        contract.setChannel(Channel.EDI);
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        doNothing().when(outboundService).processBusinessErrors(any(),any(),any(),any());

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        BookingResult result = processor.execute(message,successCallback,Collections.emptyList());


        //Then
        try {
            assertNotNull(result);
            assertTrue(result.getDisposition()==BookingDisposition.REJECTED);
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    public void testStructuralValidationException_Cancel() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);
        projections.put(MetaData.Projection.CANONICAL_JSON,"test");

        MetaData metaData = MetaData.builder().bucket("bucket").exitStatus(MetaData.EXIT_STATUS_FAILURE).fileName("filename").projections(projections).notificationParties(Collections.emptyList()).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.CANCEL);
        contract.setChannel(Channel.EDI);
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        doNothing().when(outboundService).processBusinessErrors(any(),any(),any(),any());

        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        BookingResult result = processor.execute(message,successCallback,Collections.emptyList());


        //Then
        try {
            assertNotNull(result);
            assertTrue(result.getDisposition()==BookingDisposition.REJECTED);
            verify(successCallback).accept(eq(message));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

}
