package com.inttra.mercury.booking.outbound.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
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
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Condition;
import com.inttra.mercury.booking.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.booking.networkservices.subscription.model.Operator;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.TargetType;
import com.inttra.mercury.booking.networkservices.subscription.model.ValueType;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.custom.CustomizationHandler;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.enrichment.EquipmentEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PackageEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.util.CollectionSupport;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.ws.rs.core.MultivaluedHashMap;

import org.apache.commons.lang.StringUtils;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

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
    ReferenceDataService referenceDataService;
    String equipmentSizeCodeValue;
    String equipmentGroupCodeValue;
    List<Subscription> bookerSubscriptionList;
    List<Subscription> carrierSubscriptionList;
    Channel channel;
    EmailReferences emailReferences;
    BlacklistEmailService blacklistEmailService;
    BookingDetail bookingDetail;
    SubscriptionConditionEvaluator subscriptionConditionEvaluator;
    MigrationLogic migrationLogic;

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
        migrationLogic = mock(MigrationLogic.class);
        Mockito.when(migrationLogic.isParticipantMigrated(Mockito.any())).thenReturn(true);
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
            Date.from(OffsetDateTime.now(Clock.systemUTC()).plusDays(400).toInstant()));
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

        PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService, participantsAliasService);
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

        bookerSubscriptionList = Arrays.asList(Subscription.builder()
                .actions(Arrays.asList(error_email))
                .inttraCompanyId(Integer.valueOf(bookerID))
                .moduleType("Booking")
                .build());

        carrierSubscriptionList = Arrays.asList(Subscription.builder()
                .actions(Arrays.asList(action, error_email, email_action))
                .inttraCompanyId(Integer.valueOf(carrierID))
                .moduleType("Booking")
                .build());

        subscriptionProvider = mock(SubscriptionServiceImpl.class);
        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);

        when(subscriptionProvider.getSubscriptions(Integer.valueOf(carrierID)))
                .thenReturn(carrierSubscriptionList);
        when(subscriptionProvider.getSubscriptions(Integer.valueOf(bookerID)))
                .thenReturn(bookerSubscriptionList);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(
                Mockito.any(), Mockito.any(Booking.class), Mockito.any())).thenAnswer(s -> {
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
            Mockito.any(), Mockito.any(Map.class), Mockito.any())).thenAnswer(s -> {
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
        OutboundServiceImpl outboundService =
            new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                    integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator, mock(CustomizationHandler.class), mock(BookingDetailDao.class), Executors.newSingleThreadExecutor(),
                migrationLogic);
        Booking newBooking = new Booking(bookingDetail);
        MetaData metaData = mock(MetaData.class);
        outboundService.process(newBooking, metaData);

        int numberOfRuns = 2 + carrierSubscriptionList.size();

        ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);

        Mockito.verify(eventLogger, times(numberOfRuns)).logStartRunEvent(any(), anyString());
        Mockito.verify(eventLogger, times(numberOfRuns)).logCloseRunEvent(any(), any(), eq(true), tokens.capture());

        List<Map<String, String>> tokensList = tokens.getAllValues();

        assertNotNull(tokensList);
        assertEquals(tokensList.size(), numberOfRuns);

        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER), bookingDetail.getInttraReferenceNumber());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKING_ID), bookingDetail.getBookingId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKER_COMPANY_ID), bookingDetail.getBookerId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_CARRIER_ID), bookingDetail.getCarrierId());
        assertEquals(tokensList.get(1).get(EventGenerator.TOKEN_SUBSCRIPTION_EMAILS),
                StringUtils.join(carrierSubscriptionList.get(0).getEmailActions().stream().map(a -> a.getRefId()).collect(Collectors.toList()), ","));

        carrierSubscriptionList.forEach(
                s -> {
                    ArgumentCaptor<Contract> contractArgumentCaptor = ArgumentCaptor.forClass(Contract.class);

                    List<String> emails = s.getErrorEmailActions().stream().map(Action::getRefId).collect(Collectors.toList());
                    Mockito.verify(transformerService).sendToTransformer(contractArgumentCaptor.capture(),
                            any(), any(), any(), any(),  any());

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

        Subscription subscriptionAA = Subscription.builder().conditions(Arrays.asList(getContextCondition("requestBooking")))
            .actions(Arrays.asList(getEmailAction("testAA@inttra.com")))
            .activeFlag(true).conditionOperator(ConditionOperator.AND).groupName("GROUP_1")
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
        BookingDetail detail0 = new BookingDetail(bookerID, inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setEnrichedAttributes(enrichedAttributes);
        detail0.setChannel(Channel.WEB);

        Booking booking = new Booking(CollectionSupport.list(detail0));
        MetaData metaData = Mockito.mock(MetaData.class);
        Event event = Mockito.mock(Event.class);
        EventLogger eventLogger = Mockito.mock(EventLogger.class);
        Mockito.when(eventLogger.logStartRunEvent(Mockito.eq(metaData), Mockito.any())).thenReturn(event);

        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

        subscriptionConditionEvaluator = Mockito.mock(SubscriptionConditionEvaluator.class);
        HashMap<String, String> conditionValueMap = new HashMap<>();
        conditionValueMap.put("CONDITION_CONTEXT_CODE","requestBooking");
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(Mockito.any(Booking.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(Mockito.any(), Mockito.any(Map.class), Mockito.any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(Mockito.any(), Mockito.any(Map.class), Mockito.any())).thenCallRealMethod();
        when(blacklistEmailService.validate(Mockito.any(Set.class))).thenAnswer(new Answer<List<String>>() {
            @Override
            public List<String> answer(InvocationOnMock invocation) throws Throwable {
                Object[] args = invocation.getArguments();
                return new ArrayList<String>((HashSet)args[0]);
            }
        });

        OutboundServiceImpl outboundService =
            new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                migrationLogic);

        List<Action> actionsPerformed = outboundService.processSubscriptions(Arrays.asList(subscriptionC, subscriptionB, subscriptionA, subscriptionAA, subscription_DEFAULT),
            booking, metaData, event, detail0, bookingRequestContract, channel, enrichedAttributes);

        verify(subscriptionConditionEvaluator,times(2)).evaluateSubscriptionConditions(Mockito.anyList(), Mockito.any(Map.class), Mockito.any());
        verify(subscriptionConditionEvaluator,times(3)).evaluateSubscriptionCondition(Mockito.any(Subscription.class), Mockito.any(Map.class), Mockito.any());
        Assert.assertNotNull(actionsPerformed);
        Assert.assertEquals(3, actionsPerformed.size());
        List<String> emailAddresses = actionsPerformed.stream().map(Action::getRefId).collect(Collectors.toList());
        Assert.assertTrue(emailAddresses.contains("testA@inttra.com"));
        Assert.assertTrue(emailAddresses.contains("testAA@inttra.com"));
        Assert.assertTrue(emailAddresses.contains("testC@inttra.com"));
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
        MetaData metaData = Mockito.mock(MetaData.class);
        Event event = Mockito.mock(Event.class);
        EventLogger eventLogger = Mockito.mock(EventLogger.class);
        Mockito.when(eventLogger.logStartRunEvent(Mockito.eq(metaData), Mockito.any())).thenReturn(event);

        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

        subscriptionConditionEvaluator = Mockito.mock(SubscriptionConditionEvaluator.class);
        HashMap<String, String> conditionValueMap = new HashMap<>();
        conditionValueMap.put("CONDITION_CONTEXT_CODE","requestBooking");
        when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(Mockito.any(Booking.class))).thenReturn(conditionValueMap);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(Mockito.any(), Mockito.any(Map.class), Mockito.any())).thenCallRealMethod();
        when(subscriptionConditionEvaluator.evaluateSubscriptionCondition(Mockito.any(), Mockito.any(Map.class), Mockito.any())).thenCallRealMethod();
        when(blacklistEmailService.validate(Mockito.any(Set.class))).thenAnswer(new Answer<List<String>>() {
            @Override
            public List<String> answer(InvocationOnMock invocation) throws Throwable {
                Object[] args = invocation.getArguments();
                return new ArrayList<String>((HashSet)args[0]);
            }
        });

        OutboundServiceImpl outboundService =
            new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                migrationLogic);

        List<Action> actionsPerformed = outboundService.processSubscriptions(Arrays.asList(subscriptionC, subscriptionB, subscriptionA, subscriptionAA, subscription_DEFAULT),
            booking, metaData, event, detail0, bookingRequestContract, channel, enrichedAttributes);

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
                    migrationLogic);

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

        MultivaluedHashMap<String, String> errorsMap = new MultivaluedHashMap<>();
        errorsMap.add("Code1", "Error1");
        errorsMap.add("Code1", "Error2");
        errorsMap.add("Code2", "Error3");
        errorsMap.add("Code1", "Error4");

        outboundService.processBusinessErrors(bookingRequestContract, enrichedAttributes, errorsMap, metadata);

        int numberOfRuns = 1;

        ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);

        Mockito.verify(eventLogger, times(numberOfRuns)).logStartRunEvent(any(), anyString());
        Mockito.verify(eventLogger, times(numberOfRuns)).logCloseRunEvent(any(), any(), eq(false), tokens.capture());

        List<Map<String, String>> tokensList = tokens.getAllValues();

        assertNotNull(tokensList);
        assertEquals(tokensList.size(), numberOfRuns);

        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER), bookingRequestContract.getInttraReference());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKER_COMPANY_ID), bookingDetail.getBookerId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_CARRIER_ID), bookingDetail.getCarrierId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_ERRORS), Json.toJsonString(errorsMap));

        bookerSubscriptionList.forEach(
                s -> {
                    List<String> emails = s.getErrorEmailActions().stream().map(Action::getRefId).collect(Collectors.toList());
                    Mockito.verify(outboundEmailSender).sendValidationErrorEmail(any(BookingRequestContract.class),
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
                        migrationLogic);
        IntegrationProfile profile = IntegrationProfile.builder().name("CU2000").build();
        Format format = Format.builder().description("IFTMBC").build();

        when(integrationProfileService.getIntegrationProfileById("1")).thenReturn(profile);
        when(formatService.findFormat("1")).thenReturn(format);

        Map<String, String> projections = new HashMap();
        projections.put(MetaData.Projection.INTEGRATION_PROFILE_ID, "1");
        projections.put(MetaData.Projection.FORMAT_ID, "1");

        MetaData metadata = MetaData.builder().projections(projections).build();

        InternalException internalException = new InternalException("Test Internal", new RuntimeException("WHAT JUST HAPPENED"), bookingRequestContract );
        outboundService.processInternalError(bookingRequestContract, internalException, metadata);

        int numberOfRuns = 1;

        ArgumentCaptor<Map<String, String>> tokens = ArgumentCaptor.forClass(Map.class);

        Mockito.verify(eventLogger, times(numberOfRuns)).logStartRunEvent(any(), anyString());
        Mockito.verify(eventLogger, times(numberOfRuns)).logCloseRunEvent(any(), any(), eq(false), tokens.capture());

        List<Map<String, String>> tokensList = tokens.getAllValues();

        assertNotNull(tokensList);
        assertEquals(tokensList.size(), numberOfRuns);

        System.out.println(Json.toJsonString(internalException));
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER), bookingRequestContract.getInttraReference());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_BOOKER_COMPANY_ID), bookingDetail.getBookerId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_CARRIER_ID), bookingDetail.getCarrierId());
        assertEquals(tokensList.get(0).get(EventGenerator.TOKEN_ERRORS), Json.toJsonString(internalException));

        Mockito.verify(outboundEmailSender).sendInternalErrorEmail(any(BookingRequestContract.class),
                eq(internalException), eq(metadata), eq(format), eq(profile));

    }

    @Test(expectedExceptions=IllegalArgumentException.class, expectedExceptionsMessageRegExp="No subscription .*")
    public void testProcessSubscriptionNoSuchSubscription() {
    	String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");

    	EventLogger eventLogger = Mockito.mock(EventLogger.class);

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

    	Booking booking = Mockito.mock(Booking.class);

    	MetaData metaData = Mockito.mock(MetaData.class);

    	OutboundServiceImpl outboundService =
    			new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
    					integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
    					subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
    					migrationLogic);

    	outboundService.processSubscription(booking, metaData, bookingDetail, subscriptionHashKey);

    	Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, booking, metaData);

    }

    @Test
    public void testProcessSubscriptionConditionsNotSatisfied() {

    	String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

    	Booking booking = Mockito.mock(Booking.class);
        when(booking.calcState()).thenReturn(BookingState.REQUEST);

    	MetaData metaData = Mockito.mock(MetaData.class);

    	Event event = Mockito.mock(Event.class);

    	EventLogger eventLogger = Mockito.mock(EventLogger.class);
    	Mockito.when(eventLogger.logStartRunEvent(Mockito.eq(metaData), Mockito.any())).thenReturn(event);

    	Subscription subscription = Mockito.mock(Subscription.class);
    	Mockito.when(subscriptionProvider.findByHashKey(Mockito.eq(subscriptionHashKey))).thenReturn(subscription);

    	// subscription list is filtered and returns nothing

    	SubscriptionConditionEvaluator subscriptionConditionEvaluator = Mockito.mock(SubscriptionConditionEvaluator.class);
    	Mockito.when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(Mockito.eq(CollectionSupport.list(subscription)), Mockito.any(Map.class), Mockito.any())).thenReturn(Collections.emptyList());
    	Mockito.when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(Mockito.any(Booking.class))).thenReturn(new HashMap<>());

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);

    	List<Action> actionsPerformed = outboundService.processSubscription(booking, metaData, bookingDetail, subscriptionHashKey);

    	Assert.assertNotNull(actionsPerformed);
    	Assert.assertTrue(actionsPerformed.isEmpty());

    	// verify that only the event is logged, and that the conditions were evaluated

    	Mockito.verify(eventLogger).logStartRunEvent(Mockito.eq(metaData), Mockito.anyString());
    	Mockito.verify(eventLogger).logCloseRunEvent(Mockito.any(), Mockito.eq(metaData), Mockito.eq(true), Mockito.any());
    	Mockito.verify(subscriptionProvider).findByHashKey(subscriptionHashKey);
    	Mockito.verify(subscriptionConditionEvaluator).getValuesForConditionEvaluation(Mockito.any(Booking.class));
    	Mockito.verify(subscriptionConditionEvaluator).evaluateSubscriptionConditions(Mockito.eq(CollectionSupport.list(subscription)), Mockito.any(Map.class), Mockito.any());

    	Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, bookingDetailDao, metaData, event);

    }

    @Test
    public void testProcessSubscriptionConditionsSatisfied() {

    	String bookingId = TestSupport.genRandomString("BOOKING_");
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REF_");
    	String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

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
    	MetaData metaData = Mockito.mock(MetaData.class);

    	Event event = Mockito.mock(Event.class);

    	EventLogger eventLogger = Mockito.mock(EventLogger.class);
    	Mockito.when(eventLogger.logStartRunEvent(Mockito.eq(metaData), Mockito.any())).thenReturn(event);

    	Subscription subscription = new Subscription();
    	subscription.setInttraCompanyId(Integer.parseInt(bookerID));
    	subscription.setActions(CollectionSupport.list(
    			new Action(ActionType.EMAIL, "stooge@test.com"),
    			new Action(ActionType.EMAIL, "nosoup4you@test.com"), // blacklisted
    			new Action(ActionType.EDI, "fnord")));

    	Mockito.when(subscriptionProvider.findByHashKey(Mockito.eq(subscriptionHashKey))).thenReturn(subscription);

    	SubscriptionConditionEvaluator subscriptionConditionEvaluator = Mockito.mock(SubscriptionConditionEvaluator.class);
        Mockito.when(subscriptionConditionEvaluator.getValuesForConditionEvaluation(Mockito.any(Booking.class))).thenReturn(new HashMap<>());
    	Mockito.when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(Mockito.eq(CollectionSupport.list(subscription)), Mockito.any(Map.class), Mockito.any())).thenReturn(CollectionSupport.list(subscription));

    	Mockito.when(blacklistEmailService.validate(Mockito.any())).thenReturn(CollectionSupport.list("stooge@test.com"));

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);

    	List<Action> actionsPerformed = outboundService.processSubscription(booking, metaData, detail1, subscriptionHashKey);

    	Assert.assertNotNull(actionsPerformed);
    	Assert.assertEquals(actionsPerformed.size(), 2);
    	Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.EMAIL, "stooge@test.com")));
    	Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.EDI, "fnord")));

    	// one log event for the booking, one for the subscription
    	Mockito.verify(eventLogger, Mockito.times(2)).logStartRunEvent(Mockito.eq(metaData), Mockito.anyString());
    	Mockito.verify(eventLogger, Mockito.times(2)).logCloseRunEvent(Mockito.any(), Mockito.eq(metaData), Mockito.eq(true), Mockito.any());

    	Mockito.verify(subscriptionProvider).findByHashKey(subscriptionHashKey);
        Mockito.verify(subscriptionConditionEvaluator).getValuesForConditionEvaluation(Mockito.any(Booking.class));
    	Mockito.verify(subscriptionConditionEvaluator).evaluateSubscriptionConditions(Mockito.eq(CollectionSupport.list(subscription)), Mockito.any(Map.class), Mockito.any());

    	Mockito.verify(networkParticipantService).getByInttraCompanyId(Mockito.eq(bookerID));

    	Mockito.verify(transformerService).sendToTransformer(Mockito.any(ConfirmPendingMessage.class), // will differ from confirm as it has been enriched
    			Mockito.eq(subscription.getEDIActions()),
    			Mockito.eq(metaData), Mockito.any(Event.class), Mockito.anyMap(), Mockito.eq(BookingState.CONFIRM));

    	Mockito.verify(blacklistEmailService).validate(Mockito.eq(subscription.getEmailActions().stream().filter(x -> x.getActionType() == ActionType.EMAIL).map(x -> x.getRefId()).collect(Collectors.toSet())));

    	Mockito.verify(outboundEmailSender).sendSuccessEmail(Mockito.any(ConfirmPendingMessage.class), // also will differ from confirm as it has been enriched
    			Mockito.eq(request), Mockito.eq(confirm), Mockito.eq(CollectionSupport.list("stooge@test.com")), Mockito.eq(detail1.getChannel()),
    			Mockito.any(EmailReferences.class), Mockito.eq(detail1.getOriginalInttraReferenceNumber()),
    			Mockito.eq(booking.getDetails().size()));

    	Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, bookingDetailDao, metaData, event);

    }

    @Test(expectedExceptions=IllegalArgumentException.class, expectedExceptionsMessageRegExp="No booking .*")
    public void testReprocessOutboundNoSuchBooking() {
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
    	String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
    	String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");
    	String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

    	EventLogger eventLogger = Mockito.mock(EventLogger.class);

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);

    	outboundService.reprocessOutbound(inttraReferenceNumber, sequenceNumber, subscriptionHashKey, workflowId, workflowId, workflowId);

    	Mockito.verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);

    	Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);

    }

    @Test(expectedExceptions=IllegalArgumentException.class, expectedExceptionsMessageRegExp="No detail .*")
    public void testReprocessOutboundNoSuchBookingDetail() {
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
    	String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
    	String subscriptionHashKey = TestSupport.genRandomString("SUBSCRIPTION_");
    	String workflowId = TestSupport.genRandomString("WORKFLOW_ID_");

    	EventLogger eventLogger = Mockito.mock(EventLogger.class);

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

    	BookingRequestContract request = new BookingRequestContract();
    	request.setBookingState(BookingState.REQUEST);
    	BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
    	Mockito.when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);

    	outboundService.reprocessOutbound(inttraReferenceNumber, sequenceNumber, subscriptionHashKey, workflowId, workflowId, workflowId);

    	Mockito.verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);

    	Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);

    }

    @Test(expectedExceptions=IllegalArgumentException.class, expectedExceptionsMessageRegExp="No booking .*")
    public void testReprocessEmailNoSuchBooking() {
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
    	String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
    	String email = TestSupport.genRandomString("EMAIL_");

    	EventLogger eventLogger = Mockito.mock(EventLogger.class);

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);

    	outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, Integer.parseInt(bookerID), email);

    	Mockito.verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);

    	Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);

    }

    @Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp="No detail .*")
    public void testReprocessEmailNoSuchBookingDetail() {
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
    	String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
    	String email = TestSupport.genRandomString("EMAIL_");

    	EventLogger eventLogger = Mockito.mock(EventLogger.class);

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

    	BookingRequestContract request = new BookingRequestContract();
    	request.setBookingState(BookingState.REQUEST);
    	BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("BOOKING_"), inttraReferenceNumber, request, new java.util.Date());
    	Mockito.when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber)).thenReturn(CollectionSupport.list(detail0));

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);

    	outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, Integer.parseInt(bookerID), email);

    	Mockito.verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);

    	Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);


    }

    @Test
    public void testProcessEmailNotBlacklisted() {
    	String bookingId = TestSupport.genRandomString("BOOKING_");
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
    	String sequenceNumber = TestSupport.genRandomString("SEQUENCE_NUMBER_");
    	Integer ownerCompanyId = TestSupport.genRandomInt(888999, 888999);
    	String email = TestSupport.genRandomString("EMAIL_");

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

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

    	MetaData metaData = Mockito.mock(MetaData.class);
    	Mockito.when(metaData.getWorkflowId()).thenReturn(workflowId);

    	EventLogger eventLogger = Mockito.mock(EventLogger.class);

    	Mockito.when(blacklistEmailService.validate(Mockito.any())).thenReturn(CollectionSupport.list(email));

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);

    	List<Action> actionsPerformed = outboundService.processEmail(booking, metaData, detail1, Integer.parseInt(bookerID), email);

    	Assert.assertNotNull(actionsPerformed);
    	Assert.assertEquals(actionsPerformed.size(), 1);
    	Assert.assertTrue(actionsPerformed.contains(new Action(ActionType.EMAIL, email)));

    	Mockito.verify(eventLogger).logStartRunEvent(Mockito.eq(metaData), Mockito.anyString());
    	Mockito.verify(eventLogger).logCloseRunEvent(Mockito.any(), Mockito.eq(metaData), Mockito.eq(true), Mockito.any());

    	Mockito.verify(networkParticipantService).getByInttraCompanyId(Mockito.eq(bookerID));

    	Mockito.verify(blacklistEmailService).validate(Mockito.eq(CollectionSupport.set(email)));

    	Mockito.verify(outboundEmailSender).sendSuccessEmail(Mockito.any(ConfirmPendingMessage.class),
    			Mockito.eq(request), Mockito.eq(confirm), Mockito.eq(CollectionSupport.list(email)), Mockito.eq(detail1.getChannel()),
    			Mockito.any(EmailReferences.class), Mockito.eq(detail1.getOriginalInttraReferenceNumber()),
    			Mockito.eq(booking.getDetails().size()));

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

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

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

    	MetaData metaData = Mockito.mock(MetaData.class);

    	EventLogger eventLogger = Mockito.mock(EventLogger.class);

    	Mockito.when(blacklistEmailService.validate(Mockito.any())).thenReturn(Collections.emptyList());

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);
    	
    	List<Action> actionsPerformed = outboundService.processEmail(booking, metaData, detail1, Integer.parseInt(bookerID), email);
    	
    	Assert.assertNotNull(actionsPerformed);
    	Assert.assertEquals(actionsPerformed.size(), 0);
    	
    	Mockito.verify(eventLogger).logStartRunEvent(Mockito.eq(metaData), Mockito.anyString());
    	Mockito.verify(eventLogger).logCloseRunEvent(Mockito.any(), Mockito.eq(metaData), Mockito.eq(true), Mockito.any());

    	Mockito.verify(networkParticipantService).getByInttraCompanyId(Mockito.eq(bookerID));
    	
    	Mockito.verify(blacklistEmailService).validate(Mockito.eq(CollectionSupport.set(email)));
    	
    	Mockito.verifyNoMoreInteractions(subscriptionProvider, transformerService, networkParticipantService,
                integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                subscriptionConditionEvaluator);

    }
    

    private Condition getContextCondition(String contextCodeValue) {
        return Condition.builder().targetType(TargetType.CONTEXT_CODE).operator(Operator.EQ)
            .valueType(ValueType.CONTEXT_CODE).values(Arrays.asList(contextCodeValue)).build();
    }

    private Action getEmailAction(String emailAddress) {
        return Action.builder().actionType(ActionType.EMAIL).refId(emailAddress).build();
    }
    
    @Test
    public void testSupplementOutboundContractCancelNoCarrierResponse() {
    	
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
    	
    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

    	BookingRequestContract request = new BookingRequestContract();
    	request.setBookingState(BookingState.REQUEST);
    	BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, request, new java.util.Date());
    	detail0.setState(BookingState.REQUEST);
    	detail0.setPayload(request);
    	detail0.setInttraReferenceNumber(inttraReferenceNumber);

    	CancelMessage cancel = Mockito.mock(CancelMessage.class);
    	Mockito.when(cancel.getBookingState()).thenReturn(BookingState.CANCEL);
    	Mockito.when(cancel.getBookingStateValue()).thenReturn(BookingState.CANCEL);
    	BookingDetail detail1 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, cancel, new java.util.Date());
    	detail1.setState(BookingState.CANCEL);
    	detail1.setPayload(cancel);
    	detail1.setInttraReferenceNumber(inttraReferenceNumber);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	EventLogger eventLogger = Mockito.mock(EventLogger.class);

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);

    	outboundService.supplementOutboundContract(cancel, booking);
    	
    	Mockito.verify(cancel).setInttraReference(Mockito.eq(inttraReferenceNumber));
    	Mockito.verify(cancel, Mockito.atLeastOnce()).getBookingStateValue();
    	Mockito.verify(cancel).getTransactionParties();
    	Mockito.verify(cancel).setCarrierReferenceNumber(Mockito.isNull());
    	Mockito.verifyNoMoreInteractions(cancel);
    	
    }
    
    @Test
    public void testSupplementOutboundContractCancel() {
    	
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
    	String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
    	
    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

    	BookingRequestContract request = new BookingRequestContract();
    	request.setBookingState(BookingState.REQUEST);
    	BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, request, new java.util.Date());
    	detail0.setState(BookingState.REQUEST);
    	detail0.setPayload(request);
    	detail0.setInttraReferenceNumber(inttraReferenceNumber);
    	
    	ConfirmPendingMessage confirm = new ConfirmPendingMessage();
    	confirm.setBookingState(BookingState.CONFIRM);
    	confirm.setCarrierReferenceNumber(carrierReferenceNumber);
    	BookingDetail detail1 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, confirm, new java.util.Date());
    	detail1.setState(BookingState.CONFIRM);
    	detail1.setPayload(confirm);
    	detail1.setInttraReferenceNumber(inttraReferenceNumber);
    	detail1.setCarrierReferenceNumber(carrierReferenceNumber);

    	CancelMessage cancel = Mockito.mock(CancelMessage.class);
    	Mockito.when(cancel.getBookingState()).thenReturn(BookingState.CANCEL);
    	Mockito.when(cancel.getBookingStateValue()).thenReturn(BookingState.CANCEL);
    	BookingDetail detail2 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, cancel, new java.util.Date());
    	detail2.setState(BookingState.CANCEL);
    	detail2.setPayload(cancel);
    	detail2.setInttraReferenceNumber(inttraReferenceNumber);
    	
    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1, detail2));
    	
    	EventLogger eventLogger = Mockito.mock(EventLogger.class);

    	OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic);

    	outboundService.supplementOutboundContract(cancel, booking);
    	
    	Mockito.verify(cancel).setInttraReference(Mockito.eq(inttraReferenceNumber));
    	Mockito.verify(cancel, Mockito.atLeastOnce()).getBookingStateValue();
    	Mockito.verify(cancel).getTransactionParties();
    	Mockito.verify(cancel).setCarrierReferenceNumber(Mockito.eq(carrierReferenceNumber));
    	Mockito.verifyNoMoreInteractions(cancel);
    	
    }

}
