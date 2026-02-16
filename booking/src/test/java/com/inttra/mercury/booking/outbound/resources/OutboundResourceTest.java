package com.inttra.mercury.booking.outbound.resources;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.networkservices.format.FormatService;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.webhook.WebHookService;
import com.inttra.mercury.booking.outbound.custom.CustomizationHandler;
import com.inttra.mercury.booking.outbound.diffGenerator.DiffGenerator;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.enrichment.EquipmentEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PackageEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.services.EnrichmentService;
import com.inttra.mercury.booking.outbound.services.OutboundEmailService;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import com.inttra.mercury.booking.outbound.services.PartyNameAddressFormatter;
import com.inttra.mercury.booking.outbound.services.ServiceHelper;
import com.inttra.mercury.booking.outbound.services.SubscriptionConditionEvaluator;
import com.inttra.mercury.booking.outbound.services.TransformerService;
import com.inttra.mercury.booking.outbound.services.WatermillService;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.email.module.EmailSenderConfig;
import jakarta.ws.rs.core.SecurityContext;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

public class OutboundResourceTest {

    OutboundResource outboundResource;

    OutboundService outboundService;

    EnrichmentService enrichmentService;

    SubscriptionService subscriptionService;

    TransformerService transformerService;

    NetworkParticipantService networkParticipantService;

    IntegrationProfileService integrationProfileService;

    FormatService formatService;

    OutboundEmailSender outboundEmailSender;

    BlacklistEmailService blacklistEmailService;

    EventLogger eventLogger;

    SubscriptionConditionEvaluator subscriptionConditionEvaluator;

    CustomizationHandler customizationHandler;

    @InjectMocks
    BookingDetailDao bookingDetailDao;

    ExecutorService executorService;

    MigrationLogic migrationLogic;

    DiffGenerator diffGenerator;

    WebHookService webHookService;

    IntegrationProfileFormatService integrationProfileFormatService;

    BookingConfig bookingConfig;

    EmailSenderConfig emailSenderConfig;

    PartyNameAddressFormatter partyNameAddressFormatter;

    ServiceHelper serviceHelper;

    WatermillConfig watermillConfig;

    WatermillService watermillService;

    ObjectMapper mapper;
    
    OutboundEmailService outboundEmailService;

    private static String RESOURCE_FILE_PATH_PATTERN = "lambda/s3Report/%s";

    @BeforeEach
    public void setUp() throws Exception {

        mapper = new ObjectMapper();
        SimpleModule simpleModule = new SimpleModule();
        simpleModule.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
        simpleModule.addDeserializer(Contract.class, new JsonDeserializer<Contract>() {
            @Override
            public Contract deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
                return new ContractTypeConverter().unconvert(p.getText());
            }
        });
        mapper.registerModule(simpleModule);
        networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        DynamoDBMapper dynamoDBMapper = mock(DynamoDBMapper.class);
        DynamoDBMapperConfig dynamoDBMapperConfig = mock(DynamoDBMapperConfig.class);

