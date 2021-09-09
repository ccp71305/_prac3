package com.inttra.mercury.visibility.common.model.external;

import com.inttra.mercury.visibility.common.TestUtil;
import com.inttra.mercury.visibility.common.model.EventClassifierCode;
import com.inttra.mercury.visibility.common.model.FullEmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class ContainerTrackingEventMessageTest {

    @Test
    public void testContainerEventMap() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("awsContainerEventModel/containerEvent.json");
        ContainerTrackingEventMessage message = new ContainerTrackingEventMessage(containerEvent);

        assertEquals("CA20", message.getCarrierScac());
        assertEquals("2222", message.getCarrierBookingReference());
        assertNull(message.getBillOfLadingNumber());
        assertEquals("896091", message.getInttraBookingReference());
        assertEquals("MEDU7562975", message.getEquipmentReference());
        assertEquals("4560", message.getEquipmentSizeTypeCode());
        assertEquals("40 High Cube Platform (4560)", message.getEquipmentSizeTypeDescription());
        assertNotNull(message.getSealNumber());
        assertEquals( "A", message.getEventTypeCode());
        assertEquals( "Arrived at Place of Delivery", message.getEventTypeDescription());
        assertEquals("20210101", message.getEventDateTime().getDateValue());
        assertEquals("USNYC", message.getEventLocation().getUnLocode());
        assertEquals(EventClassifierCode.ACT, message.getEventClassifierCode());
        assertEquals(FullEmptyIndicatorCode.L, message.getEmptyIndicatorCode());
        assertEquals(FullEmptyIndicatorCode.L.getDescription(), message.getEmptyIndicatorCodeDescription());
        assertEquals("Vessel Name", message.getVesselName());
        assertEquals("990990", message.getVesselIMONumber());
        assertEquals("Voyage", message.getVoyageNumber());
    }
}