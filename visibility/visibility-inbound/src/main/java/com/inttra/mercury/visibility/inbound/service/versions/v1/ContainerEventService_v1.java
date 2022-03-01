package com.inttra.mercury.visibility.inbound.service.versions.v1;

import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.versions.v1.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.versions.v1.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.inbound.service.ContainerEventService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class ContainerEventService_v1 {
    private final ContainerEventService containerEventService;

    @Inject
    public ContainerEventService_v1(ContainerEventService containerEventService) {
        this.containerEventService = containerEventService;
    }

    public List<ContainerEvent> getById(String id) {
        List<com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent> latestContainerEventModel = containerEventService.getById(id);
        return latestContainerEventModel.stream()
                .map(containerEvent -> {
                    String latestVersion = Json.toJsonString(containerEvent);
                    return Json.fromJsonString(latestVersion, ContainerEvent.class);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public ContainerEventResponse createContainerEvent(ContainerEventSubmission containerEventSubmission) {
        String ceAsString = Json.toJsonString(containerEventSubmission);
        com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission latestVersion = Json.fromJsonString(ceAsString, com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission.class);
        return containerEventService.createContainerEvent(latestVersion);
    }

}
