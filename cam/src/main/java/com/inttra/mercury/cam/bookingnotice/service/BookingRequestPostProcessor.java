package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingEventHandler;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.supply.service.SupplyService;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class BookingRequestPostProcessor implements BookingEventHandler {
    private final AllocationService allocationService;
    private final ContractService contractService;
    private final SupplyService supplyService;
    private final BookingNoticeDao bookingNoticeDao;
    private final BookingEventsAttacher bookingEventsAttacher;
    private final Clock clock;

    @Inject
    BookingRequestPostProcessor(AllocationService allocationService,
                                BookingNoticeDao bookingNoticeDao,
                                ContractService contractService,
                                BookingEventsAttacher bookingEventsAttacher,
                                SupplyService supplyService,
                                Clock clock) {
        this.allocationService = allocationService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.contractService = contractService;
        this.bookingEventsAttacher = bookingEventsAttacher;
        this.supplyService = supplyService;
        this.clock = clock;
    }

    @Override
    public void onTerminated(BookingEvent.Terminated terminated) {
        //release all matched
        Optional<BookingNotice> optionalBookingNotice = bookingNoticeDao.findOne(terminated.getParentBookingRequestId());
        if (optionalBookingNotice.isPresent()) {
            BookingNotice bookingNoticeRequest = optionalBookingNotice.get();

            List<BookingEvent.AllocationMatched> allocationMatches = bookingNoticeRequest.recover().getAllocationMatches();

            List<BookingEvent.AllocationMatchReleased> allocationMatchReleases = allocationMatches.stream()
                    .map(allocationMatched -> BookingEvent.AllocationMatchReleased.builder()
                            .tenantContext(allocationMatched.getTenantContext())
                            .uniqueMatchId(allocationMatched.getUniqueMatchId())
                            .freightForwarderReference(allocationMatched.getFreightForwarderReference())
                            .allocationId(allocationMatched.getAllocationId())
                            .supplyId(allocationMatched.getSupplyId())
                            .forecastId(allocationMatched.getForecastId())
                            .parentBookingRequestId(allocationMatched.getParentBookingRequestId())
                            .sourceBookingNoticeId(allocationMatched.getSourceBookingNoticeId())
                            .created(LocalDateTime.now(clock))
                            .build())
                    .collect(Collectors.toList());
            bookingEventsAttacher.attach(this, bookingNoticeRequest.getUniqueId(), allocationMatchReleases);
        }
    }

    @Override
    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        allocationService.onAllocationMatched(allocationMatched);
    }

    @Override
    public void onInttraConfirmed(BookingEvent.InttraConfirmed inttraConfirmed) {
        //release all, select one
        Optional<BookingNotice> optionalBookingNotice = bookingNoticeDao.findOne(inttraConfirmed.getParentBookingRequestId());
        optionalBookingNotice.ifPresent(bookingNotice ->
                confirmOneReleaseRest(bookingNotice, inttraConfirmed.getBookedTeuQuantity(), inttraConfirmed.getSourceBookingNoticeId()));
    }

    @Override
    public void onExternallyConfirmed(BookingEvent.ExternallyConfirmed confirmed) {
        //update all matched
        Optional<BookingNotice> optionalBookingNotice = bookingNoticeDao.findOne(confirmed.getParentBookingRequestId());
        if (optionalBookingNotice.isPresent()) {
            BookingNotice bookingNoticeRequest = optionalBookingNotice.get();
            List<BookingEvent.AllocationMatched> allocationMatches = bookingNoticeRequest.recover().getAllocationMatches();
            List<BookingEvent.AllocationMatchConfirmed> allocationMatchConfirms = allocationMatches.stream()
                    .map(allocationMatched -> BookingEvent.AllocationMatchConfirmed.builder()
                            .tenantContext(allocationMatched.getTenantContext())
                            .uniqueMatchId(allocationMatched.getUniqueMatchId())
                            .freightForwarderReference(allocationMatched.getFreightForwarderReference())
                            .allocationId(allocationMatched.getAllocationId())
                            .supplyId(allocationMatched.getSupplyId())
                            .forecastId(allocationMatched.getForecastId())
                            .contractId(allocationMatched.getContractId())
                            .bookedTeuQuantity(allocationMatched.getBookedTeuQuantity())
                            .parentBookingRequestId(allocationMatched.getParentBookingRequestId())
                            .sourceBookingNoticeId(allocationMatched.getSourceBookingNoticeId())
                            .created(LocalDateTime.now(clock))
                            .build())
                    .collect(Collectors.toList());
            bookingEventsAttacher.attach(this, bookingNoticeRequest.getUniqueId(), allocationMatchConfirms);
        }
    }

    @Override
    public void onAmendConfirmed(BookingEvent.AmendConfirmed amendConfirmed) {
        //release all, select one
        Optional<BookingNotice> optionalBookingNotice = bookingNoticeDao.findOne(amendConfirmed.getParentBookingRequestId());
        optionalBookingNotice.ifPresent(bookingNotice ->
                confirmOneReleaseRest(bookingNotice, amendConfirmed.getBookedTeuQuantity(), amendConfirmed.getSourceBookingNoticeId()));
    }

    @Override
    public void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
        supplyService.onSupplyMatched(supplyMatched);
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        supplyService.onSupplyMatchConfirmed(supplyMatchConfirmed);
    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        supplyService.onSupplyMatchReleased(supplyMatchReleased);
    }

    @Override
    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        allocationService.onAllocationMatchConfirmed(allocationMatchConfirmed);
        contractService.onAllocationMatchConfirmed(allocationMatchConfirmed);
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        allocationService.onAllocationMatchReleased(allocationMatchReleased);
    }

    private void confirmOneReleaseRest(BookingNotice bookingNoticeRequest, int bookedTeuQuantity, String sourceBookingNoticeId) {
        List<BookingEvent.AllocationMatched> allocationMatches = bookingNoticeRequest.recover().getAllocationMatches();
        Optional<BookingEvent.AllocationMatched> amendmentMatch = allocationMatches.stream()
                .max(Comparator.comparingInt(BookingEvent.AllocationMatched::getAllocationTeuQuantity));
        amendmentMatch.ifPresent(match -> {
            BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed = BookingEvent.AllocationMatchConfirmed.builder()
                    .tenantContext(match.getTenantContext())
                    .uniqueMatchId(match.getUniqueMatchId())
                    .parentBookingRequestId(bookingNoticeRequest.getUniqueId())
                    .freightForwarderReference(match.getFreightForwarderReference())
                    .uniqueMatchId(match.getUniqueMatchId())
                    .forecastId(match.getForecastId())
                    .contractId(match.getContractId())
                    .supplyId(match.getSupplyId())
                    .allocationId(match.getAllocationId())
                    .bookedTeuQuantity(bookedTeuQuantity)
                    .sourceBookingNoticeId(sourceBookingNoticeId)
                    .created(LocalDateTime.now(clock))
                    .build();
            bookingEventsAttacher.attach(this, bookingNoticeRequest.getUniqueId(), Collections.singletonList(allocationMatchConfirmed));
            List<BookingEvent.AllocationMatchReleased> allocationMatchReleases = allocationMatches.stream()
                    .filter(matched -> !matched.getUniqueMatchId().equals(allocationMatchConfirmed.getUniqueMatchId()))
                    .map(allocationMatched -> BookingEvent.AllocationMatchReleased.builder()
                            .tenantContext(allocationMatched.getTenantContext())
                            .uniqueMatchId(allocationMatched.getUniqueMatchId())
                            .freightForwarderReference(allocationMatched.getFreightForwarderReference())
                            .allocationId(allocationMatched.getAllocationId())
                            .supplyId(allocationMatched.getSupplyId())
                            .forecastId(allocationMatched.getForecastId())
                            .parentBookingRequestId(allocationMatched.getParentBookingRequestId())
                            .sourceBookingNoticeId(allocationMatched.getSourceBookingNoticeId())
                            .created(LocalDateTime.now(clock))
                            .build())
                    .collect(Collectors.toList());
            bookingEventsAttacher.attach(this, bookingNoticeRequest.getUniqueId(), allocationMatchReleases);
        });
    }
}
