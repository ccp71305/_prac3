package com.inttra.mercury.visibility.itv.processor;

import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.itv.processor.model.Address;
import com.inttra.mercury.visibility.itv.processor.model.Carrier;
import com.inttra.mercury.visibility.itv.processor.model.Conveyance;
import com.inttra.mercury.visibility.itv.processor.model.EndLocation;
import com.inttra.mercury.visibility.itv.processor.model.GPSEvent;
import com.inttra.mercury.visibility.itv.processor.model.GeoCoordinates;
import com.inttra.mercury.visibility.itv.processor.model.MainParty;
import com.inttra.mercury.visibility.itv.processor.model.Party;
import com.inttra.mercury.visibility.itv.processor.model.ShipmentUnit;
import com.inttra.mercury.visibility.itv.processor.model.StartLocation;
import com.inttra.mercury.visibility.itv.processor.model.TransportLeg;
import com.inttra.mercury.visibility.itv.processor.model.Upsert;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;


public class ITVGPSEventMapperTest {
    private static final String SCAC = "scac";
    private static final String EVENT_TYPE_CODE = "CI";
    private static final String EVENT_DATE_VALUE = "20200101";
    private static final DateFormat EVENT_DATE_FORMAT = DateFormat.CCYYMMDD;


    private ITVGPSEventMapper itvgpsEventMapper = new ITVGPSEventMapper();

    @Test
    public void nullInput() {
        assertNull(itvgpsEventMapper.createContainerEventSubmission(null));
    }

    @Test
    public void nullCarrier() {
        Upsert upsert = createUpsert();
        upsert.setCarrier(null);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapCarrier(upsert, containerEventSubmission);
        assertNull(containerEventSubmission.getCarrierScac());
    }

    @Test
    public void validCarrier() {
        Upsert upsert = createUpsert();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapCarrier(upsert, containerEventSubmission);
        assertEquals(upsert.getCarrier().getScac(), containerEventSubmission.getCarrierScac());
    }

    @Test
    public void multipleEvents() {
        Upsert upsert = createUpsert();
        upsert.getEvents().add(new GPSEvent("other", null, null, null, null));
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapEventTypeCode(upsert, containerEventSubmission);
        assertEquals(ProcessingConstants.GPS_EVENT_CODE, containerEventSubmission.getEventTypeCode());
    }

    @Test
    public void nullEvent() {
        Upsert upsert = createUpsert();
        upsert.getEvents().get(0).setCode(null);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapEventTypeCode(upsert, containerEventSubmission);
        assertNull(containerEventSubmission.getEventTypeCode());
    }

    @Test
    public void invalidEvent() {
        Upsert upsert = createUpsert();
        upsert.getEvents().get(0).setCode("bad");
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapEventTypeCode(upsert, containerEventSubmission);
        assertNull(containerEventSubmission.getEventTypeCode());
    }

    @Test
    public void validEvent() {
        Upsert upsert = createUpsert();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapEventTypeCode(upsert, containerEventSubmission);
        assertEquals(ProcessingConstants.GPS_EVENT_CODE, containerEventSubmission.getEventTypeCode());
    }

    @Test
    public void nullEventDateTime() {
        Upsert upsert = createUpsert();
        upsert.getEvents().get(0).setEventDateTime(null);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapEventDateTime(upsert, containerEventSubmission);
        assertNull(containerEventSubmission.getEventDateTime());
    }

    @Test
    public void validEventDateTime() {
        Upsert upsert = createUpsert();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapEventDateTime(upsert, containerEventSubmission);
        assertEquals("202001010000", containerEventSubmission.getEventDateTime().getDateValue());
        assertEquals(DateFormat.CCYYMMDDHHMM, containerEventSubmission.getEventDateTime().getDateFormat());
    }

    @Test
    public void validEventLocation() {
        Upsert upsert = createUpsert();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapEventLocation(upsert, containerEventSubmission);
        assertEquals(upsert.getTransportLeg().getEndLocation().getCode(),
                containerEventSubmission.getEventLocation().getIdentifierValue());
    }

    @Test
    public void validEquipmentDetails() {
        Upsert upsert = createUpsert();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapEquipmentDetails(upsert, containerEventSubmission);
        assertEquals(upsert.getShipmentUnit().getEquipmentId(),
                containerEventSubmission.getEquipmentDetails().getEquipmentReference());
        assertEquals(upsert.getShipmentUnit().getShipmentDescription(),
                containerEventSubmission.getEquipmentDetails().getEquipmentSizeTypeCode());
        assertEquals(EmptyIndicatorCode.Laden,
                containerEventSubmission.getEquipmentDetails().getEmptyIndicatorCode());
    }

