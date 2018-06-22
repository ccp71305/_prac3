package com.inttra.mercury.cam.bookingnotice.mappers;

import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.model.RichContainer;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Optional;

@Singleton
public class ContainerToRichContainerMapper {
    private final CachingContainerTypeService cachingContainerTypeService;

    @Inject
    public ContainerToRichContainerMapper(CachingContainerTypeService cachingContainerTypeService) {
        this.cachingContainerTypeService = cachingContainerTypeService;
    }

    public RichContainer toRich(Container container) {
        final Optional<ContainerType> containerTypeOptional =
                cachingContainerTypeService.getContainerType(container.getContainerISOCode());
        return containerTypeOptional
                .map(containerType -> RichContainer.builder()
                        .container(container)
                        .containerType(containerType)
                        .build())
                .orElseThrow(() -> new RuntimeException("Could not resolve the container type with code "
                        + container.getContainerISOCode()));
    }
}
