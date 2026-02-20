package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.networkservices.format.FormatService;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnService;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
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
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.booking.config.BookingEmailConfig;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public abstract class OutboundServiceTestBase {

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
    BookingRequestContract bookingRequestContract;
    NetworkParticipantServiceImpl networkParticipantService;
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
    BookingEmailConfig bookingEmailConfig;
    PartyNameAddressFormatter partyNameAddressFormatter;
    BookingDetail bookingDetail;
    SubscriptionConditionEvaluator subscriptionConditionEvaluator;
    CustomizationHandler customizationHandler;
    MigrationLogic migrationLogic;
    DiffGenerator diffGenerator;
    WebHookService webHookService;
    IntegrationProfileFormatService integrationProfileFormatService;
    List<Subscription> structuralErrorSubscriptionList;
    ServiceHelper serviceHelper;
    WatermillConfig watermillConfig;
    WatermillService watermillService;
    OutboundEmailService outboundEmailService;
    List<Subscription> subscriptionList;

    @BeforeMethod
    protected void setUp() throws Exception {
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
        bookingEmailConfig = mock(BookingEmailConfig.class);
        partyNameAddressFormatter = mock(PartyNameAddressFormatter.class);
        migrationLogic = mock(MigrationLogic.class);
        when(migrationLogic.isParticipantMigrated(any(), any())).thenReturn(true);
        integrationProfileFormatService = mock(IntegrationProfileFormatService.class);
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
        bookingRequestContract.getTransactionParties().add(OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
        bookingRequestContract.getTransactionParties().add(OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));
        bookingRequestContract.getTransactionLocations().add(OutboundSupport.getLocation(locationId, LocationType.PlaceOfDelivery));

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
        enrichedAttributes.addTransactionParty(OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
        enrichedAttributes.addTransactionParty(OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));
        enrichedAttributes.addTransactionLocationInfo(OutboundSupport.getLocationAdditionalInfo(locationId, LocationType.PlaceOfDelivery));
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

        when(networkParticipantService.getByInttraCompanyId(bookerID)).thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(bookerID)));
        when(networkParticipantService.getByInttraCompanyId(carrierID)).thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(carrierID)));
        when(participantsAliasService.getByParticipantId(Mockito.anyInt(), Mockito.anyInt())).thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));
        when(geographyService.findAlias(Mockito.anyInt(), Mockito.anyInt())).thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));

        ContainerType containerType = ContainerType.builder().typeCode(equipmentSizeCodeValue).groupCode(equipmentGroupCodeValue).build();
        referenceDataService = mock(ReferenceDataService.class);
        when(referenceDataService.getContainerGroupType(equipmentSizeCodeValue)).thenReturn(Optional.ofNullable(containerType));

        PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
        PackageEnrichment packageEnrichment = new PackageEnrichment();
        EquipmentEnrichment equipmentEnrichment = new EquipmentEnrichment(referenceDataService);

        enrichmentService = new EnrichmentService(locationEnrichment, partyEnrichment, packageEnrichment, equipmentEnrichment);
    }

    private void setUpSubscriptionService() throws Exception {
        Action action = Action.builder().refId("10").actionType(ActionType.EDI).build();
        Action emailAction = Action.builder().refId("pritesh.motipara+bkint@inttra.com").actionType(ActionType.EMAIL).build();
        Action errorEmail = Action.builder().refId("pritesh.motipara+bkint@inttra.com").actionType(ActionType.ERROR_EMAIL).build();
        Action structErrorEmail = Action.builder().refId("hemanth.vakkapatla@e2open.com").actionType(ActionType.ERROR_EMAIL).build();
        Action aperakAction1 = Action.builder().refId("371").actionType(ActionType.APERAK_EDI).build();
        Action aperakAction2 = Action.builder().refId("432").actionType(ActionType.APERAK_EDI).build();
        Action aperakAction3 = Action.builder().refId("APERAK").actionType(ActionType.APERAK_WATERMILL).build();

        bookerSubscriptionList = Arrays.asList(Subscription.builder().actions(Arrays.asList(errorEmail)).inttraCompanyId(Integer.valueOf(bookerID)).moduleType("Booking").build());
        bookerAperakSubscription = Subscription.builder().actions(Arrays.asList(aperakAction1, aperakAction2)).inttraCompanyId(Integer.valueOf(bookerID)).moduleType("Booking").build();
        List<Action> actions = new ArrayList<>();
        actions.add(aperakAction3);
        List<Action> actionList = new ArrayList<>();
        actionList.add(aperakAction1);
        actionList.add(aperakAction3);
        actionList.add(aperakAction2);
        bookerAperakWatermillSubscription = Subscription.builder().actions(actions).inttraCompanyId(Integer.valueOf(bookerID)).moduleType("Booking").build();
        bookerMultiAperakSubscription = Subscription.builder().actions(actionList).inttraCompanyId(Integer.valueOf(bookerID)).moduleType("Booking").build();
        bookerAperakSubcriptionList = Arrays.asList(bookerAperakSubscription);

        carrierSubscriptionList = Arrays.asList(Subscription.builder().actions(Arrays.asList(action, errorEmail, emailAction)).inttraCompanyId(Integer.valueOf(carrierID)).moduleType("Booking").build());
        structuralErrorSubscriptionList = Arrays.asList(Subscription.builder().actions(Collections.singletonList(structErrorEmail)).ediId("CU2000").moduleType("Booking").build());
        subscriptionList = Arrays.asList(Subscription.builder().actions(Arrays.asList(action, errorEmail, emailAction)).inttraCompanyId(Integer.valueOf(bookerID)).moduleType("Booking").build());

        subscriptionProvider = mock(SubscriptionServiceImpl.class);
        subscriptionConditionEvaluator = mock(SubscriptionConditionEvaluator.class);

        when(subscriptionProvider.getSubscriptions(Integer.valueOf(carrierID))).thenReturn(carrierSubscriptionList);
        when(subscriptionProvider.getSubscriptions(Integer.valueOf(bookerID))).thenReturn(bookerSubscriptionList);
        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Booking.class), any())).thenAnswer(s -> {
            List<Subscription> subscriptions = s.getArgument(0);
            Function<List<Action>, Boolean> actionPredicate = s.getArgument(2);
            List<Subscription> results = new ArrayList<>();
            for (Subscription subscription : subscriptions) {
                if (actionPredicate.apply(subscription.getActions())) {
                    results.add(subscription);
                }
            }
            return results;
        });

        when(subscriptionConditionEvaluator.evaluateSubscriptionConditions(any(), any(Map.class), any())).thenAnswer(s -> {
            List<Subscription> subscriptions = s.getArgument(0);
            Function<List<Action>, Boolean> actionPredicate = s.getArgument(2);
            List<Subscription> results = new ArrayList<>();
            for (Subscription subscription : subscriptions) {
                if (actionPredicate.apply(subscription.getActions())) {
                    results.add(subscription);
                }
            }
            return results;
        });

        when(subscriptionProvider.getSubscriptionsByEdiId("CU2000")).thenReturn(structuralErrorSubscriptionList);
    }

    private void setUpNetworkParticipantService() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().inttraCompanyId(carrierID).id(10).build();
        networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        when(networkParticipantService.getByInttraCompanyId(carrierID)).thenReturn(Optional.of(networkParticipant));
        when(networkParticipantService.getByInttraCompanyId(bookerID)).thenReturn(Optional.of(networkParticipant));
    }

    private void setUpTransformerRouterService() {
        transformerService = mock(TransformerService.class);
    }
}
