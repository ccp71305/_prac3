package com.inttra.mercury.visibility.inbound.processor.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class T315MapperTest {
    private T315Mapper t315Mapper;

    @BeforeEach
    public void setup() {
        t315Mapper = new T315Mapper();
    }

    @Test
    public void testCommentsFromReferenceWithoutComment() {
        EdiContainerEvent inboundEdi = EdiMapperUtil.createInboundContainerEvent();
        String comment = "this is a comment";
        inboundEdi.setReferences(List.of(EdiMapperUtil.createReference("id", "CarrierBookingReference", comment)));
        inboundEdi.setComment(null);

        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        t315Mapper.mapComments(inboundEdi, containerEventSubmission);
        assertEquals(comment, containerEventSubmission.getComments().get(0));
    }

    @Test
    public void testCommentsFromCommentsWithoutReferenceComment() {
        EdiContainerEvent inboundEdi = EdiMapperUtil.createInboundContainerEvent();
        inboundEdi.setReferences(List.of(EdiMapperUtil.createReference("id", "CarrierBookingReference", null)));

        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        t315Mapper.mapComments(inboundEdi, containerEventSubmission);
        assertEquals(inboundEdi.getComment(), containerEventSubmission.getComments().get(0));
    }

    @Test
    public void testCommentsFromCommentsWithReferenceComment() {
        EdiContainerEvent inboundEdi = EdiMapperUtil.createInboundContainerEvent();
        String comment = "this is a comment";
        inboundEdi.setReferences(List.of(EdiMapperUtil.createReference("id", "CarrierBookingReference", comment)));

        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        t315Mapper.mapComments(inboundEdi, containerEventSubmission);
        assertEquals(inboundEdi.getComment(), containerEventSubmission.getComments().get(0));
    }
}