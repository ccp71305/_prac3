package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;

import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ContainerEventServiceTest {
    @Mock
    private ContainerEventValidator containerEventValidator;

    @Mock
    private ContainerEventDao containerEventDao;

    @Mock
    private EventLogHandler eventLogHandler;

    private ContainerEventService containerEventService;

    @BeforeEach
    public void setup() {
        containerEventService = new ContainerEventService(containerEventValidator, containerEventDao, eventLogHandler);
    }

    @Test
    public void failedValidation() {
        MetaData metaData = getDefaultMetaData();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        when( containerEventValidator.validate(containerEventSubmission)).thenThrow(new WebApplicationException("mocked error"));
        assertThrows(WebApplicationException.class, ()->containerEventService.validateAndPersist(containerEventSubmission, metaData));
    }

    @Test
    public void validPersistence() {
        MetaData metaData = getDefaultMetaData();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        ContainerEvent containerEvent = ContainerEvent.builder()
                .containerEventSubmission(containerEventSubmission)
                .build();
        when(containerEventValidator.validate(containerEventSubmission)).thenReturn(containerEvent);
        when(containerEventDao.save(containerEvent)).thenReturn(containerEvent);
        assertEquals(containerEvent, containerEventService.validateAndPersist(containerEventSubmission, metaData));
    }

    @Test
    public void getByIdWithNullValue() {
        String id = null;
        assertEquals(0, containerEventService.getById(id).size());
    }

    @Test
    public void getByIdNotFound() {
        String id = "id";
        List<ContainerEvent> containerEvents = Collections.emptyList();
        when(containerEventDao.findById(id)).thenReturn(containerEvents);
        assertEquals(containerEvents, containerEventService.getById(id));
    }

    @Test
    public void getByIdFound() {
        String id = "id";
        List<ContainerEvent> containerEvents = List.of(new ContainerEvent());
        when(containerEventDao.findById(id)).thenReturn(containerEvents);
        assertEquals(containerEvents, containerEventService.getById(id));
    }

    private MetaData getDefaultMetaData() {
        String rootWorkflowId = "workflowid";
        Map<String, String> projections = new HashMap<>();
        LocalDateTime localDateTime = LocalDateTime.of(2021, 1, 1, 0, 0, 0, 0);

        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                "COMPONENT",
                localDateTime)
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
    }
}