package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.service.ContainerCalculator;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.redshift.model.BookingState;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Slf4j
public class INTTRAConfirmBookingProcessingRule implements BookingProcessingRule {
    private final ContainerCalculator containerCalculator;
    private final Clock clock;

    @Inject
    public INTTRAConfirmBookingProcessingRule(ContainerCalculator containerCalculator, Clock clock) {
        this.containerCalculator = containerCalculator;
        this.clock = clock;
    }

    public Optional<BookingEvent> applyToRequest(TenantContext tenantContext, BookingNotice request, List<BookingNotice> bookingNotices) {
        Optional<BookingNotice> latestConfirm = bookingNotices.stream()
                .filter(BookingNotice::isValid)
                .filter(BookingState::isINTTRASource)
                .filter(BookingState::isConfirm)
                .max(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
        if (latestConfirm.isPresent() && !request.recover().isTerminated()) {
            BookingNotice inttraConfirm = latestConfirm.get();
            List<Container> containers = inttraConfirm.getContainers();
            List<Integer> containerTeus = containerCalculator.getTeuQuantities(containers);

            int totalTeu = containerCalculator.getTotalTeuQuantity(containers);
            BookingEvent.InttraConfirmed event = BookingEvent.InttraConfirmed.builder()
                    .globalParticipantId(tenantContext.getGlobalParticipantId())
                    .parentBookingRequestId(request.getUniqueId())
                    .sourceBookingNoticeId(inttraConfirm.getUniqueId())
                    .bookedTeuQuantity(totalTeu)
                    .containerTeus(containerTeus)
                    .containers(inttraConfirm.getContainers())
                    .created(LocalDateTime.now(clock))
                    .build();
            return Optional.of(event);
        }
        return Optional.empty();
    }
}
