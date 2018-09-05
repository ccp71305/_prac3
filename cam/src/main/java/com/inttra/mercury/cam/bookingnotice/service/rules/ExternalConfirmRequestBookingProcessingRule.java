package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ExternalConfirmRequestBookingProcessingRule extends AbstractBookingProcessingRule {
    private final ViewRecovery viewRecovery;
    private final Clock clock;

    @Inject
    public ExternalConfirmRequestBookingProcessingRule(ViewRecovery viewRecovery, Clock clock) {
        this.viewRecovery = viewRecovery;
        this.clock = clock;
    }

    @Override
    public Optional<BookingEvent> applyToRequest(TenantContext tenantContext, BookingNotice request, List<BookingNotice> relatedBookingNotices) {
        BookingNoticeView bookingNoticeView = viewRecovery.recover(request, BookingNoticeView::new);
        if (bookingNoticeView.isExternallyConfirmed()) {
            return visitNextRuleIfPresent(tenantContext, request, relatedBookingNotices);
        }

        Optional<BookingNotice> confirm = relatedBookingNotices.stream()
                .filter(BookingState::isExternalSource)
                .filter(BookingState::isConfirm)
                .filter(bookingNotice -> viewRecovery.recover(bookingNotice, BookingNoticeView::new).isValid())
                .findFirst();

        if (confirm.isPresent()) {
            BookingEvent.ExternallyConfirmed event = BookingEvent.ExternallyConfirmed.builder()
                    .tenantContext(tenantContext)
                    .parentBookingRequestId(request.getUniqueId())
                    .sourceBookingNoticeId(confirm.get().getUniqueId())
                    .created(LocalDateTime.now(clock))
                    .build();
            return Optional.of(event);
        }
        return visitNextRuleIfPresent(tenantContext, request, relatedBookingNotices);
    }
}
