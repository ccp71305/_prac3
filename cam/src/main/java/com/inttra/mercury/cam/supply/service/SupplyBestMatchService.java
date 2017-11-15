package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.MatchedSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.search.SearchResultsSortComparator;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Singleton
public class SupplyBestMatchService {
    private final SupplyService supplyService;
    private final CachingCarrierServicePortsService cachingServicePortsService;
    private final SearchResultsSortComparator sortingComparator = new SearchResultsSortComparator();

    @Inject
    public SupplyBestMatchService(SupplyService supplyService, CachingCarrierServicePortsService cachingServicePortsService) {
        this.supplyService = supplyService;
        this.cachingServicePortsService = cachingServicePortsService;
    }

    public MatchedSupply findMatchedSupplies(int inttraCompanyId, Forecast forecast) {
        final YearAndWeek yearAndWeek = YearAndWeek.valueOf(forecast.getYearAndWeek());

        final List<Supply> matchedSuppliesByWeek = supplyService.find(inttraCompanyId, yearAndWeek, yearAndWeek);
        return findMatchedSupplies(matchedSuppliesByWeek, forecast);
    }

    MatchedSupply findMatchedSupplies(final List<Supply> supplies,
                                      final Forecast forecast) {
        final Seaport portOfLoad = forecast.getDetails().getPortOfLoad();
        final List<AllocationPreference> allocationPreferences = forecast.getDetails().getAllocationPreferences();

        final List<Supply> matchedSuppliesByPortOfLoad = supplies.stream()
                .filter(new BestMatchSeaportPredicate(portOfLoad.getLocationId()))
                .collect(Collectors.toList());

        final List<List<Supply>> matchedSuppliesByAllocationPreferences = allocationPreferences.stream()
                .map(allocationPreference -> {
                    final List<Supply> matchedSupplies = filterByAllocationPreference(allocationPreference, matchedSuppliesByPortOfLoad);

                    // Remove supplies already matched so that no duplicate supplies for next allocation preference
                    matchedSuppliesByPortOfLoad.removeAll(matchedSupplies);
                    return matchedSupplies;
                }).collect(Collectors.toList());
        return MatchedSupply.builder()
                .allocationPreferenceMatches(matchedSuppliesByAllocationPreferences)
                .build();
    }

    private List<Supply> filterByAllocationPreference(AllocationPreference allocationPreference, List<Supply> supplies) {
        final RateType rateType = allocationPreference.getRateType();
        final Integer carrierParticipantId = allocationPreference.getCarrierParticipantId();
        final String contractId = allocationPreference.getContractId();
        final Integer serviceId = allocationPreference.getServiceId();

        return supplies.stream()
                .filter(s -> rateType == s.getRateType())
                .filter(s -> carrierParticipantId == null || carrierParticipantId.equals(s.getDetails().getCarrierParticipantId()))
                .filter(s -> contractId == null || contractId.equals(s.getDetails().getContractId()))
                .filter(s -> serviceId == null || serviceId.equals(s.getDetails().getServiceId()))
                .sorted(sortingComparator)
                .collect(Collectors.toList());
    }


    class BestMatchSeaportPredicate implements Predicate<Supply> {
        private final Integer portLocationId;

        BestMatchSeaportPredicate(Integer portLocationId) {
            this.portLocationId = portLocationId;
        }

        @Override
        public boolean test(Supply supply) {
            if (portLocationId == null) {
                return false;
            }
            final Seaport port = supply.getPort();
            if (port != null) {
                return port.getLocationId() == portLocationId;
            }
            SupplyDetails details = supply.getDetails();
            List<CarrierServicePort> carrierServicePorts = cachingServicePortsService.getPorts(details.getServiceId(), details.getTradeLane());
            Optional<CarrierServicePort> portOptional = carrierServicePorts.stream()
                    .filter(p -> portLocationId.equals(p.getLocationId()))
                    .findFirst();
            return portOptional.isPresent();
        }
    }
}
