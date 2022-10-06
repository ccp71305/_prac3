package com.inttra.mercury.visibility.inbound.processor.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;

import java.util.Optional;

public interface InboundToSubmissionMapper {
    public Optional<ContainerEventSubmission> map(EdiContainerEvent inboundContainerEvent);

    public void mapTransactionDate(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public void mapCarrier(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public void mapEventTypeCode(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public void mapEventDateTime(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public void mapEventLocation(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public void mapEquipmentDetails(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public void mapReferences(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public void mapRecipients(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public void mapTransportationDetails(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public void mapComments(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission);
    public DataSourceType getSourceType();
}
