package com.inttra.mercury.visibility.inbound.processor.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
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
