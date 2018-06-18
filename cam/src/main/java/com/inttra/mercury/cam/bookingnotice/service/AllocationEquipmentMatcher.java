package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Data;
import lombok.NonNull;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Slf4j
public class AllocationEquipmentMatcher {
    private final CachingContainerTypeService cachingContainerTypeService;

    @Inject
    public AllocationEquipmentMatcher(CachingContainerTypeService cachingContainerTypeService) {
        this.cachingContainerTypeService = cachingContainerTypeService;
    }

    public List<AllocationContainerMatch> getBestMatches(@NonNull List<RichAllocation> allocationsMatchedByBNHeader,
                                                         @NonNull BookingNotice bookingNotice) {
        if (allocationsMatchedByBNHeader.isEmpty()) {
            return Collections.emptyList();
        }

        final List<ExtendedAllocation> extendedAllocations = allocationsMatchedByBNHeader.stream()
                .map(this::tryCreateExtendedAllocation)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(toList());

        final List<ExtendedContainer> extendedContainers = bookingNotice.getContainers().stream()
                .map(this::createExtendedContainer)
                .collect(toList());

        return extendedContainers.stream()
                .map(extendedContainer -> {
                    final ExtendedAllocation bestMatch = getBestMatch(extendedAllocations, extendedContainer);
                    bestMatch.setMatched(true);
                    return AllocationContainerMatch.builder()
                            .allocation(bestMatch.getAllocation())
                            .supply(bestMatch.getSupply())
                            .bookingNotice(bookingNotice)
                            .bookingContainer(extendedContainer.getContainer())
                            .bookingContainerType(extendedContainer.getContainerType())
                            .build();
                })
                .collect(toList());
    }

    private ExtendedAllocation getBestMatch(List<ExtendedAllocation> extendedAllocations,
                                            ExtendedContainer extendedContainer) {
        final Comparator<ExtendedAllocation> equipmentComparator = createEquipmentComparator();

        final Optional<ExtendedAllocation> exactEquipment = extendedAllocations.stream()
                .filter(allocation -> Objects.equals(allocation.getContainerType().getTypeCode(),
                        extendedContainer.getContainerType().getTypeCode()))
                .max(equipmentComparator);
        if (exactEquipment.isPresent()) {
            return exactEquipment.get();
        }

        final Optional<ExtendedAllocation> relatedEquipment = extendedAllocations.stream()
                .filter(allocation -> Objects.equals(allocation.getContainerType().getDisplayCategory(),
                        extendedContainer.getContainerType().getDisplayCategory()))
                .max(equipmentComparator);
        if (relatedEquipment.isPresent()) {
            return relatedEquipment.get();
        }

        final Optional<ExtendedAllocation> genericEquipment = extendedAllocations.stream()
                .filter(allocation -> Objects.equals(allocation.getContainerType().getTypeCode(),
                        ContainerType.GENERIC_CONTAINER_CODE))
                .max(equipmentComparator);
        if (genericEquipment.isPresent()) {
            return genericEquipment.get();
        }

        final Optional<ExtendedAllocation> noEquipment = extendedAllocations.stream()
                .max(createTeuQuantityComparator());
        return noEquipment.get();
    }

    private Comparator<ExtendedAllocation> createTeuQuantityComparator() {
        return Comparator
                .comparingInt(allocation -> allocation.getAllocation().getQuantity());
    }

    private Comparator<ExtendedAllocation> createIsNotMatchedComparator() {
        Comparator<ExtendedAllocation> byIsMatched = (a1, a2) ->
                Boolean.compare(a1.isMatched, a2.isMatched);
        return byIsMatched.reversed();
    }

    private Comparator<ExtendedAllocation> createEquipmentComparator() {
        return createIsNotMatchedComparator()
                .thenComparing(createTeuQuantityComparator());
    }

    private Optional<ExtendedAllocation> tryCreateExtendedAllocation(RichAllocation richAllocation) {
        final String containerTypeCode = richAllocation.getForecast().getDetails().getContainerType();

        final Optional<ContainerType> containerTypeOptional =
                cachingContainerTypeService.getContainerType(containerTypeCode);
        if (!containerTypeOptional.isPresent()) {
            log.error("Could not resolve the container type with code " + containerTypeCode);
        }

        return containerTypeOptional
                .map(containerType -> new ExtendedAllocation(richAllocation.getAllocation(),
                        richAllocation.getSupply(), containerType));
    }

    private ExtendedContainer createExtendedContainer(Container container) {
        final Optional<ContainerType> containerTypeOptional =
                cachingContainerTypeService.getContainerType(container.getContainerISOCode());
        return containerTypeOptional
                .map(containerType -> new ExtendedContainer(container, containerType))
                .orElseThrow(() -> new RuntimeException("Could not resolve the container type with code "
                        + container.getContainerISOCode()));
    }

    @Data
    private final class ExtendedAllocation {
        private final Allocation allocation;
        private final Supply supply;
        private final ContainerType containerType;
        private boolean isMatched;
    }

    @Value
    private final class ExtendedContainer {
        private final Container container;
        private final ContainerType containerType;
    }
}
