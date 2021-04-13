package com.inttra.mercury.visibility.inbound.service;

import com.google.common.base.Strings;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;

@Slf4j
public class ContainerEventService {
    private final ContainerEventValidator containerEventValidator;
    private final ContainerEventDao containerEventDao;

    @Inject
    public ContainerEventService(ContainerEventValidator containerEventValidator,
                                 ContainerEventDao containerEventDao) {
        this.containerEventValidator = containerEventValidator;
        this.containerEventDao = containerEventDao;
    }

    public ContainerEvent validateAndPersist(ContainerEventSubmission containerEventSubmission) {
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        return containerEventDao.save(containerEvent);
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
}
