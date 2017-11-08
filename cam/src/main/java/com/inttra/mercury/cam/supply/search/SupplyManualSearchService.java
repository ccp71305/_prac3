package com.inttra.mercury.cam.supply.search;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.supply.model.Supply;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class SupplyManualSearchService {

    public List<Supply> search(List<Supply> supplies, ManualSearchCriteria criteria) {
        return supplies.stream()
                .filter(criteria.getSeaportPredicate())
                .filter(criteria.getRateTypePredicate())
                .filter(criteria.getCarrierIdPredicate())
                .filter(criteria.getContractIdPredicate())
                .filter(criteria.getCarrierServiceIdPredicate())
                .collect(toList());
    }
}
