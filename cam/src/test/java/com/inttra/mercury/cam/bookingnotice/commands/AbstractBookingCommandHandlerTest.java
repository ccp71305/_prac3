package com.inttra.mercury.cam.bookingnotice.commands;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.service.WithEventualConsistencyRetry;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class AbstractBookingCommandHandlerTest {

    public static final String BOOKING_NOTICE_ID = "BNID";
    public static final int GLOBAL_PARTICIPANT_ID = 100;
    public static final TenantContext TENANT_CONTEXT = TenantContext.builder()
            .globalParticipantId(GLOBAL_PARTICIPANT_ID)
            .build();

    @Test
    public void shouldRetryOnConditionalCheckFailed() {
        //given
        BookingNoticeService service = mock(BookingNoticeService.class);
        ViewRecovery viewRecovery = mock(ViewRecovery.class);
        BookingEventsAttacher bookingEventsAttacher = mock(BookingEventsAttacher.class);
        given(service.findById(TENANT_CONTEXT, BOOKING_NOTICE_ID)).willReturn(Optional.of(BookingNotice.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .uniqueId(BOOKING_NOTICE_ID)
                .build()));
        AbstractBookingCommandHandler<BookingCommand.Validate> bookingCommandHandler = new AbstractBookingCommandHandler<BookingCommand.Validate>(service, viewRecovery, bookingEventsAttacher) {

            @Override
            protected List<BookingEvent> handleCommand(BookingNotice bookingNotice, BookingNoticeView bookingNoticeView, BookingCommand.Validate command) {
                throw new ConditionalCheckFailedException("Failed.");
            }
        };

        //when/then
        assertThatThrownBy(() -> bookingCommandHandler.handle(BookingCommand.Validate.builder()
                .tenantContext(TENANT_CONTEXT)
                .bookingNoticeId(BOOKING_NOTICE_ID)
                .build()))
                .isInstanceOf(WithEventualConsistencyRetry.EventualConsistencyRetryerException.class);
    }
}
