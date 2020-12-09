package com.inttra.mercury.visibility.service;

import com.inttra.mercury.visibility.model.Date;
import com.inttra.mercury.visibility.model.DateFormat;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.model.containerEvent.Location;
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
import java.util.Set;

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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(false, null, null);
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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, null, null);
        containerEventSubmission.setEventLocation(null);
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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, null, null);
        containerEventSubmission.setEventLocation(new Location());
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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, null, null);
        containerEventSubmission.getEventLocation().setIdentifierValue(null);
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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, false, null);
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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, null);
        containerEventSubmission.setEquipmentDetails(null);
        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Equipment Reference (container number) must be provided", e.getMessage());
        }
    }

    @Test
    public void missingEquipmentDetailsContainerNumber() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, null);
        containerEventSubmission.getEquipmentDetails().setEquipmentReference(null);
        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Equipment Reference (container number) must be provided", e.getMessage());
        }
    }

    @Test
    @Ignore
    public void missingEquipmentDetailsSizeType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, false);
        containerEventSubmission.getEquipmentDetails().setEquipmentSizeTypeCode(null);
        ContainerEvent containerEvent = containerEventValidationService.validate(containerEventSubmission);
    }

    @Test
    public void invalidEquipmentDetailsSizeType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, false);
        containerEventSubmission.getEquipmentDetails().setEquipmentSizeTypeCode(null);
        ContainerEvent containerEvent = containerEventValidationService.validate(containerEventSubmission);
        assertNull(containerEvent.getEnrichedProperties().getIsoContainerType());
    }

    @Test
    public void missingTransportationLocation() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations().iterator().next().setLocationType(null);

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Transportation Location - Location Type must be provided", e.getMessage());
        }
    }

    @Test
    public void missingTransportationLocationType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations().iterator().next().setLocationType(null);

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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations().iterator().next().setIdentifierType(null);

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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().setDateType(null);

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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().setDateTime(null);

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals(String.format("%s - %s, date value must be provided", LocationType.PlaceOfDelivery, TransportationDateType.ActualArrivalDate), e.getMessage());
        }
    }

    @Test
    public void invalidTransportationLocationDateFormatAndValue() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);
        Date date = new Date("20021201", DateFormat.CCYYMMDDHHMM);
        containerEventSubmission.getTransportationDetails().getTransportationLocations().iterator().next().getTransportationDates().iterator().next().setDateTime(date);

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals(String.format("%s - %s, date value %s is invalid for format %s", LocationType.PlaceOfDelivery, TransportationDateType.ActualArrivalDate, date.getDateValue(), date.getDateFormat()), e.getMessage());
        }
    }

    @Test
    public void missingEventDate() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);
        containerEventSubmission.setEventDateTime(null);

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals("Event Date must be provided", e.getMessage());
        }
    }

    @Test
    public void invalidEventDate() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);
        Date date = new Date("2020", DateFormat.CCYYMMDD);
        containerEventSubmission.setEventDateTime(date);

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_BAD_REQUEST);
            assertEquals(String.format("Event Date %s is invalid for format %s", date.getDateValue(), date.getDateFormat()), e.getMessage());
        }
    }

    @Test
    public void missingEventCode() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);
        containerEventSubmission.setEventTypeCode(null);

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
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true);

        ContainerEvent containerEvent = containerEventValidationService.validate(containerEventSubmission);
        assertEquals(containerEvent.getContainerEventSubmission(), containerEventSubmission);
        assertEquals(containerEvent.getEnrichedProperties().getCarrierNetworkParticipant(), NETWORK_PARTICIPANT);
    }

    @Test
    public void invalidEventLocationAlias() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        containerEventSubmission.getEventLocation().setIdentifierType(LocationIdentifierType.Alias);
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(1);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString);
            result = Optional.of(networkParticipant);

            geographyService.getByAliasAndOwnerId(anyString, anyInt);
            result = Optional.empty();
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_NOT_FOUND);
            assertEquals(String.format("Event Location - identifier %s with identifier type %s cannot be found", UNLOC_CODE, LocationIdentifierType.Alias), e.getMessage());
        }
    }

    @Test
    public void invalidEventLocationUnlocOrAlias() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        containerEventSubmission.getEventLocation().setIdentifierType(LocationIdentifierType.UnlocOrAlias);
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(1);

        new Expectations() {{
            networkParticipantService.getByScacCode(anyString);
            result = Optional.of(networkParticipant);

            geographyService.getByAliasAndOwnerId(anyString, anyInt);
            result = Optional.empty();

            geographyService.getByLocationCode(anyString);
            result = Optional.empty();
        }};

        try {
            containerEventValidationService.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(e.getResponse().getStatus(), HttpStatus.SC_NOT_FOUND);
            assertEquals(String.format("Event Location - identifier %s with identifier type %s cannot be found", UNLOC_CODE, LocationIdentifierType.UnlocOrAlias), e.getMessage());
        }
    }

    private ContainerEventSubmission createValidContainerEventSubmission() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC);

        Location eventLocation = new Location();
        eventLocation.setIdentifierType(LocationIdentifierType.UNLOC);
        eventLocation.setIdentifierValue(UNLOC_CODE);
        containerEventSubmission.setEventLocation(eventLocation);

        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference("ABCD123456");
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        TransportationDetail transportationDetail = new TransportationDetail();

        TransportationLocation transportationLocation = new TransportationLocation();
        transportationLocation.setLocationType(LocationType.PlaceOfDelivery);
        transportationLocation.setIdentifierValue(UNLOC_CODE);
        transportationLocation.setIdentifierType(LocationIdentifierType.UNLOC);
        TransportationDate transportationDate = new TransportationDate();
        transportationDate.setDateType(TransportationDateType.ActualArrivalDate);
        transportationDate.setDateTime(new Date("202001011111", DateFormat.CCYYMMDDHHMM));
        transportationLocation.setTransportationDates(Set.of(transportationDate));

        transportationDetail.setTransportationLocations(List.of(transportationLocation));
        containerEventSubmission.setTransportationDetails(transportationDetail);
        containerEventSubmission.setEventDateTime(new Date("20200101", DateFormat.CCYYMMDD));
        containerEventSubmission.setEventTypeCode("AB");

        return containerEventSubmission;
    }
    
    private void createExpectations(Boolean validScac, Boolean validLocation, Boolean validContainerType) {
        new Expectations() {{
            if (validScac != null) {
                networkParticipantService.getByScacCode(anyString);
                result = (validScac) ? Optional.of(NETWORK_PARTICIPANT) : Optional.empty();
            }

            if (validLocation != null) {
                geographyService.getByLocationCode(anyString);
                result = (validLocation) ? Optional.of(GEOGRAPHY) : Optional.empty();
            }

            if (validContainerType != null) {
                referenceDataService.getContainerGroupType(anyString);
                result = (validContainerType) ? Optional.of(CONTAINER_TYPE) : Optional.empty();
            }
        }};
        
    }
}
