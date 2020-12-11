package com.inttra.mercury.visibility.processor.inbound.mapper;

import com.google.common.collect.Lists;
import com.inttra.mercury.visibility.processor.inbound.model.Date;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import com.inttra.mercury.visibility.processor.inbound.model.EquipmentDetail;
import com.inttra.mercury.visibility.processor.inbound.model.Identifier;
import com.inttra.mercury.visibility.processor.inbound.model.Location;
import com.inttra.mercury.visibility.processor.inbound.model.Participant;
import com.inttra.mercury.visibility.processor.inbound.model.Reference;
import com.inttra.mercury.visibility.processor.inbound.model.Transportation;

import java.util.List;

public class EdiMapperUtil {

    public static EdiContainerEvent createInboundContainerEvent() {
        EdiContainerEvent inboundContainerEvent = new EdiContainerEvent();
        inboundContainerEvent.setParticipants(createParticipant());
        inboundContainerEvent.setReferences(createReferences());
        inboundContainerEvent.setEventCode("eventCode");
        inboundContainerEvent.setEventDate(createDate(null));
        inboundContainerEvent.setComment("comment");
        inboundContainerEvent.setEventLocation(createLocation(null));
        inboundContainerEvent.setTransportation(createTransportation());
        inboundContainerEvent.setEquipmentDetail(createEquipmentDetail());
        return inboundContainerEvent;
    }

    public static List<Participant> createParticipant() {
        return List.of(new Participant("Carrier", new Identifier("SCAC_CODE", "Scac")));
    }

    public static Reference createReference(String type, String value, String comment) {
        return new Reference(new Identifier(value, type), comment);
    }

    public static List<Reference> createReferences() {
        return List.of(
                createReference("CarrierBookingReference", "BN", null),
                createReference("SealNumber", "SN", null),
                createReference("BillOfLadingNumber", "BM", null),
                createReference("Customer", "4F", null)
        );
    }

    public static Date createDate(String dateType) {
        return new Date("202001022100", "CCYYMMDDHHMM", dateType);
    }

    public static Location createLocation(String locationType) {
        return new Location(new Identifier("USNYC", "UnlocOrAlias"), "loc Name", locationType, null, null);
    }

    public static Transportation createTransportation() {
        Transportation transportation = new Transportation();
        transportation.setTransportStage("MainCarriage");
        transportation.setVoyageNumber("voyage");
        transportation.setTransportMode("Maritime");
        transportation.setVesselOperator("operator");
        transportation.setVesselIdentifier(new Identifier("909090", "ImoNumber"));
        transportation.setVesselName("vessel");
        transportation.setVesselCountryFlag("US");

        Location portOfLoad = createLocation("PortOfLoad");
        portOfLoad.setLocationDates(List.of(createDate("EstimatedDepartureDate")));

        Location portOfDischarge = createLocation("PortOfDischarge");
        portOfDischarge.setLocationDates(List.of(createDate("EstimatedArrivalDate")));

        transportation.setTransportationLocations(Lists.newArrayList(portOfLoad, portOfDischarge));
        return transportation;
    }

    public static EquipmentDetail createEquipmentDetail() {
        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentClass("Container");
        equipmentDetail.setEquipmentIdentifier("PBOB1234567");
        equipmentDetail.setEquipmentTypeIdentifier(new Identifier("42GP", "ISO"));
        equipmentDetail.setEquipmentStatus("Empty");
        return equipmentDetail;
    }
}
