package com.inttra.mercury.visibility.processor.inbound.mapper;

import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.processor.inbound.model.DataSourceType;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import com.inttra.mercury.visibility.processor.inbound.model.Reference;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class T315Mapper extends EdiMapper {
    @Override
    public void mapComments(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        if (inboundContainerEvent.getReferences() != null) {
            containerEventSubmission.setComments(
                    inboundContainerEvent
                            .getReferences()
                            .stream()
                            .filter(Objects::nonNull)
                            .map(Reference::getComments)
                            .collect(Collectors.toList()));
        }
    }

    @Override
    public DataSourceType getSourceType() {
        return DataSourceType.T315;
    }
}
