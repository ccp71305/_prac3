package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingEventHandler;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.contract.service.ContractService;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class BookingRequestPostProcessor implements BookingEventHandler {
    private final AllocationService allocationService;
    private final ContractService contractService;
    private final BookingNoticeDao bookingNoticeDao;
    private final BookingEventsAttacher bookingEventsAttacher;
    private final Clock clock;

    @Inject
    BookingRequestPostProcessor(AllocationService allocationService,
                                BookingNoticeDao bookingNoticeDao,
                                BookingEventsAttacher bookingEventsAttacher,
                                ContractService contractService,
                                BookingEventsAttacher bookingEventsAttacher1,
                                Clock clock) {
        this.allocationService = allocationService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.contractService = contractService;
        this.bookingEventsAttacher = bookingEventsAttacher1;
        this.clock = clock;
    }

    @Override
    public void onTerminated(BookingEvent.Terminated terminated) {
        //release all matched
    }

    @Override
    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        allocationService.onAllocationMatched(allocationMatched);
    }

    @Override
    public void onInttraConfirmed(BookingEvent.InttraConfirmed confirmed) {
        //release all, select one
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
    }

    @Override
    public void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {

    }

    @Override
    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        allocationService.onAllocationMatchConfirmed(allocationMatchConfirmed);
        contractService.onAllocationMatchConfirmed(allocationMatchConfirmed);
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {

    }
}
