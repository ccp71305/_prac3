package com.inttra.mercury.visibility.inbound.processor.validator;

import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDate;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDateType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.common.networkservices.exception.NetworkServicesException;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.StatusEventCodeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import jakarta.ws.rs.WebApplicationException;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Fail.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ContainerEventValidatorTest {
    private static final NetworkParticipant NETWORK_PARTICIPANT = new NetworkParticipant();
    private static final Geography GEOGRAPHY = new Geography();
    private static final ContainerType CONTAINER_TYPE = new ContainerType();
    private static final StatusEventCode STATUS_EVENT_CODE = new StatusEventCode();
    private static final String CARRIER_SCAC = "SCAC";
    private static final String UNLOC_CODE = "USNYC";
    private static final String ISO_CONTAINER_TYPE = "4500";
    private static final String EVENT_TYPE_CODE = "AB";
    private static final String BK_REF = "BkRefNum";
    private static final String CONTAINER_NUMBER = "ABCD123456";

    @Mock
    private GeographyResolutionService geographyResolutionService;
    @Mock
    private ParticipantService participantService;
    @Mock
    private ContainerTypeService containerTypeService;
    @Mock
    private StatusEventCodeService statusEventCodeService;

    private ContainerEventValidator containerEventValidator;

    @BeforeEach
    public void setup() {
        containerEventValidator = new ContainerEventValidator(geographyResolutionService,participantService,containerTypeService, statusEventCodeService);
    }

    @Test
    public void nullRequest() {
        try {
            containerEventValidator.validate(null);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Container Event Request must be provided", e.getMessage());
        }
    }

    @Test
    public void uppercaseTest() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        containerEventSubmission.setCarrierScac(CARRIER_SCAC.toLowerCase());
        containerEventSubmission.getEquipmentDetails().setEquipmentReference(CONTAINER_NUMBER.toLowerCase());

        createExpectations(true, true, true, true);
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        assertEquals(CARRIER_SCAC.toLowerCase(), containerEvent.getContainerEventSubmission().getCarrierScac());
        assertEquals(BK_REF.toUpperCase(), containerEvent.getBookingNumber());
        assertEquals(CONTAINER_NUMBER.toUpperCase(), containerEvent.getEquipmentIdentifier());
    }

    @Test
    public void validateCommentsSize() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        String smallComment = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        containerEventSubmission.setComments(List.of(smallComment));
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        assertEquals(List.of(smallComment), containerEvent.getContainerEventSubmission().getComments());

        String comment = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQR";
        containerEventSubmission.setComments(List.of(comment));
        containerEvent = containerEventValidator.validate(containerEventSubmission);
        assertEquals(List.of(comment), containerEvent.getContainerEventSubmission().getComments());

        try {
            String overSizedComment = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTU";
            containerEventSubmission.setComments(List.of(overSizedComment));
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("comments One or more comments exceed max size", e.getMessage());
        }
    }

    @Test
    public void missingScac() {
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Carrier must be provided.", e.getMessage());
        }
    }

    @Test
    public void invalidSCAC() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(false, null, null, null);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_NOT_FOUND, e.getResponse().getStatus());
            assertEquals(String.format("Carrier Identifier '%s' not found. Provide a valid carrier identifier.", CARRIER_SCAC), e.getMessage());
        }
    }

    @Test
    public void missingEventLocation() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, null, null, null);
        containerEventSubmission.setEventLocation(null);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Event Location must be provided.", e.getMessage());
        }
    }

    @Test
    public void missingEventLocationIdentifier() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, null, null, null);
        containerEventSubmission.setEventLocation(new Location());
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Event Location must be provided.", e.getMessage());
        }
    }

    @Test
    public void missingEventLocationIdentifierValue() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, null, null, null);
        containerEventSubmission.getEventLocation().setIdentifierValue(null);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Event Location must be provided.", e.getMessage());
        }
    }

    @Test
    public void missingEventLocationIdentifierType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, null, null, null);
        containerEventSubmission.getEventLocation().setIdentifierType(null);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Event Location must be provided.", e.getMessage());
        }
    }

    @Test
    public void invalidEventLocationIdentifierType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, null, null, null);
        containerEventSubmission.getEventLocation().setIdentifierType(LocationIdentifierType.CityName);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("INTTRA no longer supports Schedule D and K or CI codes. Only valid UN location codes or valid aliases registered in INTTRA must be provided.", e.getMessage());
        }
    }

    @Test
    public void invalidEventLocation() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, false, null, null);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_NOT_FOUND, e.getResponse().getStatus());
            assertEquals(String.format("Event Location - identifier %s with identifier type %s cannot be found", UNLOC_CODE, LocationIdentifierType.UNLOC), e.getMessage());
        }
    }

    @Test
    public void validCustomEventLocation() {
        Geography customLocation = new Geography();
        customLocation.setLocationId(89);
        customLocation.setUnLocode("XYZ");
        customLocation.setLocationName("CustomTest1");
        customLocation.setCountryName("BRITISH INDIAN OCEAN TERRITORY");
        customLocation.setSubdivisionName(null);
        doReturn(Optional.empty()).when(geographyResolutionService).getGeographyByUnlocCode(eq("PQR"));
        doReturn(Optional.of(customLocation)).when(geographyResolutionService).getCustomGeographyLocation(any(NetworkParticipant.class), anyString());
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        containerEventSubmission.getEventLocation().setIdentifierValue("PQR");
        createExpectations(true, null, null, true);
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        assertEquals("XYZ",containerEvent.getEnrichedProperties().getEventLocationGeography().getUnLocode());
        verify(geographyResolutionService, times(2)).getCustomGeographyLocation(any(NetworkParticipant.class),anyString());
        containerEventSubmission.getEventLocation().setIdentifierType(LocationIdentifierType.UnlocOrAlias);
        containerEvent = containerEventValidator.validate(containerEventSubmission);
        assertEquals("XYZ",containerEvent.getEnrichedProperties().getEventLocationGeography().getUnLocode());
        verify(geographyResolutionService, times(4)).getCustomGeographyLocation(any(NetworkParticipant.class),anyString());
        doReturn(Optional.empty()).when(geographyResolutionService).getCustomGeographyLocation(any(NetworkParticipant.class), anyString());
        try {
            containerEvent = containerEventValidator.validate(containerEventSubmission);
        }
        catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_NOT_FOUND, e.getResponse().getStatus());
            assertEquals(String.format("Event Location - identifier %s with identifier type %s cannot be found", "PQR", LocationIdentifierType.UnlocOrAlias), e.getMessage());
        }
        assertEquals("XYZ",containerEvent.getEnrichedProperties().getEventLocationGeography().getUnLocode());
    }

    @Test
    public void missingEquipmentDetails() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, null, null);
        containerEventSubmission.setEquipmentDetails(null);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Container Number must be provided.", e.getMessage());
        }
    }

    @Test
    public void missingEquipmentDetailsContainerNumber() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, null, null);
        containerEventSubmission.getEquipmentDetails().setEquipmentReference(null);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Container Number must be provided.", e.getMessage());
        }
    }

    @Test
    public void missingEquipmentDetailsSizeType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, null, null);
        containerEventSubmission.getEquipmentDetails().setEquipmentSizeTypeCode(null);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Container Type must be provided.", e.getMessage());
        }
    }

    @Test
    public void missingEquipmentIndicator() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, null, null);
        containerEventSubmission.getEquipmentDetails().setEmptyIndicatorCode(null);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Container Full/Empty Indicator must be provided.", e.getMessage());
        }
    }

    @Test
    public void invalidEquipmentDetailsSizeType() {
        String containerType = "B";
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, false, true);
        containerEventSubmission.getEquipmentDetails().setEquipmentSizeTypeCode(containerType);
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        assertNull(containerEvent.getEnrichedProperties().getIsoContainerType());
    }

    @Test
    public void missingTransportationLocation() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations()
                .iterator()
                .next()
                .setLocationType(null);
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()
                .iterator()
                .forEachRemaining(transportationLocation -> {
                    assertTrue(transportationLocation.isIgnoreForOutbound());
                });
    }

    @Test
    public void missingTransportationLocationType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations().iterator().next().setLocationType(null);
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().iterator()
                .forEachRemaining(transportationLocation -> {
                    assertTrue(transportationLocation.isIgnoreForOutbound());
                });
    }

    @Test
    public void missingTransportationLocationIdentifierValueAndType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations()
                .iterator()
                .next()
                .setIdentifierType(null);

        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()
                .iterator()
                .forEachRemaining(transportationLocation -> {
                    assertTrue(transportationLocation.isIgnoreForOutbound());
                });
    }

    @Test
    public void missingTransportationLocationDateType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations()
                .iterator()
                .next()
                .getTransportationDates().
                iterator()
                .next()
                .setDateType(null);
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()
                .iterator()
                .next()
                .getTransportationDates()
                .iterator()
                .forEachRemaining(transportationLocationDate -> {
                    assertTrue(transportationLocationDate.isIgnoreForOutbound());
                });
    }

    @Test
    public void missingTransportationLocationDateFormatAndValue() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.getTransportationDetails().getTransportationLocations()
                .iterator()
                .next()
                .getTransportationDates()
                .iterator()
                .next()
                .setDateTime(null);
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()
                .iterator()
                .next()
                .getTransportationDates()
                .iterator()
                .forEachRemaining(transportationLocationDate -> {
                    assertTrue(transportationLocationDate.isIgnoreForOutbound());
                });
    }

    @Test
    public void invalidTransportationLocationDateFormatAndValue() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        Date date = new Date("20021235", DateFormat.CCYYMMDDHHMM);
        containerEventSubmission.getTransportationDetails().getTransportationLocations()
                .iterator()
                .next()
                .getTransportationDates()
                .iterator()
                .next()
                .setDateTime(date);
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()
                .iterator()
                .next()
                .getTransportationDates()
                .iterator()
                .forEachRemaining(transportationLocationDate -> {
                    assertTrue(transportationLocationDate.isIgnoreForOutbound());
                });
    }

    @Test
    public void missingEventDate() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, null);
        containerEventSubmission.setEventDateTime(null);

        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Event Date must have a valid date value and date format.", e.getMessage());
        }
    }

    @Test
    public void invalidEventDate() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, null);
        Date date = new Date("20200231", DateFormat.CCYYMMDD);
        containerEventSubmission.setEventDateTime(date);

        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals(String.format("Invalid Event Date with date value %s found. Provide a valid date.", date.getDateValue()), e.getMessage());
        }
    }

    @Test
    public void missingEventCode() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, null);
        containerEventSubmission.setEventTypeCode(null);

        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Event Type Code must be provided.", e.getMessage());
        }
    }

    @Test
    public void validContainerEventRequest() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);

        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        assertEquals(containerEvent.getContainerEventSubmission(), containerEventSubmission);
        assertEquals(NETWORK_PARTICIPANT, containerEvent.getEnrichedProperties().getCarrierNetworkParticipant());
        assertEquals(containerEvent.getEquipmentIdentifier(), containerEventSubmission.getEquipmentDetails().getEquipmentReference());
        assertEquals(BK_REF.toUpperCase(), containerEvent.getBookingNumber());
        assertNull(containerEvent.getBillOfLading());
    }

    @Test
    public void invalidEventLocationAlias() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        containerEventSubmission.getEventLocation().setIdentifierType(LocationIdentifierType.Alias);
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(1);
        when(participantService.resolveInttraOwnedAlias(anyString())).thenReturn(Optional.of(networkParticipant));
        when(geographyResolutionService.getGeographyByAliasAndOwner(anyString(), anyInt())).thenReturn(Optional.empty());
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_NOT_FOUND, e.getResponse().getStatus());
            assertEquals(String.format("Event Location - identifier %s with identifier type %s cannot be found", UNLOC_CODE, LocationIdentifierType.Alias), e.getMessage());
        }
    }

    @Test
    public void invalidEventLocationUnlocOrAlias() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        containerEventSubmission.getEventLocation().setIdentifierType(LocationIdentifierType.UnlocOrAlias);
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(1);
        when(participantService.resolveInttraOwnedAlias(anyString())).thenReturn(Optional.of(networkParticipant));
        when(geographyResolutionService.getGeographyByAliasAndOwner(anyString(), anyInt())).thenReturn(Optional.empty());
        when(geographyResolutionService.getGeographyByUnlocCode(anyString())).thenReturn(Optional.empty());
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_NOT_FOUND, e.getResponse().getStatus());
            assertEquals(String.format("Event Location - identifier %s with identifier type %s cannot be found", UNLOC_CODE, LocationIdentifierType.UnlocOrAlias), e.getMessage());
        }
    }

    @Test
    public void noReferences() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.setReferences(null);

        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Either Carrier Booking Number or Bill of Lading Number must be provided. ", e.getMessage());
        }
    }

    @Test
    public void noBkOrBlReferences() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.setReferences(Set.of(new Reference(ReferenceType.INTTRAReferenceNumber, "other", false)));

        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Either Carrier Booking Number or Bill of Lading Number must be provided. ", e.getMessage());
        }
    }

    @Test
    public void noReferenceValue() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.setReferences(Set.of(new Reference(ReferenceType.CarrierBookingReference, "", false)));

        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Either Carrier Booking Number or Bill of Lading Number must be provided. ", e.getMessage());
        }
    }

    @Disabled
    @Test
    public void tooManyReferences() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.setReferences(Set.of(
                new Reference(ReferenceType.CarrierBookingReference, "other1", false),
                new Reference(ReferenceType.BillOfLadingNumber, "other2", false),
                new Reference(ReferenceType.BillOfLadingNumber, "other3", false),
                new Reference(ReferenceType.BillOfLadingNumber, "other4", false),
                new Reference(ReferenceType.BillOfLadingNumber, "other5", false)
        ));
        int refCnt = containerEventSubmission.getReferences().size();
        containerEventSubmission.getEquipmentDetails().setSealNumbers(Set.of(
                "seal1",
                "seal2",
                "seal3",
                "seal4",
                "seal5"
        ));
        int sealCnt = containerEventSubmission.getEquipmentDetails().getSealNumbers().size();
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals(String.format("A total of 9 References, Seal Numbers, and Recipients can be provided. Found %s.", (refCnt + sealCnt)), e.getMessage());
        }
    }

    @Test
    public void emptyScac() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(null, null, null, null);
        containerEventSubmission.setCarrierScac("  ");
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Carrier must be provided.", e.getMessage());
        }
    }

    @Test
    public void emptyEventLocationIdentifierValue() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, null, null, null);
        containerEventSubmission.getEventLocation().setIdentifierValue(" ");
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Event Location must be provided.", e.getMessage());
        }
    }

    @Test
    public void emptyEquipmentDetailsContainerNumber() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, null, null);
        containerEventSubmission.getEquipmentDetails().setEquipmentReference("   ");
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Container Number must be provided.", e.getMessage());
        }
    }

    @Test
    public void emptyEquipmentDetailsSizeType() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, null, null);
        containerEventSubmission.getEquipmentDetails().setEquipmentSizeTypeCode(" ");
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Container Type must be provided.", e.getMessage());
        }
    }

    @Test
    public void emptySealNumber() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, null, true);
        containerEventSubmission.getEquipmentDetails().setSealNumbers(Set.of(" "));
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        assertEquals(0, containerEvent.getContainerEventSubmission().getEquipmentDetails().getSealNumbers().size());
    }

    @Test
    public void emptyReferences() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        containerEventSubmission.getReferences().add(
                new Reference(ReferenceType.BillOfLadingNumber, " ", false)
        );
        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        containerEvent.getContainerEventSubmission().getReferences()
                .forEach(reference -> {
                    if (reference.getReferenceType() == ReferenceType.BillOfLadingNumber) {
                        assertTrue(reference.isIgnoreForOutbound());
                    } else {
                        assertFalse(reference.isIgnoreForOutbound());
                    }
                });
    }

    @Test
    public void constraintTest() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(null, null, null, null);
        containerEventSubmission.getTransportationDetails().setVoyageNumber("this is a very long voyage number");
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("transportationDetails.voyageNumber size must be between 0 and 17", e.getMessage());
        }
    }

    @Test
    public void constraintSetTest() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(null, null, null, null);
        containerEventSubmission.setRecipients(Set.of("longlinetestlonglinetestlonglinetestlonglinetestlonglinetestlonglinetestlonglinetestlonglinetest"));
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("recipients One or more recipients exceed max size", e.getMessage());
        }
    }

    @Test
    public void constraintSetWithNullTest() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(null, null, null, null);
        Set<String> values = new HashSet<>();
        values.add(null);
        values.add("longlinetestlonglinetestlonglinetestlonglinetestlonglinetestlonglinetestlonglinetestlonglinetest");
        containerEventSubmission.setRecipients(values);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("recipients One or more recipients exceed max size", e.getMessage());
        }
    }

    @Test
    public void invalidStatusEventCode() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, false);
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Event Type Code 'AB' is not valid.", e.getMessage());
        }
    }

    @Test
    public void invalidEventDateLength() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, null);
        Date date = new Date("20200101120100.123", DateFormat.CCYYMMDD);
        containerEventSubmission.setEventDateTime(date);

        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(HttpStatus.SC_BAD_REQUEST, e.getResponse().getStatus());
            assertEquals("Invalid Event Date with date value 20200101120100.123 with format CCYYMMDD found. Provide a valid date and format.", e.getMessage());
        }
    }

    @Test
    public void validEventDateInvalidDateFormat() {
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        createExpectations(true, true, true, true);
        Date date = new Date("202001011201", DateFormat.CCYYMMDD);
        containerEventSubmission.setEventDateTime(date);

        ContainerEvent containerEvent = containerEventValidator.validate(containerEventSubmission);
        assertEquals(DateFormat.CCYYMMDDHHMM, containerEvent.getContainerEventSubmission().getEventDateTime().getDateFormat());
    }

    @Test
    public void networkServiceRuntimeError() {
        String mockedError = "Mocked runtime error";
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        when(participantService.resolveInttraOwnedAlias(anyString())).thenThrow(new NetworkServicesException(mockedError));
        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (NetworkServicesException e) {
            assertEquals(mockedError, e.getMessage());
        }
    }

    @Test
    public void networkServiceWebApplicationException() {
        String mockedError = "Mocked web-application error";
        ContainerEventSubmission containerEventSubmission = createValidContainerEventSubmission();
        when(participantService.resolveInttraOwnedAlias(anyString())).thenThrow(new WebApplicationException(mockedError));

        try {
            containerEventValidator.validate(containerEventSubmission);
            fail("Exception should be thrown");
        } catch (WebApplicationException e) {
            assertEquals(mockedError, e.getMessage());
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
        equipmentDetail.setEquipmentReference(CONTAINER_NUMBER);
        equipmentDetail.setEquipmentSizeTypeCode(ISO_CONTAINER_TYPE);
        equipmentDetail.setEmptyIndicatorCode(EmptyIndicatorCode.Empty);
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
        containerEventSubmission.setEventTypeCode(EVENT_TYPE_CODE);

        Reference reference = new Reference(ReferenceType.CarrierBookingReference, BK_REF, false);
        containerEventSubmission.setReferences(new HashSet<>(Set.of(reference)));

        return containerEventSubmission;
    }

    private void createExpectations(Boolean validScac, Boolean validLocation, Boolean validContainerType, Boolean validEventType) {
        if (validScac != null)
        {
            when(participantService.resolveInttraOwnedAlias(anyString())).thenReturn((validScac) ? Optional.of(NETWORK_PARTICIPANT) : Optional.empty());
        }

        if (validLocation != null) {
            when(geographyResolutionService.getGeographyByUnlocCode(anyString())).thenReturn((validLocation) ? Optional.of(GEOGRAPHY) : Optional.empty());
        }

        if (validContainerType != null) {
            when(containerTypeService.getContainerGroupType(anyString())).thenReturn((validContainerType) ? Optional.of(CONTAINER_TYPE) : Optional.empty());
        }

        if (validEventType != null) {
            when(statusEventCodeService.getStatusEventCode(anyString())).thenReturn((validEventType) ? Optional.of(STATUS_EVENT_CODE) : Optional.empty());
        }
    }
}
