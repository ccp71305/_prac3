package com.inttra.mercury.cam.supply.search;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.supply.model.Supply;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class SupplyManualSearchService {
    private final SearchResultsSortComparator searchResultsSortComparator = new SearchResultsSortComparator();
    private final CachingCarrierServicePortsService cachingServicePortsService;

    @Inject
    SupplyManualSearchService(CachingCarrierServicePortsService cachingServicePortsService) {
        this.cachingServicePortsService = cachingServicePortsService;
    }

    public List<Supply> search(List<Supply> supplies, ManualSearchCriteria criteria) {
        return supplies.stream()
                .filter(new SeaportPredicate(cachingServicePortsService, criteria.getPortOfLoadLocationId(), true))
                .filter(new SeaportPredicate(cachingServicePortsService, criteria.getPortOfDischargeLocationId(), false))
                .filter(criteria.getRateTypePredicate())
                .filter(criteria.getCarrierIdPredicate())
                .filter(criteria.getContractIdPredicate())
                .filter(criteria.getCarrierServiceIdPredicate())
                .filter(criteria.getTradeLanePredicate())
                .sorted(searchResultsSortComparator)
                .collect(toList());
    }
}