package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Slf4j
public class AllocationMatchingService {
    private final AllocationService allocationService;
    private final AllocationCriteriaBuilder allocationMatchingHelper;
    private final ForecastService forecastService;

    @Inject
    public AllocationMatchingService(AllocationService allocationService,
                                     AllocationCriteriaBuilder allocationCriteriaBuilder,
                                     ForecastService forecastService) {
        this.allocationService = allocationService;
        this.allocationMatchingHelper = allocationCriteriaBuilder;
        this.forecastService = forecastService;
    }

    public Allocation matchAllocation(final InttraPrincipal inttraPrincipal, String bkIdentifiers) throws UnableToMatchAllocationException {
        return allocationService.findAllocations(inttraPrincipal, bkIdentifiers)
                .orElseThrow(() -> new UnableToMatchAllocationException("Unable to find allocation for given booking notice"));
    }

    public Allocation matchAllocation(BookingNotice bookingNotice) throws UnableToMatchAllocationException {
        return findMatch(bookingNotice)
                .orElseThrow(() -> new UnableToMatchAllocationException("Unable to find allocation for given booking notice"));
    }

    public void persist(InttraPrincipal inttraPrincipal, Allocation allocation, String inttraReference,
                        String freightForwarderRef, double bookingTeu) {
        allocation.setFFReferenceNumber(freightForwarderRef);
        allocation.setInttraReferenceNumber(inttraReference);
        allocation.setBookedTeu(bookingTeu);
        allocationService.updateAllocationsWithBookingInfo(allocation, inttraPrincipal);
    }

    private Optional<Allocation> findMatch(BookingNotice requestNotice) {
        AllocationSearchCriteria searchCriteria;
        try {
            searchCriteria = allocationMatchingHelper.prepareAllocationSearchCriteria(requestNotice);
            log.info("Allocation Matching by Request Params -> FFRef : {} -> {}",
                    requestNotice.getFreightForwarderReference(),
                    searchCriteria);
        } catch (UnableToCreateSearchCriteriaException e) {
            log.error(e.getMessage());
            return Optional.empty();
        }
        List<Allocation> allocations = allocationService.findAllocations(requestNotice.getFreightForwarderReference(), searchCriteria).stream()
                .filter(allocation -> Objects.isNull(allocation.getFFReferenceNumber()))
                .collect(toList());
        log.info("Allocations which are currently not allocated  -> FFRef : {} -> {}", allocations.size(), requestNotice.getFreightForwarderReference());
        Optional<Allocation> allocationsReducedByTeu = reduceAllocationChoicesByTeu(allocations, searchCriteria.getTeuQuantity());
        log.info("Allocations selected(true/false) after applying Teu rules  -> FFRef : {} -> {}", requestNotice.getFreightForwarderReference(), allocationsReducedByTeu.isPresent());
        return allocationsReducedByTeu;
    }

    private Optional<Allocation> reduceAllocationChoicesByTeu(List<Allocation> allocations, Integer teuQuantity) {
        List<Allocation> reducedAllocations = allocations.stream()
                .filter(a -> teuQuantity.equals(a.getQuantity()))
                .collect(toList());

        if (reducedAllocations.size() > 0) {
            return Optional.of(reducedAllocations.get(0));
        }

        return allocations.stream().filter(allocation -> allocation.getQuantity() > teuQuantity)
                .max(Comparator.comparingInt(Allocation::getQuantity));
    }

    public Map<String, Allocation> matchAllocations(InttraPrincipal inttraPrincipal,
                                                    List<BookingNotice> bookingNotices) {
        return bookingNotices
                .stream()
                .map(this::matchAllocationAndUpdateIdentifers)
                .filter(Objects::nonNull)
                .map(allocation -> persist(inttraPrincipal, allocation))
                .collect(Collectors.toMap(Allocation::getFFReferenceNumber, allocation -> allocation));
    }

    public Allocation persist(InttraPrincipal inttraPrincipal, Allocation allocation) {
        allocationService.updateAllocationsWithBookingInfo(allocation, inttraPrincipal);
        return allocation;
    }

    public Map<String, Allocation> matchAllocationsByIdentifier(
            InttraPrincipal inttraPrincipal, List<String> bkIdentifiers) {

        return bkIdentifiers
                .stream()
                .map(bkIdentifier -> matchAllocationAndUpdateIdentifers(inttraPrincipal, bkIdentifier))
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Allocation::getFFReferenceNumber,
                        allocation -> allocation));
    }

    private Allocation matchAllocationAndUpdateIdentifers(BookingNotice requestNotice) {
        Allocation allocation = null;
        try {
            allocation = matchAllocation(requestNotice);
            log.info("Booking Notice Request Matched Allocation -> FFRef : {} , ForecastId :{} , AllocationId :{}",
                    requestNotice.getFreightForwarderReference(), allocation.getForecastId(), allocation.getAllocationId());
            allocation.setFFReferenceNumber(requestNotice.getFreightForwarderReference());
            allocation.setInttraReferenceNumber(requestNotice.getInttraReference());
        } catch (UnableToMatchAllocationException e) {
            log.warn("Booking Notice Request could not Match Allocation -> FFRef : {}", requestNotice.getFreightForwarderReference());
        }
        return allocation;
    }

    private Allocation matchAllocationAndUpdateIdentifers(InttraPrincipal inttraPrincipal, String bkIdentifiers) {
        Allocation allocation = null;
        try {
            allocation = matchAllocation(inttraPrincipal, bkIdentifiers);
        } catch (UnableToMatchAllocationException e) {
            log.warn("Could not match booking request with allocation");
        }
        return allocation;
    }

    public Optional<Allocation> getAllocation(InttraPrincipal inttraPrincipal, String forecastId, String allocationId) {
        Optional<Forecast> optionalForecast = forecastService.findOne(inttraPrincipal.getCompanyId(), forecastId);
        if (optionalForecast.isPresent() && optionalForecast.get().getAllocations() != null) {
            return optionalForecast.get().getAllocations().stream()
                    .filter(x -> x.getAllocationId().equals(allocationId)).findFirst();
        }
        return Optional.empty();
    }


}
