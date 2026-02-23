package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.networkservices.format.FormatService;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.booking.networkservices.webhook.WebHookService;
import com.inttra.mercury.booking.outbound.custom.CustomizationHandler;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.module.EmailSenderConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboundServiceImplTest {

    private OutboundServiceImpl outboundService;
    private ExecutorService executorService;
    private SubscriptionService subscriptionService;
    private EventLogger eventLogger;

    @BeforeEach
    void setUp() {
        executorService = mock(ExecutorService.class);
        subscriptionService = mock(SubscriptionService.class);
        eventLogger = mock(EventLogger.class);
        outboundService = new OutboundServiceImpl(
                mock(EnrichmentService.class),
             subscriptionService,
                mock(TransformerService.class),
                mock(NetworkParticipantService.class),
                mock(IntegrationProfileService.class),
                mock(FormatService.class),
                mock(OutboundEmailSender.class),
                mock(BlacklistEmailService.class),
               eventLogger,
                mock(SubscriptionConditionEvaluator.class),
                mock(CustomizationHandler.class),
                mock(BookingDetailDao.class),
                executorService,
                mock(MigrationLogic.class),
                mock(WebHookService.class),
                mock(IntegrationProfileFormatService.class),
                mock(EmailSenderConfig.class),
                mock(PartyNameAddressFormatter.class),
                mock(ServiceHelper.class),
                mock(WatermillConfig.class),
                mock(WatermillService.class),
                mock(OutboundEmailService.class)
        );
    }

    @Test
    void testProcessOutbound_SubmitsTask() {
        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);
        List<ValidationError> errors = Collections.emptyList();

        outboundService.processOutbound(booking, metaData, errors, "REQUEST");

        verify(executorService, times(1)).submit(any(Runnable.class));
    }

    @Test
    void testProcessOutbound_NullMetaData() {
        Booking booking = mock(Booking.class);
        List<ValidationError> errors = Collections.emptyList();

        outboundService.processOutbound(booking, null, errors, "REQUEST");

        verify(executorService, times(1)).submit(any(Runnable.class));
    }

    @Test
    void testProcessOutbound_NullBooking() {
        MetaData metaData = mock(MetaData.class);
        List<ValidationError> errors = Collections.emptyList();

        outboundService.processOutbound(null, metaData, errors, "REQUEST");

        verify(executorService, times(1)).submit(any(Runnable.class));
    }

    @Test
    void testProcessOutbound_NullErrors() {
        Booking booking = mock(Booking.class);
        MetaData metaData = mock(MetaData.class);

        outboundService.processOutbound(booking, metaData, null, "REQUEST");

        verify(executorService, times(1)).submit(any(Runnable.class));
    }

    @Test
    void testProcess_WhenBookerPresent_ShouldCallIsValuePackActive() {
        // Arrange
        ServiceHelper serviceHelper = mock(ServiceHelper.class);
        EventLogger eventLogger = mock(EventLogger.class);
        SubscriptionService subscriptionService = mock(SubscriptionService.class);
        OutboundEmailService outboundEmailService = mock(OutboundEmailService.class);
        
        OutboundServiceImpl service = new OutboundServiceImpl(
                mock(EnrichmentService.class),
                subscriptionService,
                mock(TransformerService.class),
                mock(NetworkParticipantService.class),
                mock(IntegrationProfileService.class),
                mock(FormatService.class),
                mock(OutboundEmailSender.class),
                mock(BlacklistEmailService.class),
                eventLogger,
                mock(SubscriptionConditionEvaluator.class),
                mock(CustomizationHandler.class),
                mock(BookingDetailDao.class),
                mock(ExecutorService.class),
                mock(MigrationLogic.class),
                mock(WebHookService.class),
                mock(IntegrationProfileFormatService.class),
                mock(EmailSenderConfig.class),
                mock(PartyNameAddressFormatter.class),
                serviceHelper,
                mock(WatermillConfig.class),
                mock(WatermillService.class),
                outboundEmailService
        );

        // Mock booking and its dependencies
        Booking booking = mock(Booking.class);
        BookingDetail bookingDetail = mock(BookingDetail.class);
        Contract contract = mock(Contract.class);
        EnrichedAttributes enrichedAttributes = mock(EnrichedAttributes.class);
        MetaData metaData = new MetaData();
        Event event = mock(Event.class);

        List<BookingDetail> details = new ArrayList<>();
        details.add(bookingDetail);
        List<TransactionParty> enrichedParties = new ArrayList<>();
        TransactionParty enrichedBooker = mock(TransactionParty.class);
        when(enrichedBooker.getPartyId()).thenReturn("12345");
        enrichedParties.add(enrichedBooker);
        
        List<TransactionParty> parties = new ArrayList<>();
        TransactionParty carrierParty = mock(TransactionParty.class);
        when(carrierParty.getPartyRole()).thenReturn(PartyRole.Carrier.name());
        parties.add(carrierParty);

        when(booking.getDetails()).thenReturn(details);
        when(booking.calcAllHeaderPartiesFromEnrichedAttributes()).thenReturn(parties);
        when(booking.getChannel()).thenReturn(Channel.EDI);
        when(booking.calcCarrier()).thenReturn(carrierParty);
        when(booking.calcState()).thenReturn(BookingState.REQUEST);
        when(bookingDetail.getEnrichedAttributes()).thenReturn(enrichedAttributes);
        when(bookingDetail.getPayload()).thenReturn(contract);
        when(bookingDetail.getSequenceNumber()).thenReturn("1");
        when(contract.getInttraReference()).thenReturn("TEST123");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(TransactionParty.builder().partyINTTRACompanyId("12345").build())));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);
        when(serviceHelper.isValuePackActive("12345", "IONVB")).thenReturn(true);
        when(subscriptionService.getSubscriptions(any())).thenReturn(Collections.emptyList());
        when(eventLogger.logStartRunEvent(any(), anyString())).thenReturn(event);

        // Act
        service.process(booking, metaData, null, null);

        // Assert - verify isValuePackActive was called when booker is present in enriched attributes
        verify(serviceHelper, times(1)).isValuePackActive("12345", "IONVB");
    }

    @Test
    void testProcess_WhenProcessingSubscriptions_ShouldCallIsSendLegalTerms() {
        // Arrange
        ServiceHelper serviceHelper = mock(ServiceHelper.class);
        EventLogger eventLogger = mock(EventLogger.class);
        SubscriptionService subscriptionService = mock(SubscriptionService.class);
        OutboundEmailService outboundEmailService = mock(OutboundEmailService.class);
        
        OutboundServiceImpl service = new OutboundServiceImpl(
                mock(EnrichmentService.class),
                subscriptionService,
                mock(TransformerService.class),
                mock(NetworkParticipantService.class),
                mock(IntegrationProfileService.class),
                mock(FormatService.class),
                mock(OutboundEmailSender.class),
                mock(BlacklistEmailService.class),
                eventLogger,
                mock(SubscriptionConditionEvaluator.class),
                mock(CustomizationHandler.class),
                mock(BookingDetailDao.class),
                mock(ExecutorService.class),
                mock(MigrationLogic.class),
                mock(WebHookService.class),
                mock(IntegrationProfileFormatService.class),
                mock(EmailSenderConfig.class),
                mock(PartyNameAddressFormatter.class),
                serviceHelper,
                mock(WatermillConfig.class),
                mock(WatermillService.class),
                outboundEmailService
        );

        // Mock booking and its dependencies
        Booking booking = mock(Booking.class);
        BookingDetail bookingDetail = mock(BookingDetail.class);
        Contract contract = mock(Contract.class);
        EnrichedAttributes enrichedAttributes = mock(EnrichedAttributes.class);
        TransactionParty partyWithNumericId = mock(TransactionParty.class);
        MetaData metaData = new MetaData();
        Event event = mock(Event.class);

        List<BookingDetail> details = new ArrayList<>();
        details.add(bookingDetail);
        List<TransactionParty> parties = new ArrayList<>();
        when(partyWithNumericId.getPartyRole()).thenReturn(PartyRole.Shipper.name());
        when(partyWithNumericId.getPartyId()).thenReturn("99999");
        parties.add(partyWithNumericId);

        when(booking.getDetails()).thenReturn(details);
        when(booking.calcAllHeaderPartiesFromEnrichedAttributes()).thenReturn(parties);
        when(booking.getChannel()).thenReturn(Channel.EDI);
        when(booking.calcState()).thenReturn(BookingState.REQUEST);
        when(booking.getInttraReferenceNumber()).thenReturn("TEST123");
        when(bookingDetail.getEnrichedAttributes()).thenReturn(enrichedAttributes);
        when(bookingDetail.getPayload()).thenReturn(contract);
        when(bookingDetail.getSequenceNumber()).thenReturn("1");
        when(contract.getInttraReference()).thenReturn("TEST123");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(TransactionParty.builder().partyINTTRACompanyId("12345").build())));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);
        when(serviceHelper.isValuePackActive(any(), eq("IONVB"))).thenReturn(false);
        when(serviceHelper.isSendLegalTerms(any(), eq(99999), eq(false))).thenReturn(false);
        when(subscriptionService.getSubscriptions(99999)).thenReturn(Collections.emptyList());
        when(eventLogger.logStartRunEvent(any(), anyString())).thenReturn(event);

        // Act
        service.process(booking, metaData, null, null);

        // Assert - verify isSendLegalTerms was called with correct parameters
        verify(serviceHelper, times(1)).isSendLegalTerms(any(), eq(99999), eq(false));
    }

   
}