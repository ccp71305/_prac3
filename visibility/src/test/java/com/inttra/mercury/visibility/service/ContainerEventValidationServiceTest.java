package com.inttra.mercury.visibility.service;

import com.inttra.mercury.visibility.model.Date;
import com.inttra.mercury.visibility.model.DateFormat;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.model.containerEvent.Location;
import com.inttra.mercury.visibility.model.containerEvent.LocationIdentifier;
import com.inttra.mercury.visibility.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.model.containerEvent.TransportationDate;
import com.inttra.mercury.visibility.model.containerEvent.TransportationDateType;
import com.inttra.mercury.visibility.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.networkservices.geography.GeographyServiceImpl;
import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.visibility.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.networkservices.referencedata.ReferenceDataServiceImpl;
import com.inttra.mercury.visibility.networkservices.referencedata.model.ContainerType;
import mockit.Expectations;
import mockit.Mocked;
import org.apache.http.HttpStatus;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

public class ContainerEventValidationServiceTest {
    private static final NetworkParticipant NETWORK_PARTICIPANT = new NetworkParticipant();
    private static final Geography GEOGRAPHY = new Geography();
    private static final ContainerType CONTAINER_TYPE = new ContainerType();
    private static final String CARRIER_SCAC = "SCAC";
    private static final String UNLOC_CODE = "USNYC";
    private static final String ISO_CONTAINER_TYPE = "4500";

    @Mocked
    private GeographyServiceImpl geographyService;
    @Mocked
    private NetworkParticipantServiceImpl networkParticipantService;
    @Mocked
    private ReferenceDataServiceImpl referenceDataService;


    private ContainerEventValidationService containerEventValidationService;

    @Before
    public void setup() {
        containerEventValidationService = new ContainerEventValidationService(geographyService, networkParticipantService, referenceDataService);
    }

    @Test
    public void nullRequest() {
        try {
            containerEventValidationService.validate(null);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Container Event Request must be provided", e.getMessage());
        }
    }

