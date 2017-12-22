package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.exceptions.ForecastSupplyNotFoundException;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.allocation.model.RichAllocationToAllocationDetailsMapper;
import com.inttra.mercury.cam.allocation.search.PortOfLoadPredicate;
import com.inttra.mercury.cam.core.model.Audit;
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

    @Inject
    public AllocationService(SupplyService supplyService,
                             ForecastService forecastService,
                             ForecastToRichAllocationsMapper forecastToRichAllocationsMapper, RichAllocationToAllocationDetailsMapper richAllocationToAllocationDetailsMapper, AuditService auditService) {
        this.supplyService = supplyService;
        this.forecastService = forecastService;
        this.forecastToRichAllocationsMapper = forecastToRichAllocationsMapper;
        this.richAllocationToAllocationDetailsMapper = richAllocationToAllocationDetailsMapper;
        this.auditService = auditService;
    }


    public List<Allocation> updateAllocationsQuantity(final String forecastId,
                                                      final String supplyId,
                                                      final int quantity,
                                                      final User user) {
        final int inttraCompanyId = user.getCompanyId();
        final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, forecastId);
        final Optional<Supply> optionalSupply = supplyService.findOne(inttraCompanyId, supplyId);
        final Allocation allocation = this.generateAllocation(user, forecastId, supplyId, quantity);
        final Set<Allocation> allocationsResult = new HashSet<>();

        if (!optionalForecast.isPresent() || !optionalSupply.isPresent()) {
            throw new ForecastSupplyNotFoundException(forecastId, supplyId);
        }
        final Forecast forecast = optionalForecast.get();
        final Supply supply = optionalSupply.get();

        if (quantity > 0) {
            supply.setAllocations(this.updateAllocation(supply.getAllocations(), allocation, user));
            forecast.setAllocations(this.updateAllocation(forecast.getAllocations(), allocation, user));
        } else if (quantity == 0) {
            supply.setAllocations(this.deleteAllocation(supply.getAllocations(), allocation));
            forecast.setAllocations(this.deleteAllocation(forecast.getAllocations(), allocation));
        }

        // TODO : transaction required
        forecastService.save(user, forecast);
        supplyService.save(supply);

        // Add into the set to remove duplicates allocation that exist in both supply and forecast
        allocationsResult.addAll(forecast.getAllocations());
        allocationsResult.addAll(supply.getAllocations());

        return new ArrayList<>(allocationsResult);
    }


    private Allocation generateAllocation(final InttraPrincipal user,
                                          final String forecastId,
                                          final String supplyId,
                                          final int quantity) {
        Allocation allocation = Allocation.builder()
                .allocationId(UUID.randomUUID().toString())
                .forecastId(forecastId)
                .supplyId(supplyId)
                .quantity(quantity)
                .build();
        Audit audit = auditService.generateAuditOld(allocation, user);
        allocation.setAudit(audit);
        return allocation;
    }

    private List<Allocation> updateAllocation(final List<Allocation> allocations,
                                              final Allocation allocation, InttraPrincipal user) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        final Optional<Allocation> optionalAllocation = results.stream()
                .filter(a -> a.equals(allocation))
                .findFirst();
        optionalAllocation.ifPresent(a -> {
            a.setQuantity(allocation.getQuantity());
            a.setAudit(auditService.generateAuditOld(a, user));
        });
        if (!optionalAllocation.isPresent()) {
            results.add(allocation);
        }
        return results;
    }

    private List<Allocation> deleteAllocation(final List<Allocation> allocations,
                                              final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        return results.stream()
                .filter(a -> !a.equals(allocation))
                .collect(toList());
    }

    public List<Allocation> findAllocations(String ffRef, AllocationSearchCriteria searchCriteria) {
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

    private List<RichAllocation> filterBySupply(AllocationSearchCriteria searchCriteria, List<Forecast> forecastsFiltered) {
        return forecastsFiltered.stream()
                .flatMap(forecastToRichAllocationsMapper)
                .filter(allocation -> searchCriteria.getCarrierParticipantId().equals(allocation.getSupply().getDetails().getCarrierParticipantId()))
                .filter(allocation -> searchCriteria.getContractNumber().equalsIgnoreCase(allocation.getSupply().getDetails().getContractNumber()))
                .collect(toList());
    }

    private List<Allocation> filterAllocationByPOL(AllocationSearchCriteria searchCriteria, List<RichAllocation> richAllocations) {
        return richAllocations.stream()
                .filter(new PortOfLoadPredicate(searchCriteria.getPortOfLoadLocationId(), false))
                .map(RichAllocation::getAllocation).collect(toList());
    }

    private List<Forecast> filterByForecast(AllocationSearchCriteria searchCriteria, List<Forecast> forecasts) {
        return forecasts.stream()
                .filter(forecast -> filterByParties(searchCriteria, forecast))
                .filter(forecast -> searchCriteria.getPortOfDischargeLocationId().equals(forecast.getDetails().getPortOfDischarge().getLocationId()))
                .collect(toList());
    }

    private boolean filterByParties(AllocationSearchCriteria searchCriteria, Forecast forecast) {
        Integer consigneeParticipantId = searchCriteria.getConsignee();
        Integer consignorParticipantId = searchCriteria.getConsignor();
        Integer forecastCustParticipantId = forecast.getDetails().getCustomerParticipantId();

        return (consigneeParticipantId != null && consigneeParticipantId.equals(forecastCustParticipantId) ||
                (consignorParticipantId != null && consignorParticipantId.equals(forecastCustParticipantId)));
    }

    private List<Allocation> updateAllocationWithBookingInfo(final List<Allocation> allocations,
                                                             final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        final Optional<Allocation> optionalAllocation = results.stream()
                .filter(a -> a.equals(allocation))
                .findFirst();
        optionalAllocation.ifPresent(
                a -> {
                    a.setFFReferenceNumber(allocation.getFFReferenceNumber());
                    a.setInttraReferenceNumber(allocation.getInttraReferenceNumber());
                    a.setBookedTeu(allocation.getBookedTeu());
                }
        );
        if (!optionalAllocation.isPresent()) {
            results.add(allocation);
        }
        return results;
    }

    public List<Allocation> updateAllocationsWithBookingInfo(Allocation allocation,
                                                             final InttraPrincipal inttraPrincipal) {
        final int inttraCompanyId = inttraPrincipal.getCompanyId();
        final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, allocation.getForecastId());

        final Set<Allocation> allocationsResult = new HashSet<>();

        if (!optionalForecast.isPresent()) {
            throw new ForecastSupplyNotFoundException(allocation.getForecastId(), allocation.getSupplyId());
        }
        final Forecast forecast = optionalForecast.get();

        if (allocation.getBookedTeu() >= 0) {
            forecast.setAllocations(this.updateAllocationWithBookingInfo(forecast.getAllocations(), allocation));
        } else if (allocation.getBookedTeu() == TERMINATING_INDICATOR) {
            allocation.setFFReferenceNumber(null);
            allocation.setInttraReferenceNumber(null);
            allocation.setBookedTeu(0);
            forecast.setAllocations(this.updateAllocationWithBookingInfo(forecast.getAllocations(), allocation));
        }

        forecastService.save(inttraPrincipal, forecast);

        // Add into the set to remove duplicates allocation that exist in both supply and forecast
        allocationsResult.addAll(forecast.getAllocations());

        return new ArrayList<>(allocationsResult);
    }

    public Optional<Allocation> findAllocations(final InttraPrincipal inttraPrincipal, String identifier) {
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
}
