package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Slf4j
public class AllocationMatchingService {
    private final AllocationService allocationService;
    private final AllocationSearchCriteriaBuilder allocationSearchCriteriaBuilder;
    private final ForecastService forecastService;
    private final ContainerTypeServiceClient containerTypeService;

    @Inject
    public AllocationMatchingService(AllocationService allocationService,
                                     AllocationSearchCriteriaBuilder allocationSearchCriteriaBuilder,
                                     ForecastService forecastService,
                                     ContainerTypeServiceClient containerTypeService) {
        this.allocationService = allocationService;
        this.allocationSearchCriteriaBuilder = allocationSearchCriteriaBuilder;
        this.forecastService = forecastService;
        this.containerTypeService = containerTypeService;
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
        allocationService.updateAllocationsWithBookingInfo(allocation, inttraPrincipal.getCompanyId());
    }

    private Optional<Allocation> findMatch(BookingNotice requestNotice) {
        AllocationSearchCriteria searchCriteria;
        try {
            searchCriteria = allocationSearchCriteriaBuilder.createFromBookingNoticeHeader(requestNotice);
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

        int teuQuantity = getTeuQuantity(requestNotice);
        Optional<Allocation> allocationsReducedByTeu = reduceAllocationChoicesByTeu(allocations, teuQuantity);
        log.info("Allocations selected(true/false) after applying Teu rules  -> FFRef : {} -> {}", requestNotice.getFreightForwarderReference(), allocationsReducedByTeu.isPresent());

        return allocationsReducedByTeu;
    }

    private int getTeuQuantity(BookingNotice bookingNotice) {
        Container container = getContainer(bookingNotice);

        ContainerType containerType = containerTypeService.getContainerType(container.getContainerISOCode())
                .orElseThrow(() -> new InvalidBookingNoticeException("Unable to find container: " + container.getContainerISOCode()));

        Float teu = TeuUtil.calculateTeu(containerType, container.getCount());
        return teu.intValue();
    }

    private Container getContainer(BookingNotice bookingNotice) {
        List<Container> containers = bookingNotice.getContainers();
        if (containers.isEmpty() || containers.size() > 1) {
            throw new InvalidBookingNoticeException("Only one container per bookingNotice is supported.");
        }
        return containers.get(0);
    }

    private Optional<Allocation> reduceAllocationChoicesByTeu(List<Allocation> allocations, Integer teuQuantity) {
        List<Allocation> reducedAllocations = allocations.stream()
                .filter(a -> teuQuantity.equals(a.getQuantity()))
                .collect(toList());

        if (reducedAllocations.size() > 0) {
            return Optional.of(reducedAllocations.get(0));
        }

        Optional<Allocation> closestTeuBelowLimit = allocations.stream()
                .filter(allocation -> allocation.getQuantity() > teuQuantity)
                .min(Comparator.comparingInt(Allocation::getQuantity));
        if (closestTeuBelowLimit.isPresent()) {
            return closestTeuBelowLimit;
        }

        Optional<Allocation> closestTeuAboveLimit = allocations.stream()
                .filter(allocation -> allocation.getQuantity() < teuQuantity)
                .max(Comparator.comparingInt(Allocation::getQuantity));
        return closestTeuAboveLimit;
    }


    public Allocation persist(InttraPrincipal inttraPrincipal, Allocation allocation) {
        allocationService.updateAllocationsWithBookingInfo(allocation, inttraPrincipal.getCompanyId());
        return allocation;
    }

    Optional<Allocation> matchAllocationsWithBookingNoticeRequest(BookingNotice requestNotice) {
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
        return Optional.ofNullable(allocation);
    }

    public Optional<Allocation> getAllocation(InttraPrincipal inttraPrincipal, String forecastId, String allocationId) {
        Optional<Forecast> optionalForecast = forecastService.findOne(inttraPrincipal.getCompanyId(), forecastId);
        if (optionalForecast.isPresent() && optionalForecast.get().getAllocations() != null) {
            return optionalForecast.get().getAllocations().stream()
                    .filter(allocation -> allocationId.equals(allocation.getAllocationId())).findFirst();
        }
        return Optional.empty();
    }
}
