package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.redshift.model.BookingState;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Singleton
public class TerminatingStateBookingProcessingRule implements BookingProcessingRule {
    private final Clock clock;

    @Inject
    public TerminatingStateBookingProcessingRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Optional<BookingEvent> applyToRequest(TenantContext tenantContext, BookingNotice request, List<BookingNotice> bookingNotices) {
        if (!request.recover().isTerminated()) {
            Optional<BookingNotice> terminatingStateOptional = bookingNotices.stream()
                    .filter(BookingNotice::isValid)
                    .filter(BookingState::isTerminatingState)
                    .findFirst();

            if (terminatingStateOptional.isPresent()) {
                BookingNotice terminatingState = terminatingStateOptional.get();
                BookingEvent.Terminated terminated = BookingEvent.Terminated.builder()
                        .globalParticipantId(tenantContext.getGlobalParticipantId())
                        .parentBookingRequestId(request.getUniqueId())
                        .sourceBookingNoticeId(terminatingState.getUniqueId())
                        .created(LocalDateTime.now(clock))
                        .build();
                return Optional.of(terminated);
            }
        }
        return Optional.empty();
    }
}
