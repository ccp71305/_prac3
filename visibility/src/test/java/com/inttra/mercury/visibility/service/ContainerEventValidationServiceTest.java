package com.inttra.mercury.visibility.service;

import com.inttra.mercury.visibility.model.Date;
import com.inttra.mercury.visibility.model.DateFormat;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventRequest;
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
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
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
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Carrier SCAC Code must be provided", e.getMessage());
        }
    }

    @Test
    public void invalidSCAC() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.empty();
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_NOT_FOUND);
            assertEquals(String.format("Carrier SCAC Code %s is invalid", CARRIER_SCAC), e.getMessage());
        }
    }

    @Test
    public void missingEventLocation() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Event Location must be provided", e.getMessage());
        }
    }

    @Test
    public void missingEventLocationIdentifier() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        containerEventRequest.setEventLocation(eventLocation);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Event Location Identifier must be provided", e.getMessage());
        }
    }

    @Test
    public void missingEventLocationIdentifierTypeAndValue() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Event Location Identifier Type and Value must be provided", e.getMessage());
        }
    }

    @Test
    public void invalidEventLocation() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.empty();
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_NOT_FOUND);
            assertEquals(String.format("Event Location - identifier %s with identifier type %s cannot be found", UNLOC_CODE, LocationIdentifierType.UNLOC), e.getMessage());
        }
    }

    @Test
    public void missingEquipmentDetails() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Container Details must be provided", e.getMessage());
        }
    }

    @Test
    public void missingEquipmentDetailsContainerNumber() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        containerEventRequest.setContainerDetails(equipmentDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Container Details reference number (container identifier) must be provided", e.getMessage());
        }
    }

    @Test
    public void missingEquipmentDetailsZiseType() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        containerEventRequest.setContainerDetails(equipmentDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Container Details ISO Container Size/Type must be provided", e.getMessage());
        }
    }

    @Test
    public void invalidEquipmentDetailsZiseType() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventRequest.setContainerDetails(equipmentDetail);


        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.empty();
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_NOT_FOUND);
            assertEquals(String.format("Container Details ISO Container Size/Type %s cannot be found", ISO_CONTAINER_TYPE), e.getMessage());
        }
    }

    @Test
    public void missingTransportationLocationType() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventRequest.setContainerDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();
        TransportationLocation transportationLocation = new TransportationLocation();
        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventRequest.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Transportation Location - Location Type must be provided", e.getMessage());
        }
    }

    @Test
    public void missingTransportationLocationIdentifierValueAndType() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventRequest.setContainerDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();

        TransportationLocation transportationLocation = new TransportationLocation();
        transportationLocation.setLocationType(LocationType.PlaceOfDelivery);
        LocationIdentifier locationIdentifier = new LocationIdentifier();
        transportationLocation.setIdentifier(locationIdentifier);

        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventRequest.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("PlaceOfDelivery Identifier Type and Value must be provided", e.getMessage());
        }
    }

    @Test
    public void missingTransportationLocationDateType() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventRequest.setContainerDetails(equipmentDetail);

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
        containerEventRequest.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals(String.format("Transportation Location %s, date type must be provided when a date is provided", LocationType.PlaceOfDelivery), e.getMessage());
        }
    }

    @Test
    public void missingTransportationLocationDateFormatAndValue() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventRequest.setContainerDetails(equipmentDetail);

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
        containerEventRequest.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals(String.format("%s must have a date value and date format", LocationType.PlaceOfDelivery + " - " + TransportationDateType.ActualArrivalDate), e.getMessage());
        }
    }

    @Test
    public void missingEventDate() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventRequest.setContainerDetails(equipmentDetail);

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
        containerEventRequest.setTransportationDetails(transportationDetail);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        try {
            containerEventValidationService.validate(containerEventRequest);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals(String.format("%s must have a date value and date format", "Event Date"), e.getMessage());
        }
    }

    @Test
    public void validContainerEventRequest() {
        ContainerEventRequest containerEventRequest = new ContainerEventRequest();
        containerEventRequest.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        LocationIdentifier eventLocationIdentifier =  new LocationIdentifier();
        eventLocationIdentifier.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocationIdentifier.setIdentifierValue(UNLOC_CODE);
        eventLocation.setIdentifier(eventLocationIdentifier);
        containerEventRequest.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventRequest.setContainerDetails(equipmentDetail);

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
        containerEventRequest.setTransportationDetails(transportationDetail);
        containerEventRequest.setEventDateTime(transportationDatetime);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString); result = Optional.of(NETWORK_PARTICIPANT);
            geographyService.getByLocationCode(anyString); result = Optional.of(GEOGRAPHY);
            referenceDataService.getContainerGroupType(anyString); result = Optional.of(CONTAINER_TYPE);
        }};

        ContainerEvent containerEvent = containerEventValidationService.validate(containerEventRequest);
        assertEquals(containerEvent.getContainerEventRequest(), containerEventRequest);
        assertEquals(containerEvent.getEnrichedProperties().getCarrierNetworkParticipant(), NETWORK_PARTICIPANT);
    }
}
