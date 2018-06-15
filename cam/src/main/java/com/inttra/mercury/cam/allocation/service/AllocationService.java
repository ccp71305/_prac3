package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.exceptions.ForecastSupplyNotFoundException;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.allocation.model.RichAllocationToAllocationDetailsMapper;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.allocation.search.PortOfDischargePredicate;
import com.inttra.mercury.cam.allocation.search.PortOfLoadPredicate;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Singleton
@Slf4j
public class AllocationService implements BookingEventHandler {

    public static final int TERMINATING_INDICATOR = -1;
    private final SupplyService supplyService;
    private final ForecastService forecastService;
    private final ContractService contractService;
    private final ForecastToRichAllocationsMapper forecastToRichAllocationsMapper;
    private final RichAllocationToAllocationDetailsMapper richAllocationToAllocationDetailsMapper;
    private final AuditService auditService;
    private final AllocationDao allocationDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public AllocationService(SupplyService supplyService,
                             ForecastService forecastService,
                             ContractService contractService, ForecastToRichAllocationsMapper forecastToRichAllocationsMapper,
                             RichAllocationToAllocationDetailsMapper richAllocationToAllocationDetailsMapper,
                             AuditService auditService,
                             AllocationDao allocationDao,
                             NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.supplyService = supplyService;
        this.forecastService = forecastService;
        this.contractService = contractService;
        this.forecastToRichAllocationsMapper = forecastToRichAllocationsMapper;
        this.richAllocationToAllocationDetailsMapper = richAllocationToAllocationDetailsMapper;
        this.auditService = auditService;
        this.allocationDao = allocationDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }


    public List<Allocation> updateAllocationsQuantity(final String forecastId,
                                                      final String supplyId,
                                                      final int quantity,
                                                      final User user) {
        // find allocations through forecast and supply to verify inttraCompanyId
        final int inttraCompanyId = user.getCompanyId();
        final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, forecastId);
        final Optional<Supply> optionalSupply = supplyService.findOne(inttraCompanyId, supplyId);

        if (!optionalForecast.isPresent() || !optionalSupply.isPresent()) {
            throw new ForecastSupplyNotFoundException(forecastId, supplyId);
        }

        final Forecast forecast = optionalForecast.get();
        final Supply supply = optionalSupply.get();
        final Optional<Allocation> optionalAllocation = forecast.getAllocations().stream()
                .filter(a -> forecastId.equals(a.getForecastId()) && supplyId.equals(a.getSupplyId()))
                .findFirst();

        final Allocation latestAllocation = this.generateOrGetUpdatedAllocation(forecastId, supplyId, quantity,
                forecast.getGlobalParticipantId(), forecast.getYearAndWeek(), optionalAllocation);

