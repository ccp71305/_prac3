package com.inttra.mercury.visibility.processor.inbound.mapper;

import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.processor.inbound.model.DataSourceType;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

@Slf4j
public class IFTSTAMapper extends EdiMapper {

    @Override
    public void mapComments(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        containerEventSubmission.setComments(Arrays.asList(inboundContainerEvent.getComment()));
    }

    @Override
    public DataSourceType getSourceType() {
        return DataSourceType.IFTSTA;
    }
}
