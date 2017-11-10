package com.inttra.mercury.cam.supply.search;

import com.inttra.mercury.cam.supply.model.Supply;

import java.util.Comparator;

public class SearchResultsSortComparator implements Comparator<Supply> {
    private final Comparator<Supply> compositeComparator;

    public SearchResultsSortComparator() {
        Comparator<Supply> byServiceComparator = Comparator.comparingInt(supply -> supply.getDetails()
                .getSupplyBy().getOrder());
        Comparator<Supply> teuComparator = Comparator.comparingInt(Supply::getTeuQuantity).reversed();
        Comparator<Supply> carrierNameComparator = Comparator.comparing(Supply ->
                        Supply.getDetails().getCarrierName(),
                Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER));

        compositeComparator = byServiceComparator
                .thenComparing(teuComparator)
                .thenComparing(carrierNameComparator);
    }

    @Override
    public int compare(Supply o1, Supply o2) {
        return compositeComparator.compare(o1, o2);
    }
}