        return saveAllocation(quantity, optionalAllocation, latestAllocation, forecast.getAllocations(), supply.getAllocations(), supply.getDetails().getContractId());
    }

    public List<RichAllocation> findRichAllocations(final String ffRef, final AllocationSearchCriteria searchCriteria) {
        List<Forecast> forecasts = forecastService.findAllocated(searchCriteria.getGlobalParticipantId(),
                searchCriteria.getSailDate(), searchCriteria.getSailDate());

        List<Forecast> filteredForecasts = filterByForecastParameters(searchCriteria, forecasts);
        log.info("Forecasts filtered based on forecast params -> FFRef : {} -> {}", filteredForecasts.size(), ffRef);

        List<RichAllocation> richAllocations = filteredForecasts.stream()
                .flatMap(forecastToRichAllocationsMapper).collect(toList());

        List<RichAllocation> filteredRichAllocations = filterBySupplyParameters(searchCriteria, richAllocations);
        log.info("Allocations filtered based on supply params  -> FFRef : {} -> {}", filteredRichAllocations.size(), ffRef);

        List<RichAllocation> allocations = filterByPortOfLoad(searchCriteria, filteredRichAllocations);
        log.info("Allocations filtered based on forecast pol -> FFRef : {} -> {}", allocations.size(), ffRef);

        return allocations;
    }

    public List<Allocation> findAllocations(final String ffRef, final AllocationSearchCriteria searchCriteria) {
        return findRichAllocations(ffRef, searchCriteria).stream()
                .map(RichAllocation::getAllocation)
                .collect(toList());
    }

    private List<RichAllocation> filterBySupplyParameters(final AllocationSearchCriteria searchCriteria,
                                                          final List<RichAllocation> richAllocations) {
        return richAllocations.stream()
                .filter(allocation -> searchCriteria.getCarrierParticipantId().equals(allocation.getSupply().getDetails().getCarrierParticipantId()))
                .filter(allocation -> searchCriteria.getContractNumber().equalsIgnoreCase(allocation.getSupply().getDetails().getContractNumber()))
                .collect(toList());
    }

    private List<RichAllocation> filterByPortOfLoad(AllocationSearchCriteria searchCriteria, List<RichAllocation> richAllocations) {
        return richAllocations.stream()
                .filter(new PortOfLoadPredicate(searchCriteria.getPortOfLoadLocationCodes(), false))
                .collect(toList());
    }

    private List<Forecast> filterByForecastParameters(AllocationSearchCriteria searchCriteria, List<Forecast> forecasts) {
        return forecasts.stream()
                .filter(forecast -> filterByParties(searchCriteria, forecast))
                .filter(new PortOfDischargePredicate(searchCriteria.getPortOfDischargeLocationCodes(), false))
                .collect(toList());
    }

    private boolean filterByParties(AllocationSearchCriteria searchCriteria, Forecast forecast) {
        String consigneeKey = searchCriteria.getConsignee();
        String consignorKey = searchCriteria.getConsignor();
        String forecastCustomerKey = forecast.getDetails().getCustomerKey();

        return (consigneeKey != null && consigneeKey.equals(forecastCustomerKey) ||
                (consignorKey != null && consignorKey.equals(forecastCustomerKey)));
    }

    public List<AllocationDetails> getAllocationDetails(InttraPrincipal user, YearAndWeek yearAndWeekFrom, YearAndWeek yearAndWeekTo) {
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        List<Forecast> forecasts = forecastService.findAllocated(globalParticipantId, yearAndWeekFrom, yearAndWeekTo);

        return forecasts.stream()
                .flatMap(forecastToRichAllocationsMapper)
                .map(richAllocationToAllocationDetailsMapper)
                .collect(toList());
    }

    private Allocation generateOrGetUpdatedAllocation(final String forecastId,
                                                      final String supplyId,
                                                      final int quantity,
                                                      final int globalParticipantId,
                                                      final int yearAndWeek,
                                                      final Optional<Allocation> optionalAllocation) {
        if (optionalAllocation.isPresent()) {
            Allocation existingAllocation = optionalAllocation.get();
            existingAllocation.setQuantity(quantity);
            auditService.fillAuditInfo(existingAllocation);

            return existingAllocation;
        } else {
            final Allocation newAllocation = Allocation.builder()
                    .allocationId(UUID.randomUUID().toString())
                    .forecastId(forecastId)
                    .supplyId(supplyId)
                    .quantity(quantity)
                    .globalParticipantId(globalParticipantId)
                    .yearAndWeek(yearAndWeek)
                    .build();
            auditService.fillAuditInfo(newAllocation);

            return newAllocation;
        }
    }

    private List<Allocation> saveAllocation(int quantity, Optional<Allocation> optionalAllocation,
                                            Allocation latestAllocation, List<Allocation> forecastAllocations,
                                            List<Allocation> supplyAllocations, String contractId) {
        // return unique set that contains all allocations from forecast and supply
        final Set<Allocation> allocationsResult = new HashSet<>();
        if (forecastAllocations != null) {
            allocationsResult.addAll(forecastAllocations);
        }
        if (supplyAllocations != null) {
            allocationsResult.addAll(supplyAllocations);
        }

        // create, update or delete in database
        if (quantity > 0 && optionalAllocation.isPresent()) {
            allocationsResult.add(latestAllocation);
            allocationDao.updateQuantity(latestAllocation);
        } else if (quantity > 0 && !optionalAllocation.isPresent()) {
            allocationsResult.add(latestAllocation);
            allocationDao.save(latestAllocation);
        } else if (quantity == 0) {
            allocationsResult.remove(latestAllocation);

            removeBookingFromContract(latestAllocation, contractId);
            allocationDao.delete(latestAllocation);
        }
        return new ArrayList<>(allocationsResult);
    }

    private void removeBookingFromContract(Allocation latestAllocation, String contractId) {
        if (latestAllocation.getBookings() != null) {
            for (AllocationBooking booking : latestAllocation.getBookings()) {
                contractService.updateContracts(contractId, AllocationBooking.builder()
                        .matchId(booking.getMatchId())
                        .allocationId(latestAllocation.getAllocationId())
                        .fFReferenceNumber(booking.getFFReferenceNumber())
                        .inttraReferenceNumber(latestAllocation.getInttraReferenceNumber())
                        .bookedTeu(TERMINATING_INDICATOR)
                        .build());
            }
        }
    }

    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        final Optional<Allocation> optionalAllocation = allocationDao.findOne(allocationMatched.getForecastId(),
                Allocation.getSortKey(allocationMatched.getSupplyId()))
                .filter(allocation -> allocationMatched.getGlobalParticipantId() == allocation.getGlobalParticipantId());

        if (optionalAllocation.isPresent()) {
            Allocation allocation = optionalAllocation.get();
            AllocationBooking allocationBooking = AllocationBooking.builder()
                    .matchId(allocationMatched.getUniqueMatchId())
                    .allocationId(allocation.getAllocationId())
                    .bookingRequestId(allocationMatched.getParentBookingRequestId())
                    .fFReferenceNumber(allocationMatched.getFreightForwarderReference())
                    .build();

            if (allocation.getBookings() == null) {
                allocation.setBookings(new ArrayList<>());
            }

            List<AllocationBooking> bookings = allocation.getBookings();
            bookings.removeIf(oldBooking -> allocationBooking.getMatchId().equals(oldBooking.getMatchId()));
            bookings.add(allocationBooking);

            auditService.fillAuditInfo(allocation);
            allocationDao.save(allocation);
        }
    }

    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        final Optional<Allocation> optionalAllocation = allocationDao.findOne(allocationMatchConfirmed.getForecastId(),
                Allocation.getSortKey(allocationMatchConfirmed.getSupplyId()))
                .filter(allocation -> allocationMatchConfirmed.getGlobalParticipantId() == allocation.getGlobalParticipantId());

        if (optionalAllocation.isPresent()) {
            Allocation allocation = optionalAllocation.get();
            AllocationBooking allocationBooking = AllocationBooking.builder()
                    .matchId(allocationMatchConfirmed.getUniqueMatchId())
                    .allocationId(allocation.getAllocationId())
                    .bookingRequestId(allocationMatchConfirmed.getParentBookingRequestId())
                    .bookedTeu(allocationMatchConfirmed.getBookedTeuQuantity())
                    .fFReferenceNumber(allocationMatchConfirmed.getFreightForwarderReference())
                    .build();

            if (allocation.getBookings() == null) {
                allocation.setBookings(new ArrayList<>());
            }

            List<AllocationBooking> bookings = allocation.getBookings();
            bookings.removeIf(oldBooking -> allocationBooking.getMatchId().equals(oldBooking.getMatchId()));
            bookings.add(allocationBooking);

            auditService.fillAuditInfo(allocation);
            allocationDao.save(allocation);
        }
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        final Optional<Allocation> optionalAllocation = allocationDao.findOne(allocationMatchReleased.getForecastId(),
                Allocation.getSortKey(allocationMatchReleased.getSupplyId()))
                .filter(allocation -> allocationMatchReleased.getGlobalParticipantId() == allocation.getGlobalParticipantId());

        if (optionalAllocation.isPresent()) {
            Allocation allocation = optionalAllocation.get();
            if (allocation.getBookings() != null) {
                allocation.getBookings().removeIf(releasedBooking -> allocationMatchReleased.getUniqueMatchId().equals(releasedBooking.getMatchId()));
            }
            allocationDao.save(allocation);
        }
    }
}