    @Test
    public void missingScac() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Carrier SCAC Code must be provided", e.getMessage());
        }
    }

    @Test
    public void invalidSCAC() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.empty();
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_NOT_FOUND);
            assertEquals(String.format("Carrier SCAC Code %s is invalid", CARRIER_SCAC), e.getMessage());
        }
    }

    @Test
    public void missingEventLocation() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Event Location must be provided", e.getMessage());
        }
    }

    @Test
    public void missingEventLocationIdentifier() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        containerEventSubmission.setEventLocation(eventLocation);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Event Location Identifier must be provided", e.getMessage());
        }
    }

    @Test
    public void missingEventLocationIdentifierTypeAndValue() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Event Location Identifier must be provided", e.getMessage());
        }
    }

    @Test
    public void invalidEventLocation() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.empty();
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_NOT_FOUND);
            assertEquals(String.format("Event Location - identifier %s with identifier type %s cannot be found", UNLOC_CODE, LocationIdentifierType.UNLOC), e.getMessage());
        }
    }

    @Test
    public void missingEquipmentDetails() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Equipment Reference (container number) must be provided", e.getMessage());
        }
    }

    @Test
    public void missingEquipmentDetailsContainerNumber() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Equipment Reference (container number) must be provided", e.getMessage());
        }
    }

    // NO LONGER REQUIRED
    @Test
    @Ignore
    public void missingEquipmentDetailsSizeType() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Container Details ISO Container Size/Type must be provided", e.getMessage());
        }
    }

    @Test
    public void invalidEquipmentDetailsSizeType() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);
        containerEventSubmission.setEventDateTime(new Date("20200101", DateFormat.CCYYMMDD));
        containerEventSubmission.setEventTypeCode("AB");

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.empty();
        }};

        ContainerEvent containerEvent = containerEventValidationService.validate(containerEventSubmission);
        assertNull(containerEvent.getEnrichedProperties().getIsoContainerType());
    }

    @Test
    public void missingTransportationLocationType() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();
        TransportationLocation transportationLocation = new TransportationLocation();
        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventSubmission.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Transportation Location - Location Type must be provided", e.getMessage());
        }
    }

    @Test
    public void missingTransportationLocationIdentifierValueAndType() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();

        TransportationLocation transportationLocation = new TransportationLocation();
        transportationLocation.setLocationType(LocationType.PlaceOfDelivery);
        LocationIdentifier locationIdentifier = new LocationIdentifier();
        transportationLocation.setIdentifier(locationIdentifier);

        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventSubmission.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("PlaceOfDelivery Identifier must be provided", e.getMessage());
        }
    }

    @Test
    public void missingTransportationLocationDateType() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();

        TransportationLocation transportationLocation = new TransportationLocation();
        transportationLocation.setLocationType(LocationType.PlaceOfDelivery);
        LocationIdentifier locationIdentifier = new LocationIdentifier();
        locationIdentifier.setIdentifierValue(UNLOC_CODE);
        locationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        transportationLocation.setIdentifier(locationIdentifier);
        TransportationDate transportationDate = new TransportationDate();
        transportationLocation.setTransportationDates(List.of(transportationDate));

        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventSubmission.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals(String.format("Transportation Location %s, date type must be provided when a date is provided", LocationType.PlaceOfDelivery), e.getMessage());
        }
    }

    @Test
    public void missingTransportationLocationDateFormatAndValue() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();

        TransportationLocation transportationLocation = new TransportationLocation();
        transportationLocation.setLocationType(LocationType.PlaceOfDelivery);
        LocationIdentifier locationIdentifier = new LocationIdentifier();
        locationIdentifier.setIdentifierValue(UNLOC_CODE);
        locationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        transportationLocation.setIdentifier(locationIdentifier);
        TransportationDate transportationDate = new TransportationDate();
        transportationDate.setTransportationDateType(TransportationDateType.ActualArrivalDate);
        transportationLocation.setTransportationDates(List.of(transportationDate));

        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventSubmission.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals(String.format("%s must have a date value and date format", LocationType.PlaceOfDelivery + " - " + TransportationDateType.ActualArrivalDate), e.getMessage());
        }
    }

    @Test
    public void missingEventDate() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();

        TransportationLocation transportationLocation = new TransportationLocation();
        transportationLocation.setLocationType(LocationType.PlaceOfDelivery);
        LocationIdentifier locationIdentifier = new LocationIdentifier();
        locationIdentifier.setIdentifierValue(UNLOC_CODE);
        locationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        transportationLocation.setIdentifier(locationIdentifier);
        TransportationDate transportationDate = new TransportationDate();
        transportationDate.setTransportationDateType(TransportationDateType.ActualArrivalDate);
        Date transportationDatetime = new Date();
        transportationDatetime.setDateFormat(DateFormat.CCYYMMDD);
        transportationDatetime.setDateValue("20200101");
        transportationDate.setTransportationDateTime(transportationDatetime);
        transportationLocation.setTransportationDates(List.of(transportationDate));

        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventSubmission.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals(String.format("%s must have a date value and date format", "Event Date"), e.getMessage());
        }
    }

    @Test
    public void missingEventCode() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();

        TransportationLocation transportationLocation = new TransportationLocation();
        transportationLocation.setLocationType(LocationType.PlaceOfDelivery);
        LocationIdentifier locationIdentifier = new LocationIdentifier();
        locationIdentifier.setIdentifierValue(UNLOC_CODE);
        locationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        transportationLocation.setIdentifier(locationIdentifier);
        TransportationDate transportationDate = new TransportationDate();
        transportationDate.setTransportationDateType(TransportationDateType.ActualArrivalDate);
        Date transportationDatetime = new Date();
        transportationDatetime.setDateFormat(DateFormat.CCYYMMDD);
        transportationDatetime.setDateValue("20200101");
        transportationDate.setTransportationDateTime(transportationDatetime);
        transportationLocation.setTransportationDates(List.of(transportationDate));

        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventSubmission.setTransportationDetails(transportationDetail);
        containerEventSubmission.setEventDateTime(transportationDatetime);
        containerEventSubmission.setEventTypeCode("");

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Event Type Code must be provided", e.getMessage());
        }
    }

    @Test
    public void validContainerEventRequest() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();

        TransportationLocation transportationLocation = new TransportationLocation();
        transportationLocation.setLocationType(LocationType.PlaceOfDelivery);
        LocationIdentifier locationIdentifier = new LocationIdentifier();
        locationIdentifier.setIdentifierValue(UNLOC_CODE);
        locationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        transportationLocation.setIdentifier(locationIdentifier);
        TransportationDate transportationDate = new TransportationDate();
        transportationDate.setTransportationDateType(TransportationDateType.ActualArrivalDate);
        Date transportationDatetime = new Date();
        transportationDatetime.setDateFormat(DateFormat.CCYYMMDD);
        transportationDatetime.setDateValue("20200101");
        transportationDate.setTransportationDateTime(transportationDatetime);
        transportationLocation.setTransportationDates(List.of(transportationDate));

        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventSubmission.setTransportationDetails(transportationDetail);
        containerEventSubmission.setEventDateTime(transportationDatetime);
        containerEventSubmission.setEventTypeCode("AB");

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        ContainerEvent containerEvent = containerEventValidationService.validate(containerEventSubmission);
        assertEquals(containerEvent.getContainerEventSubmission(), containerEventSubmission);
        assertEquals(containerEvent.getEnrichedProperties().getCarrierNetworkParticipant(), NETWORK_PARTICIPANT);
    }
}
