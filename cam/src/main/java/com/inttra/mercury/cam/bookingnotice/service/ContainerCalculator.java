package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class ContainerCalculator {
    private final CachingContainerTypeService cachingContainerTypeService;

    @Inject
    public ContainerCalculator(CachingContainerTypeService cachingContainerTypeService) {
        this.cachingContainerTypeService = cachingContainerTypeService;
    }

    public List<Integer> getTeuQuantities(List<Container> containers) {
        List<Integer> containerTeus = new ArrayList<>();
        for (Container container : containers) {
            Optional<ContainerType> containerType = cachingContainerTypeService.getContainerType(container.getContainerISOCode());
            if (containerType.isPresent()) {
                int teu = TeuUtil.calculateRoundedUpTeu(containerType.get(), container.getCount());
                containerTeus.add(teu);
            }
        }
        return containerTeus;
    }

    public int getTotalTeuQuantity(List<Container> containers) {
        return getTeuQuantities(containers).stream()
                .mapToInt(Integer::intValue)
                .sum();
    }
}
