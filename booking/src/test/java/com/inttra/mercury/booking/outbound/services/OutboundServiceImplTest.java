package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.networkservices.format.FormatService;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.booking.networkservices.webhook.WebHookService;
import com.inttra.mercury.booking.outbound.custom.CustomizationHandler;
import com.inttra.mercury.booking.outbound.diffGenerator.DiffGenerator;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.module.EmailSenderConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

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
                mock(DiffGenerator.class),
                mock(WebHookService.class),
                mock(IntegrationProfileFormatService.class),
                mock(BookingConfig.class),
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

   
}