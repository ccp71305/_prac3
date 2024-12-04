package com.inttra.mercury.visibility.inbound.processor.mapper;

import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselCoordinates;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.processor.model.Identifier;
import com.inttra.mercury.visibility.inbound.processor.model.InboundProcessConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;


public class IFTSTAMapperTest {

    private IFTSTAMapper iFTSTAMapper;

    @BeforeEach
    public void setup() {
        iFTSTAMapper = new IFTSTAMapper();
    }

    @Test
    public void testCommentsSizeAndTransactionDate() {
        EdiContainerEvent inboundEdi = EdiMapperUtil.createInboundContainerEvent();
        inboundEdi.setInterchangeDate("20241212");
        inboundEdi.setInterchangeTime("1201");
        String comment = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZ";
        inboundEdi.setComment(comment);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        iFTSTAMapper.mapComments(inboundEdi, containerEventSubmission);
        assertEquals(inboundEdi.getComment(), containerEventSubmission.getComments().get(0));

        iFTSTAMapper.mapTransactionDate(inboundEdi, containerEventSubmission);
        assertEquals(DateFormat.CCYYMMDDHHMM, containerEventSubmission.getTransactionCreateDate().getDateFormat());
        assertEquals("202412121201", containerEventSubmission.getTransactionCreateDate().getDateValue());

        inboundEdi.setInterchangeDate("241212");
        inboundEdi.setInterchangeTime("1201");
        iFTSTAMapper.mapTransactionDate(inboundEdi, containerEventSubmission);
        assertEquals(DateFormat.YYMMDDHHMM, containerEventSubmission.getTransactionCreateDate().getDateFormat());
        assertEquals("2412121201", containerEventSubmission.getTransactionCreateDate().getDateValue());

        inboundEdi.setInterchangeDate("20241212");
        inboundEdi.setInterchangeTime("120101");
        iFTSTAMapper.mapTransactionDate(inboundEdi, containerEventSubmission);
        assertEquals(DateFormat.CCYYMMDDHHMMSS, containerEventSubmission.getTransactionCreateDate().getDateFormat());
        assertEquals("20241212120101", containerEventSubmission.getTransactionCreateDate().getDateValue());

        inboundEdi.setInterchangeDate("24");
        inboundEdi.setInterchangeTime("12");
        iFTSTAMapper.mapTransactionDate(inboundEdi, containerEventSubmission);
        assertNull(containerEventSubmission.getTransactionCreateDate());

        inboundEdi.setInterchangeDate("20241212");
        inboundEdi.setInterchangeTime("12");
        iFTSTAMapper.mapTransactionDate(inboundEdi, containerEventSubmission);
        assertNull(containerEventSubmission.getTransactionCreateDate());
    }

    @Test
    public void testMapCarrier(){
        EdiContainerEvent inboundEdi = EdiMapperUtil.createInboundContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();

        inboundEdi.setParticipants(Collections.emptyList());
        iFTSTAMapper.mapCarrier(inboundEdi, containerEventSubmission);
        assertNull(containerEventSubmission.getCarrierScac());
    }

    @Test
    public void testMapVesselDetails(){
        TransportationDetail transportationDetail = new TransportationDetail();
        EdiContainerEvent inboundEdi = EdiMapperUtil.createInboundContainerEvent();
        Identifier identifier = new Identifier();
        identifier.setIdentifierType(InboundProcessConstants.MMSI_Number);
        identifier.setIdentifierValue("mmsi");
        inboundEdi.getTransportation().setVesselIdentifier(identifier);

        iFTSTAMapper.mapVesselDetail(inboundEdi, transportationDetail);
        assertNotNull(transportationDetail.getVesselDetails().getMmsiNumber());

        transportationDetail.getVesselDetails().setMmsiNumber(null);
        identifier.setIdentifierType(null);
        identifier.setIdentifierValue("mmsi");
        iFTSTAMapper.mapVesselDetail(inboundEdi, transportationDetail);
        assertNull(transportationDetail.getVesselDetails().getMmsiNumber());

        VesselCoordinates vesselCoordinates = VesselCoordinates.builder().latitude("123").longitude("456").build();
        inboundEdi.getTransportation().setVesselCoordinates(vesselCoordinates);
        iFTSTAMapper.mapVesselDetail(inboundEdi, transportationDetail);
        assertNotNull(transportationDetail.getVesselDetails().getLastKnownCoordinates());

        transportationDetail.getVesselDetails().setLastKnownCoordinates(null);
        inboundEdi.getTransportation().setVesselCoordinates(null);
        iFTSTAMapper.mapVesselDetail(inboundEdi, transportationDetail);
        assertNull(transportationDetail.getVesselDetails().getLastKnownCoordinates());
    }
}