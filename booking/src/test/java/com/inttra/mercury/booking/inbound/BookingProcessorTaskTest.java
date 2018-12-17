package com.inttra.mercury.booking.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.exceptions.StructuralValidationException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.ArrayList;
import java.util.List;

import com.inttra.mercury.config.ParameterStoreLookup;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.JsonNode;
import org.codehaus.jackson.map.ObjectMapper;
import org.junit.Ignore;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import javax.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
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

    @BeforeClass
    public void setup() {
        s3WorkspaceService = mock(S3WorkspaceService.class);
        bookingService = mock(BookingService.class);
        partyLocator = mock(PartyLocator.class);
        outboundService = mock(OutboundService.class);
        migrationLogic = mock(MigrationLogic.class);
        bookingConfig = mock(BookingConfig.class);
        when(migrationLogic.isRACMigrated(any())).thenReturn(true);
        when(bookingConfig.getIsNonInttraEnabled()).thenReturn("isNonInttraEnabled_Int");

        processor = new BookingProcessorTask(s3WorkspaceService, bookingService, 
                partyLocator,outboundService, Mockito.mock(EventLogger.class), migrationLogic, bookingConfig);
    }

    @BeforeMethod
    public void reset() {
        Mockito.reset(s3WorkspaceService);
        Mockito.reset(bookingService);
        Mockito.reset(partyLocator);
        Mockito.reset(outboundService);
    }

    @Test
    public void testValidRequest() throws IOException {
        //Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.CONTEXT_CODE, BookingProcessorTask.RAC);

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(bookingService.request(any(), eq(contract), eq(Channel.EDI), any())).thenReturn(new BookingResult(null, null, BookingDisposition.APPLIED));
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {});
        

        //Then
        try {
            f.get();            
            verify(bookingService).request(any(), eq(contract), eq(Channel.EDI), any(MetaData.class));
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

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.CONFIRM);
        contract.setInttraReference("123456789123456");
        contract.setSplit(false);


        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {});

        //Then
        try {
            f.get();
            verify(bookingService).confirm(any(), eq(contract), eq(Channel.EDI), any(MetaData.class));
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

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.PENDING);
        contract.setInttraReference("123456789123456");
        contract.setSplit(false);

        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {});

        //Then
        try {
            f.get();
            verify(bookingService).pending(any(), eq(contract), eq(Channel.EDI), any(MetaData.class));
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

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(contract));
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        BookingValidationException ex = new BookingValidationException("Error", Collections.emptyList(), contract, new EnrichedAttributes());

        //External Error call Outbound Service process validation errors test.
        when(bookingService.request(any(), any(), any(), any())).thenThrow(ex);
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {
        });

        //Then
        try {
            f.get();
            verify(outboundService).processBusinessErrors(eq(contract), any(),
                    any(), any(MetaData.class));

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

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setInttraReference("123456789123456");
        confirm.setSplit(false);
        
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();

        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        log.error(Json.toJsonString(confirm));
        when(s3WorkspaceService.getContent(anyString(), anyString() , any())).thenReturn(Json.toJsonString(confirm));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        StateTransitionException ex = new StateTransitionException(BookingState.ERROR_213001, "Message", confirm, enrichedAttributes);

        //External Error call Outbound Service process validation errors test.
        when(bookingService.confirm(any(), any(), any(), any())).thenThrow(ex);
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {});

        //Then
        try {
            f.get();
            verify(outboundService).processBusinessErrors(eq(confirm), eq(enrichedAttributes),
                    any(), any(MetaData.class));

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

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        //Internal error no outbound service calls.
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {});

        try {
            f.get();
            verify(outboundService).processInternalError(any(), any(), any(MetaData.class));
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

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        //Internal error no outbound service calls.
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {});

        try {
            f.get();
            verify(outboundService).processInternalError(any(), any(), any(MetaData.class));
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

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);

        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn("Not a valid Json");
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        
        //Internal error no outbound service calls.
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {});

        try {
            f.get();
            verify(outboundService).processInternalError(any(), any(), any(MetaData.class));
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
                .projections(projections).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        contract.setBookingState(BookingState.REQUEST);
        
        String jsonString = "{\"error1\":\"blahblahblah\",\"error2\":\"mehmehmeh\"}";

        ObjectMapper mapper = new ObjectMapper();
        JsonNode errors = mapper.readTree(jsonString);
        
        Map<String, JsonNode> annotations = new HashMap<>();
        annotations.put("Annotations", errors);
        
        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        System.out.println(mapper.writeValueAsString(annotations));
        
        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(mapper.writeValueAsString(annotations));
        
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        //Internal error no outbound service calls.
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {});

        try {
            f.get();
            verify(outboundService).processInternalError(any(), any(), any(MetaData.class));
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

        MetaData metaData = MetaData.builder().bucket("bucket").fileName("filename").projections(projections).build();

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.getParties().add(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setInttraReference(TestSupport.genRandomString("INTTRA_REFERENCE_")); // needs to be > 14 chars long or will be silently dropped
        
        //When
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        String expectedCode = TestSupport.genRandomString("CODE_");
        String expectedMessage = TestSupport.genRandomString("MESSAGE_");

        when(s3WorkspaceService.getContent(anyString(), anyString(), any())).thenReturn(Json.toJsonString(confirm));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());
        when(bookingService.confirm(any(), eq(confirm), any(), eq(metaData)))
        .thenThrow(new BookingNotFoundException(expectedCode, expectedMessage, confirm, null));

        MultivaluedHashMap<String, String> expectedError = new MultivaluedHashMap<>(1);

        expectedError.putSingle(expectedCode, expectedMessage);
        
        processor.process(Collections.singletonList(message), (m) -> {}).get();
        
        verify(outboundService).processBusinessErrors(eq(confirm), eq(null), eq(expectedError), eq(metaData));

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
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(Json.toJsonString(metaData));

        when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(Json.toJsonString(contract));
        when(partyLocator.resolveParty(any(), any())).thenReturn(TransactionParty.builder().partyINTTRACompanyId("12345").build());

        //Internal error no outbound service calls.
        when(bookingService.request(any(), any(), any(), any())).thenThrow(NumberFormatException.class);
        
        //Internal error no outbound service calls.
        Future<?> f = processor.process(Collections.singletonList(message), (m) -> {});

        try {
            f.get();
            verify(outboundService).processInternalError(any(), any(), any(MetaData.class));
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
    	
    	Assert.assertFalse(processor.shouldProcess(confirm));
    }

    @Test(enabled = true)
    public void testShouldProcessNoInttraRef() {
    	ConfirmPendingMessage confirm = new ConfirmPendingMessage();
    	confirm.setBookingState(BookingState.CONFIRM);

    	ParameterStoreLookup parameterStoreLookup = mock(ParameterStoreLookup.class);
    	Assert.assertTrue(processor.shouldProcess(confirm));
    	
    	Mockito.verifyNoMoreInteractions(bookingService);
    }

    @Test
    public void testShouldProcessInttraRef() {

    	ConfirmPendingMessage confirm = new ConfirmPendingMessage();
    	confirm.setBookingState(BookingState.CONFIRM);
    	confirm.setInttraReference(TestSupport.genRandomString("INTTRA_REFERENCE_")); // needs to be longer than 14 chars
    	
    	Assert.assertTrue(processor.shouldProcess(confirm));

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

}
