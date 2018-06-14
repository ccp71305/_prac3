package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsProcessor;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeFinder;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.redshift.model.BookingState;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Collections.singletonList;

@Slf4j
public class BookingNoticeMatcher {
    private final AllocationMatchingService allocationMatchingService;
    private final BookingProcessingService bookingProcessingService;
    private final SupplyMatcher supplyMatcher;
    private final BookingEventsAttacher bookingEventsAttacher;
    private final ContainerCalculator containerCalculator;
    private final Clock clock;
    private final BookingEventsProcessor bookingEventsProcessor;
    private final BookingNoticeFinder bookingNoticeFinder;

    @Inject
    public BookingNoticeMatcher(AllocationMatchingService allocationMatchingService,
                                BookingProcessingService bookingProcessingService,
                                SupplyMatcher supplyMatcher,
                                BookingEventsAttacher bookingEventsAttacher,
                                ContainerCalculator containerCalculator,
                                Clock clock, BookingEventsProcessor bookingEventsProcessor,
                                BookingNoticeFinder bookingNoticeFinder) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingProcessingService = bookingProcessingService;
        this.supplyMatcher = supplyMatcher;
        this.bookingEventsAttacher = bookingEventsAttacher;
        this.containerCalculator = containerCalculator;
        this.clock = clock;
        this.bookingEventsProcessor = bookingEventsProcessor;
        this.bookingNoticeFinder = bookingNoticeFinder;
    }

    public void matchAll(TenantContext tenantContext, List<BookingNotice> bookingNotices) {
        for (BookingNotice bookingNotice : bookingNotices) {
            match(tenantContext, bookingNotice);
        }
    }

    public void match(TenantContext tenantContext, BookingNotice bookingNotice) {
        if (BookingState.isRequest(bookingNotice) && BookingState.isExternalSource(bookingNotice)) {
            onExternalRequest(tenantContext, bookingNotice);
            processRequest(tenantContext, bookingNotice);
        } else if (BookingState.isTerminatingState(bookingNotice) || BookingState.isConfirm(bookingNotice)) {
            final Optional<BookingNotice> relatedBookingNoticeRequest =
                    bookingNoticeFinder.findRelatedBookingNoticeRequest(tenantContext, bookingNotice);
            relatedBookingNoticeRequest.ifPresent(bookingNoticeRequest -> processRequest(tenantContext, bookingNoticeRequest));
        }
    }

    private void processRequest(TenantContext tenantContext, BookingNotice bookingNotice) {
        final List<BookingNotice> relatedBookingNotices =
                bookingNoticeFinder.findRelatedBookingNotices(tenantContext, bookingNotice);
        relatedBookingNotices.sort(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
        bookingProcessingService.getBookingProjection(tenantContext, bookingNotice, relatedBookingNotices).ifPresent(event -> {
            bookingEventsAttacher.attach(bookingNotice, singletonList(event));
            event.visit(bookingEventsProcessor);
        });
    }

    private void onExternalRequest(TenantContext tenantContext, BookingNotice bookingNoticeRequest) {
        List<AllocationContainerMatch> allocationContainerMatches = allocationMatchingService.matchAllocationsWithBookingNoticeRequest(bookingNoticeRequest);

        if (!allocationContainerMatches.isEmpty()) {
            List<BookingEvent.AllocationMatched> allocationsMatches = allocationContainerMatches.stream()
                    .map(match -> BookingEvent.AllocationMatched.builder()
                            .tenantContext(tenantContext)
                            .parentBookingRequestId(bookingNoticeRequest.getUniqueId())
                            .sourceBookingNoticeId(bookingNoticeRequest.getUniqueId())
                            .uniqueMatchId(UUID.randomUUID().toString())
                            .freightForwarderReference(bookingNoticeRequest.getFreightForwarderReference())
                            .allocationId(match.getAllocation().getAllocationId())
                            .allocationTeuQuantity(match.getAllocation().getQuantity())
                            .supplyId(match.getAllocation().getSupplyId())
                            .forecastId(match.getAllocation().getForecastId())
                            .contractId(match.getSupply().getDetails().getContractId())
                            .container(match.getBookingContainer())
                            .containerType(match.getBookingContainerType())
                            .bookedTeuQuantity(TeuUtil.calculateRoundedUpTeu(match.getBookingContainerType(), match.getBookingContainer().getCount()))
                            .created(LocalDateTime.now(clock))
                            .build())
                    .collect(Collectors.toList());
            bookingEventsAttacher.attach(bookingNoticeRequest, allocationsMatches);
            allocationsMatches.forEach(event -> event.visit(bookingEventsProcessor));
        } else {
            Optional<Supply> bestMatchSupply = supplyMatcher.getBestMatchSupply(tenantContext.getCompanyId(), bookingNoticeRequest);
            bestMatchSupply.ifPresent(supply -> {
                BookingEvent.SupplyMatched supplyMatched = BookingEvent.SupplyMatched.builder()
                        .tenantContext(tenantContext)
                        .parentBookingRequestId(bookingNoticeRequest.getUniqueId())
                        .sourceBookingNoticeId(bookingNoticeRequest.getUniqueId())
                        .bookedTeuQuantity(containerCalculator.getTotalTeuQuantity(bookingNoticeRequest.getContainers()))
                        .supplyId(supply.getUniqueId())
                        .freightForwarderReference(bookingNoticeRequest.getFreightForwarderReference())
                        .contractId(supply.getDetails().getContractId())
                        .created(LocalDateTime.now(clock))
                        .build();
                bookingEventsAttacher.attach(bookingNoticeRequest, singletonList(supplyMatched));
                supplyMatched.visit(bookingEventsProcessor);
            });
        }
    }
}
