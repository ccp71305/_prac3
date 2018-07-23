package com.inttra.mercury.cam.dashboards.supply;

import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;

import java.util.Comparator;

public class ExpansionRowsSortingComparator implements Comparator<ExpansionRow> {
    private final Comparator<ExpansionRow> compositeComparator;

    ExpansionRowsSortingComparator() {
        Comparator<ExpansionRow> carrierNameComparator = Comparator.comparing(expansionRow ->
                        expansionRow.getCustomer() != null ? expansionRow.getCustomer().getName() : null,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        Comparator<ExpansionRow> fulfilledComparator = Comparator.comparingDouble(ExpansionRow::getFulfilledTeu).reversed();
        Comparator<ExpansionRow> bookedComparator = Comparator.comparingDouble(ExpansionRow::getBookedTeu).reversed();

        compositeComparator = carrierNameComparator
                .thenComparing(fulfilledComparator)
                .thenComparing(bookedComparator);
    }

    @Override
    public int compare(ExpansionRow o1, ExpansionRow o2) {
        return compositeComparator.compare(o1, o2);
    }
}
