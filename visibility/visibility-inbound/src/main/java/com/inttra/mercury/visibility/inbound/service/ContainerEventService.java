package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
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
    private Clock clock;

    @Inject
    public ContainerEventService(ContainerEventValidator containerEventValidator,
                                 ContainerEventDao containerEventDao,
                                 EventLogHandler eventLogHandler, Clock clock) {
        this.containerEventValidator = containerEventValidator;
        this.containerEventDao = containerEventDao;
        this.eventLogHandler = eventLogHandler;
        this.clock = clock;
    }

    public ContainerEvent validateAndPersist(ContainerEventSubmission containerEventSubmission, MetaData sourceMetaData) {
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        MetaData strippedMetaData = containerEventDao.removeUnwantedAttributes(sourceMetaData, clock);
        containerEvent.setMetaData(strippedMetaData);
        containerEvent = containerEventDao.save(containerEvent);
        log.info("Created Container Event {}, Create Timestamp: {}", containerEvent.getHashKey(), containerEvent.getCreatedDate());
        return containerEvent;
    }

    public List<ContainerEvent> getById(String id) {
        if (StringUtils.isBlank(id)) {
            return Collections.emptyList();
        }
        return containerEventDao.findById(id);
    }

    public ContainerEventResponse createContainerEvent(ContainerEventSubmission containerEventSubmission) {
        try {
            MetaData metaData = createMetadata();
            ContainerEvent containerEvent = validateAndPersist(containerEventSubmission, metaData);
            eventLogHandler.logEvent(metaData, JsonSupport.toJsonString(containerEventSubmission), COMPONENT, true, ProcessingConstants.buildContainerEventTokens(containerEvent), null);
            return new ContainerEventResponse(containerEvent.getHashKey());
        } catch (WebApplicationException wae) {
            log.warn("Failed to process inbound message due to {}", wae.getMessage());
            throw wae;
        } catch (Exception e) {
            log.error("Critical error occurred", e);
            throw e;
        }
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
}
