package com.inttra.mercury.cam.bookingnotice.commands;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.mappers.AllocationMatchedToConfirmedMapper;
import com.inttra.mercury.cam.bookingnotice.mappers.AllocationMatchedToReleasedMapper;
import com.inttra.mercury.cam.bookingnotice.mappers.SupplyMatchedToConfirmedMapper;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.bookingnotice.service.AllocationContainerMatch;
import com.inttra.mercury.cam.bookingnotice.service.AllocationMatchingService;
import com.inttra.mercury.cam.bookingnotice.service.AllocationSearchCriteriaBuilder;
import com.inttra.mercury.cam.bookingnotice.service.UnableToCreateSearchCriteriaException;
import com.inttra.mercury.cam.core.IdFactory;
import com.inttra.mercury.cam.core.TeuUtil;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Collections.singletonList;

@Slf4j
@Singleton
public class AllocationMatchCommandHandler extends AbstractBookingCommandHandler<BookingCommand.MatchAllocations> {
    public static final String NO_MATCH_MESSAGE = "No matches to predicate";
    private final AllocationMatchingService allocationMatchingService;
    private final AllocationSearchCriteriaBuilder allocationSearchCriteriaBuilder;
    private final IdFactory idFactory;
    private final Clock clock;

    @Inject
    public AllocationMatchCommandHandler(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery,
                                         BookingEventsAttacher bookingEventsAttacher,
                                         AllocationMatchingService allocationMatchingService,
                                         AllocationSearchCriteriaBuilder allocationSearchCriteriaBuilder,
                                         IdFactory idFactory, Clock clock) {
        super(bookingNoticeService, viewRecovery, bookingEventsAttacher);
        this.allocationMatchingService = allocationMatchingService;
        this.allocationSearchCriteriaBuilder = allocationSearchCriteriaBuilder;
        this.idFactory = idFactory;
        this.clock = clock;
    }

    @Override
    protected List<BookingEvent> handleCommand(BookingNotice bookingNotice, BookingNoticeView bookingNoticeView, BookingCommand.MatchAllocations command) {

        try {
            AllocationSearchCriteria searchCriteria = allocationSearchCriteriaBuilder.createFromBookingNoticeHeader(bookingNotice);
            log.info("Allocation Matching by Request Params -> FFRef : {} -> {}", bookingNotice.getFreightForwarderReference(), searchCriteria);

            BookingEvent.AllocationMatchPredicateResolved predicateResolved = BookingEvent.AllocationMatchPredicateResolved.builder()
                    .parentBookingRequestId(bookingNotice.getUniqueId())
                    .sourceBookingNoticeId(bookingNotice.getUniqueId())
                    .created(LocalDateTime.now(clock))
                    .tenantContext(command.getTenantContext())
                    .allocationSearchCriteria(searchCriteria)
                    .build();

            List<AllocationContainerMatch> allocationContainerMatches = allocationMatchingService.matchAllocation(searchCriteria, bookingNotice);
            List<BookingEvent> allocationMatchEvents = getAllocationMatches(bookingNotice, command, allocationContainerMatches);

            return ImmutableList.<BookingEvent>builder()
                    .add(predicateResolved)
                    .addAll(allocationMatchEvents)
                    .build();
        } catch (UnableToCreateSearchCriteriaException e) {
            log.error(e.getMessage());
            return noAllocationsMatched(command, e.getMessage());
        }
    }

    private List<BookingEvent> getAllocationMatches(BookingNotice bookingNotice, BookingCommand.MatchAllocations command, List<AllocationContainerMatch> allocationContainerMatches) {
        if (!allocationContainerMatches.isEmpty()) {
           return allocationContainerMatches.stream()
                    .map(match -> mapToAllocationMatched(match, bookingNotice, command))
                    .collect(Collectors.toList());

        } else {
            return noAllocationsMatched(command, NO_MATCH_MESSAGE);
        }
    }

    private BookingEvent.AllocationMatched mapToAllocationMatched(AllocationContainerMatch match, BookingNotice bookingNotice, BookingCommand.MatchAllocations command) {
        return BookingEvent.AllocationMatched.builder()
                .tenantContext(command.getTenantContext())
                .parentBookingRequestId(command.getBookingNoticeId())
                .sourceBookingNoticeId(command.getBookingNoticeId())
                .uniqueMatchId(idFactory.get())
                .freightForwarderReference(bookingNotice.getFreightForwarderReference())
                .allocationId(match.getAllocation().getAllocationId())
                .allocationTeuQuantity(match.getAllocation().getQuantity())
                .supplyId(match.getAllocation().getSupplyId())
                .forecastId(match.getAllocation().getForecastId())
                .contractId(match.getSupply().getDetails().getContractId())
                .container(match.getBookingContainer())
                .containerType(match.getBookingContainerType())
                .bookedTeuQuantity(TeuUtil.calculateRoundedUpTeu(match.getBookingContainerType(), match.getBookingContainer().getCount()))
                .created(LocalDateTime.now(clock))
                .build();
    }

    private List<BookingEvent> noAllocationsMatched(BookingCommand.MatchAllocations command, String reason) {
        BookingEvent.NoAllocationsMatched noAllocationsMatched = BookingEvent.NoAllocationsMatched.builder()
                .tenantContext(command.getTenantContext())
                .parentBookingRequestId(command.getBookingNoticeId())
                .sourceBookingNoticeId(command.getBookingNoticeId())
                .reason(reason)
                .created(LocalDateTime.now(clock))
                .build();
        return singletonList(noAllocationsMatched);
    }
}
