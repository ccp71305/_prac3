package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;
import com.inttra.mercury.cam.bookingnotice.service.ContainerCalculator;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ExternalConfirmAmendBookingProcessingRule extends AbstractBookingProcessingRule {
    private final ViewRecovery viewRecovery;
    private final ContainerCalculator containerCalculator;
    private final Clock clock;

    @Inject
    public ExternalConfirmAmendBookingProcessingRule(ViewRecovery viewRecovery,
                                                     ContainerCalculator containerCalculator,
                                                     Clock clock) {
        this.viewRecovery = viewRecovery;
        this.containerCalculator = containerCalculator;
        this.clock = clock;
    }

    @Override
    public Optional<BookingEvent> applyToRequest(TenantContext tenantContext, BookingNotice request, List<BookingNotice> bookingNotices) {
        BookingNoticeView requestView = viewRecovery.recover(request, BookingNoticeView::new);

        Optional<BookingNotice> bookingNoticeConfirmOpt = bookingNotices.stream()
                .filter(BookingState::isExternalSource)
                .filter(BookingState::isConfirm)
                .filter(bookingNotice -> viewRecovery.recover(bookingNotice, BookingNoticeView::new).isValid())
                .max(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));

        if (bookingNoticeConfirmOpt.isPresent()) {
            BookingNotice bookingNoticeConfirm = bookingNoticeConfirmOpt.get();
            Optional<BookingNotice> amend = bookingNotices.stream()
                    .filter(BookingState::isExternalSource)
                    .filter(BookingState::isAmend)
                    .filter(bookingNotice -> viewRecovery.recover(bookingNotice, BookingNoticeView::new).isValid())
                    .filter(bookingNoticeAmend -> (bookingNoticeAmend.getCreatedDateTimeUTC().isBefore(bookingNoticeConfirm.getCreatedDateTimeUTC()) ||
                            bookingNoticeAmend.getCreatedDateTimeUTC().isEqual(bookingNoticeConfirm.getCreatedDateTimeUTC())))
                    .max(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));

            if (amend.isPresent()) {
                BookingNotice bookingNoticeAmend = amend.get();

                // do not create AmendConfirmed if the amend was applied before.
                if (Objects.equals(bookingNoticeAmend.getUniqueId(), requestView.getLatestConfirmedAmendId())) {
                    return Optional.empty();
                }

                List<Integer> teuQuantities = containerCalculator.getTeuQuantities(bookingNoticeAmend.getContainers());
                int totalTeu = containerCalculator.getTotalTeuQuantity(bookingNoticeAmend.getContainers());
                BookingEvent.AmendConfirmed event = BookingEvent.AmendConfirmed.builder()
                        .tenantContext(tenantContext)
                        .parentBookingRequestId(request.getUniqueId())
                        .sourceBookingNoticeId(bookingNoticeAmend.getUniqueId())
                        .confirmBookingNoticeId(bookingNoticeConfirm.getUniqueId())
                        .bookedTeuQuantity(totalTeu)
                        .containers(bookingNoticeAmend.getContainers())
                        .containerTeus(teuQuantities)
                        .created(LocalDateTime.now(clock))
                        .build();
                return Optional.of(event);
            }
        }
        return visitNextRuleIfPresent(tenantContext, request, bookingNotices);
    }
}