        bookingDetailDao = new BookingDetailDao(dynamoDBMapper,dynamoDBMapperConfig){
            @SneakyThrows
            @Override
            protected List<BookingDetail> query(String hashKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
                return Collections.singletonList(getBookingDetail("request_detail.json"));
            }
            @SneakyThrows
            @Override
            protected List<BookingDetail> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
                return Collections.singletonList(getBookingDetail("request_detail.json"));
            }

        };


        partyNameAddressFormatter = mock(PartyNameAddressFormatter.class);
        enrichmentService = spy(new EnrichmentService(mock(LocationEnrichment.class),mock(PartyEnrichment.class),
                mock(PackageEnrichment.class),mock(EquipmentEnrichment.class)));
        serviceHelper = mock(ServiceHelper.class);
        subscriptionService = mock(SubscriptionService.class);
        blacklistEmailService = mock(BlacklistEmailService.class);
        outboundEmailSender = mock(OutboundEmailSender.class);
        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        customizationHandler = mock(CustomizationHandler.class);
        transformerService = mock(TransformerService.class);
        bookingConfig = mock(BookingConfig.class);
        eventLogger = mock(EventLogger.class);
        outboundEmailService = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                networkParticipantService,
                diffGenerator);
        outboundService = new OutboundServiceImpl(enrichmentService, subscriptionService,
                transformerService,networkParticipantService,integrationProfileService,
                formatService,outboundEmailSender,blacklistEmailService,eventLogger,
                subscriptionConditionEvaluator,customizationHandler,bookingDetailDao,
                executorService,migrationLogic,webHookService,
                integrationProfileFormatService,emailSenderConfig,
                partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService );

        outboundResource = new OutboundResource(outboundService);

    }

    @Test
    public void testGetBookingDetail() throws NoSuchMethodException, IOException {

      // doReturn(null).when((DynamoDBCrudRepository)bookingDetailDao).
        /**Class<?>[] argClasses1 = { String.class,String.class,String.class,String.class ,DYNAMO_READ_BEHAVIOUR.class };
        ReflectionSupport.invokeMethod(
                DynamoDBCrudRepository.class.getDeclaredMethod("query",argClasses1),
                doReturn(Collections.singletonList(getBookingDetail("request_detail.json"))).when(bookingDetailDao));

        Class<?>[] argClasses = { String.class,String.class, DYNAMO_READ_BEHAVIOUR.class };
        ReflectionSupport.invokeMethod(
                DynamoDBCrudRepository.class.getDeclaredMethod("query",argClasses),
                doReturn(Collections.singletonList(getBookingDetail("request_detail.json"))).when(bookingDetailDao)); **/

        when(networkParticipantService.getAllChildren(any())).thenReturn(Optional.ofNullable(Collections.singletonList(ParticipantHierarchy
                .builder().childInttraCompanyId(1000).build())));

        doNothing().when(partyNameAddressFormatter).formatPartyAddressGeneralComments(any());
        doCallRealMethod().when(enrichmentService).enrich(any(),any(),any(),any(),nullable(boolean.class));
        doNothing().when(enrichmentService).contractEnrichment(any(),any(),any(),any(),nullable(boolean.class),nullable(boolean.class),nullable(boolean.class));

        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(actor);
        BookingDetail bookingDetail = outboundResource.getBookingDetail(securityContext,"12345",1);

        Assertions.assertThat(bookingDetail!=null);
        Assertions.assertThat(bookingDetail.getPayload()!=null);
        Assertions.assertThat(bookingDetail.getPayload().getBookingStateValue()==BookingState.REQUEST);

    }

    private BookingDetail getBookingDetail(String fileName) throws IOException {
        String bookingDetailStr = TestSupport.getResourceAsString(fileName);
        BookingDetail bookingDetail = mapper.readValue(bookingDetailStr, BookingDetail.class);
        return prepBookingDetail(bookingDetail);
    }

    private BookingDetail prepBookingDetail(BookingDetail bookingDetail) {
        Contract contract = bookingDetail.getPayload();
        contract.calcTransactionReferences().clear();

        if(contract.getBookingStateValue() == BookingState.REQUEST) {
            BookingRequestContract brContract = (BookingRequestContract) contract;
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.PurchaseOrderNumber)
                    .referenceValue(TestSupport.genRandomString("PurchaseOrder_"))
                    .build());
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.ShipperReferenceNumber)
                    .referenceValue(TestSupport.genRandomString("ShipperReferenceNumber_"))
                    .build());
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.BillOfLadingNumber)
                    .referenceValue(TestSupport.genRandomString("BillOfLadingNumber_"))
                    .build());
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.ContractNumber)
                    .referenceValue(TestSupport.genRandomString("ContractNumber_"))
                    .build());
        }

        if(contract.getBookingStateValue() == BookingState.CONFIRM) {
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.PurchaseOrderNumber)
                    .referenceValue(TestSupport.genRandomString("PurchaseOrder_"))
                    .build());
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.ShipperReferenceNumber)
                    .referenceValue(TestSupport.genRandomString("ShipperReferenceNumber_"))
                    .build());
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.BillOfLadingNumber)
                    .referenceValue(TestSupport.genRandomString("BillOfLadingNumber_"))
                    .build());
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.ContractNumber)
                    .referenceValue(TestSupport.genRandomString("ContractNumber_"))
                    .build());
        }
        return bookingDetail;
    }

       @Test
    public void getBookingDetail_throwsExceptionForInvalidInput() {
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(actor);

        when(outboundService.getBookingDetail(actor, "invalid", null))
                .thenThrow(new IllegalArgumentException("Invalid reference ID"));

        Assertions.assertThatThrownBy(() -> outboundResource.getBookingDetail(securityContext, "invalid", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid reference ID");
    }

    @Test
    public void reprocessOutbound_returnsActionsForValidRequest() {
        ReprocessOutboundRequest request = mock(ReprocessOutboundRequest.class);
        when(request.getSequenceNumber()).thenReturn("m_1584033016569_REQUEST_2002275006");
        when(request.getSubscriptionHashKey()).thenReturn("hashKey");
        when(request.getInttraCompanyId()).thenReturn(12345);
        when(request.getRootWorkflowId()).thenReturn("rootWorkflow");
        when(request.getParentWorkflowId()).thenReturn("parentWorkflow");
        when(request.getWorkflowId()).thenReturn("workflow");
       MetaData metaData = MetaData.builder().workflowId("abcd").build();
        metaData.setProjections(new HashMap<>());
       when(eventLogger.buildInitialMetaData(anyString(),anyString(),anyString())).thenReturn(metaData);
        List<Action> mockActions = List.of(mock(Action.class));
        when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(NetworkParticipant
                .builder().id(1000).build()));
        Subscription subscription = Subscription.builder().hashKey("abc").inttraCompanyId(1000).actions(Collections.singletonList(Action.builder().actionType(ActionType.EDI).build())).build();
        when(subscriptionService.findByHashKey(anyString())).thenReturn(subscription);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), anyMap(), any())).thenReturn(Collections.singletonList(subscription));
        when(customizationHandler.applyCompanySpecificEDICustomizations(any(),any(),any(),any())).thenReturn(true);
        List<Action> result = outboundResource.reprocessOutbound(mock(SecurityContext.class), "ref123", request);

        Assertions.assertThat(result.get(0).getActionType()).isEqualTo(ActionType.EDI);
    }

    @Test
    public void reprocessEmail_returnsActionsForValidRequest() {
        ReprocessEmailRequest request = mock(ReprocessEmailRequest.class);
        when(request.getSequenceNumber()).thenReturn("m_1584033016569_REQUEST_2002275006");
        when(request.getInttraCompanyId()).thenReturn(12345);
        when(request.getEmail()).thenReturn("test@example.com");
        when(blacklistEmailService.validate(any())).thenReturn(Collections.singletonList("test@example.com"));

        when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(NetworkParticipant
                .builder().id(1000).build()));
        
        List<Action> result = outboundResource.reprocessEmail(mock(SecurityContext.class), "ref123", request);

        Assertions.assertThat(result.get(0).getRefId()).isEqualTo("test@example.com");
    }

    @Test
    public void processPartnerIntegrationSubscriptions_returnsTrueForValidInput() {

        boolean result = outboundResource.processPartnerIntegrationSubscriptions(
                mock(SecurityContext.class), "booking123", "m_1584033016569_REQUEST_2002275006", 12345);

        Assertions.assertThat(result).isTrue();
    }

    @Test
    public void processPartnerIntegrationSubscriptions_returnsException() {
        IllegalArgumentException exception = org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> {
                    boolean result = outboundResource.processPartnerIntegrationSubscriptions(
                            mock(SecurityContext.class), "invalidBooking", "seq123", 12345);
                }
        );

        org.junit.jupiter.api.Assertions.assertEquals("Cannot find booking with bookingid: invalidBooking & sequence number seq123", exception.getMessage());
       
    }
}
