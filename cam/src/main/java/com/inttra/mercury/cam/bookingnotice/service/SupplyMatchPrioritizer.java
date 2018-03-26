package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;

import javax.annotation.Nonnull;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

public class SupplyMatchPrioritizer {
    private final CachingContainerTypeService cachingContainerTypeService;

    @Inject
    public SupplyMatchPrioritizer(CachingContainerTypeService cachingContainerTypeService) {
        this.cachingContainerTypeService = cachingContainerTypeService;
    }

    public Optional<Supply> getBestMatch(@Nonnull List<Supply> supplies, @Nonnull BookingNotice bookingNotice) {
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
        final int bookingNoticeTeu = getTeuFrom(bookingNotice).intValue();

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

    private Float getTeuFrom(BookingNotice bookingNotice) {
        Container container = getContainerFrom(bookingNotice);
        ContainerType containerType = cachingContainerTypeService.getContainerType(container.getContainerISOCode())
                .orElseThrow(() -> new InvalidBookingNoticeException("Unable to find container: " + container.getContainerISOCode()));
        return TeuUtil.calculateTeu(containerType, container.getCount());
    }

    private Container getContainerFrom(BookingNotice bookingNotice) {
        List<Container> containers = bookingNotice.getContainers();
        if (containers.isEmpty() || containers.size() > 1) {
            throw new InvalidBookingNoticeException("Only one container per bookingNotice is supported.");
        }
        return containers.get(0);
    }
}