    @Test
    public void validReferences() {
        Upsert upsert = createUpsert();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapReferences(upsert, containerEventSubmission);
        assertEquals(upsert.getBillOfLading(),
                containerEventSubmission.getReferences()
                        .stream()
                        .filter(ref -> ReferenceType.BillOfLadingNumber == ref.getReferenceType())
                        .findFirst()
                        .map(Reference::getReferenceValue)
                        .orElse(""));

        assertEquals(upsert.getBookingNumber(),
                containerEventSubmission.getReferences()
                        .stream()
                        .filter(ref -> ReferenceType.CarrierBookingReference == ref.getReferenceType())
                        .findFirst()
                        .map(Reference::getReferenceValue)
                        .orElse(""));
    }

    @Test
    public void validTransportationDetails() {
        Upsert upsert = createUpsert();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        itvgpsEventMapper.mapTransportationDetails(upsert, containerEventSubmission);
        assertEquals(upsert.getEvents().get(0).getGeoCoordinates().getLatitude(),
                containerEventSubmission.getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLatitude());

        assertEquals(upsert.getTransportLeg().getConveyance().getName(),
                containerEventSubmission.getTransportationDetails().getVesselDetails().getVesselName());
    }

    @Test
    public void testMapAll() {
        assertNull(itvgpsEventMapper.createContainerEventSubmission(null));
        Upsert upsert = createUpsert();
        ContainerEventSubmission containerEventSubmission = itvgpsEventMapper.createContainerEventSubmission(upsert);
        assertNotNull(containerEventSubmission);
        assertNotNull(containerEventSubmission.getCarrierScac());
        assertNotNull(containerEventSubmission.getEventTypeCode());
        assertNotNull(containerEventSubmission.getEventDateTime());
        assertNotNull(containerEventSubmission.getEventLocation());
        assertNotNull(containerEventSubmission.getEquipmentDetails());
        assertNotNull(containerEventSubmission.getReferences());
        assertNotNull(containerEventSubmission.getTransportationDetails());
    }

    @Test
    public void testCreateContainerEVentSubmission() {
        Upsert upsert = createUpsert();
        ContainerEventSubmission containerEventSubmission = itvgpsEventMapper.createContainerEventSubmission(upsert);
       assertNotNull(containerEventSubmission);
    }

    public static Upsert createUpsert() {
        Upsert upsert = new Upsert();
        upsert.setPrimaryKey("sample");
        upsert.setVersion("version");
        upsert.setShipmentId("id");
        upsert.setBookingNumber("bkNum");
        upsert.setBillOfLading("bol");
        upsert.setTransportMode("mode");

        LocalDateTime localDateTime = LocalDateTime.of(2020, 1, 1, 0, 0, 0, 0);
        GPSEvent gpsEvent = new GPSEvent();
        gpsEvent.setCode(ITVGPSEventMapper.ITV_GPS_EVENT_CODE);
        gpsEvent.setEventDateTime(localDateTime);
        gpsEvent.setDescription("desc");
        gpsEvent.setGeoCoordinates(new GeoCoordinates("-1", "-1"));
        gpsEvent.setGpsUpdateDate(localDateTime);
        upsert.setEvents(newList(gpsEvent));

        upsert.setCarrier(new Carrier("scac", "name"));

        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setId("ID");
        StartLocation startLocation = new StartLocation();
        startLocation.setCode("START");
        startLocation.setAddress(new Address());
        startLocation.setEstimatedDepartureDate(localDateTime);
        transportLeg.setStartLocation(startLocation);

        EndLocation endLocation = new EndLocation();
        endLocation.setCode("END");
        endLocation.setAddress(new Address());
        endLocation.setEstimatedArrivalDate(localDateTime);
        transportLeg.setEndLocation(endLocation);

        Conveyance conveyance = new Conveyance();
        conveyance.setId("lloyds");
        conveyance.setName("vessel");
        transportLeg.setConveyance(conveyance);
        upsert.setTransportLeg(transportLeg);

        MainParty mainParty = new MainParty();
        mainParty.setId("id");
        upsert.setMainParty(mainParty);

        Party party = new Party();
        party.setRole("role");
        party.setEnid("id");
        party.setExternalId("inttra id");
        upsert.setAdditionalParties(newList(party));

        upsert.setAttributes(Map.of("tenantId", "INTTRA", "originatorPlatformNo", "2013600875B"));
        upsert.setSourceSystem("itv");
        upsert.setShipmentUnit(new ShipmentUnit("cntrnum", "isotype"));

        return upsert;
    }

    private static <T> List<T> newList(T object) {
        List<T> list = new ArrayList<>();
        list.add(object);
        return list;
    }
}