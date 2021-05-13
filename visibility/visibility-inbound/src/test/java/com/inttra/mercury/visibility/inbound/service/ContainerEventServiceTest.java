package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class ContainerEventServiceTest {
    @Mocked
    private ContainerEventValidator containerEventValidator;

    @Mocked
    private ContainerEventDao containerEventDao;

    @Mocked
    private EventLogHandler eventLogHandler;

    private ContainerEventService containerEventService;

    @Before
    public void setup() {
        containerEventService = new ContainerEventService(containerEventValidator, containerEventDao, eventLogHandler);
    }

    @Test(expected = WebApplicationException.class)
    public void failedValidation() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        new Expectations() {{
            containerEventValidator.validate(containerEventSubmission);
            result = new WebApplicationException("mocked error");
        }};
        containerEventService.validateAndPersist(containerEventSubmission);
        fail("expected exception");
    }

    @Test
    public void validPersistence() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        ContainerEvent containerEvent = ContainerEvent.builder()
                .containerEventSubmission(containerEventSubmission)
                .build();
        new Expectations() {{
            containerEventValidator.validate(containerEventSubmission);
            result = containerEvent;
            containerEventDao.save(containerEvent);
            result = containerEvent;
        }};
        assertEquals(containerEvent, containerEventService.validateAndPersist(containerEventSubmission));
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
        new Expectations() {{
            containerEventDao.findById(id);
            result = containerEvents;
        }};
        assertEquals(containerEvents, containerEventService.getById(id));
    }

    @Test
    public void getByIdFound() {
        String id = "id";
        List<ContainerEvent> containerEvents = List.of(new ContainerEvent());
        new Expectations() {{
            containerEventDao.findById(id);
            result = containerEvents;
        }};
        assertEquals(containerEvents, containerEventService.getById(id));
    }

    @Test
    public void updateContainer() {
        ContainerEvent containerEvent = new ContainerEvent();
        new Expectations() {{
            containerEventDao.update(containerEvent);
            result = containerEvent;
        }};
        assertEquals(containerEvent, containerEventService.update(containerEvent));
    }

    @Test
    public void addContainer() {
        ContainerEvent containerEvent = new ContainerEvent();
        new Expectations() {{
            containerEventDao.save(containerEvent);
            result = containerEvent;
        }};
        assertEquals(containerEvent, containerEventService.add(containerEvent));
    }
}