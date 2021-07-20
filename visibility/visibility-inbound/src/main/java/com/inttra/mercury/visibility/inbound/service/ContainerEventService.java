package com.inttra.mercury.visibility.inbound.service;

import com.google.common.base.Strings;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class ContainerEventService {
    private static final String COMPONENT = "visibility-inbound-api";
    private final ContainerEventValidator containerEventValidator;
    private final ContainerEventDao containerEventDao;
    private EventLogHandler eventLogHandler;

    @Inject
    public ContainerEventService(ContainerEventValidator containerEventValidator,
                                 ContainerEventDao containerEventDao,
                                 EventLogHandler eventLogHandler) {
        this.containerEventValidator = containerEventValidator;
        this.containerEventDao = containerEventDao;
        this.eventLogHandler = eventLogHandler;
    }

    public ContainerEvent validateAndPersist(ContainerEventSubmission containerEventSubmission) {
        ContainerEvent containerEvent = createContainerEvent(containerEventSubmission);
        return saveContainerEvent(containerEvent);
    }

    public List<ContainerEvent> getById(String id) {
        if (Strings.isNullOrEmpty(id)) {
            return Collections.emptyList();
        }
        return containerEventDao.findById(id);
    }

    public ContainerEvent update(ContainerEvent containerEvent) {
        return containerEventDao.update(containerEvent);
    }

    public ContainerEvent add(ContainerEvent containerEvent) {
        return containerEventDao.save(containerEvent);
    }

    public ContainerEventResponse createContainerEventResponse(ContainerEventSubmission containerEventSubmission) {
        ContainerEvent containerEvent = validateAndPersist(containerEventSubmission);
        MetaData metaData = createMetadata();
        eventLogHandler.logEvent(metaData, Json.toJsonString(containerEventSubmission), COMPONENT, true, ProcessingConstants.buildContainerEventTokens(containerEvent), null);
        return new ContainerEventResponse(containerEvent.getHashKey());
    }

    private MetaData createMetadata() {
        String rootWorkflowId = UUID.randomUUID().toString();
        Map<String, String> projections = new HashMap<>();

        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                COMPONENT,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
    }

    public ContainerEvent createContainerEvent(ContainerEventSubmission containerEventSubmission) {
        return containerEventValidator.validate(containerEventSubmission);
    }

    public ContainerEvent saveContainerEvent(ContainerEvent containerEvent) {
        return containerEventDao.save(containerEvent);
    }

}
