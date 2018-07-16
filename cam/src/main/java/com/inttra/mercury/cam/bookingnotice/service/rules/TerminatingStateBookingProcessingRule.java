package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Singleton
public class TerminatingStateBookingProcessingRule extends AbstractBookingProcessingRule {
    private final Clock clock;
    private final ViewRecovery viewRecovery;

    @Inject
    public TerminatingStateBookingProcessingRule(Clock clock, ViewRecovery viewRecovery) {
        this.clock = clock;
        this.viewRecovery = viewRecovery;
    }

    @Override
    public Optional<BookingEvent> applyToRequest(TenantContext tenantContext, BookingNotice request, List<BookingNotice> bookingNotices) {
        BookingNoticeView view = viewRecovery.recover(request, BookingNoticeView::new);
        if (!view.isTerminated() && view.isValid()) {
            Optional<BookingNotice> terminatingStateOptional = bookingNotices.stream()
                    .filter(BookingState::isTerminatingState)
                    .filter(bookingNotice -> viewRecovery.recover(bookingNotice, BookingNoticeView::new).isValid())
                    .findFirst();

            if (terminatingStateOptional.isPresent()) {
                BookingNotice terminatingState = terminatingStateOptional.get();
                BookingEvent.Terminated terminated = BookingEvent.Terminated.builder()
                        .tenantContext(tenantContext)
                        .parentBookingRequestId(request.getUniqueId())
                        .sourceBookingNoticeId(terminatingState.getUniqueId())
                        .terminationType(BookingState.getByCode(terminatingState.getState()))
                        .created(LocalDateTime.now(clock))
                        .build();
                return Optional.of(terminated);
            }
            return visitNextRuleIfPresent(tenantContext, request, bookingNotices);
        }
        return Optional.empty();
    }
}
