package com.inttra.mercury.booking.outbound.services;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.common.event.DummyEventPublisher;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.BookingStateConverter;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.ValueAddedServiceOffer;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.EmailContext;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.networkservices.format.FormatService;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatAttribute;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnService;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Condition;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences;
import com.inttra.mercury.booking.networkservices.subscription.model.TargetType;
import com.inttra.mercury.booking.networkservices.subscription.model.ValueType;
import com.inttra.mercury.booking.networkservices.webhook.WebHookService;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.custom.CustomizationHandler;
import com.inttra.mercury.booking.outbound.diffGenerator.DiffGenerator;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.enrichment.EquipmentEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PackageEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.booking.outbound.model.NotificationCollector;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.condition.ConditionEvaluator;
import com.inttra.mercury.condition.ConditionOperator;
import com.inttra.mercury.condition.Operator;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.util.CollectionSupport;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.apache.commons.lang3.StringUtils;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class OutboundServiceTest {

    EnrichedAttributes enrichedAttributes;
    String bookerID = "88888";
    String carrierID = "999999";
    NetworkParticipant carrierNetworkParticipant;
    int carrierNetworkId = 88888;
    int locationId = 88999;
    List<Action> tranformerActions = new ArrayList<>();
    BookingConfig bookingConfig;
    TransformerService transformerService;
    EnrichmentService enrichmentService;
    SubscriptionServiceImpl subscriptionProvider;
    IntegrationProfileService integrationProfileService;
    FormatService formatService;
    OutboundEmailSender outboundEmailSender;
    SQSClient sqsClient;
    S3WorkspaceService s3Service;
    private BookingRequestContract bookingRequestContract;
    private NetworkParticipantServiceImpl networkParticipantService;
    private GeographyService geographyService;
    ReferenceDataService referenceDataService;
    String equipmentSizeCodeValue;
    String equipmentGroupCodeValue;
    List<Subscription> bookerSubscriptionList;
    List<Subscription> bookerAperakSubcriptionList;
    Subscription bookerAperakSubscription;
    Subscription bookerAperakWatermillSubscription;

    Subscription bookerMultiAperakSubscription;
    List<Subscription> carrierSubscriptionList;
    Channel channel;
    BlacklistEmailService blacklistEmailService;
    EmailSenderConfig emailSenderConfig;
    PartyNameAddressFormatter partyNameAddressFormatter;
    BookingDetail bookingDetail;
    SubscriptionConditionEvaluator subscriptionConditionEvaluator;
    CustomizationHandler customizationHandler;
    MigrationLogic migrationLogic;
    DiffGenerator diffGenerator;
    WebHookService webHookService;
    private IntegrationProfileFormatService integrationProfileFormatService;
    List<Subscription> structuralErrorSubscriptionList;
    ServiceHelper serviceHelper;
    WatermillConfig watermillConfig ;
    WatermillService watermillService;
    OutboundEmailService outboundEmailService;
    List<Subscription> subscriptionList;
    
    @BeforeMethod
    private void setUp() throws  Exception {
        setUpEnrichedAttributes();
        setUpEnrichmentService();
        setUpNetworkParticipantService();
        setUpSubscriptionService();
        setUpTransformerRouterService();
        setUpBookingDetail();
        integrationProfileService = mock(IntegrationProfileService.class);
        formatService = mock(FormatService.class);
        outboundEmailSender = mock(OutboundEmailSender.class);
        blacklistEmailService = mock(BlacklistEmailService.class);
        emailSenderConfig = mock(EmailSenderConfig.class);
        partyNameAddressFormatter = mock(PartyNameAddressFormatter.class);
        migrationLogic = mock(MigrationLogic.class);
        when(migrationLogic.isParticipantMigrated(any(), any())).thenReturn(true);
        integrationProfileFormatService = mock(IntegrationProfileFormatService.class);
        geographyService = mock(GeographyService.class);
        customizationHandler = mock(CustomizationHandler.class);
        bookingConfig = mock(BookingConfig.class);
        when(bookingConfig.getMailConfig()).thenReturn(MailConfig.builder().removeNestedEmailTag(Boolean.FALSE).build());
        ReferenceDataService ref = mock(ReferenceDataService.class);
        ParticipantAddOnService participantAddOnService = mock(ParticipantAddOnService.class);
        when(participantAddOnService.getParticipantAddOn(any(), anyString())).thenReturn(Collections.emptyList());
        serviceHelper = new ServiceHelper(ref, participantAddOnService);
        watermillService = mock(WatermillService.class);
        watermillConfig = new WatermillConfig();
        watermillConfig.setAperakWatermillSQS(TestSupport.genRandomString("SQS_URL_"));
        outboundEmailService = mock(OutboundEmailService.class);
    }

    private void setUpBookingDetail() {
        String bookingID = TestSupport.genRandomString("BookingID_");
        String inttraReferenceNumber = TestSupport.genRandomString("inttraRefNumber_");

        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        bookingRequestContract.setInttraReference(inttraReferenceNumber);

        // set parties.
        bookingRequestContract
                .getTransactionParties()
                .add(OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
        bookingRequestContract
                .getTransactionParties()
                .add(OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));
        // set locations.
        bookingRequestContract
                .getTransactionLocations()
                .add(OutboundSupport.getLocation(locationId, LocationType.PlaceOfDelivery));
        Equipment equipment = new Equipment();
        equipment.setEquipmentSizeCode(EquipmentSizeCode.builder()
                .sizeCodeType(EquipmentSizeCodeType.ISO.toString())
                .sizeCodeValue(equipmentSizeCodeValue).build());
        equipment.setHaulage(EquipmentHaulage.builder().build());
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        bookingDetail = new BookingDetail(bookingID, inttraReferenceNumber, bookingRequestContract,
                java.util.Date.from(OffsetDateTime.now(Clock.systemUTC()).plusDays(400).toInstant()));
        bookingDetail.setEnrichedAttributes(enrichedAttributes);
        bookingDetail.setCarrierId(carrierID);
        bookingDetail.setBookerId(bookerID);
        bookingDetail.setState(bookingRequestContract.getBookingStateValue());
        bookingDetail.setAudit(Audit.builder().createdById("1").createdByChannel(Channel.WEB.getDescription()).createdBy("user").build());
        
    }


    private void setUpEnrichedAttributes() {
        enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionParty(
                OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
        enrichedAttributes.addTransactionParty(
                OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));
        enrichedAttributes.addTransactionLocationInfo(
                OutboundSupport.getLocationAdditionalInfo(locationId, LocationType.PlaceOfDelivery));
        MultiVersionAttributes multiVersionAttributes = enrichedAttributes.getMultiVersionAttributes();
        multiVersionAttributes.addCodedParty(PartyRole.Booker, OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
        multiVersionAttributes.addCodedParty(PartyRole.Carrier, OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));
        enrichedAttributes.setMultiVersionAttributes(multiVersionAttributes);        
    }

    private void setUpEnrichmentService() {
        carrierNetworkParticipant = new NetworkParticipant();
        carrierNetworkParticipant.setInttraCompanyId(carrierID);
        carrierNetworkParticipant.setId(carrierNetworkId);

        equipmentSizeCodeValue = TestSupport.genRandomString("TYPECODE_");
        equipmentGroupCodeValue = TestSupport.genRandomString("GROUP_CODE");

        GeographyService geographyService = mock(GeographyService.class);
        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService participantsAliasService = mock(ParticipantsAliasServiceCacheImpl.class);

        when(networkParticipantService.getByInttraCompanyId(bookerID))
                .thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(bookerID)));
        when(networkParticipantService.getByInttraCompanyId(carrierID))
                .thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(carrierID)));

        when(participantsAliasService.getByParticipantId(Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));

        Location location = OutboundSupport.getLocation(locationId, LocationType.PlaceOfDelivery);
        LocationAdditionalInfo locationAdditionalInfo =
                OutboundSupport.getLocationAdditionalInfo(locationId, LocationType.PlaceOfDelivery);

        when(geographyService.findAlias(Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));

        ContainerType containerType = ContainerType.builder()
                .typeCode(equipmentSizeCodeValue)
                .groupCode(equipmentGroupCodeValue)
                .build();
        referenceDataService = mock(ReferenceDataService.class);
        when(referenceDataService.getContainerGroupType(equipmentSizeCodeValue))
                .thenReturn(Optional.ofNullable(containerType));

        PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
        PackageEnrichment packageEnrichment = new PackageEnrichment();
        EquipmentEnrichment equipmentEnrichment = new EquipmentEnrichment(referenceDataService);

        enrichmentService = new EnrichmentService(locationEnrichment,
                partyEnrichment,
                packageEnrichment,
                equipmentEnrichment);
    }

    private void setUpSubscriptionService() throws Exception {
        Action action =  Action.builder()
                .refId("10")
                .actionType(ActionType.EDI)
                .build();

        Action email_action = Action.builder()
                .refId("pritesh.motipara+bkint@inttra.com")
                .actionType(ActionType.EMAIL)
                .build();

        Action error_email = Action.builder()
                .refId("pritesh.motipara+bkint@inttra.com")
                .actionType(ActionType.ERROR_EMAIL)
                .build();

        Action struct_error_email = Action.builder()
                .refId("hemanth.vakkapatla@e2open.com")
                .actionType(ActionType.ERROR_EMAIL)
                .build();

        Action aperakAction1 =  Action.builder()
                .refId("371")
                .actionType(ActionType.APERAK_EDI)
                .build();

        Action aperakAction2 =  Action.builder()
                .refId("432")
                .actionType(ActionType.APERAK_EDI)
                .build();

        Action aperakAction3 =  Action.builder()
                .refId("APERAK")
                .actionType(ActionType.APERAK_WATERMILL)
                .build();

        bookerSubscriptionList = Arrays.asList(Subscription.builder()
                .actions(Arrays.asList(error_email))
                .inttraCompanyId(Integer.valueOf(bookerID))
                .moduleType("Booking")
                .build());

        bookerAperakSubscription = Subscription.builder()
                .actions(Arrays.asList(aperakAction1, aperakAction2))
                .inttraCompanyId(Integer.valueOf(bookerID))
                .moduleType("Booking")
                .build();

        //creating modifiable list
        List<Action> actions = new ArrayList<>();
        actions.add(aperakAction3);

        List<Action> actionList = new ArrayList<>();
        actionList.add(aperakAction1);
        actionList.add(aperakAction3);
        actionList.add(aperakAction2);

        bookerAperakWatermillSubscription = Subscription.builder()
                .actions(actions)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .moduleType("Booking")
                .build();

        bookerMultiAperakSubscription = Subscription.builder()
                .actions(actionList)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .moduleType("Booking")
                .build();
        
        bookerAperakSubcriptionList = Arrays.asList(bookerAperakSubscription);

        carrierSubscriptionList = Arrays.asList(Subscription.builder()
                .actions(Arrays.asList(action, error_email, email_action))
                .inttraCompanyId(Integer.valueOf(carrierID))
                .moduleType("Booking")
                .build());

        structuralErrorSubscriptionList = Arrays.asList(Subscription.builder()
                .actions(Collections.singletonList(struct_error_email))
                .ediId("CU2000")
                .moduleType("Booking")
                .build());

        subscriptionList = Arrays.asList(Subscription.builder()
                .actions(Arrays.asList(action, error_email, email_action))
                .inttraCompanyId(Integer.valueOf(bookerID))
                .moduleType("Booking")
                .build());

        subscriptionProvider = mock(SubscriptionServiceImpl.class);
        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);

        when(subscriptionProvider.getSubscriptions(Integer.valueOf(carrierID)))
                .thenReturn(carrierSubscriptionList);
        when(subscriptionProvider.getSubscriptions(Integer.valueOf(bookerID)))
                .thenReturn(bookerSubscriptionList);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(
                any(), any(Booking.class), any())).thenAnswer(s -> {
                    List<Subscription> subscriptions = s.getArgument(0);
                    Function<List<Action>, Boolean> actionPredicate = s.getArgument(2);
                    List<Subscription> results = new ArrayList<>();
                    for (Subscription subscription : subscriptions) {
                        if (actionPredicate.apply(subscription.getActions())) {
                            results.add(subscription);
                        }
                    }
                    return results;
                }
        );

        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(
                any(), any(Map.class), any())).thenAnswer(s -> {
                    List<Subscription> subscriptions = s.getArgument(0);
                    Function<List<Action>, Boolean> actionPredicate = s.getArgument(2);
                    List<Subscription> results = new ArrayList<>();
                    for (Subscription subscription : subscriptions) {
                        if (actionPredicate.apply(subscription.getActions())) {
                            results.add(subscription);
                        }
                    }
                    return results;
                }
        );

        when(subscriptionProvider.getSubscriptionsByEdiId("CU2000"))
                .thenReturn(structuralErrorSubscriptionList);

    }

    private void setUpNetworkParticipantService() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(carrierID)
                .id(10)
                .build();
        networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        when(networkParticipantService.getByInttraCompanyId(carrierID)).thenReturn(Optional.of(networkParticipant));
        when(networkParticipantService.getByInttraCompanyId(bookerID)).thenReturn(Optional.of(networkParticipant));

    }

    private void setUpTransformerRouterService() {
        transformerService = mock(TransformerService.class);
    }

    @Test
    public void testProcessBookingOutbound() throws Exception {

        List<String> subErrorEmailList = carrierSubscriptionList.stream().map(Subscription::getEmailActions)
                .flatMap(List::stream).map(Action::getRefId).collect(Collectors.toList());
        
        when(blacklistEmailService.validate(Mockito.anyCollection())).thenReturn(subErrorEmailList);


        EventLogger eventLogger = mock(EventLogger.class);
        OutboundEmailService outboundEmailService1 = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                 networkParticipantService,
                 diffGenerator);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService1);
        Booking newBooking = new Booking(bookingDetail);
        MetaData metaData = mock(MetaData.class);

        MessageSupport messages = new MessageSupport("MessageSupportTest");
        messages.newELContext("input", newBooking.getLatestCustomerContract());
        InttraPrincipal actor = User.builder().networkParticipantId(102).userId(10).companyId(400).build();
        ValidationContext validationContext = new ValidationContext(actor, null, null, null, null, Channel.WEB, null, null, null);
        List<ValidationError> errors = new ArrayList<>();
        ValidationError error = ValidationError.builder(messages, "testResolveMessage").validationType(ValidationType.WARNING.getValidationType()).build();
        ValidationError error1 = ValidationError.builder(messages, "testQuotedCharacter").validationType(ValidationType.WARNING.getValidationType()).build();
        error.calcMessage(newBooking.getLatestCustomerContract(), validationContext);
        error1.calcMessage(newBooking.getLatestCustomerContract(), validationContext);
        errors.add(error);
        errors.add(error1);
        validationContext.addAllValidationError(errors);

        when(customizationHandler.applyCompanySpecificEDICustomizations(any(),any(),any(), any())).thenReturn(true);
        outboundService.process(newBooking, metaData, validationContext.getValidationErrors(),null);

        int numberOfRuns = 2 + carrierSubscriptionList.size();

        ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);

        verify(eventLogger, times(4)).logStartRunEvent(any(), anyString());
        verify(eventLogger, times(4)).logCloseRunEvent(any(), any(), anyBoolean(), tokens.capture());

        List<Map<String, String>> tokensList = tokens.getAllValues();

        assertNotNull(tokensList);
        assertEquals(tokensList.size(), 4);

        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER), bookingDetail.getInttraReferenceNumber());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKING_ID), bookingDetail.getBookingId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKER_COMPANY_ID), bookingDetail.getBookerId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_CARRIER_ID), bookingDetail.getCarrierId());
        assertEquals(tokensList.get(2).get(EventGenerator.TOKEN_SUBSCRIPTION_EMAILS),
                StringUtils.join(carrierSubscriptionList.get(0).getEmailActions().stream().map(a -> a.getRefId()).collect(Collectors.toList()), ","));
        tokensList.get(0).get(EventGenerator.TOKEN_WARNINGS).
                equalsIgnoreCase("{\"testQuotedCharacter\":[\"The input with carrierId 888999 has a 'obscure' validation failure!\"],\"testResolveMessage\":[\"The input with carrierId 888999, inttraReference  and state REQUEST is being tested\"]}");
        carrierSubscriptionList.forEach(
                s -> {
                    ArgumentCaptor<Contract> contractArgumentCaptor = ArgumentCaptor.forClass(Contract.class);

                    List<String> emails = s.getErrorEmailActions().stream().map(Action::getRefId).collect(Collectors.toList());
                    verify(transformerService).sendToTransformer(contractArgumentCaptor.capture(),
                            any(), any(), any(), any(),  any(), anyBoolean(), any());

                    Contract contract = contractArgumentCaptor.getValue();

                    Assert.assertNotNull(contract);
                    Assert.assertNotNull(contract.getTransactionParties());
                    Assert.assertEquals(2, contract.getTransactionParties().size());
                    Assert.assertNotNull(
                            contract.getTransactionParties().get(0).getPartyResolvedAlias());
                    Assert.assertNotNull(
                            contract.getTransactionParties().get(1).getPartyResolvedAlias());

                    Assert.assertNotNull(contract.getTransactionLocations());
                    Assert.assertEquals(1, contract.getTransactionLocations().size());
                    Assert.assertNotNull(
                            contract.getTransactionLocations().get(0).getLocationResolvedAlias());
                }
        );
    }

    @Test
    public void testProcessBookingOutboundEmails() {
        bookingRequestContract
                .getTransactionParties()
                .add(OutboundSupport.getUnCodedTransactionPartyWithContact(PartyRole.MessageRecipient));
        bookingRequestContract
                .getTransactionParties()
                .add(OutboundSupport.getUnCodedTransactionPartyWithContact(PartyRole.MainNotifyParty));
        List<String> subErrorEmailList = carrierSubscriptionList.stream().map(Subscription::getEmailActions)
                .flatMap(List::stream).map(Action::getRefId).collect(Collectors.toList());
        // Only subscription emails are in TOKEN_SUBSCRIPTION_EMAILS - transaction party emails are processed separately
        when(blacklistEmailService.validate(Mockito.anyCollection())).thenReturn(subErrorEmailList);

        EventLogger eventLogger = mock(EventLogger.class);
        OutboundEmailService outboundEmailService1 = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                networkParticipantService,
                diffGenerator);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService1);
        Booking newBooking = new Booking(bookingDetail);
        MetaData metaData = mock(MetaData.class);

        MessageSupport messages = new MessageSupport("MessageSupportTest");
        messages.newELContext("input", newBooking.getLatestCustomerContract());
        InttraPrincipal actor = User.builder().networkParticipantId(102).userId(10).companyId(400).build();
        ValidationContext validationContext = new ValidationContext(actor, null, null, null, null, Channel.WEB, null, null, null);
        List<ValidationError> errors = new ArrayList<>();
        ValidationError error = ValidationError.builder(messages, "testResolveMessage").validationType(ValidationType.WARNING.getValidationType()).build();
        ValidationError error1 = ValidationError.builder(messages, "testQuotedCharacter").validationType(ValidationType.WARNING.getValidationType()).build();
        error.calcMessage(newBooking.getLatestCustomerContract(), validationContext);
        error1.calcMessage(newBooking.getLatestCustomerContract(), validationContext);
        errors.add(error);
        errors.add(error1);
        validationContext.addAllValidationError(errors);

        when(customizationHandler.applyCompanySpecificEDICustomizations(any(),any(),any(), any())).thenReturn(true);
        outboundService.process(newBooking, metaData, validationContext.getValidationErrors(),null);

        int numberOfRuns = 2 + carrierSubscriptionList.size();

        ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);

        verify(eventLogger, times(4)).logStartRunEvent(any(), anyString());
        verify(eventLogger, times(4)).logCloseRunEvent(any(), any(), anyBoolean(), tokens.capture());

        List<Map<String, String>> tokensList = tokens.getAllValues();

        assertNotNull(tokensList);
        assertEquals(tokensList.size(), 4);

        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER), bookingDetail.getInttraReferenceNumber());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKING_ID), bookingDetail.getBookingId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKER_COMPANY_ID), bookingDetail.getBookerId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_CARRIER_ID), bookingDetail.getCarrierId());
        // TOKEN_SUBSCRIPTION_EMAILS contains only subscription action emails, not transaction party contact emails
        assertEquals(tokensList.get(2).get(EventGenerator.TOKEN_SUBSCRIPTION_EMAILS),
                StringUtils.join(carrierSubscriptionList.get(0).getEmailActions().stream().map(Action::getRefId).collect(Collectors.toList()), ","));
        tokensList.get(0).get(EventGenerator.TOKEN_WARNINGS).
                equalsIgnoreCase("{\"testQuotedCharacter\":[\"The input with carrierId 888999 has a 'obscure' validation failure!\"],\"testResolveMessage\":[\"The input with carrierId 888999, inttraReference  and state REQUEST is being tested\"]}");
        carrierSubscriptionList.forEach(
                s -> {
                    ArgumentCaptor<Contract> contractArgumentCaptor = ArgumentCaptor.forClass(Contract.class);

                    List<String> emails = s.getErrorEmailActions().stream().map(Action::getRefId).collect(Collectors.toList());
                    verify(transformerService).sendToTransformer(contractArgumentCaptor.capture(),
                            any(), any(), any(), any(),  any(), anyBoolean(), any());

                    Contract contract = contractArgumentCaptor.getValue();

                    Assert.assertNotNull(contract);
                    Assert.assertNotNull(contract.getTransactionParties());
                    Assert.assertEquals(4, contract.getTransactionParties().size());
                    Assert.assertNotNull(
                            contract.getTransactionParties().get(0).getPartyResolvedAlias());
                    Assert.assertNotNull(
                            contract.getTransactionParties().get(1).getPartyResolvedAlias());

                    Assert.assertNotNull(contract.getTransactionLocations());
                    Assert.assertEquals(1, contract.getTransactionLocations().size());
                    Assert.assertNotNull(
                            contract.getTransactionLocations().get(0).getLocationResolvedAlias());
                }
        );
    }

    @Test
    public void testEmailSubscriptionForGroupingAndPriority() {

        Subscription subscriptionA = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testA@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(1).build();

        Subscription subscription_DEFAULT = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testDEFAULT@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName(String.format("%s_%s", bookerID, "DEFAULT"))
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(1000).build();

        Map<String, String> preferenceMap = new HashMap<>();
        preferenceMap.put("BK_SendVASDetails", "true");
        Subscription subscriptionAA = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testAA@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .preferences(preferenceMap)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(1).build();

        Subscription subscriptionB = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testB@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(2).build();

        Subscription subscriptionC = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testC@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .build();

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        ValueAddedServiceOffer vasOffer = new ValueAddedServiceOffer();
        request.setValueAddedServiceOffers(Arrays.asList(vasOffer));
        BookingDetail detail0 = new BookingDetail(bookerID, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        Booking booking = new Booking(CollectionSupport.list(detail0));
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        HashMap<String, Object> conditionValueMap = new HashMap<>();
        String conditionKey = String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.CONTEXT_CODE.name(), ValueType.CONTEXT_CODE.name());
        conditionValueMap.put(conditionKey,"requestBooking");
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(any(), any(Map.class), any())).thenCallRealMethod();
        when(blacklistEmailService.validate(any(Set.class))).thenAnswer(new Answer<List<String>>() {
            @Override
            public List<String> answer(InvocationOnMock invocation) throws Throwable {
                Object[] args = invocation.getArguments();
                return new ArrayList<String>((HashSet)args[0]);
            }
        });

        OutboundEmailService outboundEmailService1 = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                networkParticipantService,
                diffGenerator);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService1);

        List<Action> actionsPerformed = outboundService.processSubscriptions(Arrays.asList(subscriptionC, subscriptionB, subscriptionA, subscriptionAA, subscription_DEFAULT),
                booking, metaData, event, detail0, bookingRequestContract, channel, enrichedAttributes, true, null,false);

        verify(subscriptionConditionEvaluator,times(2)).evaluateSubscriptionConditions(Mockito.anyList(), any(Map.class), any());
        verify(subscriptionConditionEvaluator,times(3)).evaluateSubscriptionCondition(any(Subscription.class), any(Map.class), any());
        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(3, actionsPerformed.size());
        List<String> emailAddresses = actionsPerformed.stream().map(Action::getRefId).collect(Collectors.toList());
        Assert.assertTrue(emailAddresses.contains("testA@inttra.com"));
        Assert.assertTrue(emailAddresses.contains("testAA@inttra.com"));
        Assert.assertTrue(emailAddresses.contains("testC@inttra.com"));
    }

    @Test
    public void testEmailSubscriptionForChannel() {
        Subscription subscriptionD = Subscription.builder().conditions(Arrays.asList(getChannelCondition(Channel.EDI.name())))
                .actions(Arrays.asList(getEmailAction("testD@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .build();

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        BookingDetail detail0 = new BookingDetail(bookerID, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail0));
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        HashMap<String, Object> conditionValueMap = new HashMap<>();
        String conditionKey = String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.BOOKING_ORIGINATED_CHANNEL.name(), ValueType.CHANNEL.name());
        conditionValueMap.put(conditionKey,Channel.EDI.name());
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(any(), any(Map.class), any())).thenCallRealMethod();
        when(blacklistEmailService.validate(any(Set.class))).thenAnswer(new Answer<List<String>>() {
            @Override
            public List<String> answer(InvocationOnMock invocation) throws Throwable {
                Object[] args = invocation.getArguments();
                return new ArrayList<String>((HashSet)args[0]);
            }
        });
        OutboundEmailService outboundEmailService1 = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                networkParticipantService,
                diffGenerator);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService,
                        emailSenderConfig, partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService1);

        List<Action> actionsPerformed = outboundService.processSubscriptions(Arrays.asList(subscriptionD),
                booking, metaData, event, detail0, bookingRequestContract, channel, enrichedAttributes, true, null,false);

        verify(subscriptionConditionEvaluator,times(1)).evaluateSubscriptionConditions(Mockito.anyList(), any(Map.class), any());
        verify(subscriptionConditionEvaluator,times(1)).evaluateSubscriptionCondition(any(Subscription.class), any(Map.class), any());
        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(1, actionsPerformed.size());
        List<String> emailAddresses = actionsPerformed.stream().map(Action::getRefId).collect(Collectors.toList());
        Assert.assertTrue(emailAddresses.contains("testD@inttra.com"));
    }

    @Test
    public void testEmailSubscriptionForGroupingAndPriorityWithDefault() {

        Subscription subscriptionA = Subscription.builder().conditions(Arrays.asList(getContextCondition("confirmBooking")))
                .actions(Arrays.asList(getEmailAction("testA@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(1).build();

        Subscription subscriptionAA = Subscription.builder().conditions(Arrays.asList(getContextCondition("confirmBooking")))
                .actions(Arrays.asList(getEmailAction("testAA@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(1).build();

        Subscription subscriptionB = Subscription.builder().conditions(Arrays.asList(getContextCondition("confirmBooking")))
                .actions(Arrays.asList(getEmailAction("testB@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_2")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(2).build();

        Subscription subscription_DEFAULT = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testDEFAULT@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName(String.format("%s_%s", bookerID, "DEFAULT"))
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(1000).build();

        Subscription subscriptionC = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testC@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .build();

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        BookingDetail detail0 = new BookingDetail(bookerID, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        Booking booking = new Booking(CollectionSupport.list(detail0));
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        HashMap<String, Object> conditionValueMap = new HashMap<>();
        String conditionKey = String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.CONTEXT_CODE.name(), ValueType.CONTEXT_CODE.name());
        conditionValueMap.put(conditionKey,"requestBooking");
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(any(), any(Map.class), any())).thenCallRealMethod();
        when(blacklistEmailService.validate(any(Set.class))).thenAnswer(new Answer<List<String>>() {
            @Override
            public List<String> answer(InvocationOnMock invocation) throws Throwable {
                Object[] args = invocation.getArguments();
                return new ArrayList<String>((HashSet)args[0]);
            }
        });

        OutboundEmailService outboundEmailService1 = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                networkParticipantService,
                diffGenerator);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter
                        ,serviceHelper,watermillConfig,watermillService,outboundEmailService1);

        List<Action> actionsPerformed = outboundService.processSubscriptions(Arrays.asList(subscriptionC, subscriptionB, subscriptionA, subscriptionAA, subscription_DEFAULT),
                booking, metaData, event, detail0, bookingRequestContract, channel, enrichedAttributes, true, null,false);

        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(2, actionsPerformed.size());
        List<String> emailAddresses = actionsPerformed.stream().map(Action::getRefId).collect(Collectors.toList());
        Assert.assertTrue(emailAddresses.contains("testDEFAULT@inttra.com"));
        Assert.assertTrue(emailAddresses.contains("testC@inttra.com"));
    }

    @Test
    public void testProcessValidationErrorOutbound() throws Exception {
        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        List<String> subErrorEmailList = bookerSubscriptionList.stream().map(Subscription::getErrorEmailActions)
                .flatMap(List::stream).map(Action::getRefId).collect(Collectors.toList());
        when(blacklistEmailService.validate(Mockito.anyList())).thenReturn(subErrorEmailList);

        IntegrationProfile profile = IntegrationProfile.builder().name("CU2000").build();
        Format format = Format.builder().description("IFTMBC").build();

        when(integrationProfileService.getIntegrationProfileById("1")).thenReturn(profile);
        when(formatService.findFormat("1")).thenReturn(format);

        Map<String, String> projections = new HashMap();
        projections.put(MetaData.Projection.INTEGRATION_PROFILE_ID, "1");
        projections.put(MetaData.Projection.FORMAT_ID, "1");

        MetaData metadata = MetaData.builder().projections(projections).build();

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        errorsMap.add("Code1", ValidationMessage.builder().message("Error1").build());
        errorsMap.add("Code1", ValidationMessage.builder().message("Error2").build());
        errorsMap.add("Code2", ValidationMessage.builder().message("Error3").build());
        errorsMap.add("Code1", ValidationMessage.builder().message("Error4").build());
        errorsMap.add("Code2", ValidationMessage.builder().message("Error3").messageType(ValidationType.WARNING.getValidationType()).build());

        outboundService.processBusinessErrors(bookingRequestContract, enrichedAttributes, errorsMap, metadata);

        int numberOfRuns = 1;

        ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);

        verify(eventLogger, times(2)).logStartRunEvent(any(), anyString());
        verify(eventLogger, times(2)).logCloseRunEvent(any(), any(), anyBoolean(), tokens.capture());

        List<Map<String, String>> tokensList = tokens.getAllValues();

        assertNotNull(tokensList);
        assertEquals(tokensList.size(), 2);

        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER), bookingRequestContract.getInttraReference());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKER_COMPANY_ID), bookingDetail.getBookerId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_CARRIER_ID), bookingDetail.getCarrierId());
        MultivaluedHashMap<String, String> outErrorMap = ValidationError.extractErrorsOrWarnings(errorsMap, ValidationType.ERROR);
        MultivaluedHashMap<String, String> outWarningMap = ValidationError.extractErrorsOrWarnings(errorsMap, ValidationType.WARNING);
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_ERRORS), Json.toJsonString(outErrorMap));
        assertEquals(tokensList.get(1).get(EventGenerator.TOKEN_WARNINGS), Json.toJsonString(outWarningMap));

        bookerSubscriptionList.forEach(
                s -> {
                    List<String> emails = s.getErrorEmailActions().stream().map(Action::getRefId).collect(Collectors.toList());
                    verify(outboundEmailSender).sendValidationErrorEmail(any(BookingRequestContract.class),
                            eq(errorsMap), eq(emails), eq(metadata), eq(format), eq(profile));
                }
        );
    }

    @Test
    public void testProcessInternalError() throws Exception {
        EventLogger eventLogger = mock(EventLogger.class);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);
        IntegrationProfile profile = IntegrationProfile.builder().name("CU2000").build();
        Format format = Format.builder().description("IFTMBC").build();
        List<String> internalRecipients = CollectionSupport.list("testInternal@e2open.com", "blocked@e2open.com");
        List<String> filteredRecipients = CollectionSupport.list("testInternal@e2open.com");

        when(integrationProfileService.getIntegrationProfileById("1")).thenReturn(profile);
        when(formatService.findFormat("1")).thenReturn(format);
        when(emailSenderConfig.getInternalEmails()).thenReturn(internalRecipients);
        when(blacklistEmailService.validate(internalRecipients)).thenReturn(filteredRecipients);

        Map<String, String> projections = new HashMap();
        projections.put(MetaData.Projection.INTEGRATION_PROFILE_ID, "1");
        projections.put(MetaData.Projection.FORMAT_ID, "1");

        MetaData metadata = MetaData.builder().projections(projections).build();

        InternalException internalException = new InternalException("Test Internal", new RuntimeException("WHAT JUST HAPPENED"), bookingRequestContract );
        outboundService.processInternalError(bookingRequestContract, internalException, metadata);

        int numberOfRuns = 1;

        ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);

        verify(eventLogger, times(numberOfRuns)).logStartRunEvent(any(), anyString());
        verify(eventLogger, times(numberOfRuns)).logCloseRunEvent(any(), any(), eq(false), tokens.capture());

        List<Map<String, String>> tokensList = tokens.getAllValues();

        assertNotNull(tokensList);
        assertEquals(tokensList.size(), numberOfRuns);

        System.out.println(Json.toJsonString(internalException));
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER), bookingRequestContract.getInttraReference());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKER_COMPANY_ID), bookingDetail.getBookerId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_CARRIER_ID), bookingDetail.getCarrierId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_ERRORS), Json.toJsonString(internalException));

        verify(outboundEmailSender).sendInternalErrorEmail(any(BookingRequestContract.class),
                eq(internalException), eq(metadata), eq(format), eq(profile), eq(filteredRecipients));
    }

    @Test(expectedExceptions=IllegalArgumentException.class, expectedExceptionsMessageRegExp="No subscription .*")
    public void testProcessSubscriptionNoSuchSubscription() {
        String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");

        EventLogger eventLogger = mock(EventLogger.class);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        Booking booking = mock(Booking.class);

        MetaData metaData = mock(MetaData.class);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.processSubscription(booking, metaData, bookingDetail, subscriptionHashKey, null);

        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, booking, metaData);

    }

    @Test
    public void testProcessSubscriptionConditionsNotSatisfied() {

        String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        Booking booking = mock(Booking.class);
        when(booking.calcState()).thenReturn(BookingState.REQUEST);

        MetaData metaData = mock(MetaData.class);

        Event event = mock(Event.class);

        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);

        Subscription subscription = mock(Subscription.class);
        when(subscriptionProvider.findByHashKey(eq(subscriptionHashKey))).thenReturn(subscription);

        // subscription list is filtered and returns nothing

        SubscriptionConditionEvaluator subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(eq(CollectionSupport.list(subscription)), any(Map.class), any())).thenReturn(Collections.emptyList());
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class))).thenReturn(new HashMap<>());


        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        List<Action> actionsPerformed = outboundService.processSubscription(booking, metaData, bookingDetail, subscriptionHashKey, null);

        Assert.assertNotNull(actionsPerformed);
        Assert.assertTrue(actionsPerformed.isEmpty());

        // verify that only the event is logged, and that the conditions were evaluated

        verify(eventLogger).logStartRunEvent(eq(metaData), anyString());
        verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());
        verify(subscriptionProvider).findByHashKey(subscriptionHashKey);
        verify(subscriptionConditionEvaluator).getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class));
        verify(subscriptionConditionEvaluator).evaluateSubscriptionConditions(eq(CollectionSupport.list(subscription)), any(Map.class), any());
        verify(metaData, times(4)).getWorkflowId();

        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator, bookingDetailDao, metaData, event);

    }

    @Test
    public void testProcessSubscriptionConditionsSatisfied() {

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
        MetaData metaData = mock(MetaData.class);

        Event event = mock(Event.class);

        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);

        Subscription subscription = new Subscription();
        subscription.setInttraCompanyId(Integer.parseInt(bookerID));
        subscription.setActions(CollectionSupport.list(
                new Action(ActionType.EMAIL, "stooge@test.com", null, null),
                new Action(ActionType.EMAIL, "nosoup4you@test.com", null, null), // blacklisted
                new Action(ActionType.EDI, "fnord", null, null)));

        when(subscriptionProvider.findByHashKey(eq(subscriptionHashKey))).thenReturn(subscription);

        SubscriptionConditionEvaluator subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class))).thenReturn(new HashMap<>());
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(eq(CollectionSupport.list(subscription)), any(Map.class), any())).thenReturn(CollectionSupport.list(subscription));

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list("stooge@test.com"));
        when(customizationHandler.applyCompanySpecificEDICustomizations(any(),any(),any(), any())).thenReturn(true);
        OutboundEmailService outboundEmailService1 = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                networkParticipantService,
                diffGenerator);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService1);

        List<Action> actionsPerformed = outboundService.processSubscription(booking, metaData, detail1, subscriptionHashKey, null);

        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(actionsPerformed.size(), 2);
        Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.EMAIL, "stooge@test.com", null, null)));
        Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.EDI, "fnord", null, null)));

        // one log event for the booking, one for the subscription
        verify(eventLogger, times(2)).logStartRunEvent(eq(metaData), anyString());
        verify(eventLogger, times(2)).logCloseRunEvent(any(), eq(metaData), eq(true), any());

        verify(subscriptionProvider).findByHashKey(subscriptionHashKey);
        verify(subscriptionConditionEvaluator).getValuesForConditionEvaluation(any(Booking.class),any(BookingDetail.class));
        verify(subscriptionConditionEvaluator).evaluateSubscriptionConditions(eq(CollectionSupport.list(subscription)), any(Map.class), any());

        verify(networkParticipantService).getByInttraCompanyId(eq(bookerID));

        verify(transformerService).sendToTransformer(any(ConfirmPendingMessage.class), // will differ from confirm as it has been enriched
                eq(subscription.getEDIActions()),
                eq(metaData), any(Event.class), Mockito.anyMap(), eq(BookingState.CONFIRM), anyBoolean(), any());

        verify(blacklistEmailService).validate(eq(subscription.getEmailActions().stream().filter(x -> x.getActionType() == ActionType.EMAIL).map(x -> x.getRefId()).collect(Collectors.toSet())));

        verify(outboundEmailSender).sendSuccessEmail(any(ConfirmPendingMessage.class), // also will differ from confirm as it has been enriched
                eq(request), eq(confirm), eq(CollectionSupport.list("stooge@test.com")), any(EmailContext.class));

        verify(metaData, times(11)).getWorkflowId();

        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator, bookingDetailDao, metaData, event);

    }

    @Test(expectedExceptions=IllegalArgumentException.class, expectedExceptionsMessageRegExp="No booking .*")
    public void testReprocessOutboundNoSuchBooking() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
        String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");
        Integer inttraCompanyId = 11111111;
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

        EventLogger eventLogger = mock(EventLogger.class);
        MetaData metaData = mock(MetaData.class);
        when(eventLogger.buildInitialMetaData(any(), any(), any())).thenReturn(metaData);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessOutbound(inttraReferenceNumber, sequenceNumber, subscriptionHashKey,inttraCompanyId, workflowId, workflowId, workflowId);

        verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);

        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);

    }

    @Test(expectedExceptions=IllegalArgumentException.class, expectedExceptionsMessageRegExp="No detail .*")
    public void testReprocessOutboundNoSuchBookingDetail() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
        String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");
        Integer inttraCompanyId = 11111111;
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

        EventLogger eventLogger = mock(EventLogger.class);
        MetaData metaData = mock(MetaData.class);
        when(eventLogger.buildInitialMetaData(any(), any(), any())).thenReturn(metaData);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessOutbound(inttraReferenceNumber, sequenceNumber, subscriptionHashKey, inttraCompanyId, workflowId, workflowId, workflowId);

        verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);

        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);

    }

    @Test(expectedExceptions=IllegalArgumentException.class, expectedExceptionsMessageRegExp="No booking .*")
    public void testReprocessEmailNoSuchBooking() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
        String email = TestSupport.genRandomString("EMAIL_");

        EventLogger eventLogger = mock(EventLogger.class);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, Integer.parseInt(bookerID), email);

        verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);

        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);

    }

    @Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp="No detail .*")
    public void testReprocessEmailNoSuchBookingDetail() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
        String email = TestSupport.genRandomString("EMAIL_");

        EventLogger eventLogger = mock(EventLogger.class);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, Integer.parseInt(bookerID), email);

        verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);

        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);


    }

    @Test
    public void testProcessEmailNotBlacklisted() {
        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String email = TestSupport.genRandomString("EMAIL_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail0, detail1));

        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn(workflowId);

        EventLogger eventLogger = mock(EventLogger.class);

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list(email));

        OutboundEmailService outboundEmailService1 = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                networkParticipantService,
                diffGenerator);

       /* OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);
*/
        List<Action> actionsPerformed = outboundEmailService1.processEmail(booking, metaData, detail1, Integer.parseInt(bookerID), email,false);

        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(actionsPerformed.size(), 1);
        Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.EMAIL, email, null, null)));

        verify(eventLogger).logStartRunEvent(eq(metaData), anyString());
        verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());

        verify(networkParticipantService).getByInttraCompanyId(eq(bookerID));

        verify(blacklistEmailService).validate(eq(CollectionSupport.set(email)));
        verify(outboundEmailSender).sendSuccessEmail(any(ConfirmPendingMessage.class), eq(request), eq(confirm),
                eq(CollectionSupport.list(email)), any(EmailContext.class));


        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);

    }

    @Test
    public void testProcessEmailBlacklisted() {
        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
        Integer ownerCompanyId = TestSupport.genRandomInt(888999, 888999);
        String email = TestSupport.genRandomString("EMAIL_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail0, detail1));

        MetaData metaData = mock(MetaData.class);

        EventLogger eventLogger = mock(EventLogger.class);

        when(blacklistEmailService.validate(any())).thenReturn(Collections.emptyList());

        OutboundEmailService outboundEmailService1 = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                networkParticipantService,
                diffGenerator);

       /* OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);
*/
        List<Action> actionsPerformed = outboundEmailService1.processEmail(booking, metaData, detail1, Integer.parseInt(bookerID), email,false);

        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(actionsPerformed.size(), 0);

        verify(eventLogger).logStartRunEvent(eq(metaData), anyString());
        verify(eventLogger).logCloseRunEvent(any(), eq(metaData), eq(true), any());

        verify(networkParticipantService).getByInttraCompanyId(eq(bookerID));

        verify(blacklistEmailService).validate(eq(CollectionSupport.set(email)));

        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);

    }

    @Test
    public  void testAperakSubscription(){
        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        Booking booking = new Booking(detail0);
        MetaData metaData = mock(MetaData.class);

        when(metaData.getProjections()).thenReturn(mock(HashMap.class));
        when(metaData.getProjections().containsKey(MetaData.Projection.EDIID)).thenReturn(true);
        when(metaData.getProjections().containsKey(MetaData.Projection.MFT_ID)).thenReturn(true);

        Event event = mock(Event.class);

        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);
        when(subscriptionProvider.findByHashKey(eq(subscriptionHashKey))).thenReturn(bookerAperakSubscription);

        SubscriptionConditionEvaluator subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class))).thenReturn(new HashMap<>());
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(eq(CollectionSupport.list(bookerAperakSubscription)), any(Map.class), any())).thenReturn(CollectionSupport.list(bookerAperakSubscription));

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list("stooge@test.com"));

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        IntegrationProfile integrationProfile = new IntegrationProfile();
        List<IntegrationProfileAttribute> attributesList1 = new ArrayList<>();
        IntegrationProfileAttribute attribute1 = new IntegrationProfileAttribute();
        attribute1.setCode(MetaData.Projection.EDIID);
        attribute1.setValue("CU2000");
        IntegrationProfileAttribute attribute2 = new IntegrationProfileAttribute();
        attribute2.setCode(MetaData.Projection.MFT_ID);
        attribute2.setValue("CU2000");
        attributesList1.add(attribute1);
        attributesList1.add(attribute2);
        integrationProfile.setIntegrationProfileAttributes(attributesList1);

        IntegrationProfile integrationProfile1 = new IntegrationProfile();
        List<IntegrationProfileAttribute> attributesList2 = new ArrayList<>();
        IntegrationProfileAttribute attribute3 = new IntegrationProfileAttribute();
        attribute3.setCode(MetaData.Projection.EDIID);
        attribute3.setValue("CU2100");
        IntegrationProfileAttribute attribute4 = new IntegrationProfileAttribute();
        attribute4.setCode(MetaData.Projection.MFT_ID);
        attribute4.setValue("CU2100");
        attributesList2.add(attribute3);
        attributesList2.add(attribute4);
        integrationProfile1.setIntegrationProfileAttributes(attributesList2);

        IntegrationProfileFormat profileFormat1 = new IntegrationProfileFormat();
        profileFormat1.setIntegrationProfileId(4);

        IntegrationProfileFormat profileFormat2 = new IntegrationProfileFormat();
        profileFormat2.setIntegrationProfileId(26);


        when(outboundService.getProjectionFromMetaData(metaData,MetaData.Projection.EDIID)).thenReturn("CU2000");
        when(outboundService.getProjectionFromMetaData(metaData,MetaData.Projection.MFT_ID)).thenReturn("CU2000");
        when(integrationProfileService.getIntegrationProfileById("4")).thenReturn(integrationProfile1);
        when(integrationProfileFormatService.getIntegrationProfileFormat("432")).thenReturn(profileFormat1);
        when(integrationProfileService.getIntegrationProfileById("26")).thenReturn(integrationProfile);
        when(integrationProfileFormatService.getIntegrationProfileFormat("371")).thenReturn(profileFormat2);
        List<Action> actionsPerformed = outboundService.processSubscription(booking, metaData, detail0, subscriptionHashKey, null);

        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(actionsPerformed.size(), 2);
        Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.APERAK_EDI, "371", null, null)));

    }

    @Test
    public  void testAccentSubscription() {
        Map<String, String> preferenceMap = new HashMap<>();
        preferenceMap.put("BK_RemoveAccentCharacters", "true");
        ArgumentCaptor<Contract> contractArgumentCaptor = ArgumentCaptor.forClass(Contract.class);

        Subscription subscriptionA = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testA@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .priority(1).build();

        Subscription subscription_DEFAULT = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testDEFAULT@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName(String.format("%s_%s", bookerID, "DEFAULT"))
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .priority(1000).build();

        Subscription subscriptionAA = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testAA@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .priority(1).build();

        Subscription subscriptionB = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testB@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .priority(2).build();

        Subscription subscriptionC = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testC@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .build();

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        // Some String which has accent diacritics and superscripts
        bookingRequestContract.getTransactionLocations().get(0).setLocationSystemLiteral(":ÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖ×ØÙÚÛÜÝÞßàáâãä' élevàtor ôperàtor coöperate Ų á ã à ä Ç M² M³ 1ª 1º 3ª 4º");
        BookingDetail detail0 = new BookingDetail(bookerID, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        Booking booking = new Booking(CollectionSupport.list(detail0));
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        HashMap<String, Object> conditionValueMap = new HashMap<>();
        conditionValueMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.CONTEXT_CODE.name(), ValueType.CONTEXT_CODE.name()),"requestBooking");
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(any(), any(Map.class), any())).thenCallRealMethod();
        when(blacklistEmailService.validate(any(Set.class))).thenAnswer(new Answer<List<String>>() {
            @Override
            public List<String> answer(InvocationOnMock invocation) throws Throwable {
                Object[] args = invocation.getArguments();
                return new ArrayList<String>((HashSet)args[0]);
            }
        });

        EnrichmentService enrichmentService1 = mock(EnrichmentService.class);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService1, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        List<Action> actionsPerformed = outboundService.processSubscriptions(Arrays.asList(subscriptionC, subscriptionB, subscriptionA, subscriptionAA, subscription_DEFAULT),
                booking, metaData, event, detail0, bookingRequestContract, channel, enrichedAttributes, true, null,false);

        verify(enrichmentService1, times(3)).enrich(contractArgumentCaptor.capture(), any(EnrichedAttributes.class),
                any(Subscription.class), any(Integer.class), anyBoolean());

        Contract contract = contractArgumentCaptor.getValue();
        assertNotNull(contract);
        assertTrue(!contract.getTransactionLocations().isEmpty());
        // Confirm that Accents diacritics and superscript values are replaced
        assertEquals(contract.getTransactionLocations().get(0).getLocationSystemLiteral(), ":AAAAÆCEEEEIIIIÐNOOOOO×ØUUUUYÞßaaaaa' elevator operator cooperate U a a a a C M2 M3 1a 1o 3a 4o");
    }

    @Test
    public  void testRemoveNewlineFromAddressAndCommentsSubscription() {
        Map<String, String> preferenceMap = new HashMap<>();
        preferenceMap.put("BK_RemoveNewLinesFromAddressAndComments", "true");
        ArgumentCaptor<Contract> contractArgumentCaptor = ArgumentCaptor.forClass(Contract.class);

        Subscription subscriptionA = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testA@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .priority(1).build();

        Subscription subscription_DEFAULT = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testDEFAULT@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName(String.format("%s_%s", bookerID, "DEFAULT"))
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .priority(1000).build();

        Subscription subscriptionAA = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testAA@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .priority(1).build();

        Subscription subscriptionB = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testB@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .priority(2).build();

        Subscription subscriptionC = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
                .actions(Arrays.asList(getEmailAction("testC@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .preferences(preferenceMap)
                .build();

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        List<String> commentsList =  Arrays.asList("Test Comment 1\nwithout line break",
                "Test Comment 2\rwithout CR",
                "Test Comment 3\r\nwithout CRLF");
        bookingRequestContract.setGeneralComments(commentsList);
        Address address = Address.builder().unstructuredAddress01("Test Street\n1000").
                unstructuredAddress02("Test City").
                unstructuredAddress03("Test Z\r\nip")
                .unstructuredAddress04("Test Z\r\naddr4")
                .street01("Test Z\r\nstrt01")
                .street02("Test Z\r\nstrt02")
                .city("Test Z\r\ncity")
                .postalCode("Test Z\r\nip")
                .state("Test Z\r\nstate")
                .build();
        TransactionParty booker = (TransactionParty) bookingRequestContract.getBooker();
        booker.setAddress(address);
        BookingDetail detail0 = new BookingDetail(bookerID, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        TransactionParty party;
        HaulageDate haulageDate;
        HaulagePoint haulagePoint;
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;

        equipmentSizeCode = EquipmentSizeCode.builder().sizeCodeValue("220BA")
                .sizeCodeType(EquipmentSizeCodeType.ISO.toString()).build();
        haulageDate = new HaulageDate("20201029", DateFormat.CCYYMMDD, HaulageDateType.EmptyPickupDate);
        party = TestSupport.getTestTransactionParty();
        party.setRole(PartyRole.EmptyPickUp);
        party.setAddress(address);
        haulagePoint = HaulagePoint.builder().haulageParty(party).dates(Arrays.asList(haulageDate)).build();
        equipment = Equipment.builder()
                .equipmentSizeCode(equipmentSizeCode)
                .haulage(EquipmentHaulage.builder().points(Arrays.asList(haulagePoint)).build())
                .build();
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        Booking booking = new Booking(CollectionSupport.list(detail0));
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        HashMap<String, Object> conditionValueMap = new HashMap<>();
        String conditionKey = String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.CONTEXT_CODE.name(), ValueType.CONTEXT_CODE.name());
        conditionValueMap.put(conditionKey,"requestBooking");
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(any(), any(Map.class), any())).thenCallRealMethod();
        when(blacklistEmailService.validate(any(Set.class))).thenAnswer(new Answer<List<String>>() {
            @Override
            public List<String> answer(InvocationOnMock invocation) throws Throwable {
                Object[] args = invocation.getArguments();
                return new ArrayList<String>((HashSet)args[0]);
            }
        });

        EnrichmentService enrichmentService1 = mock(EnrichmentService.class);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService1, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        List<Action> actionsPerformed = outboundService.processSubscriptions(Arrays.asList(subscriptionC, subscriptionB, subscriptionA, subscriptionAA, subscription_DEFAULT),
                booking, metaData, event, detail0, bookingRequestContract, channel, enrichedAttributes, true, null,false);

        verify(enrichmentService1, times(3)).enrich(contractArgumentCaptor.capture(), any(EnrichedAttributes.class),
                any(Subscription.class), any(Integer.class), anyBoolean());

        Contract contract = contractArgumentCaptor.getValue();
        assertNotNull(contract);
        assertTrue(!contract.getGeneralComments().isEmpty());
        assertEquals(contract.getGeneralComments().get(0), "Test Comment 1 without line break");
        assertEquals(contract.getGeneralComments().get(1), "Test Comment 2 without CR");
        assertEquals(contract.getGeneralComments().get(2), "Test Comment 3  without CRLF");

        assertEquals(((TransactionParty)contract.getBooker()).getAddress().getUnstructuredAddress01(),
        "Test Street 1000");
        assertEquals(((TransactionParty)contract.getBooker()).getAddress().getUnstructuredAddress03(),
                "Test Z  ip");
        assertEquals(contract.calcEquipment().get(0).getHaulage().getPoints().get(0).
                        getHaulageParty().getAddress().getUnstructuredAddress01(), "Test Street 1000");
        assertEquals(contract.calcEquipment().get(0).getHaulage().getPoints().get(0).
                getHaulageParty().getAddress().getUnstructuredAddress03(), "Test Z  ip");
    }

    @Test
    public  void testIncludeSeawayBillAndHouseBillOfLadingInEDI() {
        ArgumentCaptor<Contract> contractArgumentCaptor = ArgumentCaptor.forClass(Contract.class);

        Subscription subscriptionEDI = Subscription.builder().conditions(Arrays.asList(getContextCondition(
                "confirmBooking")))
                .actions(Arrays.asList(getEDIAction("1234")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(1).build();

        Subscription subscriptionEMAIL = Subscription.builder().conditions(Arrays.asList(getContextCondition(
                        "confirmBooking")))
                .actions(Arrays.asList(getEmailAction("testDEFAULT@inttra.com")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND)
                .inttraCompanyId(Integer.valueOf(bookerID))
                .priority(1000).build();

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_house_bill.json",
                ConfirmPendingMessage.class);
        BookingDetail detail0 = new BookingDetail(bookerID, inttraReferenceNumber, confirm, new java.util.Date());
        detail0.setState(BookingState.CONFIRM);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail0));
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        HashMap<String, Object> conditionValueMap = new HashMap<>();
        String conditionKey = String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.CONTEXT_CODE.name(), ValueType.CONTEXT_CODE.name());
        conditionValueMap.put(conditionKey,"confirmBooking");
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(any(), any(Map.class), any())).thenCallRealMethod();
        when(blacklistEmailService.validate(any(Set.class))).thenAnswer(new Answer<List<String>>() {
            @Override
            public List<String> answer(InvocationOnMock invocation) throws Throwable {
                Object[] args = invocation.getArguments();
                return new ArrayList<String>((HashSet)args[0]);
            }
        });

        EnrichmentService enrichmentService1 = mock(EnrichmentService.class);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService1, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.processSubscriptions(Arrays.asList(subscriptionEDI),
                booking, metaData, event, detail0, confirm, channel, enrichedAttributes, true, null,false);
        verify(enrichmentService1, times(1)).enrich(contractArgumentCaptor.capture(), any(EnrichedAttributes.class),
                any(Subscription.class), any(Integer.class), anyBoolean());

        Contract contract = contractArgumentCaptor.getValue();
        ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
        assertTrue(confirmPendingMessage.getReferences().stream().filter( item -> item.getReferenceType() == BCReferenceType.HouseBillOfLadingNumber).count()==0);

         outboundService.processSubscriptions(Arrays.asList(subscriptionEMAIL),
                booking, metaData, event, detail0, confirm, channel, enrichedAttributes, true, null,false);
        verify(enrichmentService1, times(2)).enrich(contractArgumentCaptor.capture(), any(EnrichedAttributes.class), any(Subscription.class),
                any(Integer.class), anyBoolean());

        contract = contractArgumentCaptor.getValue();
        confirmPendingMessage = (ConfirmPendingMessage) contract;
        assertTrue(confirmPendingMessage.getReferences().stream().filter( item -> item.getReferenceType() == BCReferenceType.HouseBillOfLadingNumber).count()==1);

        Map<String, String> preferenceMap = new HashMap<>();
        preferenceMap.put("BK_Include_SWB_HBL_In_EDI", "true");
        subscriptionEDI.setPreferences(preferenceMap);
        outboundService.processSubscriptions(Arrays.asList(subscriptionEDI),
                booking, metaData, event, detail0, confirm, channel, enrichedAttributes, true, null,false);
        verify(enrichmentService1, times(3)).enrich(contractArgumentCaptor.capture(), any(EnrichedAttributes.class), any(Subscription.class),
                any(Integer.class), anyBoolean());

        // When there is  preference  send House Bill Number to transformer
        contract = contractArgumentCaptor.getValue();
        confirmPendingMessage = (ConfirmPendingMessage) contract;
        assertTrue(confirmPendingMessage.getReferences().stream().filter( item -> item.getReferenceType() == BCReferenceType.HouseBillOfLadingNumber).count()==1);

    }

    @Test
    public void testRequestedSeaWayBillInEDI() {
        ArgumentCaptor<Contract> contractArgumentCaptor = ArgumentCaptor.forClass(Contract.class);
    
        Subscription ediSubscription = Subscription.builder()
            .conditions(Arrays.asList(getContextCondition("requestBooking")))
            .actions(Arrays.asList(getEDIAction("1234")))
            .activeFlag(true)
            .conditionOperator(ConditionOperator.AND)
            .inttraCompanyId(Integer.valueOf(carrierID))
            .build();
    
        Subscription emailSubscription = Subscription.builder()
            .conditions(Arrays.asList(getContextCondition("requestBooking")))
            .actions(Arrays.asList(getEmailAction("testUser@e2open.com")))
            .activeFlag(true)
            .conditionOperator(ConditionOperator.AND)
            .inttraCompanyId(Integer.valueOf(carrierID))
            .build();
        
        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        String wayBillNumber = "5";
        request.setNumberOfSeaWayBills(wayBillNumber);
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        BookingDetail detail0 = new BookingDetail(bookerID, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.EDI);
        
        Booking booking = new Booking(CollectionSupport.list(detail0));
        
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);
    
        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        HashMap<String, Object> conditionValueMap = new HashMap<>();
        String conditionKey = String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.CONTEXT_CODE.name(), ValueType.CONTEXT_CODE.name());
        conditionValueMap.put(conditionKey,"requestBooking");
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(any(), any(Map.class), any())).thenCallRealMethod();
        when(blacklistEmailService.validate(any(Set.class))).thenReturn(Arrays.asList("testUser@e2open.com"));
    
        EnrichmentService enrichmentService1 = mock(EnrichmentService.class);
        
        OutboundServiceImpl outboundService = 
            new OutboundServiceImpl(enrichmentService1, subscriptionProvider, transformerService, networkParticipantService, 
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator, mock(CustomizationHandler.class), mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                    serviceHelper,watermillConfig,watermillService,outboundEmailService);
        
        // Process the EDI subscription without the Preference being set 
        outboundService.processSubscriptions(Arrays.asList(ediSubscription), booking, metaData, event, detail0, request, channel, enrichedAttributes, true, null,false);
        verify(enrichmentService1, times(1)).enrich(contractArgumentCaptor.capture(), any(EnrichedAttributes.class), any(Subscription.class),
            any(Integer.class), anyBoolean());
        
        // Preference is not set so numberOfSeaWayBill will be set to null 
        Contract contract = contractArgumentCaptor.getValue();
        BookingRequestContract requestContract = (BookingRequestContract) contract;
        assertThat(requestContract.getNumberOfSeaWayBills()).isNull(); 
        
        // Now set the preference and processSubscription again 
        Map<String, String> preferenceMap = new HashMap<>();
        preferenceMap.put("BK_Include_SWB_HBL_In_EDI", "true");
        ediSubscription.setPreferences(preferenceMap);
        outboundService.processSubscriptions(Arrays.asList(ediSubscription),
            booking, metaData, event, detail0, request, channel, enrichedAttributes, true, null,false);
        verify(enrichmentService1, times(2)).enrich(contractArgumentCaptor.capture(), any(EnrichedAttributes.class), any(Subscription.class),
            any(Integer.class), anyBoolean());
    
        // When the preference is set, the numberOfSeaWayBill will be set 
        contract = contractArgumentCaptor.getValue();
        requestContract = (BookingRequestContract) contract;
        assertThat(requestContract.getNumberOfSeaWayBills()).isNotNull();
        assertThat(requestContract.getNumberOfSeaWayBills()).isEqualTo(wayBillNumber);
        
        // process emailSubscription 
        outboundService.processSubscriptions(Arrays.asList(emailSubscription),
            booking, metaData, event, detail0, request, channel, enrichedAttributes, true, null,false);
        verify(enrichmentService1, times(3)).enrich(contractArgumentCaptor.capture(), any(EnrichedAttributes.class), any(Subscription.class),
            any(Integer.class), anyBoolean());
    
        contract = contractArgumentCaptor.getValue();
        requestContract = (BookingRequestContract) contract;
        assertThat(requestContract.getNumberOfSeaWayBills()).isNotNull();
        assertThat(requestContract.getNumberOfSeaWayBills()).isEqualTo(wayBillNumber);
    }
    
    private Condition getContextCondition(String contextCodeValue) {
        return Condition.bookingConditionBuilder().targetType(TargetType.CONTEXT_CODE).operator(Operator.EQ)
                .valueType(ValueType.CONTEXT_CODE).values(Arrays.asList(contextCodeValue)).build();
    }

    private Condition getChannelCondition(String channelValue) {
        return Condition.bookingConditionBuilder().targetType(TargetType.BOOKING_ORIGINATED_CHANNEL).operator(Operator.EQ)
                .valueType(ValueType.CHANNEL).values(Arrays.asList(channelValue)).build();
    }

    private Action getEmailAction(String emailAddress) {
        return Action.builder().actionType(ActionType.EMAIL).refId(emailAddress).build();
    }

    private Action getEDIAction(String ipfId) {
        return Action.builder().actionType(ActionType.EDI).refId(ipfId).build();
    }

    private Action getSQSAction(String sqs) {
        return Action.builder().actionType(ActionType.SQS).refId(sqs).build();
    }

    @Test
    public void processTransformationErrors() {
        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        List<String> subErrorEmailList = structuralErrorSubscriptionList.stream().map(Subscription::getErrorEmailActions)
                .flatMap(List::stream).map(Action::getRefId).collect(Collectors.toList());
        when(blacklistEmailService.validate(Mockito.anyList())).thenReturn(subErrorEmailList);

        IntegrationProfile profile = IntegrationProfile.builder().name("CU2000").build();
        Format format = Format.builder().description("IFTMBF").build();

        when(integrationProfileService.getIntegrationProfileById("1")).thenReturn(profile);
        when(formatService.findFormat("1")).thenReturn(format);

        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.INTEGRATION_PROFILE_ID, "1");
        projections.put(MetaData.Projection.FORMAT_ID, "1");
        projections.put(MetaData.Projection.EDIID, "CU2000");

        MetaData metadata = MetaData.builder().projections(projections).build();

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        errorsMap.add("/exception/transformer/business/messagePipeline/transformationException", ValidationMessage.builder().message("Transformation failed with errors:\\n<Errors>\\n<Message>\\n<SourcePath value=\\\"IFTMBF|Envelope|UNB|UNH_Loop|GID_Loop|DGS_Loop|MEA_Loop|MEA\\\">\\n<InputData>:</InputData>\\n<Description>Error discovered while parsing the file.</Description>\\n<AdditionalInfo>\\n<Expected>RDel with value '</Expected>\\n<Byte_Offset>1587</Byte_Offset>\\n<Line_:_Position_in_Line>1:1587</Line_:_Position_in_Line>\\n<Detailed_Message>Expected Delimiter</Detailed_Message>\\n</AdditionalInfo>").build());

        outboundService.processTransformationErrors(errorsMap, metadata);


        ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);

        verify(eventLogger, times(1)).logStartRunEvent(any(), anyString());
        verify(eventLogger, times(1)).logCloseRunEvent(any(), any(), anyBoolean(), tokens.capture());

        List<Map<String, String>> tokensList = tokens.getAllValues();

        assertNotNull(tokensList);
        assertEquals(tokensList.size(), 1);

        structuralErrorSubscriptionList.forEach(
                s -> {
                    List<String> emails = s.getErrorEmailActions().stream().map(Action::getRefId).collect(Collectors.toList());
                    verify(outboundEmailSender).sendValidationErrorEmail(any(), eq(errorsMap),  eq(emails), eq(metadata), eq(format), eq(profile));
                }
        );
    }
    
    @Test
    public void testAperakOnValidationErrorsWithAperakActions() {
        // Subscrption has multiple APERAK actions
        when(subscriptionProvider.getSubscriptions(Integer.valueOf(bookerID)))
            .thenReturn(bookerAperakSubcriptionList);
        
        // setup IP and IP attributes 
        IntegrationProfile profile = getIntegrationProfile("SCANSHIPPING", 121, "SCANSHIPPING", "s0637752");
            
        // set up IPF with the above ip
        IntegrationProfileFormat profileFormat1 = new IntegrationProfileFormat();
        profileFormat1.setIntegrationProfileId(profile.getIntegrationProfileId());
    
        IntegrationProfileFormat profileFormat2 = new IntegrationProfileFormat();
        profileFormat2.setIntegrationProfileId(profile.getIntegrationProfileId());
    
        when(integrationProfileFormatService.getIntegrationProfileFormat("432")).thenReturn(profileFormat1);
        when(integrationProfileFormatService.getIntegrationProfileFormat("371")).thenReturn(profileFormat2);
    
        when(integrationProfileService.getIntegrationProfileById("121")).thenReturn(profile);
    
        Map<String, String> projections = new HashMap();
        projections.put(MetaData.Projection.EDIID, "SCANSHIPPING");
        projections.put(MetaData.Projection.MFT_ID, "s0637752");
    
        MetaData metadata = new MetaData();
        metadata.setProjections(projections);
        /**setting manually - Lombok @Builder is primarily meant for
         immutables (and uses either Collections.unmodifiableList or Guava's ImmutableList**/
        
        Event event = mock(Event.class);
    
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metadata), any())).thenReturn(event);
        
        OutboundServiceImpl outboundService =
            new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator, mock(CustomizationHandler.class), mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                    serviceHelper,watermillConfig,watermillService,outboundEmailService);
    
        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        errorsMap.add("Code1", ValidationMessage.builder().message("Error1").messageType(ValidationType.ERROR.getValidationType()).build());
        errorsMap.add("Code2", ValidationMessage.builder().message("Error2").messageType(ValidationType.ERROR.getValidationType()).build());
 
        outboundService.processBusinessErrors(bookingRequestContract, enrichedAttributes, errorsMap, metadata);
    
       verify(transformerService, times(2)).sendToTransformer(any(), any(), eq(metadata), eq(event), any(Map.class),
                    any(), eq(false), any());       
    }
    
    @Test
    public void testAperakOnValidationErrorWithNoAperakActions(){
        // Subscription has no APERAK actions. transformer service will be not be called to send aperaks
        when(subscriptionProvider.getSubscriptions(Integer.valueOf(bookerID)))
            .thenReturn(bookerSubscriptionList); // only error email action no aperak actions
    
        // setup IP and IP attributes 
        IntegrationProfile profile = getIntegrationProfile("SCANSHIPPING", 121, "SCANSHIPPING", "s0637752");
    
        // set up IPF with the above ip
        IntegrationProfileFormat profileFormat1 = new IntegrationProfileFormat();
        profileFormat1.setIntegrationProfileId(profile.getIntegrationProfileId());
    
        IntegrationProfileFormat profileFormat2 = new IntegrationProfileFormat();
        profileFormat2.setIntegrationProfileId(profile.getIntegrationProfileId());
    
        when(integrationProfileFormatService.getIntegrationProfileFormat("432")).thenReturn(profileFormat1);
        when(integrationProfileFormatService.getIntegrationProfileFormat("371")).thenReturn(profileFormat2);
    
        when(integrationProfileService.getIntegrationProfileById("121")).thenReturn(profile);
    
        Map<String, String> projections = new HashMap();
        projections.put(MetaData.Projection.EDIID, "SCANSHIPPING");
        projections.put(MetaData.Projection.MFT_ID, "s0637752");
    
        MetaData metadata = MetaData.builder().projections(projections).build();
    
        Event event = mock(Event.class);
    
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metadata), any())).thenReturn(event);
    
        OutboundServiceImpl outboundService =
            new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator, mock(CustomizationHandler.class), mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                    serviceHelper,watermillConfig,watermillService,outboundEmailService);
    
        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        errorsMap.add("Code1", ValidationMessage.builder().message("Error1").messageType(ValidationType.ERROR.getValidationType()).build());
        errorsMap.add("Code2", ValidationMessage.builder().message("Error2").messageType(ValidationType.ERROR.getValidationType()).build());
    
        ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);
    
        outboundService.processBusinessErrors(bookingRequestContract, enrichedAttributes, errorsMap, metadata);
    
        verify(transformerService, times(0)).sendToTransformer(any(), any(), eq(metadata), eq(event), any(Map.class),
            any(), eq(false), any());        
    }
    
    private IntegrationProfile getIntegrationProfile(String name, int profileId, String ediId, String mftId){
        IntegrationProfile profile = IntegrationProfile.builder().name(name).integrationProfileId(profileId).build();
    
        List<IntegrationProfileAttribute> attributeList = new ArrayList<>();
        IntegrationProfileAttribute attribute1 = new IntegrationProfileAttribute();
        attribute1.setCode(MetaData.Projection.EDIID);
        attribute1.setValue(ediId);
        IntegrationProfileAttribute attribute2 = new IntegrationProfileAttribute();
        attribute2.setCode(MetaData.Projection.MFT_ID);
        attribute2.setValue(mftId);
        attributeList.add(attribute1);
        attributeList.add(attribute2);
        profile.setIntegrationProfileAttributes(attributeList);        
        return profile;        
    }


    @Test
    public  void testAperakWatermillSubscription(){

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        AppianWayConfig appianWayConfig = new AppianWayConfig();
        appianWayConfig.setS3WorkSpaceLocation(TestSupport.genRandomString("S3_BUCKET_"));
        appianWayConfig.setTransformerSQSUrl(TestSupport.genRandomString("SQS_URL_"));
        appianWayConfig.setInQueueUrl(TestSupport.genRandomString("SQS_URL"));

        Booking booking = new Booking(detail0);
        EventGenerator eventGenerator = new EventGenerator();
        EventLogger eventLogger = new EventLogger(new DummyEventPublisher(), eventGenerator, appianWayConfig );
        MetaData metaData = eventLogger.buildInitialMetaData();

        Event event = eventGenerator.getStartRunEvent(metaData, "runid", Json.toJsonString(metaData.getProjections()), "booking", "booking-inbound" );

        when(subscriptionProvider.findByHashKey(eq(subscriptionHashKey))).thenReturn(bookerAperakWatermillSubscription);

        SubscriptionConditionEvaluator subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class))).thenReturn(new HashMap<>());
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(eq(CollectionSupport.list(bookerAperakWatermillSubscription)), any(Map.class), any())).thenReturn(CollectionSupport.list(bookerAperakWatermillSubscription));

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list("stooge@test.com"));

        WatermillConfig watermillConfig = new WatermillConfig();
        watermillConfig.setAperakWatermillSQS(TestSupport.genRandomString("SQS_URL_"));

        SQSClient sqsClient = Mockito.mock(SQSClient.class);
        S3WorkspaceService s3Service = Mockito.mock(S3WorkspaceService.class);
        IntegrationProfileFormatService ipfService = Mockito.mock(IntegrationProfileFormatService.class);

        TransformerService transformerServiceAperak = new TransformerService(appianWayConfig,
                sqsClient,s3Service,ipfService, watermillConfig);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerServiceAperak, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        List<Action> actionsPerformed = outboundService.processSubscription(booking, metaData, detail0, subscriptionHashKey, null);

        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(actionsPerformed.size(), 1);
        Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.APERAK_WATERMILL, "APERAK", null, null)));

    }


    @Test
    public  void testFilterAperakWatermillSubscription(){

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        request.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        AppianWayConfig appianWayConfig = new AppianWayConfig();
        appianWayConfig.setS3WorkSpaceLocation(TestSupport.genRandomString("S3_BUCKET_"));
        appianWayConfig.setTransformerSQSUrl(TestSupport.genRandomString("SQS_URL_"));
        appianWayConfig.setInQueueUrl(TestSupport.genRandomString("SQS_URL"));

        Booking booking = new Booking(detail0);
        MetaData metaData = mock(MetaData.class);

        when(metaData.getProjections()).thenReturn(mock(HashMap.class));
        when(metaData.getProjections().containsKey(MetaData.Projection.EDIID)).thenReturn(true);
        when(metaData.getProjections().containsKey(MetaData.Projection.MFT_ID)).thenReturn(true);

        Event event = mock(Event.class);
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(eq(metaData), any())).thenReturn(event);
        when(subscriptionProvider.findByHashKey(eq(subscriptionHashKey))).thenReturn(bookerMultiAperakSubscription);

        SubscriptionConditionEvaluator subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class))).thenReturn(new HashMap<>());
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(eq(CollectionSupport.list(bookerMultiAperakSubscription)), any(Map.class), any())).thenReturn(CollectionSupport.list(bookerMultiAperakSubscription));

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list("stooge@test.com"));

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        IntegrationProfile integrationProfile = new IntegrationProfile();
        List<IntegrationProfileAttribute> attributesList1 = new ArrayList<>();
        IntegrationProfileAttribute attribute1 = new IntegrationProfileAttribute();
        attribute1.setCode(MetaData.Projection.EDIID);
        attribute1.setValue("CU2000");
        IntegrationProfileAttribute attribute2 = new IntegrationProfileAttribute();
        attribute2.setCode(MetaData.Projection.MFT_ID);
        attribute2.setValue("CU2000");
        attributesList1.add(attribute1);
        attributesList1.add(attribute2);
        integrationProfile.setIntegrationProfileAttributes(attributesList1);

        IntegrationProfile integrationProfile1 = new IntegrationProfile();
        List<IntegrationProfileAttribute> attributesList2 = new ArrayList<>();
        IntegrationProfileAttribute attribute3 = new IntegrationProfileAttribute();
        attribute3.setCode(MetaData.Projection.EDIID);
        attribute3.setValue("CU2100");
        IntegrationProfileAttribute attribute4 = new IntegrationProfileAttribute();
        attribute4.setCode(MetaData.Projection.MFT_ID);
        attribute4.setValue("CU2100");
        attributesList2.add(attribute3);
        attributesList2.add(attribute4);
        integrationProfile1.setIntegrationProfileAttributes(attributesList2);

        IntegrationProfileFormat profileFormat1 = new IntegrationProfileFormat();
        profileFormat1.setIntegrationProfileId(4);

        IntegrationProfileFormat profileFormat2 = new IntegrationProfileFormat();
        profileFormat2.setIntegrationProfileId(26);


        when(outboundService.getProjectionFromMetaData(metaData,MetaData.Projection.EDIID)).thenReturn("CU2000");
        when(outboundService.getProjectionFromMetaData(metaData,MetaData.Projection.MFT_ID)).thenReturn("CU2000");
        when(integrationProfileService.getIntegrationProfileById("4")).thenReturn(integrationProfile1);
        when(integrationProfileFormatService.getIntegrationProfileFormat("432")).thenReturn(profileFormat1);
        when(integrationProfileService.getIntegrationProfileById("26")).thenReturn(integrationProfile);
        when(integrationProfileFormatService.getIntegrationProfileFormat("371")).thenReturn(profileFormat2);

        List<Action> actionsPerformed = outboundService.processSubscription(booking, metaData, detail0, subscriptionHashKey, null);

        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(actionsPerformed.size(), 3);
        Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.APERAK_EDI, "371", null, null)));
        Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.APERAK_EDI, "432", null, null)));
        Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.APERAK_WATERMILL, "APERAK", null, null)));


    }
    
    private Contract testRequestDateSupplementSetupCeremony(final String dateValue, final DateFormat dateFormat) {

        ArgumentCaptor<Contract> contractArgumentCaptor = ArgumentCaptor.forClass(Contract.class);
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        MetaData metaData = mock(MetaData.class);
        EventLogger eventLogger = mock(EventLogger.class);
        Event event = mock(Event.class);

        Date updCreationDt = Date.builder().dateValue(dateValue).dateFormat(dateFormat).build();

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");

        // Create Request
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setCreationDate(updCreationDt);

        // Create Confirm 
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setInttraReference(inttraReferenceNumber);
        assertThat(confirm.getRequestedDate()).isNull();

        // Create BookingDetail 
        BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.EDI);

        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail0, detail1));

        when(blacklistEmailService.validate(any())).thenReturn(Collections.emptyList());
        when(customizationHandler.applyCompanySpecificEDICustomizations(any(), any(), any(), any())).thenReturn(true);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        // create subscription for context confirmBooking 
        Subscription ediSubscription = Subscription.builder()
                .conditions(Arrays.asList(getContextCondition("confirmBooking")))
                .actions(Arrays.asList(getEDIAction("1234")))
                .activeFlag(true)
                .conditionOperator(ConditionOperator.AND)
                .inttraCompanyId(Integer.valueOf(carrierID))
                .build();

        List<Action> actionsPerformed = outboundService.processSubscriptions(Collections.singletonList(ediSubscription), booking, metaData, event, detail1, confirm, channel, enrichedAttributes, true, null,false);
        assertThat(actionsPerformed).isNotNull().isNotEmpty();

        verify(transformerService).sendToTransformer(contractArgumentCaptor.capture(),
                any(), any(), any(), any(),  any(), anyBoolean(), any());

        Contract contract = contractArgumentCaptor.getValue();
        assertThat(contract).isNotNull();
        return contract;
    }

    @Test
    public void testRequestDateSupplement_DateFormat_CCYYMMDDHHMM(){
        
        Contract contract = testRequestDateSupplementSetupCeremony("202312021213", DateFormat.CCYYMMDD);
        ConfirmPendingMessage confirmFromCapture = (ConfirmPendingMessage) contract;

        assertThat(confirmFromCapture).isNotNull();
        assertThat(confirmFromCapture.getRequestedDate()).isNotNull();
        assertThat(confirmFromCapture.getRequestedDate().getDateFormat()).isSameAs(DateFormat.CCYYMMDDHHMM);
        assertThat(confirmFromCapture.getRequestedDate().getDateValue()).isEqualTo("202312021213");
        LocalDateTime ldt = confirmFromCapture.getRequestedDate().getLocalDateTime();
        assertThat(ldt).isNotNull();
    }

    @Test
    public void testRequestDateSupplement_DateFormat_CCYYMMDDHHMM_match(){

        Contract contract = testRequestDateSupplementSetupCeremony("202312021213", DateFormat.CCYYMMDDHHMM);
        ConfirmPendingMessage confirmFromCapture = (ConfirmPendingMessage) contract;

        assertThat(confirmFromCapture).isNotNull();
        assertThat(confirmFromCapture.getRequestedDate()).isNotNull();
        assertThat(confirmFromCapture.getRequestedDate().getDateFormat()).isSameAs(DateFormat.CCYYMMDDHHMM);
        assertThat(confirmFromCapture.getRequestedDate().getDateValue()).isEqualTo("202312021213");
        LocalDateTime ldt = confirmFromCapture.getRequestedDate().getLocalDateTime();
        assertThat(ldt).isNotNull();
    }

    @Test
    public void testRequestDateSupplement_DateFormat_CCYYMMDD(){

        Contract contract = testRequestDateSupplementSetupCeremony("20231108", DateFormat.CCYYMMDDHHMM);
        ConfirmPendingMessage confirmFromCapture = (ConfirmPendingMessage) contract;

        assertThat(confirmFromCapture).isNotNull();
        assertThat(confirmFromCapture.getRequestedDate()).isNotNull();
        assertThat(confirmFromCapture.getRequestedDate().getDateFormat()).isSameAs(DateFormat.CCYYMMDD);
        assertThat(confirmFromCapture.getRequestedDate().getDateValue()).isEqualTo("20231108");
        LocalDateTime ldt = confirmFromCapture.getRequestedDate().getLocalDateTime();
        assertThat(ldt).isNotNull();
    }

    @Test
    public void testRequestDateSupplement_DateFormat_CCYYMMDD_match(){

        Contract contract = testRequestDateSupplementSetupCeremony("20231108", DateFormat.CCYYMMDD);
        ConfirmPendingMessage confirmFromCapture = (ConfirmPendingMessage) contract;

        assertThat(confirmFromCapture).isNotNull();
        assertThat(confirmFromCapture.getRequestedDate()).isNotNull();
        assertThat(confirmFromCapture.getRequestedDate().getDateFormat()).isSameAs(DateFormat.CCYYMMDD);
        assertThat(confirmFromCapture.getRequestedDate().getDateValue()).isEqualTo("20231108");
        LocalDateTime ldt = confirmFromCapture.getRequestedDate().getLocalDateTime();
        assertThat(ldt).isNotNull();
    }


    @Test
    public void testMultiversionParties() throws IOException {

        Subscription subscriptionA = Subscription.builder().conditions(Arrays.asList(getContextCondition("confirmBooking")))
                .actions(Arrays.asList(getSQSAction("https://sqs.us-east-1.amazonaws.com/081020446316/inttra_int_sqs_watermill_bk")))
                .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
                .inttraCompanyId(-100)
                .priority(1).build();


        ArgumentCaptor<String> contractArgumentCaptor = ArgumentCaptor.forClass(String.class);
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
        String bookingId = TestSupport.genRandomString("BOOKING_");

        BookingRequestContract request = TestSupport.getJsonResource("request_mr_mn_parties.json", BookingRequestContract.class);
        ValueAddedServiceOffer vasOffer = new ValueAddedServiceOffer();
        request.setValueAddedServiceOffers(Arrays.asList(vasOffer));
        BookingDetail detail0 = new BookingDetail(bookerID, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        enrichedAttributes.getMultiVersionAttributes().addCodedParty(PartyRole.MainNotifyParty, OutboundSupport.getTransactionParty("001234", PartyRole.MainNotifyParty));
        enrichedAttributes.getMultiVersionAttributes().addCodedParty(PartyRole.SecondAdditionalNotifyParty, OutboundSupport.getTransactionParty("004567", PartyRole.SecondAdditionalNotifyParty));

        Booking booking = new Booking(CollectionSupport.list(detail0,detail1));
        Map<String, String> projections = new HashMap();
        projections.put(MetaData.Projection.INTEGRATION_PROFILE_ID, "1");
        projections.put(MetaData.Projection.FORMAT_ID, "1");

        MetaData metadata = new MetaData();
        metadata.setProjections(projections);

        Event event = mock(Event.class);
        EventLogger eventLogger = mock(EventLogger.class);
        when(eventLogger.logStartRunEvent(any(), any())).thenReturn(event);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);
        HashMap<String, Object> conditionValueMap = new HashMap<>();
        String conditionKey = String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.CONTEXT_CODE.name(), ValueType.CONTEXT_CODE.name());
        conditionValueMap.put(conditionKey,"confirmBooking");
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(any(), any(Map.class), any())).thenCallRealMethod();
        when(blacklistEmailService.validate(any(Set.class))).thenAnswer((Answer<List<String>>) invocation -> {
            Object[] args = invocation.getArguments();
            return new ArrayList<String>((HashSet)args[0]);
        });
        when(customizationHandler.applyCompanySpecificEDICustomizations(any(),any(),any(), any())).thenReturn(true);
        when(watermillService.sendToWatermill(any(),any(),any(),any(),any())).thenCallRealMethod();
        //doCallRealMethod().when(watermillService).sendToS3(any(),any(),any());
        AppianWayConfig appianWayConfig = new AppianWayConfig();
        appianWayConfig.setS3WorkSpaceLocation(TestSupport.genRandomString("S3_BUCKET_"));

        SQSClient sqsClient = Mockito.mock(SQSClient.class);
        S3WorkspaceService s3Service = Mockito.mock(S3WorkspaceService.class);

         WatermillService watermillService1 = new WatermillService(appianWayConfig, sqsClient, s3Service, networkParticipantService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService1,outboundEmailService);

        List<Action> actionsPerformed = outboundService.processSubscriptions(Arrays.asList(subscriptionA),
                booking, metadata, event, detail1, confirm, channel, enrichedAttributes, false, null,false);

        verify(subscriptionConditionEvaluator,times(2)).evaluateSubscriptionConditions(Mockito.anyList(), any(Map.class), any());
        verify(subscriptionConditionEvaluator,times(1)).evaluateSubscriptionCondition(any(Subscription.class), any(Map.class), any());
        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(actionsPerformed.size(),1);
        List<String> sqs = actionsPerformed.stream().map(Action::getRefId).collect(Collectors.toList());
        Assert.assertTrue(sqs.contains("https://sqs.us-east-1.amazonaws.com/081020446316/inttra_int_sqs_watermill_bk"));

        verify(s3Service).putObject(any(),any(),contractArgumentCaptor.capture());
        ObjectMapper mapper= new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        mapper.registerModule(new JavaTimeModule());
        SimpleModule module = new SimpleModule();
        module.addDeserializer(BookingState.class, new BookingStateConverter());
        module.addDeserializer(Contract.class, new ContractDeserializer());
        mapper.registerModule(module);
        JsonNode actualObj = mapper.readTree(contractArgumentCaptor.getValue());
        ((ObjectNode)actualObj).put("expiresOn", new java.util.Date().getTime());
        BookingDetail detail = mapper.convertValue(actualObj,BookingDetail.class);

        assertThat(detail).isNotNull();
        assertThat(detail.getEnrichedAttributes()).isNotNull();
        assertThat(detail.getEnrichedAttributes().getMultiVersionAttributes()).isNotNull();
        assertThat(detail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap()).isNotNull();
        assertTrue(detail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap().containsKey(PartyRole.SecondAdditionalNotifyParty.toString()));
        assertTrue(detail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap().containsKey(PartyRole.MainNotifyParty.toString()));
        assertTrue(detail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap().get(PartyRole.MainNotifyParty.toString()).get(0).getPartyINTTRACompanyId().equals("001234"));
        assertTrue(detail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap().get(PartyRole.SecondAdditionalNotifyParty.toString()).get(0).getPartyINTTRACompanyId().equals("004567"));
        assertTrue(detail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap().size() == enrichedAttributes.getMultiVersionAttributes().getPartyMap().size());
    }

    public class ContractDeserializer extends JsonDeserializer<Contract> {
        @Override
        public Contract deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
            ObjectMapper mapper = (ObjectMapper) jsonParser.getCodec();
            ObjectNode root = mapper.readTree(jsonParser);
            Class<? extends Contract> instanceClass = null;
            String state = root.get("bookingState").textValue();
            if(org.apache.commons.lang3.StringUtils.equalsIgnoreCase(state, "Request")) {
                instanceClass = BookingRequestContract.class;
            } else {
                instanceClass = ConfirmPendingMessage.class;
            }
            if (instanceClass == null){
                return null;
            }
            return mapper.readValue(root.toString(), instanceClass );
        }

    }

    @Test
    public void applySenderOnlyOBPreference_removesActionsWhenSenderIdDoesNotMatchReceiverEdiId() {
        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);
        Subscription subscription = new Subscription();
        IntegrationProfileFormat integrationProfileFormat = mock(IntegrationProfileFormat.class);
        IntegrationProfileFormatAttribute attribute = mock(IntegrationProfileFormatAttribute.class);
        BookingDetail earliestCustomerBookingDetail = mock(BookingDetail.class);
        BookingRequestContract payload = mock(BookingRequestContract.class);
        Action action = new Action();
        action.setActionType(ActionType.EDI);
        action.setRefId("REF_ID");

        Action action2 = new Action();
        action2.setActionType(ActionType.EMAIL);
        action2.setRefId("test_email");

        Action action3 = new Action();
        action3.setActionType(ActionType.EDI);
        action3.setRefId("REF_ID1");

        when(booking.getEarliestCustomerBookingDetail()).thenReturn(earliestCustomerBookingDetail);
        when(earliestCustomerBookingDetail.getPayload()).thenReturn(payload);
        when(payload.getSenderID()).thenReturn("SENDER_ID");
        when(earliestCustomerBookingDetail.getChannel()).thenReturn(Channel.EDI);
        List<Action> actions = new ArrayList<>();
        actions.add(action);
        actions.add(action2);
        actions.add(action3);
        subscription.setActions(actions);
        subscription.setPreferences(Collections.singletonMap(SubscriptionPreferences.OUTBOUND_TO_SUBMITTER_ONLY.getCode(),"true"));
        when(integrationProfileFormatService.getIntegrationProfileFormat("REF_ID")).thenReturn(integrationProfileFormat);
        when(integrationProfileFormatService.getIntegrationProfileFormat("REF_ID1")).thenReturn(integrationProfileFormat);
        when(integrationProfileFormat.getIntegrationProfileFormatAttributes()).thenReturn(Collections.singletonList(attribute));
        when(attribute.getCode()).thenReturn("receiverEDIId");
        when(attribute.getValue()).thenReturn("DIFFERENT_RECEIVER_ID");
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);

        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.applySenderOnlyOBPreference(booking, subscriptions, metaData);

        verify(integrationProfileFormatService).getIntegrationProfileFormat("REF_ID");
        assertFalse(subscriptions.isEmpty());
        assertTrue(subscriptions.get(0).getActions().size()==1);
    }

    @Test
    public void applySenderOnlyOBPreference_doesNotRemoveActionsWhenSenderIdMatchesReceiverEdiId() {
        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);
        Subscription subscription = new Subscription();
        IntegrationProfileFormat integrationProfileFormat = mock(IntegrationProfileFormat.class);
        IntegrationProfileFormatAttribute attribute = mock(IntegrationProfileFormatAttribute.class);
        BookingDetail earliestCustomerBookingDetail = mock(BookingDetail.class);
        BookingRequestContract payload = mock(BookingRequestContract.class);
        Action action = new Action();
        action.setActionType(ActionType.EDI);
        action.setRefId("REF_ID");

        Action action2 = new Action();
        action2.setActionType(ActionType.EMAIL);
        action2.setRefId("test_email");

        Action action3 = new Action();
        action3.setActionType(ActionType.EDI);
        action3.setRefId("REF_ID1");

        when(booking.getEarliestCustomerBookingDetail()).thenReturn(earliestCustomerBookingDetail);
        when(earliestCustomerBookingDetail.getPayload()).thenReturn(payload);
        when(payload.getSenderID()).thenReturn("SENDER_ID");
        when(earliestCustomerBookingDetail.getChannel()).thenReturn(Channel.EDI);
        List<Action> actions = new ArrayList<>();
        actions.add(action);
        actions.add(action2);
        actions.add(action3);
        subscription.setActions(actions);
        subscription.setPreferences(Collections.singletonMap(SubscriptionPreferences.OUTBOUND_TO_SUBMITTER_ONLY.getCode(),"true"));
        when(integrationProfileFormatService.getIntegrationProfileFormat("REF_ID")).thenReturn(integrationProfileFormat);
        when(integrationProfileFormatService.getIntegrationProfileFormat("REF_ID1")).thenReturn(integrationProfileFormat);
        when(integrationProfileFormat.getIntegrationProfileFormatAttributes()).thenReturn(Collections.singletonList(attribute));
        when(attribute.getCode()).thenReturn("receiverEDIId");
        when(attribute.getValue()).thenReturn("SENDER_ID");
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);


        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.applySenderOnlyOBPreference(booking, subscriptions, metaData);

        verify(integrationProfileFormatService).getIntegrationProfileFormat("REF_ID");
        assertFalse(subscriptions.isEmpty());
        assertTrue(subscriptions.get(0).getActions().size()==3);
    }

    @Test
    public void applySenderOnlyOBPreference_doesNotProcessWhenNoSubscriptions() {
        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);
        Subscription subscription = mock(Subscription.class);
        List<Subscription> subscriptions = new ArrayList<>();

        Action action = mock(Action.class);
        List<Action> actions = new ArrayList<>();
        actions.add(action);
        when(subscription.getActions()).thenReturn(actions);

        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.applySenderOnlyOBPreference(booking, subscriptions, metaData);

        assertTrue(subscriptions.isEmpty());
    }

    @Test
    public void applySenderOnlyOBPreference_doesNotProcessWhenEarliestCustomerBookingDetailIsNull() {
        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);
        Subscription subscription = mock(Subscription.class);

        Action action = mock(Action.class);
        List<Action> actions = new ArrayList<>();
        actions.add(action);
        when(subscription.getActions()).thenReturn(actions);

        when(booking.getEarliestCustomerBookingDetail()).thenReturn(null);
        when(subscription.isPreferenceEnabled(SubscriptionPreferences.OUTBOUND_TO_SUBMITTER_ONLY)).thenReturn(true);

        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);

        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.applySenderOnlyOBPreference(booking, subscriptions, metaData);

        assertFalse(subscriptions.isEmpty());
    }

    @Test
    public void applySenderOnlyOBPreference_doesNotProcessWhenPayloadIsNull() {
        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);
        Subscription subscription = mock(Subscription.class);
        BookingDetail earliestCustomerBookingDetail = mock(BookingDetail.class);

        Action action = mock(Action.class);
        List<Action> actions = new ArrayList<>();
        actions.add(action);
        when(subscription.getActions()).thenReturn(actions);

        when(booking.getEarliestCustomerBookingDetail()).thenReturn(earliestCustomerBookingDetail);
        when(earliestCustomerBookingDetail.getPayload()).thenReturn(null);
        when(subscription.isPreferenceEnabled(SubscriptionPreferences.OUTBOUND_TO_SUBMITTER_ONLY)).thenReturn(true);

        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);

        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.applySenderOnlyOBPreference(booking, subscriptions, metaData);

        assertFalse(subscriptions.isEmpty());
    }

    @Test
    public void applySenderOnlyOBPreference_doesNotProcessWhenChannelIsWeb() {

        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);
        Subscription subscription = mock(Subscription.class);
        BookingDetail earliestCustomerBookingDetail = mock(BookingDetail.class);
        BookingRequestContract payload = mock(BookingRequestContract.class);

        Action action = mock(Action.class);
        List<Action> actions = new ArrayList<>();
        actions.add(action);
        when(subscription.getActions()).thenReturn(actions);

        when(booking.getEarliestCustomerBookingDetail()).thenReturn(earliestCustomerBookingDetail);
        when(earliestCustomerBookingDetail.getPayload()).thenReturn(payload);
        when(payload.getSenderID()).thenReturn("SENDER_ID");
        when(earliestCustomerBookingDetail.getChannel()).thenReturn(Channel.WEB);
        when(subscription.isPreferenceEnabled(SubscriptionPreferences.OUTBOUND_TO_SUBMITTER_ONLY)).thenReturn(true);

        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);

        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.applySenderOnlyOBPreference(booking, subscriptions, metaData);

        assertFalse(subscriptions.isEmpty());
    }

    @Test
    public void applySenderOnlyOBPreference_doesNotProcessWhenChannelIsAPI() {

        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);
        Subscription subscription = mock(Subscription.class);
        BookingDetail earliestCustomerBookingDetail = mock(BookingDetail.class);
        BookingRequestContract payload = mock(BookingRequestContract.class);

        Action action = mock(Action.class);
        List<Action> actions = new ArrayList<>();
        actions.add(action);
        when(subscription.getActions()).thenReturn(actions);

        when(booking.getEarliestCustomerBookingDetail()).thenReturn(earliestCustomerBookingDetail);
        when(earliestCustomerBookingDetail.getPayload()).thenReturn(payload);
        when(payload.getSenderID()).thenReturn("SENDER_ID");
        when(earliestCustomerBookingDetail.getChannel()).thenReturn(Channel.API);
        when(subscription.isPreferenceEnabled(SubscriptionPreferences.OUTBOUND_TO_SUBMITTER_ONLY)).thenReturn(true);

        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);

        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.applySenderOnlyOBPreference(booking, subscriptions, metaData);

        assertFalse(subscriptions.isEmpty());
    }
    @Test
    public void applySenderOnlyOBPreference_doesNotProcessWhenPreferenceFalse() {
        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);
        Subscription subscription = mock(Subscription.class);
        BookingDetail earliestCustomerBookingDetail = mock(BookingDetail.class);
        BookingRequestContract payload = mock(BookingRequestContract.class);

        Action action = mock(Action.class);
        List<Action> actions = new ArrayList<>();
        actions.add(action);
        when(subscription.getActions()).thenReturn(actions);

        when(booking.getEarliestCustomerBookingDetail()).thenReturn(earliestCustomerBookingDetail);
        when(earliestCustomerBookingDetail.getPayload()).thenReturn(payload);
        when(payload.getSenderID()).thenReturn("SENDER_ID");
        when(earliestCustomerBookingDetail.getChannel()).thenReturn(Channel.EDI);
        when(subscription.isPreferenceEnabled(SubscriptionPreferences.OUTBOUND_TO_SUBMITTER_ONLY)).thenReturn(false);

        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);

        EventLogger eventLogger = mock(EventLogger.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig,
                        partyNameAddressFormatter,serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.applySenderOnlyOBPreference(booking, subscriptions, metaData);

        assertFalse(subscriptions.isEmpty());
    }

    
    @Test
    void testProcess_WithPushNotifications_Confirm() {

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String email = TestSupport.genRandomString("EMAIL_");
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail1));

        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn(workflowId);

        EventLogger eventLogger = mock(EventLogger.class);
        OutboundEmailService outboundEmailService1 = new OutboundEmailService(blacklistEmailService,eventLogger,enrichmentService,partyNameAddressFormatter,outboundEmailSender, bookingConfig,
                networkParticipantService,
                diffGenerator);
        Map<String, List<NotificationCollector>> notificationMap = new HashMap<>();
       notificationMap.put(PartyRole.Booker.toString(),List.of(NotificationCollector.builder().partyRole("Booker")
               .isCarrierStatus(false).inttraCompanyId("12345").pushNTEmails(List.of("test@email.com")).build()));
        enrichedAttributes.getMultiVersionAttributes().setNotificationMap(notificationMap);

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list(email));
       
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService1);
        outboundService.process(booking, metaData, Collections.emptyList(), null);

        // Assert
        verify(outboundEmailSender, times(1)).sendPushNotificationEmail(any(), any(), any(), any(), any());
    }

    @Test
    void testProcessAllSubscriptions() {

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String email = TestSupport.genRandomString("EMAIL_");
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail1));

        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn(workflowId);

        EventLogger eventLogger = mock(EventLogger.class);

        Map<String, List<NotificationCollector>> notificationMap = new HashMap<>();
        notificationMap.put(PartyRole.Booker.toString(),List.of(NotificationCollector.builder().partyRole("Booker")
                .isCarrierStatus(false).inttraCompanyId("12345").pushNTEmails(List.of("test@email.com")).build()));
        enrichedAttributes.getMultiVersionAttributes().setNotificationMap(notificationMap);

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list(email));
        when(customizationHandler.applyCompanySpecificEDICustomizations(any(),any(),any(), any())).thenReturn(true);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);
        List<Action> actions = outboundService.processAllSubscriptions(booking, metaData, detail1,999999,Collections.emptyList());

        // Assert
        verify(transformerService).sendToTransformer(any(),
                any(), any(), any(), any(),  any(), anyBoolean(), any());
        assertTrue(actions!=null && !actions.isEmpty());
        assertTrue(actions.stream().anyMatch(action -> action.getActionType() == ActionType.EDI));
        assertTrue(actions.stream().anyMatch(action -> action.getRefId().equals("10")));
    }

    @Test
    public void testReprocessEmail() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = "SEQUENCE_NUMBER_123";
        String email = TestSupport.genRandomString("EMAIL_");

        EventLogger eventLogger = mock(EventLogger.class);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setSequenceNumber(sequenceNumber);
        detail0.setBookerId(bookerID);
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));
        
        // Mock ParticipantAddOnService to return a participant addon with active status
        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ParticipantAddOn activeAddOn = new ParticipantAddOn();
        activeAddOn.setEffectiveStatus(true);
        when(testParticipantAddOnService.getParticipantAddOn(any(Integer.class), anyString()))
                .thenReturn(CollectionSupport.list(activeAddOn));
        
        // Create a new ServiceHelper with the mocked ParticipantAddOnService
        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);
        
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, Integer.parseInt(bookerID), email);

        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Integer.class), any(String.class), eq(true));

        Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);


    }

    @Test
    public void testReprocessEmail_WhenOwnerCompanyIdIsNull_VpInactive() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = "SEQUENCE_NUMBER_124";
        String email = TestSupport.genRandomString("EMAIL_");

        EventLogger eventLogger = mock(EventLogger.class);
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setSequenceNumber(sequenceNumber);
        detail0.setBookerId(bookerID);
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, null, email);

        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), eq(null), any(String.class), eq(false));
        verify(testParticipantAddOnService, times(0)).getParticipantAddOn(any(Integer.class), anyString());
    }

    @Test
    public void testReprocessEmail_WhenBookerIdBlank_VpInactive() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = "SEQUENCE_NUMBER_125";
        String email = TestSupport.genRandomString("EMAIL_");

        EventLogger eventLogger = mock(EventLogger.class);
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setSequenceNumber(sequenceNumber);
        detail0.setBookerId(" ");
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, Integer.parseInt(bookerID), email);

        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Integer.class), any(String.class), eq(false));
        verify(testParticipantAddOnService, times(0)).getParticipantAddOn(any(Integer.class), anyString());
    }

    @Test
    public void testReprocessEmail_WhenBookerIdNonNumeric_VpInactive() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = "SEQUENCE_NUMBER_126";
        String email = TestSupport.genRandomString("EMAIL_");

        EventLogger eventLogger = mock(EventLogger.class);
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setSequenceNumber(sequenceNumber);
        detail0.setBookerId("BOOKER_ABC");
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, Integer.parseInt(bookerID), email);

        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Integer.class), any(String.class), eq(false));
        verify(testParticipantAddOnService, times(0)).getParticipantAddOn(any(Integer.class), anyString());
    }

    @Test
    public void testReprocessEmail_WhenOwnerCompanyDoesNotMatchBooker_VpInactive() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = "SEQUENCE_NUMBER_127";
        String email = TestSupport.genRandomString("EMAIL_");

        EventLogger eventLogger = mock(EventLogger.class);
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setSequenceNumber(sequenceNumber);
        detail0.setBookerId(bookerID);
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, Integer.parseInt(bookerID) + 1, email);

        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Integer.class), any(String.class), eq(false));
        verify(testParticipantAddOnService, times(0)).getParticipantAddOn(any(Integer.class), anyString());
    }

    @Test
    public void testReprocessEmail_WhenOwnerCompanyMatchesBookerAndAddonInactive_VpInactive() {
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String sequenceNumber = "SEQUENCE_NUMBER_128";
        String email = TestSupport.genRandomString("EMAIL_");

        EventLogger eventLogger = mock(EventLogger.class);
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setSequenceNumber(sequenceNumber);
        detail0.setBookerId(bookerID);
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ParticipantAddOn inactiveAddOn = new ParticipantAddOn();
        inactiveAddOn.setEffectiveStatus(false);
        when(testParticipantAddOnService.getParticipantAddOn(any(Integer.class), anyString()))
                .thenReturn(CollectionSupport.list(inactiveAddOn));

        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, Integer.parseInt(bookerID), email);

        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Integer.class), any(String.class), eq(false));
        verify(testParticipantAddOnService, times(1)).getParticipantAddOn(eq(Integer.parseInt(bookerID)), eq("IONVB"));
    }

    @Test
    public void testReprocessOutbound() {
        String inttraReferenceNumber = "INTTRA_123";
        String sequenceNumber = "SEQUENCE_NUMBER_12345";
        String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");
        Integer inttraCompanyId = 11111111;
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

        EventLogger eventLogger = mock(EventLogger.class);
        MetaData metaData = mock(MetaData.class);
        when(eventLogger.buildInitialMetaData(any(), any(), any())).thenReturn(metaData);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setSequenceNumber(sequenceNumber);
        detail0.setBookerId(bookerID);
        detail0.setState(BookingState.REQUEST);
        EnrichedAttributes enrichedAttributes = mock(EnrichedAttributes.class);
        detail0.setEnrichedAttributes(enrichedAttributes);
        when(enrichedAttributes.getTransactionPartyList()).thenReturn(List.of(TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole("Booker").build()));
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ParticipantAddOn inactiveAddOn = new ParticipantAddOn();
        inactiveAddOn.setEffectiveStatus(false);
        when(testParticipantAddOnService.getParticipantAddOn(any(Integer.class), anyString()))
                .thenReturn(CollectionSupport.list(inactiveAddOn));

        Subscription subscription = mock(Subscription.class);
        when(subscription.getInttraCompanyId()).thenReturn(Integer.valueOf(bookerID));
        when(subscriptionProvider.findByHashKey(any())).thenReturn(subscription);

        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);


        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.reprocessOutbound(inttraReferenceNumber, sequenceNumber, subscriptionHashKey,inttraCompanyId, workflowId, workflowId, workflowId);

        verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);

        verify(testParticipantAddOnService, times(1)).getParticipantAddOn(any(), any());

    }

    @Test
    public void testReprocessOutbound_WhenSubscriptionHashKeyNull_UsesProcessAllSubscriptionsAndVpCheck() {
        String inttraReferenceNumber = "INTTRA_456";
        String sequenceNumber = "SEQUENCE_NUMBER_456";
        Integer inttraCompanyId = Integer.parseInt(bookerID);
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

        EventLogger eventLogger = mock(EventLogger.class);
        MetaData metaData = new MetaData();
        when(eventLogger.buildInitialMetaData(any(), any(), any())).thenReturn(metaData);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setSequenceNumber(sequenceNumber);
        detail0.setBookerId(bookerID);
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ParticipantAddOn activeAddOn = new ParticipantAddOn();
        activeAddOn.setEffectiveStatus(true);
        when(testParticipantAddOnService.getParticipantAddOn(eq(Integer.parseInt(bookerID)), eq("IONVB")))
                .thenReturn(CollectionSupport.list(activeAddOn));

        Subscription subscription = mock(Subscription.class);
        when(subscription.getInttraCompanyId()).thenReturn(Integer.parseInt(bookerID));
        when(subscription.getActions()).thenReturn(new ArrayList<>());
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(any(Booking.class), any(BookingDetail.class)))
                .thenReturn(new HashMap<>());
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any()))
                .thenReturn(CollectionSupport.list(subscription));
        when(subscriptionProvider.getSubscriptions(inttraCompanyId)).thenReturn(CollectionSupport.list(subscription));

        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper, watermillConfig, watermillService, outboundEmailService);

        List<Action> result = outboundService.reprocessOutbound(inttraReferenceNumber, sequenceNumber, null,
                inttraCompanyId, workflowId, workflowId, workflowId);

        assertNotNull(result);
        verify(subscriptionProvider, times(1)).getSubscriptions(inttraCompanyId);
        verify(subscriptionProvider, never()).findByHashKey(anyString());
        verify(testParticipantAddOnService, times(1)).getParticipantAddOn(eq(Integer.parseInt(bookerID)), eq("IONVB"));
    }

    @Test
    public void testReprocessOutbound_WhenNoSubscriptionAndNoCompanyId_CallsProcessAndReturnsEmptyList() {
        String inttraReferenceNumber = "INTTRA_789";
        String sequenceNumber = "SEQUENCE_NUMBER_789";
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

        EventLogger eventLogger = mock(EventLogger.class);
        MetaData metaData = new MetaData();
        when(eventLogger.buildInitialMetaData(any(), any(), any())).thenReturn(metaData);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setSequenceNumber(sequenceNumber);
        detail0.setBookerId(bookerID);
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper, watermillConfig, watermillService, outboundEmailService);

        OutboundServiceImpl outboundServiceSpy = spy(outboundService);
        doNothing().when(outboundServiceSpy).process(any(Booking.class), any(MetaData.class), isNull(), isNull());

        List<Action> result = outboundServiceSpy.reprocessOutbound(inttraReferenceNumber, sequenceNumber, null,
                null, null, "", workflowId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(outboundServiceSpy, times(1)).process(any(Booking.class), any(MetaData.class), isNull(), isNull());
        verify(eventLogger, times(1)).buildInitialMetaData(eq(workflowId), eq(workflowId), eq(workflowId));
    }

    @Test
    void testProcessAllSubscriptions_sendLegalTerms() {

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String email = TestSupport.genRandomString("EMAIL_");
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail1));

        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn(workflowId);

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ParticipantAddOn inactiveAddOn = new ParticipantAddOn();
        inactiveAddOn.setEffectiveStatus(true);
        when(testParticipantAddOnService.getParticipantAddOn(any(Integer.class), anyString()))
                .thenReturn(CollectionSupport.list(inactiveAddOn));

        EventLogger eventLogger = mock(EventLogger.class);
        when(subscriptionProvider.getSubscriptions(any())).thenReturn(subscriptionList);

        Map<String, List<NotificationCollector>> notificationMap = new HashMap<>();
        notificationMap.put(PartyRole.Booker.toString(),List.of(NotificationCollector.builder().partyRole("Booker")
                .isCarrierStatus(false).inttraCompanyId(bookerID).pushNTEmails(List.of("test@email.com")).build()));
        enrichedAttributes.getMultiVersionAttributes().setNotificationMap(notificationMap);

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list(email));
        when(customizationHandler.applyCompanySpecificEDICustomizations(any(),any(),any(), any())).thenReturn(true);
        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);
        List<Action> actions = outboundService.processAllSubscriptions(booking, metaData, detail1,88888,Collections.emptyList());

        // Assert
        verify(transformerService).sendToTransformer(any(),
                any(), any(), any(), any(),  any(), anyBoolean(), any());
        
        // Capture the EmailContext argument to verify sendLegalTerms is true
        ArgumentCaptor<EmailContext> emailContextCaptor = ArgumentCaptor.forClass(EmailContext.class);
        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Contract.class), 
                any(Map.class), emailContextCaptor.capture());
        
        // Assert that sendLegalTerms is true in the captured EmailContext
        EmailContext capturedEmailContext = emailContextCaptor.getValue();
        assertTrue(capturedEmailContext.isSendLegalTerms(), "sendLegalTerms should be true");
        
        assertTrue(actions!=null && !actions.isEmpty());
        assertTrue(actions.stream().anyMatch(action -> action.getActionType() == ActionType.EDI));
        assertTrue(actions.stream().anyMatch(action -> action.getRefId().equals("10")));
    }

    @Test
    void testProcessAllSubscriptions_notSendLegalTerms() {

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String email = TestSupport.genRandomString("EMAIL_");
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail1));

        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn(workflowId);

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ParticipantAddOn inactiveAddOn = new ParticipantAddOn();
        inactiveAddOn.setEffectiveStatus(false);
        when(testParticipantAddOnService.getParticipantAddOn(any(Integer.class), anyString()))
                .thenReturn(CollectionSupport.list(inactiveAddOn));

        EventLogger eventLogger = mock(EventLogger.class);
        when(subscriptionProvider.getSubscriptions(any())).thenReturn(subscriptionList);

        Map<String, List<NotificationCollector>> notificationMap = new HashMap<>();
        notificationMap.put(PartyRole.Booker.toString(),List.of(NotificationCollector.builder().partyRole("Booker")
                .isCarrierStatus(false).inttraCompanyId(bookerID).pushNTEmails(List.of("test@email.com")).build()));
        enrichedAttributes.getMultiVersionAttributes().setNotificationMap(notificationMap);

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list(email));
        when(customizationHandler.applyCompanySpecificEDICustomizations(any(),any(),any(), any())).thenReturn(true);
        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);
        List<Action> actions = outboundService.processAllSubscriptions(booking, metaData, detail1,88888,Collections.emptyList());

        // Assert
        verify(transformerService).sendToTransformer(any(),
                any(), any(), any(), any(),  any(), anyBoolean(), any());

        // Capture the EmailContext argument to verify sendLegalTerms is true
        ArgumentCaptor<EmailContext> emailContextCaptor = ArgumentCaptor.forClass(EmailContext.class);
        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Contract.class),
                any(Map.class), emailContextCaptor.capture());

        // Assert that sendLegalTerms is false in the captured EmailContext
        EmailContext capturedEmailContext = emailContextCaptor.getValue();
        assertFalse(capturedEmailContext.isSendLegalTerms(), "sendLegalTerms should be false");

        assertTrue(actions!=null && !actions.isEmpty());
        assertTrue(actions.stream().anyMatch(action -> action.getActionType() == ActionType.EDI));
        assertTrue(actions.stream().anyMatch(action -> action.getRefId().equals("10")));
    }

    @Test
    void testProcessSubscription_sendLegalTerms_WhenVpActiveTrue() {

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
        String email = TestSupport.genRandomString("EMAIL_");
        String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");
        String subscriptionHashKey = TestSupport.genRandomString("SUB_HASH_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail1));

        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn(workflowId);

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ParticipantAddOn activeAddOn = new ParticipantAddOn();
        activeAddOn.setEffectiveStatus(true);
        when(testParticipantAddOnService.getParticipantAddOn(any(Integer.class), anyString()))
                .thenReturn(CollectionSupport.list(activeAddOn));

        EventLogger eventLogger = mock(EventLogger.class);
        Subscription subscription = subscriptionList.get(0);
        when(subscriptionProvider.findByHashKey(subscriptionHashKey)).thenReturn(subscription);

        Map<String, List<NotificationCollector>> notificationMap = new HashMap<>();
        notificationMap.put(PartyRole.Booker.toString(),List.of(NotificationCollector.builder().partyRole("Booker")
                .isCarrierStatus(false).inttraCompanyId(bookerID).pushNTEmails(List.of("test@email.com")).build()));
        enrichedAttributes.getMultiVersionAttributes().setNotificationMap(notificationMap);

        when(blacklistEmailService.validate(any())).thenReturn(CollectionSupport.list(email));
        when(customizationHandler.applyCompanySpecificEDICustomizations(any(),any(),any(), any())).thenReturn(true);
        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);

        List<Action> actions = outboundService.processSubscription(booking, metaData, detail1, subscriptionHashKey, Collections.emptyList());

        verify(transformerService).sendToTransformer(any(),
                any(), any(), any(), any(),  any(), anyBoolean(), any());

        ArgumentCaptor<EmailContext> emailContextCaptor = ArgumentCaptor.forClass(EmailContext.class);
        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Contract.class),
                any(Map.class), emailContextCaptor.capture());

        EmailContext capturedEmailContext = emailContextCaptor.getValue();
        assertTrue(capturedEmailContext.isSendLegalTerms(), "sendLegalTerms should be true for processSubscription");

        verify(testParticipantAddOnService, times(1)).getParticipantAddOn(eq(Integer.parseInt(bookerID)), eq("IONVB"));
        assertTrue(actions!=null && !actions.isEmpty());
    }

    @Test(expectedExceptions=IllegalArgumentException.class, expectedExceptionsMessageRegExp="No subscriptions found")
    void testProcessAllSubscriptions_WhenNoSubscriptions_ThrowsIllegalArgumentException() {
        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Carrier)).partyINTTRACompanyId(carrierID).build());
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId(bookerID).build());
        confirm.setInttraReference(inttraReferenceNumber);
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setEnrichedAttributes(enrichedAttributes);
        detail1.setChannel(Channel.EDI);

        Booking booking = new Booking(CollectionSupport.list(detail1));
        MetaData metaData = mock(MetaData.class);
        EventLogger eventLogger = mock(EventLogger.class);

        when(subscriptionProvider.getSubscriptions(any(Integer.class))).thenReturn(Collections.emptyList());

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, customizationHandler, bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, emailSenderConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.processAllSubscriptions(booking, metaData, detail1, Integer.parseInt(bookerID), Collections.emptyList());
    }
    
}
   

