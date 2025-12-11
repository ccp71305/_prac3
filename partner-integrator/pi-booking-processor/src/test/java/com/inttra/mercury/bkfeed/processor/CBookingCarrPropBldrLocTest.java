package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.ChargeType;
import com.inttra.mercury.common.schema.bkws.core.v1.ChargesType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;

public class CBookingCarrPropBldrLocTest {
    // Tests for populateLocationType
    @Test
    void testPopulateLocationType_WithLastNonUSPort_SetsCorrectLocationType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("LastNonUSPort");
        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertNotNull(piBCPropertiesType.getLocations().getLocationDetails());
        assertFalse(piBCPropertiesType.getLocations().getLocationDetails().isEmpty());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationTypeValues.LAST_NON_US_PORT,
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationType());
    }

    @Test
    void testPopulateLocationType_WithFirstUSPort_SetsCorrectLocationType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertNotNull(piBCPropertiesType.getLocations().getLocationDetails());
        assertFalse(piBCPropertiesType.getLocations().getLocationDetails().isEmpty());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationTypeValues.FIRST_US_PORT,
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationType());
    }

    @Test
    void testPopulateLocationType_WithFirstForeignPortOfAcceptance_SetsCorrectLocationType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstForeignPortOfAcceptance");
        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertNotNull(piBCPropertiesType.getLocations().getLocationDetails());
        assertFalse(piBCPropertiesType.getLocations().getLocationDetails().isEmpty());
        assertEquals(
                com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationTypeValues.FIRST_FOREIGN_PORT_OF_ACCEPTANCE,
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationType());
    }

    @Test
    void testPopulateLocationType_WithFinalPortForAMSDocumentation_SetsCorrectLocationType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FinalPortForAMSDocumentation");
        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertNotNull(piBCPropertiesType.getLocations().getLocationDetails());
        assertFalse(piBCPropertiesType.getLocations().getLocationDetails().isEmpty());
        assertEquals(
                com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationTypeValues.FINAL_PORT_FOR_AMS_DOCUMENTATION,
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationType());
    }

    @Test
    void testPopulateLocationType_WithUnknownLocationType_DoesNotSetLocation() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("UnknownLocationType");
        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertTrue(piBCPropertiesType.getLocations() == null ||
                piBCPropertiesType.getLocations().getLocationDetails() == null ||
                piBCPropertiesType.getLocations().getLocationDetails().isEmpty());
    }

    // Tests for populateLocationDate
    @Test
    void testPopulateLocationDate_WithEstimatedArrivalDate_CCYYMMDD() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationDetailsType.setLocation(locationType);

        DateType dateType = new DateType();
        dateType.setType("EstimatedArrivalDate");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20240115");
        locationDetailsType.getDate().add(dateType);

        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertNotNull(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate());
        assertEquals(
                com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocDateTypeValues.ESTIMATED_ARRIVAL_DATE,
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate().getType());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues.CCYYMMDD,
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate().getFormat());
        assertEquals("20240115",
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate().getValue());
    }

    @Test
    void testPopulateLocationDate_WithAMSFilingDueDate_CCYYMMDDHHMM() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationDetailsType.setLocation(locationType);

        DateType dateType = new DateType();
        dateType.setType("AMSFilingDueDate");
        dateType.setFormat("CCYYMMDDHHMM");
        dateType.setValue("202401151430");
        locationDetailsType.getDate().add(dateType);

        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertNotNull(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocDateTypeValues.AMS_FILING_DUE_DATE,
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate().getType());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues.CCYYMMDDHHMM,
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate().getFormat());
    }

    @Test
    void testPopulateLocationDate_WithCCYYMMDDHHMMSS() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationDetailsType.setLocation(locationType);

        DateType dateType = new DateType();
        dateType.setType("EstimatedArrivalDate");
        dateType.setFormat("CCYYMMDDHHMMSS");
        dateType.setValue("20240115143045");
        locationDetailsType.getDate().add(dateType);

        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues.CCYYMMDDHHMMSS,
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate().getFormat());
    }

    @Test
    void testPopulateLocationDate_WithNullDateType_SkipsDate() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationDetailsType.setLocation(locationType);

        DateType dateType = new DateType();
        dateType.setType(null);
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20240115");
        locationDetailsType.getDate().add(dateType);

        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertTrue(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate() == null);
    }

    @Test
    void testPopulateLocationDate_WithUnknownDateType_SkipsDate() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationDetailsType.setLocation(locationType);

        DateType dateType = new DateType();
        dateType.setType("UnknownDateType");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20240115");
        locationDetailsType.getDate().add(dateType);

        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertTrue(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate() == null);
    }

    @Test
    void testPopulateLocationDate_WithUnknownFormat_SkipsDate() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationDetailsType.setLocation(locationType);

        DateType dateType = new DateType();
        dateType.setType("EstimatedArrivalDate");
        dateType.setFormat("UnknownFormat");
        dateType.setValue("20240115");
        locationDetailsType.getDate().add(dateType);

        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertTrue(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocationDate() == null);
    }

    // Tests for populateLocation and getLocationCountry, getLocationSubDivision
    @Test
    void testPopulateLocation_WithUNLOC() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");

        StringAttributeTypeType locationIdentifierType = new StringAttributeTypeType();
        locationIdentifierType.setType("UNLOC");
        locationIdentifierType.setValue("USNYC");
        locationType.getLocationIdentifier().add(locationIdentifierType);

        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertNotNull(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation());
        assertEquals("USNYC", piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation()
                .getLocationIdentifier().getValue());
    }

    @Test
    void testPopulateLocation_WithCity() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationType.setCity("New York");

        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertEquals("New York", piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation().getCity());
    }

    @Test
    void testGetLocationSubDivision_WithState() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationType.setState("NY");
        locationType.setCity("New York"); // City needed to trigger subdivision

        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertEquals("NY",
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation().getSubDivision());
    }

    @Test
    void testGetLocationCountry_WithValidCountryCode() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");

        CountryType countryType = new CountryType();
        countryType.setName("United States");
        StringAttributeTypeType codeType = new StringAttributeTypeType();
        codeType.setType("ISO");
        codeType.setValue("US");
        countryType.getCode().add(codeType);
        locationType.setCountry(countryType);

        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertNotNull(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation().getCountry());
        assertEquals("United States",
                piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation().getCountry().getName());
        assertEquals("US", piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation().getCountry()
                .getCode().getValue());
    }

    @Test
    void testGetLocationCountry_WithNullCountry() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationType.setCity("New York");
        locationType.setCountry(null);

        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertTrue(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation().getCountry() == null);
    }

    @Test
    void testGetLocationCountry_WithEmptyCodeList() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationType.setCity("New York");

        CountryType countryType = new CountryType();
        countryType.setName("United States");
        locationType.setCountry(countryType);

        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertTrue(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation().getCountry() == null);
    }

    @Test
    void testGetLocationCountry_WithWrongCodeType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        LocationsType locationsType = new LocationsType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        LocationType locationType = new LocationType();
        locationType.setType("FirstUSPort");
        locationType.setCity("New York");

        CountryType countryType = new CountryType();
        countryType.setName("United States");
        StringAttributeTypeType codeType = new StringAttributeTypeType();
        codeType.setType("WrongType");
        codeType.setValue("US");
        countryType.getCode().add(codeType);
        locationType.setCountry(countryType);

        locationDetailsType.setLocation(locationType);
        locationsType.getLocationDetails().add(locationDetailsType);
        bkHarmPropertiesType.setLocations(locationsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getLocations());
        assertTrue(piBCPropertiesType.getLocations().getLocationDetails().get(0).getLocation().getCountry() == null);
    }

    // Tests for populateAcknowledgedCharges method
    @Test
    void testPopulateAcknowledgedCharges_WithAllSevenChargeTypes_AddsAllCharges() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();

        // Add all 7 charge types
        String[] chargeTypes = { "Additional", "AllCharges", "DestinationHaulage",
                "DestinationTerminalHandling", "OceanFreight", "OriginTerminalHandling", "OriginHaulage" };

        for (String type : chargeTypes) {
            ChargeType chargeType = new ChargeType();
            chargeType.setChargeType(type);
            chargesType.getCharge().add(chargeType);
        }

        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertEquals(7, piBCPropertiesType.getAcknowledgedCharges().getCharge().size());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithAdditionalChargeType_SetsCorrectChargeType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType("Additional");
        chargesType.getCharge().add(chargeType);
        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertEquals(1, piBCPropertiesType.getAcknowledgedCharges().getCharge().size());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIChargeTypeValues.ADDITIONAL,
                piBCPropertiesType.getAcknowledgedCharges().getCharge().get(0).getChargeType());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithOceanFreightChargeType_SetsCorrectChargeType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType("OceanFreight");
        chargesType.getCharge().add(chargeType);
        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIChargeTypeValues.OCEAN_FREIGHT,
                piBCPropertiesType.getAcknowledgedCharges().getCharge().get(0).getChargeType());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithChargeNote_AddsChargeNote() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType("Additional");

        ReferencesType referencesType = new ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("ChargeNote");
        referenceType.setValue("Test charge note");
        referencesType.getReference().add(referenceType);
        chargeType.setReferences(referencesType);

        chargesType.getCharge().add(chargeType);
        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertEquals(1, piBCPropertiesType.getAcknowledgedCharges().getCharge().size());
        assertEquals("Test charge note",
                piBCPropertiesType.getAcknowledgedCharges().getCharge().get(0).getChargeNote());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithNullCharges_DoesNotSetAcknowledgedCharges() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        bkHarmPropertiesType.setCharges(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getAcknowledgedCharges());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithEmptyChargeList_DoesNotSetAcknowledgedCharges() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();
        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getAcknowledgedCharges());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithEmptyChargeType_SkipsCharge() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();

        // Add charge with empty type
        ChargeType emptyChargeType = new ChargeType();
        emptyChargeType.setChargeType("");
        chargesType.getCharge().add(emptyChargeType);

        // Add valid charge
        ChargeType validChargeType = new ChargeType();
        validChargeType.setChargeType("Additional");
        chargesType.getCharge().add(validChargeType);

        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertEquals(1, piBCPropertiesType.getAcknowledgedCharges().getCharge().size());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithUnknownChargeType_SkipsCharge() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();

        // Add unknown charge type
        ChargeType unknownChargeType = new ChargeType();
        unknownChargeType.setChargeType("UnknownChargeType");
        chargesType.getCharge().add(unknownChargeType);

        // Add valid charge
        ChargeType validChargeType = new ChargeType();
        validChargeType.setChargeType("Additional");
        chargesType.getCharge().add(validChargeType);

        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertEquals(1, piBCPropertiesType.getAcknowledgedCharges().getCharge().size());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithNullReferences_DoesNotAddChargeNote() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType("Additional");
        chargeType.setReferences(null);
        chargesType.getCharge().add(chargeType);
        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertNull(piBCPropertiesType.getAcknowledgedCharges().getCharge().get(0).getChargeNote());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithEmptyReferenceList_DoesNotAddChargeNote() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType("Additional");
        // References object exists but list is empty
        bkHarmPropertiesType.setCharges(chargesType);
        chargesType.getCharge().add(chargeType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertNull(piBCPropertiesType.getAcknowledgedCharges().getCharge().get(0).getChargeNote());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithNullReferenceType_SkipsReference() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType("Additional");

        ReferencesType referencesType = new ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType(null);
        referenceType.setValue("Test");
        referencesType.getReference().add(referenceType);
        chargeType.setReferences(referencesType);

        chargesType.getCharge().add(chargeType);
        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertNull(piBCPropertiesType.getAcknowledgedCharges().getCharge().get(0).getChargeNote());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithNullReferenceValue_SkipsReference() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType("Additional");

        ReferencesType referencesType = new ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("ChargeNote");
        referenceType.setValue(null);
        referencesType.getReference().add(referenceType);
        chargeType.setReferences(referencesType);

        chargesType.getCharge().add(chargeType);
        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertNull(piBCPropertiesType.getAcknowledgedCharges().getCharge().get(0).getChargeNote());
    }

    @Test
    void testPopulateAcknowledgedCharges_WithNonChargeNoteReference_SkipsReference() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);

        ChargesType chargesType = new ChargesType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType("Additional");

        ReferencesType referencesType = new ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("OtherReference");
        referenceType.setValue("Test value");
        referencesType.getReference().add(referenceType);
        chargeType.setReferences(referencesType);

        chargesType.getCharge().add(chargeType);
        bkHarmPropertiesType.setCharges(chargesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getAcknowledgedCharges());
        assertNull(piBCPropertiesType.getAcknowledgedCharges().getCharge().get(0).getChargeNote());
    }

}
