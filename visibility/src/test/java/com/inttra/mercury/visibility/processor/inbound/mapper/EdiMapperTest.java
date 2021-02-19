package com.inttra.mercury.visibility.processor.inbound.mapper;

import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.processor.inbound.model.DataSourceType;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.visibility.processor.inbound.mapper.EdiMapperUtil.createInboundContainerEvent;
import static com.inttra.mercury.visibility.processor.inbound.mapper.EdiMapperUtil.createReference;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class EdiMapperTest {
    private final EdiMapper mapper = new EdiMapper() {
        @Override
        public void mapComments(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
            // do nothing
        }
        @Override
        public DataSourceType getSourceType() {
            return null;
         }
    };

    @Test
    public void nullInboundContainerEvent() {
        Optional<ContainerEventSubmission> result = mapper.map(null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void missingParticipant() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setParticipants(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getCarrierScac());
    }

    @Test
    public void missingParticipantIdentifier() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getParticipants().get(0).setParticipantIdentifier(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getCarrierScac());
    }

    @Test
    public void missingParticipantIdentifierValue() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getParticipants().get(0).getParticipantIdentifier().setIdentifierValue(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getCarrierScac());
    }

    @Test
    public void validParticipant() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(ediContainerEvent.getParticipants().get(0).getParticipantIdentifier().getIdentifierValue(), result.get().getCarrierScac());
    }

    @Test
    public void emptyEventTypeCode() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setEventCode("");
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(ediContainerEvent.getEventCode(), result.get().getEventTypeCode());
    }

    @Test
    public void nullEventTypeCode() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setEventCode(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEventTypeCode());
    }

    @Test
    public void nullEventDate() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setEventDate(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEventDateTime());
    }

    @Test
    public void nullEventDateValue() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getEventDate().setDateValue(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEventDateTime());
    }

    @Test
    public void emptyEventDateFormat() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getEventDate().setDateFormat("");
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEventDateTime());
    }

    @Test
    public void invalidEventDateFormat() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getEventDate().setDateFormat("bad");
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEventDateTime().getDateFormat());
    }

    @Test
    public void validEventDate() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(ediContainerEvent.getEventDate().getDateValue(), result.get().getEventDateTime().getDateValue());
        assertEquals(ediContainerEvent.getEventDate().getDateFormat(), result.get().getEventDateTime().getDateFormat().name());
    }

    @Test
    public void nullEventLocation() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setEventLocation(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEventLocation());
    }

    @Test
    public void nullEventLocationIdentifier() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getEventLocation().setLocationIdentifier(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEventLocation());
    }

    @Test
    public void emptyEventLocationIdentifierValue() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getEventLocation().getLocationIdentifier().setIdentifierValue("");
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEventLocation());
    }

    @Test
    public void validEventLocation() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(ediContainerEvent.getEventLocation().getLocationName(), result.get().getEventLocation().getName());
        assertEquals(ediContainerEvent.getEventLocation().getLocationIdentifier().getIdentifierValue(), result.get().getEventLocation().getIdentifierValue());
        assertEquals(LocationIdentifierType.UnlocOrAlias, result.get().getEventLocation().getIdentifierType());
    }

    @Test
    public void nullEquipmentDetail() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setEquipmentDetail(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEquipmentDetails());
    }

    @Test
    public void nullEquipmentDetailReferences() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setReferences(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getEquipmentDetails().getSealNumbers());
    }

    @Test
    public void validEquipmentDetail() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(ediContainerEvent.getEquipmentDetail().getEquipmentIdentifier()
                , result.get().getEquipmentDetails().getEquipmentReference());

        assertEquals(ediContainerEvent.getEquipmentDetail().getEquipmentStatus()
                , result.get().getEquipmentDetails().getEmptyIndicatorCode().name());

        assertEquals(ediContainerEvent.getEquipmentDetail().getEquipmentTypeIdentifier().getIdentifierValue()
                , result.get().getEquipmentDetails().getEquipmentSizeTypeCode());

        assertEquals(ediContainerEvent.getReferences().stream().filter(reference -> "SealNumber".equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType())).findFirst().get().getReferenceIdentifier().getIdentifierValue()
                , result.get().getEquipmentDetails().getSealNumbers().iterator().next());
    }

    @Test
    public void nullReferences() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setReferences(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getReferences());
    }

    @Test
    public void duplicateReferences() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setReferences(List.of(
                createReference("CarrierBookingReference", "V1", null),
                createReference("CarrierBookingReference", "V1", null)
        ));
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(1, result.get().getReferences().size());

        assertEquals(ediContainerEvent.getReferences().stream().filter(reference -> "CarrierBookingReference".equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType())).findFirst().get().getReferenceIdentifier().getIdentifierValue()
                , result.get().getReferences().stream().filter(reference -> ReferenceType.CarrierBookingReference == reference.getReferenceType()).findFirst().get().getReferenceValue());
    }

    @Test
    public void invalidReferences() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setReferences(List.of(
                createReference("Bad", "V1", null)
        ));
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(1, result.get().getReferences().size());
        assertNull(result.get().getReferences().iterator().next().getReferenceType());
    }

    @Test
    public void validReferences() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(ediContainerEvent.getReferences().stream().filter(reference -> "CarrierBookingReference".equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType())).findFirst().get().getReferenceIdentifier().getIdentifierValue()
                , result.get().getReferences().stream().filter(reference -> ReferenceType.CarrierBookingReference == reference.getReferenceType()).findFirst().get().getReferenceValue());

        assertEquals(ediContainerEvent.getReferences().stream().filter(reference -> "BillOfLadingNumber".equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType())).findFirst().get().getReferenceIdentifier().getIdentifierValue()
                , result.get().getReferences().stream().filter(reference -> ReferenceType.BillOfLadingNumber == reference.getReferenceType()).findFirst().get().getReferenceValue());
    }

    @Test
    public void validRecipients() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(1, result.get().getRecipients().size());

        assertEquals(ediContainerEvent.getReferences().stream().filter(reference -> "Customer".equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType())).findFirst().get().getReferenceIdentifier().getIdentifierValue()
                , result.get().getRecipients().iterator().next());

    }

    @Test
    public void nullTransportationDetails() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.setTransportation(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails());
    }

    @Test
    public void nullTransportationDetailsLocations() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().setTransportationLocations(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations());
    }

    @Test
    public void nullTransportationDetailsLocationDates() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).setLocationDates(null);
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).setLocationDates(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates());
    }

    @Test
    public void nullTransportationDetailsLocationDateType() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationDates().get(0).setDateType(null);
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).getLocationDates().get(0).setDateType(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().getDateType());
    }

    @Test
    public void invalidTransportationDetailsLocationDateType() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationDates().get(0).setDateType("bad");
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).getLocationDates().get(0).setDateType("bad");
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().getDateType());
    }

    @Test
    public void nullTransportationDetailsLocationDateFormat() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationDates().get(0).setDateFormat(null);
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).getLocationDates().get(0).setDateFormat(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().getDateTime().getDateFormat());
    }

    @Test
    public void invalidTransportationDetailsLocationDateFormat() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationDates().get(0).setDateFormat("bad");
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).getLocationDates().get(0).setDateFormat("bad");
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().getDateTime().getDateFormat());
    }

    @Test
    public void nullTransportationDetailsLocationType() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).setLocationType(null);
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).setLocationType(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getLocationType());
    }

    @Test
    public void invalidTransportationDetailsLocationType() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).setLocationType("null");
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).setLocationType("null");
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getLocationType());
    }

    @Test
    public void nullTransportationDetailsLocationIdentifier() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).setLocationIdentifier(null);
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).setLocationIdentifier(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getIdentifierValue());
    }

    @Test
    public void nullTransportationDetailsLocationIdentifierType() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationIdentifier().setIdentifierType(null);
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).getLocationIdentifier().setIdentifierType(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getIdentifierType());
    }

    @Test
    public void invalidTransportationDetailsLocationIdentifierType() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationIdentifier().setIdentifierType("bad");
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).getLocationIdentifier().setIdentifierType("bad");
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getIdentifierType());
    }

    @Test
    public void missingTransportationDetailsLocationIdentifierValue() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationIdentifier().setIdentifierValue(null);
        ediContainerEvent.getTransportation().getTransportationLocations().get(1).getLocationIdentifier().setIdentifierValue(null);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertNull(result.get().getTransportationDetails().getTransportationLocations().iterator().next().getIdentifierValue());
    }

    @Test
    public void validTransportationDetails() {
        EdiContainerEvent ediContainerEvent = createInboundContainerEvent();
        ediContainerEvent.getTransportation().getTransportationLocations().remove(1);
        Optional<ContainerEventSubmission> result = mapper.map(ediContainerEvent);
        assertEquals(ediContainerEvent.getTransportation().getVoyageNumber()
                , result.get().getTransportationDetails().getVoyageNumber());

        assertEquals(ediContainerEvent.getTransportation().getVesselName()
                , result.get().getTransportationDetails().getVesselDetails().getVesselName());

        assertEquals(ediContainerEvent.getTransportation().getVesselOperator()
                , result.get().getTransportationDetails().getVesselDetails().getVesselOperator());

        assertEquals(ediContainerEvent.getTransportation().getVesselCountryFlag()
                , result.get().getTransportationDetails().getVesselDetails().getVesselCountryFlag());

        assertEquals(ediContainerEvent.getTransportation().getVesselIdentifier().getIdentifierValue()
                , result.get().getTransportationDetails().getVesselDetails().getImoNumber());

        assertEquals(1, result.get().getTransportationDetails().getTransportationLocations().size());

        assertEquals(ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationName()
                , result.get().getTransportationDetails().getTransportationLocations().iterator().next().getName());

        assertEquals(ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationType()
                , result.get().getTransportationDetails().getTransportationLocations().iterator().next().getLocationType().name());

        assertEquals(ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationIdentifier().getIdentifierValue()
                , result.get().getTransportationDetails().getTransportationLocations().iterator().next().getIdentifierValue());

        assertEquals(ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationDates().get(0).getDateType()
                , result.get().getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().getDateType().name());

        assertEquals(ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationDates().get(0).getDateValue()
                , result.get().getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().getDateTime().getDateValue());

        assertEquals(ediContainerEvent.getTransportation().getTransportationLocations().get(0).getLocationDates().get(0).getDateFormat()
                , result.get().getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().getDateTime().getDateFormat().name());
    }
}
