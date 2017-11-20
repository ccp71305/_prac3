package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.exceptions.ForecastSupplyNotFoundException;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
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

    private SupplyService supplyService;

    private ForecastService forecastService;

    @Inject
    public AllocationService(SupplyService supplyService,
                             ForecastService forecastService) {
        this.supplyService = supplyService;
        this.forecastService = forecastService;
    }


    public List<Allocation> updateAllocationsQuantity(final String forecastId,
                                                      final String supplyId,
                                                      final int quantity,
                                                      final User user) {
        final int inttraCompanyId = user.getCompanyId();
        final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, forecastId);
        final Optional<Supply> optionalSupply = supplyService.findOne(inttraCompanyId, supplyId);
        final Allocation allocation = this.generateAllocation(forecastId, supplyId, quantity);
        final Set<Allocation> allocationsResult = new HashSet<>();

        if (!optionalForecast.isPresent() || !optionalSupply.isPresent()) {
            throw new ForecastSupplyNotFoundException(forecastId, supplyId);
        }
        final Forecast forecast = optionalForecast.get();
        final Supply supply = optionalSupply.get();

        if (quantity > 0) {
            supply.setAllocations(this.updateAllocation(supply.getAllocations(), allocation));
            forecast.setAllocations(this.updateAllocation(forecast.getAllocations(), allocation));
        } else if (quantity == 0) {
            supply.setAllocations(this.deleteAllocation(supply.getAllocations(), allocation));
            forecast.setAllocations(this.deleteAllocation(forecast.getAllocations(), allocation));
        }

        // TODO : transaction required
        supplyService.save(user, supply);
        forecastService.save(user, forecast);

        // Add into the set to remove duplicates allocation that exist in both supply and forecast
        allocationsResult.addAll(forecast.getAllocations());
        allocationsResult.addAll(supply.getAllocations());

        return new ArrayList<>(allocationsResult);
    }


    private Allocation generateAllocation(final String forecastId,
                                          final String supplyId,
                                          final int quantity) {
        return Allocation.builder()
                .allocationId(UUID.randomUUID().toString())
                .forecastId(forecastId)
                .supplyId(supplyId)
                .quantity(quantity)
                .build();
    }

    public List<Allocation> updateAllocation(final List<Allocation> allocations,
                                             final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        final Optional<Allocation> optionalAllocation = results.stream()
                .filter(a -> a.equals(allocation))
                .findFirst();
        optionalAllocation.ifPresent(a -> a.setQuantity(allocation.getQuantity()));
        if (!optionalAllocation.isPresent()) {
            results.add(allocation);
        }
        return results;
    }

    public List<Allocation> deleteAllocation(final List<Allocation> allocations,
                                             final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        return results.stream()
                .filter(a -> !a.equals(allocation))
                .collect(toList());
    }

    public Optional<Allocation> findAllocations(AllocationSearchCriteria searchCriteria) {
        List<Forecast> forecasts = forecastService.find(searchCriteria.getInttraCompanyId(), YearAndWeek.valueOf(searchCriteria.getYearWeek()),
                YearAndWeek.valueOf(searchCriteria.getYearWeek().intValue()));

        List<Forecast> forecastsFiltered = filterByForecast(searchCriteria, forecasts);
        List<RichAllocation> richAllocations = filterBySupply(searchCriteria, forecastsFiltered);
        List<Allocation> simpleAllocations = filterAllocationByPOL(searchCriteria, richAllocations);

        return reduceAllocationChoicesByTeu(simpleAllocations, searchCriteria.getTeuQuantity());
    }

    private List<RichAllocation> filterBySupply(AllocationSearchCriteria searchCriteria, List<Forecast> forecastsFiltered) {
        List<RichAllocation> richAllocation = getRichAllocations(searchCriteria.getInttraCompanyId(), forecastsFiltered);

        List<RichAllocation> filteredAllocations = richAllocation.stream()
                .filter(allocation -> searchCriteria.getCarrierParticipantId().equals(allocation.getSupply().getDetails().getCarrierParticipantId()))
                .filter(allocation -> searchCriteria.getContractNumber().equals(allocation.getSupply().getDetails().getContractNumber())).collect(toList());

        return filteredAllocations.stream().collect(toList());
    }

    private List<Allocation> filterAllocationByPOL(AllocationSearchCriteria searchCriteria, List<RichAllocation> richAllocations) {
        return richAllocations.stream().filter(x -> filterBySupplySeaPort(searchCriteria, x)).map(RichAllocation::getAllocation).collect(toList());
    }

    private boolean filterBySupplySeaPort(AllocationSearchCriteria searchCriteria, RichAllocation richAllocation) {
        SupplyBy supplyBy = richAllocation.getSupply().getDetails().getSupplyBy();
        if (SupplyBy.PORT == supplyBy) {
            return searchCriteria.getPortOfLoadLocationId().equals(richAllocation.getSupply().getPort().getLocationId());
        } else {
            return searchCriteria.getPortOfLoadLocationId().equals(richAllocation.getForecast().getDetails().getPortOfLoad().getLocationId());
        }
    }

    private List<Forecast> filterByForecast(AllocationSearchCriteria searchCriteria, List<Forecast> forecasts) {
        return forecasts.stream()
                .filter(forecast -> !forecast.getAllocations().isEmpty())
                .filter(forecast -> searchCriteria.getConsignee().equals(forecast.getDetails().getCustomerParticipantId()) ||
                        searchCriteria.getConsignor().equals(forecast.getDetails().getCustomerParticipantId()))
                .filter(forecast -> searchCriteria.getPortOfDischargeLocationId().equals(forecast.getDetails().getPortOfDischarge().getLocationId()))
                .filter(forecast -> searchCriteria.getYearWeek().equals(forecast.getYearAndWeek()))
                .collect(toList());
    }

    private List<RichAllocation> getRichAllocations(Integer companyId, List<Forecast> forecastsFiltered) {
        return forecastsFiltered.stream()
                .flatMap(forecast ->
                        forecast.getAllocations().stream()
                                .map(allocation -> new RichAllocation(allocation, forecast, findSupply(companyId, allocation.getSupplyId()))))
                .collect(toList());
    }

    private Optional<Allocation> reduceAllocationChoicesByTeu(List<Allocation> allocations, Integer teuQuantity) {
        List<Allocation> reducedAllocations = allocations.stream()
                .filter(a -> teuQuantity.equals(a.getQuantity()))
                .collect(toList());

        if (reducedAllocations.size() > 0) {
            return Optional.of(reducedAllocations.get(0));
        }

        return allocations.stream().filter(allocation -> allocation.getQuantity() > teuQuantity)
                .max((x, y) -> x.getQuantity() - y.getQuantity());
    }

    private Supply findSupply(Integer companyId, String supplyId) {
        return supplyService.findOne(companyId, supplyId).orElseThrow(() -> new SupplyNotFoundException(supplyId));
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
                    a.setBookedTEU(allocation.getBookedTEU());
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
        //allocation.setBookedTEU(bookingTEU);
        //allocation.setInttraReferenceNumber(inttraReference);
        //allocation.setFFReferenceNumber(freightForwarderReference);

        final Set<Allocation> allocationsResult = new HashSet<>();

        if (!optionalForecast.isPresent()) {
            throw new ForecastSupplyNotFoundException(allocation.getForecastId(), allocation.getSupplyId());
        }
        final Forecast forecast = optionalForecast.get();

        if (allocation.getBookedTEU() >= 0) {
            forecast.setAllocations(this.updateAllocationWithBookingInfo(forecast.getAllocations(), allocation));
        } else if (allocation.getBookedTEU() == -1) {
            allocation.setFFReferenceNumber(null);
            allocation.setInttraReferenceNumber(null);
            allocation.setBookedTEU(0);
            forecast.setAllocations(this.updateAllocationWithBookingInfo(forecast.getAllocations(), allocation));
        }

        forecastService.save(inttraPrincipal, forecast);

        // Add into the set to remove duplicates allocation that exist in both supply and forecast
        allocationsResult.addAll(forecast.getAllocations());

        return new ArrayList<>(allocationsResult);
    }

    public Optional<Allocation> findAllocations(final InttraPrincipal inttraPrincipal, String freightForwarderRef,
                                                String inttraReference) {
        List<Forecast> forecasts = forecastService.findall(inttraPrincipal.getCompanyId());
        return forecasts.stream()
                .flatMap(forecast ->
                        forecast.getAllocations().stream())
                .filter(x ->
                        (freightForwarderRef != null && freightForwarderRef.equals(x.getFFReferenceNumber())) ||
                                (inttraReference != null && inttraReference.equals(x.getInttraReferenceNumber()))
                )
                .findFirst();
    }

    @RequiredArgsConstructor
    @Getter
    private class RichAllocation {
        private final Allocation allocation;
        private final Forecast forecast;
        private final Supply supply;
    }
}
