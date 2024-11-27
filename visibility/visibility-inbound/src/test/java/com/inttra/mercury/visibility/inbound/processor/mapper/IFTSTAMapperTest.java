package com.inttra.mercury.visibility.inbound.processor.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class IFTSTAMapperTest {

    private IFTSTAMapper iFTSTAMapper;

    @BeforeEach
    public void setup() {
        iFTSTAMapper = new IFTSTAMapper();
    }

    @Test
    public void testCommentsSize() {
        EdiContainerEvent inboundEdi = EdiMapperUtil.createInboundContainerEvent();
        String comment = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZ";
        inboundEdi.setComment(comment);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        iFTSTAMapper.mapComments(inboundEdi, containerEventSubmission);
        assertEquals(inboundEdi.getComment(), containerEventSubmission.getComments().get(0));
    }

}