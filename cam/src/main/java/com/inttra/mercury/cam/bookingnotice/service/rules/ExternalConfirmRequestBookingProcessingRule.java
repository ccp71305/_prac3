package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.redshift.model.BookingState;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ExternalConfirmRequestBookingProcessingRule implements BookingProcessingRule {
    private final Clock clock;

    @Inject
    public ExternalConfirmRequestBookingProcessingRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Optional<BookingEvent> applyToRequest(TenantContext tenantContext, BookingNotice request, List<BookingNotice> relatedBookingNotices) {
        Optional<BookingNotice> confirm = relatedBookingNotices.stream()
                .filter(BookingNotice::isValid)
                .filter(BookingState::isExternalSource)
                .filter(BookingState::isConfirm)
                .findFirst();

        if (confirm.isPresent()) {
            BookingEvent.ExternallyConfirmed event = BookingEvent.ExternallyConfirmed.builder()
                    .globalParticipantId(tenantContext.getGlobalParticipantId())
                    .parentBookingRequestId(request.getUniqueId())
                    .sourceBookingNoticeId(confirm.get().getUniqueId())
                    .created(LocalDateTime.now(clock))
                    .build();
            return Optional.of(event);
        }
        return Optional.empty();
    }
}
