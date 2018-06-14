package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import lombok.NonNull;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

public class SupplyMatchPrioritizer {
    private final ContainerCalculator containerCalculator;

    @Inject
    public SupplyMatchPrioritizer(ContainerCalculator containerCalculator) {
        this.containerCalculator = containerCalculator;
    }

    public Optional<Supply> getBestMatch(@NonNull List<Supply> supplies, @NonNull BookingNotice bookingNotice) {
        final List<Supply> reducedSupplies = reduceBySupplyBy(supplies);
        return selectByTeu(reducedSupplies, bookingNotice);
    }

    private List<Supply> reduceBySupplyBy(List<Supply> supplies) {
        final Map<SupplyBy, List<Supply>> supplyByToSupplies = supplies.stream()
                .collect(groupingBy(supply -> supply.getDetails().getSupplyBy()));

        final List<Supply> portSupplies = supplyByToSupplies.get(SupplyBy.PORT);
        if (portSupplies != null) {
            return portSupplies;
        }

        final List<Supply> serviceSupplies = supplyByToSupplies.get(SupplyBy.SERVICE);
        if (serviceSupplies != null) {
            return serviceSupplies;
        }

        return Collections.emptyList();
    }

    private Optional<Supply> selectByTeu(List<Supply> supplies, BookingNotice bookingNotice) {
        final int bookingNoticeTeu = containerCalculator.getTotalTeuQuantity(bookingNotice.getContainers());

        List<Supply> exactSupplies = supplies.stream()
                .filter(supply -> supply.getTeuQuantity() == bookingNoticeTeu)
                .collect(toList());
        if (!exactSupplies.isEmpty()) {
            return Optional.of(exactSupplies.get(0));
        }

        List<Supply> underbookedSupplies = supplies.stream()
                .filter(supply -> supply.getTeuQuantity() > bookingNoticeTeu)
                .collect(toList());
        if (!underbookedSupplies.isEmpty()) {
            return Optional.of(underbookedSupplies.get(0));
        }

        List<Supply> overbookedSupplies = supplies.stream()
                .filter(supply -> supply.getTeuQuantity() < bookingNoticeTeu)
                .collect(toList());
        if (!overbookedSupplies.isEmpty()) {
            return Optional.of(overbookedSupplies.get(0));
        }

        return Optional.empty();
    }
}
