package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CTransportLocationVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.CarriageType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.LegLocationsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationType;
import com.inttra.mercury.common.schema.bkws.core.v1.TransportType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLegDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLegDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;

/**
 * Unit tests for CBookingCarrierTransportBuilder class - Location tests
 * Tests location-related methods via the public populateTransport method to achieve full Sonar coverage
 */
class CBookingCarrierTransportBuilderLocationTest {

    // Tests for populateTransportLocations - Start Location

    @Test
    void testPopulateStartLocation_WithCompleteLocationDetails_SetsAllFields() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        // Location identifier
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("UNLOC");
        identifier.setValue("USNYC");
        startLocationType.getLocationIdentifier().add(identifier);
        
        // City
        startLocationType.setCity("New York");
        
        // State
        startLocationType.setState("NY");
        
        // Country
        CountryType countryType = new CountryType();
        StringAttributeTypeType countryCode = new StringAttributeTypeType();
        countryCode.setType("ISO");
        countryCode.setValue("US");
        countryType.getCode().add(countryCode);
        countryType.setName("United States");
        startLocationType.setCountry(countryType);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        carriageType.setLocations(locationsType);
        
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations());
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation());
        
        assertEquals(PILocationIdentifierTypeValues.UNLOC, 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getLocationIdentifier().getType());
        assertEquals("USNYC", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getLocationIdentifier().getValue());
        assertEquals("New York", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getCity());
        assertEquals("NY", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getSubDivision());
        assertEquals(PICountryCodeTypeValues.ISO, 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getCountry().getCode().getType());
        assertEquals("US", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getCountry().getCode().getValue());
        assertEquals("United States", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getCountry().getName());
    }

    @Test
    void testPopulateStartLocation_WithEstimatedDepartureDate_SetsDepartureDate() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("Hamburg");
        startLocation.setLocation(startLocationType);
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedDepartureDate");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20250115");
        startLocation.getDate().add(dateType);
        
        locationsType.setStartLocation(startLocation);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation());
        assertEquals(1, piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getDates().size());
        PIBCLegDateType resultDate = piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getDates().get(0);
        assertEquals(PIBCLegDateTypeValues.ESTIMATED_DEPARTURE_DATE, resultDate.getType());
        assertEquals(PIDateFormatValues.CCYYMMDD, resultDate.getFormat());
        assertEquals("20250115", resultDate.getValue());
    }

    @Test
    void testPopulateStartLocation_WithClosingDate_SetsClosingDate() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("Rotterdam");
        startLocation.setLocation(startLocationType);
        
        DateType dateType = new DateType();
        dateType.setType("ClosingDate");
        dateType.setFormat("CCYYMMDDHHMM");
        dateType.setValue("202501151430");
        startLocation.getDate().add(dateType);
        
        locationsType.setStartLocation(startLocation);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(1, piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getDates().size());
        PIBCLegDateType resultDate = piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getDates().get(0);
        assertEquals(PIBCLegDateTypeValues.CLOSING_DATE, resultDate.getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMM, resultDate.getFormat());
        assertEquals("202501151430", resultDate.getValue());
    }

    @Test
    void testPopulateStartLocation_WithEstimatedArrivalDate_SetsArrivalDate() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("Singapore");
        startLocation.setLocation(startLocationType);
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedArrivalDate");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20250120");
        startLocation.getDate().add(dateType);
        
        locationsType.setStartLocation(startLocation);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(1, piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getDates().size());
        PIBCLegDateType resultDate = piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getDates().get(0);
        assertEquals(PIBCLegDateTypeValues.ESTIMATED_ARRIVAL_DATE, resultDate.getType());
    }

    @Test
    void testPopulateStartLocation_WithUnknownDateType_DoesNotAddDate() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("Dubai");
        startLocation.setLocation(startLocationType);
        
        DateType dateType = new DateType();
        dateType.setType("UnknownDateType");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20250115");
        startLocation.getDate().add(dateType);
        
        locationsType.setStartLocation(startLocation);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(0, piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getDates().size());
    }

    @Test
    void testPopulateStartLocation_WithUnknownDateFormat_DoesNotAddDate() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("Mumbai");
        startLocation.setLocation(startLocationType);
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedDepartureDate");
        dateType.setFormat("UnknownFormat");
        dateType.setValue("20250115");
        startLocation.getDate().add(dateType);
        
        locationsType.setStartLocation(startLocation);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(0, piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getDates().size());
    }

    @Test
    void testPopulateStartLocation_WithNonUNLOCIdentifier_DoesNotSetValue() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("OTHER");
        identifier.setValue("12345");
        startLocationType.getLocationIdentifier().add(identifier);
        startLocationType.setCity("Tokyo");
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        // Location identifier object is created but type and value should not be set for non-UNLOC
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getLocationIdentifier());
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getLocationIdentifier().getType());
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getLocationIdentifier().getValue());
    }

    // Tests for End Location

    @Test
    void testPopulateEndLocation_WithCompleteLocationDetails_SetsAllFields() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("UNLOC");
        identifier.setValue("CNSHA");
        endLocationType.getLocationIdentifier().add(identifier);
        
        endLocationType.setCity("Shanghai");
        endLocationType.setState("SH");
        
        CountryType countryType = new CountryType();
        StringAttributeTypeType countryCode = new StringAttributeTypeType();
        countryCode.setType("ISO");
        countryCode.setValue("CN");
        countryType.getCode().add(countryCode);
        countryType.setName("China");
        endLocationType.setCountry(countryType);
        
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        carriageType.setLocations(locationsType);
        
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation());
        assertEquals("CNSHA", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getLocationIdentifier().getValue());
        assertEquals("Shanghai", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getCity());
        assertEquals("SH", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getSubDivision());
        assertEquals("CN", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getCountry().getCode().getValue());
    }

    @Test
    void testPopulateEndLocationDates_WithEstimatedArrivalDate_SetsArrivalDate() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setCity("Los Angeles");
        endLocation.setLocation(endLocationType);
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedArrivalDate");
        dateType.setFormat("CCYYMMDDHHMM");
        dateType.setValue("202501201800");
        endLocation.getDate().add(dateType);
        
        locationsType.setEndLocation(endLocation);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(1, piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getDates().size());
        PIBCLegDateType resultDate = piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getDates().get(0);
        assertEquals(PIBCLegDateTypeValues.ESTIMATED_ARRIVAL_DATE, resultDate.getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMM, resultDate.getFormat());
        assertEquals("202501201800", resultDate.getValue());
    }

    @Test
    void testPopulateEndLocationDates_WithClosingDate_SetsClosingDate() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setCity("Seattle");
        endLocation.setLocation(endLocationType);
        
        DateType dateType = new DateType();
        dateType.setType("ClosingDate");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20250118");
        endLocation.getDate().add(dateType);
        
        locationsType.setEndLocation(endLocation);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(1, piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getDates().size());
        assertEquals(PIBCLegDateTypeValues.CLOSING_DATE, 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getDates().get(0).getType());
    }

    @Test
    void testPopulateEndLocationDates_WithEstimatedDepartureDate_SetsDepartureDate() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setCity("Vancouver");
        endLocation.setLocation(endLocationType);
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedDepartureDate");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20250122");
        endLocation.getDate().add(dateType);
        
        locationsType.setEndLocation(endLocation);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(1, piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getDates().size());
        assertEquals(PIBCLegDateTypeValues.ESTIMATED_DEPARTURE_DATE, 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getDates().get(0).getType());
    }

    // Tests for missing start/end location scenarios

    @Test
    void testPopulateTransportLocations_WithOnlyEndLocation_AddsNotProvidedStartLocation() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setCity("London");
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        carriageType.setLocations(locationsType);
        
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation());
        assertEquals("Not Provided", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getCity());
    }

    @Test
    void testPopulateTransportLocations_WithOnlyStartLocation_AddsNotProvidedEndLocation() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("Paris");
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        carriageType.setLocations(locationsType);
        
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation());
        assertEquals("Not Provided", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getCity());
    }

    // Tests for populateLocationLocationSystemLiteral

    @Test
    void testPopulateLocationSystemLiteral_WithTransportLocationMap_SetsStartLocationLiteral() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        HashMap<Integer, CTransportLocationVO> transportLocationMap = new HashMap<>();
        CTransportLocationVO locationVO = new CTransportLocationVO();
        locationVO.setStartLocationLiteral("START_LOC_123");
        locationVO.setEndLocationLiteral("END_LOC_456");
        transportLocationMap.put(1, locationVO);
        bookingVO.setTransportLocationMap(transportLocationMap);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("Amsterdam");
        startLocation.setLocation(startLocationType);
        
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setCity("Antwerp");
        endLocation.setLocation(endLocationType);
        
        locationsType.setStartLocation(startLocation);
        locationsType.setEndLocation(endLocation);
        carriageType.setLocations(locationsType);
        
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals("START_LOC_123", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getLocationSystemLiteral());
        assertEquals("END_LOC_456", 
                piBCDetailsType.getTransport().getLeg().get(0).getLocations().getEndLocation().getLocationSystemLiteral());
    }

    @Test
    void testPopulateLocationSystemLiteral_WithNotProvidedStartCity_DoesNotSetStartLiteral() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        HashMap<Integer, CTransportLocationVO> transportLocationMap = new HashMap<>();
        CTransportLocationVO locationVO = new CTransportLocationVO();
        locationVO.setStartLocationLiteral("START_LOC_123");
        transportLocationMap.put(1, locationVO);
        bookingVO.setTransportLocationMap(transportLocationMap);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setCity("Brussels");
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        carriageType.setLocations(locationsType);
        
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getLocationSystemLiteral());
    }

    @Test
    void testPopulateLocationSystemLiteral_WithNullTransportLocationMap_DoesNotSetLiteral() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bookingVO.setTransportLocationMap(null);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("Barcelona");
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        carriageType.setLocations(locationsType);
        
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations().getStartLocation().getLocationSystemLiteral());
    }

    @Test
    void testPopulateTransportLocations_WithNullLocations_DoesNotSetLocations() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setLocations(null);
        
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getLocations());
    }
}

