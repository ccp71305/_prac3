package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.service.ContainerCalculator;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Slf4j
public class INTTRAConfirmBookingProcessingRule extends AbstractBookingProcessingRule {
    private final ContainerCalculator containerCalculator;
    private final ViewRecovery viewRecovery;
    private final Clock clock;

    @Inject
    public INTTRAConfirmBookingProcessingRule(ContainerCalculator containerCalculator, ViewRecovery viewRecovery, Clock clock) {
        this.containerCalculator = containerCalculator;
        this.viewRecovery = viewRecovery;
        this.clock = clock;
    }

    public Optional<BookingEvent> applyToRequest(TenantContext tenantContext, BookingNotice request, List<BookingNotice> bookingNotices) {
        Optional<BookingNotice> latestConfirm = bookingNotices.stream()
                .filter(BookingState::isINTTRASource)
                .filter(BookingState::isConfirm)
                .filter(bookingNotice -> viewRecovery.recover(bookingNotice, BookingNoticeView::new).isValid())
                .max(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
        if (latestConfirm.isPresent()) {
            BookingNotice inttraConfirm = latestConfirm.get();
            List<Container> containers = inttraConfirm.getContainers();
            List<Integer> containerTeus = containerCalculator.getTeuQuantities(containers);

            int totalTeu = containerCalculator.getTotalTeuQuantity(containers);
            BookingEvent.InttraConfirmed event = BookingEvent.InttraConfirmed.builder()
                    .tenantContext(tenantContext)
                    .parentBookingRequestId(request.getUniqueId())
                    .sourceBookingNoticeId(inttraConfirm.getUniqueId())
                    .bookedTeuQuantity(totalTeu)
                    .containerTeus(containerTeus)
                    .containers(inttraConfirm.getContainers())
                    .created(LocalDateTime.now(clock))
                    .build();
            return Optional.of(event);
        }
        return visitNextRuleIfPresent(tenantContext, request, bookingNotices);
    }
}
