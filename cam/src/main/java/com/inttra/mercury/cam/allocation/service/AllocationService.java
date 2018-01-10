package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.exceptions.ForecastSupplyNotFoundException;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.allocation.model.RichAllocationToAllocationDetailsMapper;
import com.inttra.mercury.cam.allocation.search.PortOfDischargePredicate;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.allocation.search.PortOfLoadPredicate;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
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
public class AllocationService {

    public static final int TERMINATING_INDICATOR = -1;
    private final SupplyService supplyService;
    private final ForecastService forecastService;
    private final ForecastToRichAllocationsMapper forecastToRichAllocationsMapper;
    private final RichAllocationToAllocationDetailsMapper richAllocationToAllocationDetailsMapper;
    private final AuditService auditService;
    private final AllocationDao allocationDao;

    @Inject
    public AllocationService(SupplyService supplyService,
                             ForecastService forecastService,
                             ForecastToRichAllocationsMapper forecastToRichAllocationsMapper,
                             RichAllocationToAllocationDetailsMapper richAllocationToAllocationDetailsMapper,
                             AuditService auditService,
                             AllocationDao allocationDao) {
        this.supplyService = supplyService;
        this.forecastService = forecastService;
        this.forecastToRichAllocationsMapper = forecastToRichAllocationsMapper;
        this.richAllocationToAllocationDetailsMapper = richAllocationToAllocationDetailsMapper;
        this.auditService = auditService;
        this.allocationDao = allocationDao;
    }


    public List<Allocation> updateAllocationsQuantity(final String forecastId,
                                                      final String supplyId,
                                                      final int quantity,
                                                      final User user) {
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

        // unique set of allocations
        final Set<Allocation> allocationsResult = new HashSet<>();
        allocationsResult.addAll(forecast.getAllocations());
        allocationsResult.addAll(supply.getAllocations());

        return this.createOrUpdateAllocation(quantity, optionalAllocation, latestAllocation, allocationsResult);
    }

    public List<Allocation> findAllocations(final String ffRef, final AllocationSearchCriteria searchCriteria) {
        List<Forecast> forecasts = forecastService.findAllocated(searchCriteria.getInttraCompanyId(), YearAndWeek.valueOf(searchCriteria.getYearWeek()),
                YearAndWeek.valueOf(searchCriteria.getYearWeek()));

        List<Forecast> forecastsFiltered = filterByForecast(searchCriteria, forecasts);
        log.info("Forecasts filtered based on forecast params -> FFRef : {} -> {}", forecastsFiltered.size(), ffRef);

        List<RichAllocation> richAllocations = filterBySupply(searchCriteria, forecastsFiltered);
        log.info("Allocations filtered based on supply params -> FFRef : {} -> {}", richAllocations.size(), ffRef);

        List<Allocation> allocations = filterAllocationByPOL(searchCriteria, richAllocations);
        log.info("Allocations filtered based on forecast pol -> FFRef : {} -> {}", allocations.size(), ffRef);

        return allocations;
    }

    private List<RichAllocation> filterBySupply(final AllocationSearchCriteria searchCriteria,
                                                final List<Forecast> forecastsFiltered) {
        return forecastsFiltered.stream()
                .flatMap(forecastToRichAllocationsMapper)
                .filter(allocation -> searchCriteria.getCarrierParticipantId().equals(allocation.getSupply().getDetails().getCarrierParticipantId()))
                .filter(allocation -> searchCriteria.getContractNumber().equalsIgnoreCase(allocation.getSupply().getDetails().getContractNumber()))
                .collect(toList());
    }

    private List<Allocation> filterAllocationByPOL(AllocationSearchCriteria searchCriteria, List<RichAllocation> richAllocations) {
        return richAllocations.stream()
                .filter(new PortOfLoadPredicate(searchCriteria.getPortOfLoadLocationCodes(), false))
                .map(RichAllocation::getAllocation).collect(toList());
    }

    private List<Forecast> filterByForecast(AllocationSearchCriteria searchCriteria, List<Forecast> forecasts) {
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

    public void updateAllocationsWithBookingInfo(final Allocation allocation,
                                                 final InttraPrincipal inttraPrincipal) {
        final int inttraCompanyId = inttraPrincipal.getCompanyId();
        final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, allocation.getForecastId());

        if (!optionalForecast.isPresent()) {
            throw new ForecastSupplyNotFoundException(allocation.getForecastId(), allocation.getSupplyId());
        }
        final Forecast forecast = optionalForecast.get();

        if (allocation.getBookedTeu() == TERMINATING_INDICATOR) {
            allocation.setFFReferenceNumber(null);
            allocation.setInttraReferenceNumber(null);
            allocation.setBookedTeu(0);
        }

        this.updateAllocationWithBookingInfo(forecast.getAllocations(), allocation);

    }

    public Optional<Allocation> findAllocations(final InttraPrincipal inttraPrincipal, final String identifier) {
        List<Forecast> forecasts = forecastService.findAllocated(inttraPrincipal.getCompanyId(), YearAndWeek.MIN, YearAndWeek.MAX);
        return forecasts.stream()
                .flatMap(forecast -> forecast.getAllocations().stream())
                .filter(allocation ->
                        (identifier != null && identifier.equals(allocation.getFFReferenceNumber())) ||
                                (identifier != null && identifier.equals(allocation.getInttraReferenceNumber()))
                )
                .findFirst();
    }

    public List<AllocationDetails> getAllocationDetails(InttraPrincipal user, YearAndWeek yearAndWeekFrom, YearAndWeek yearAndWeekTo) {
        List<Forecast> forecasts = forecastService.findAllocated(user.getCompanyId(), yearAndWeekFrom, yearAndWeekTo);

        return forecasts.stream()
                .flatMap(forecastToRichAllocationsMapper)
                .map(richAllocationToAllocationDetailsMapper)
                .collect(toList());
    }

    private void updateAllocationWithBookingInfo(final List<Allocation> allocations,
                                                 final Allocation allocation) {
        final Optional<Allocation> optionalAllocation = allocations.stream()
                .filter(a -> a.equals(allocation))
                .findFirst();

        optionalAllocation.ifPresent(a -> {
            a.setFFReferenceNumber(allocation.getFFReferenceNumber());
            a.setInttraReferenceNumber(allocation.getInttraReferenceNumber());
            a.setBookedTeu(allocation.getBookedTeu());
            allocationDao.updateBookingFields(a.getForecastId(), a.getDistinguishedName(),
                    a.getBookedTeu(), a.getFFReferenceNumber(), a.getInttraReferenceNumber(), a.getAudit());
        });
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

    private List<Allocation> createOrUpdateAllocation(int quantity, Optional<Allocation> optionalAllocation, Allocation latestAllocation, Set<Allocation> allocationsResult) {
        if (quantity > 0) {
            allocationsResult.add(latestAllocation);
            // update or create new allocation
            if (optionalAllocation.isPresent()) {
                allocationDao.updateQuantity(latestAllocation.getForecastId(),
                        latestAllocation.getDistinguishedName(),
                        latestAllocation.getQuantity(),
                        latestAllocation.getAudit());
            } else {
                allocationDao.save(latestAllocation);
            }
        } else if (quantity == 0) {
            allocationsResult.remove(latestAllocation);
            allocationDao.delete(latestAllocation);
        }
        return new ArrayList<>(allocationsResult);
    }
}
