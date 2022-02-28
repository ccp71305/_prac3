package com.inttra.mercury.visibility.inbound.service.versions.v1;

import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.versions.v1.containerEvent.ContainerEvent_v1;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.versions.v1.containerEvent.ContainerEventSubmission_v1;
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

    public List<ContainerEvent_v1> getById(String id) {
        List<ContainerEvent> latestContainerEventModel = containerEventService.getById(id);
        return latestContainerEventModel.stream()
                .map(containerEvent -> {
                    String latestVersion = Json.toJsonString(containerEvent);
                    return Json.fromJsonString(latestVersion, ContainerEvent_v1.class);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public ContainerEventResponse createContainerEvent(ContainerEventSubmission_v1 containerEventSubmission) {
        String ceAsString = Json.toJsonString(containerEventSubmission);
        ContainerEventSubmission latestVersion = Json.fromJsonString(ceAsString, ContainerEventSubmission.class);
        return containerEventService.createContainerEvent(latestVersion);
    }

}
