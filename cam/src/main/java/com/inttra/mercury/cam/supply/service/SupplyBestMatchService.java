package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.MatchedSupply;
import com.inttra.mercury.cam.supply.model.Supply;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class SupplyBestMatchService {
    private final SupplyService supplyService;

    @Inject
    public SupplyBestMatchService(SupplyService supplyService) {
        this.supplyService = supplyService;
    }

    public MatchedSupply findMatchedSupplies(int inttraCompanyId, Forecast forecast) {
        final YearAndWeek yearAndWeek = YearAndWeek.valueOf(forecast.getYearAndWeek());

        final List<Supply> matchedSuppliesByWeek = supplyService.find(inttraCompanyId, yearAndWeek, yearAndWeek);
        // TODO :match by service and trade lane if port of load does not match
        return findMatchedSupplies(matchedSuppliesByWeek, forecast);
    }

    MatchedSupply findMatchedSupplies(final List<Supply> supplies,
                                      final Forecast forecast) {
        final Seaport portOfLoad = forecast.getDetails().getPortOfLoad();
        final List<AllocationPreference> allocationPreferences = forecast.getDetails().getAllocationPreferences();

        final List<Supply> matchedSuppliesByPortOfLoad = supplies.stream()
                .filter(s -> s.getPort() != null && s.getPort().getLocationId() == portOfLoad.getLocationId())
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
                .sorted(Comparator.comparingInt(Supply::getTeuQuantity).reversed())
                .collect(Collectors.toList());
    }
}
