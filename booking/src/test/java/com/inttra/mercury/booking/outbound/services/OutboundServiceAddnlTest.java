package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.EmailContext;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnService;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.custom.CustomizationHandler;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.booking.outbound.model.NotificationCollector;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.util.CollectionSupport;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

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

public class OutboundServiceAddnlTest extends OutboundServiceTestBase {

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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);
        List<Action> actions = outboundService.processAllSubscriptions(booking, metaData, detail1,999999,Collections.emptyList());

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

        ParticipantAddOnService testParticipantAddOnService = mock(ParticipantAddOnService.class);
        ParticipantAddOn activeAddOn = new ParticipantAddOn();
        activeAddOn.setEffectiveStatus(true);
        when(testParticipantAddOnService.getParticipantAddOn(any(Integer.class), anyString()))
                .thenReturn(CollectionSupport.list(activeAddOn));

        ReferenceDataService testRef = mock(ReferenceDataService.class);
        ServiceHelper testServiceHelper = new ServiceHelper(testRef, testParticipantAddOnService);

        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService,
                        integrationProfileService, formatService, outboundEmailSender, blacklistEmailService, eventLogger,
                        subscriptionConditionEvaluator, mock(CustomizationHandler.class), bookingDetailDao, Executors.newSingleThreadExecutor(),
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(TransactionParty.builder().partyINTTRACompanyId(bookerID).build())));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);
        List<Action> actions = outboundService.processAllSubscriptions(booking, metaData, detail1,88888,Collections.emptyList());

        verify(transformerService).sendToTransformer(any(),
                any(), any(), any(), any(),  any(), anyBoolean(), any());

        ArgumentCaptor<EmailContext> emailContextCaptor = ArgumentCaptor.forClass(EmailContext.class);
        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Contract.class),
                any(Map.class), emailContextCaptor.capture());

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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
                        testServiceHelper,watermillConfig,watermillService,outboundEmailService);
        List<Action> actions = outboundService.processAllSubscriptions(booking, metaData, detail1,88888,Collections.emptyList());

        verify(transformerService).sendToTransformer(any(),
                any(), any(), any(), any(),  any(), anyBoolean(), any());

        ArgumentCaptor<EmailContext> emailContextCaptor = ArgumentCaptor.forClass(EmailContext.class);
        verify(outboundEmailService).processEmail(any(Booking.class),
                any(MetaData.class), any(BookingDetail.class), any(Contract.class),
                any(Map.class), emailContextCaptor.capture());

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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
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
                        migrationLogic, webHookService, integrationProfileFormatService, bookingEmailConfig, partyNameAddressFormatter,
                        serviceHelper,watermillConfig,watermillService,outboundEmailService);

        outboundService.processAllSubscriptions(booking, metaData, detail1, Integer.parseInt(bookerID), Collections.emptyList());
    }
}
