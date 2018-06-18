package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.bookingnotice.service.ContainerCalculator;
import com.inttra.mercury.cam.bookingnotice.service.SupplyMatchPredicate;
import com.inttra.mercury.cam.bookingnotice.service.SupplyMatcher;
import com.inttra.mercury.cam.bookingnotice.service.UnableToMatchSupplyException;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class SupplyMatchCommandHandler extends AbstractBookingCommandHandler<BookingCommand.MatchSupply> {
    public static final String NO_SUPPLY_MATCHES = "No supply matches found.";
    private final SupplyMatcher supplyMatcher;
    private final ContainerCalculator containerCalculator;
    private final Clock clock;

    @Inject
    public SupplyMatchCommandHandler(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery, BookingEventsAttacher bookingEventsAttacher,
                                     SupplyMatcher supplyMatcher, ContainerCalculator containerCalculator, Clock clock) {
        super(bookingNoticeService, viewRecovery, bookingEventsAttacher);
        this.supplyMatcher = supplyMatcher;
        this.containerCalculator = containerCalculator;
        this.clock = clock;
    }

    @Override
    protected List<BookingEvent> handleCommand(BookingNotice bookingNotice, BookingNoticeView bookingNoticeView, BookingCommand.MatchSupply command) {
        TenantContext tenantContext = command.getTenantContext();

        try {
            SupplyMatchPredicate matchPredicate = supplyMatcher.getMatchPredicate(bookingNotice);
            BookingEvent.SupplyMatchPredicateResolved matchPredicateResolved = BookingEvent.SupplyMatchPredicateResolved.builder()
                    .tenantContext(tenantContext)
                    .parentBookingRequestId(bookingNotice.getUniqueId())
                    .sourceBookingNoticeId(bookingNotice.getUniqueId())
                    .supplyMatchPredicate(matchPredicate)
                    .created(LocalDateTime.now(clock))
                    .build();

            Optional<Supply> supplyOptional = supplyMatcher.findSupply(tenantContext.getCompanyId(), bookingNotice, matchPredicate);
            if (supplyOptional.isPresent()) {
                Supply supply = supplyOptional.get();
                log.info("Found best match supply ffRef {} -> {}", bookingNotice.getFreightForwarderReference(), supply);

                BookingEvent.SupplyMatched supplyMatched = BookingEvent.SupplyMatched.builder()
                        .tenantContext(tenantContext)
                        .parentBookingRequestId(bookingNotice.getUniqueId())
                        .sourceBookingNoticeId(bookingNotice.getUniqueId())
                        .bookedTeuQuantity(containerCalculator.getTotalTeuQuantity(bookingNotice.getContainers()))
                        .supplyId(supply.getUniqueId())
                        .freightForwarderReference(bookingNotice.getFreightForwarderReference())
                        .contractId(supply.getDetails().getContractId())
                        .created(LocalDateTime.now(clock))
                        .build();
                return Arrays.asList(matchPredicateResolved, supplyMatched);
            } else {
                BookingEvent noSuppliesMatched = noSuppliesMatched(bookingNotice, tenantContext, NO_SUPPLY_MATCHES);
                return Arrays.asList(matchPredicateResolved, noSuppliesMatched);
            }
        } catch (UnableToMatchSupplyException e) {
            log.error("Unable to match a supply, ffRef -> " + bookingNotice.getFreightForwarderReference(), e);
            return Collections.singletonList(noSuppliesMatched(bookingNotice, tenantContext, e.getMessage()));
        }
    }

    private BookingEvent noSuppliesMatched(BookingNotice bookingNotice, TenantContext tenantContext, String reason) {
        return BookingEvent.NoSupplyMatched.builder()
                .tenantContext(tenantContext)
                .parentBookingRequestId(bookingNotice.getUniqueId())
                .sourceBookingNoticeId(bookingNotice.getUniqueId())
                .reason(reason)
                .created(LocalDateTime.now(clock))
                .build();
    }
}
