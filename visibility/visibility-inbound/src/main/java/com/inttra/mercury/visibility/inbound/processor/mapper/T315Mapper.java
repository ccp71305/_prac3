package com.inttra.mercury.visibility.inbound.processor.mapper;

import com.google.common.collect.Lists;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.common.Strings;

import java.util.Arrays;

@Slf4j
public class T315Mapper extends EdiMapper {
    // Get last reference with a comment and use it as the transaction's comment
    @Override
    public void mapComments(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        if (StringUtils.isNotBlank(inboundContainerEvent.getComment())) {
            containerEventSubmission.setComments(Arrays.asList(inboundContainerEvent.getComment()));
        } else if (inboundContainerEvent.getReferences() != null) {
            inboundContainerEvent.getReferences()
                    .stream()
                    .filter(reference -> reference != null &&
                            reference.getReferenceIdentifier() != null &&
                            !Strings.isNullOrEmpty(reference.getReferenceIdentifier().getIdentifierType()) &&
                            !Strings.isNullOrEmpty(reference.getReferenceIdentifier().getIdentifierValue()) &&
                            !Strings.isNullOrEmpty(reference.getComments()))
                    .reduce((first, second) -> second)
                    .ifPresent(reference -> containerEventSubmission.setComments(Lists.newArrayList(reference.getComments())));
        }
    }

    @Override
    public DataSourceType getSourceType() {
        return DataSourceType.T315;
    }
}
