package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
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
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLegDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLegDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;

public class CBKCustomerTransportBldrLocTest {
    
    private CBKCustomerTransportBuilder builder;
    private PIBRDetailsType keBRDetailsType;
    private DetailsType bkHarmDetailsType;
    private CBookingVO bookingVO;
    
    @BeforeEach
    void setUp() {
        builder = new CBKCustomerTransportBuilder();
        keBRDetailsType = new PIBRDetailsType();
        bkHarmDetailsType = new DetailsType();
        bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
    }
    
    
    // ========== TESTS FOR populateTransportLocations AND HELPER METHODS ==========
    // Tests cover all private methods called from populateTransportLocations via protected populateTransport
    
    @Test
    void testPopulateTransportLocations_WithNullLocations_DoesNotSetLocations() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setLocations(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getLocations());
    }
    
    @Test
    void testPopulateTransportLocations_WithBothStartAndEndNull_CreatesEmptyLocationsObject() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        LegLocationsType locationsType = new LegLocationsType();
        locationsType.setStartLocation(null);
        locationsType.setEndLocation(null);
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNotNull(resultCarriage.getLocations());
        assertNull(resultCarriage.getLocations().getStartLocation());
        assertNull(resultCarriage.getLocations().getEndLocation());
    }
    
    @Test
    void testPopulateTransportLocations_WithStartNullAndEndExists_AddsDefaultStartCity() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        locationsType.setStartLocation(null);
        
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setCity("Hamburg");
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNotNull(resultCarriage.getLocations().getStartLocation());
        assertEquals("Not Provided", resultCarriage.getLocations().getStartLocation().getCity());
        assertNotNull(resultCarriage.getLocations().getEndLocation());
        assertEquals("Hamburg", resultCarriage.getLocations().getEndLocation().getCity());
    }
    
    @Test
    void testPopulateTransportLocations_WithEndNullAndStartExists_AddsDefaultEndCity() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("Rotterdam");
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        locationsType.setEndLocation(null);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNotNull(resultCarriage.getLocations().getStartLocation());
        assertEquals("Rotterdam", resultCarriage.getLocations().getStartLocation().getCity());
        assertNotNull(resultCarriage.getLocations().getEndLocation());
        assertEquals("Not Provided", resultCarriage.getLocations().getEndLocation().getCity());
    }
    
    // Tests for populateStartLocation helper method
    
    @Test
    void testPopulateStartLocation_WithNullLocationObject_DoesNotSetStartLocation() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        startLocation.setLocation(null);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation());
    }
    
    // Tests for populateStartLocationLocationIdentifier
    
    @Test
    void testPopulateStartLocationLocationIdentifier_WithUNLOCType_SetsIdentifier() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("UNLOC");
        identifier.setValue("USNYC");
        startLocationType.getLocationIdentifier().add(identifier);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        PILocationIdentifierType resultIdentifier = resultCarriage.getLocations().getStartLocation().getLocationIdentifier();
        assertNotNull(resultIdentifier);
        assertEquals("USNYC", resultIdentifier.getValue());
        assertEquals(PILocationIdentifierTypeValues.UNLOC, resultIdentifier.getType());
    }
    
    @Test
    void testPopulateStartLocationLocationIdentifier_WithEmptyList_DoesNotSetIdentifier() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        // Empty identifier list
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getLocationIdentifier());
    }
    
    // Tests for populateStartLocationCity
    
    @Test
    void testPopulateStartLocationCity_WithCity_SetsCity() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("New York");
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertEquals("New York", resultCarriage.getLocations().getStartLocation().getCity());
    }
    
    @Test
    void testPopulateStartLocationCity_WithNullCity_DoesNotSetCity() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity(null);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getCity());
    }
    
    // Tests for populateStartLocationSubDivision
    
    @Test
    void testPopulateStartLocationSubDivision_WithState_SetsSubDivision() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setState("NY");
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertEquals("NY", resultCarriage.getLocations().getStartLocation().getSubDivision());
    }
    
    @Test
    void testPopulateStartLocationSubDivision_WithNullState_DoesNotSetSubDivision() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setState(null);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getSubDivision());
    }
    
    // Tests for populateStartLocationCountry
    
    @Test
    void testPopulateStartLocationCountry_WithNullCountry_DoesNotSetCountry() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCountry(null);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getCountry());
    }
    
    @Test
    void testPopulateStartLocationCountry_WithEmptyCodeList_DoesNotSetCountry() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        CountryType countryType = new CountryType();
        countryType.setName("United States");
        // Empty code list
        
        startLocationType.setCountry(countryType);
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getCountry());
    }
    
    @Test
    void testPopulateStartLocationCountry_WithISOCodeAndName_SetsCountryWithCodeAndName() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        CountryType countryType = new CountryType();
        countryType.setName("United States");
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("ISO");
        code.setValue("US");
        countryType.getCode().add(code);
        
        startLocationType.setCountry(countryType);
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNotNull(resultCarriage.getLocations().getStartLocation().getCountry());
        assertEquals("United States", resultCarriage.getLocations().getStartLocation().getCountry().getName());
        PICountryCodeType resultCode = resultCarriage.getLocations().getStartLocation().getCountry().getCode();
        assertNotNull(resultCode);
        assertEquals("US", resultCode.getValue());
        assertEquals(PICountryCodeTypeValues.ISO, resultCode.getType());
    }
    
    @Test
    void testPopulateStartLocationCountry_WithISOCodeWithoutName_SetsCountryWithCodeOnly() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        CountryType countryType = new CountryType();
        countryType.setName(null);
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("ISO");
        code.setValue("US");
        countryType.getCode().add(code);
        
        startLocationType.setCountry(countryType);
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNotNull(resultCarriage.getLocations().getStartLocation().getCountry());
        assertNull(resultCarriage.getLocations().getStartLocation().getCountry().getName());
        assertEquals("US", resultCarriage.getLocations().getStartLocation().getCountry().getCode().getValue());
    }
    
    @Test
    void testPopulateStartLocationCountry_WithEmptyName_DoesNotSetName() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        CountryType countryType = new CountryType();
        countryType.setName("");
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("ISO");
        code.setValue("US");
        countryType.getCode().add(code);
        
        startLocationType.setCountry(countryType);
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNotNull(resultCarriage.getLocations().getStartLocation().getCountry());
        assertNull(resultCarriage.getLocations().getStartLocation().getCountry().getName());
    }
    
    // Tests for populateStartLocationDates
    
    @Test
    void testPopulateStartLocationDates_WithNullDateList_DoesNotSetDates() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        // Date list is null by default
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getDates());
    }
    
    @Test
    void testPopulateStartLocationDates_WithEmptyDateList_DoesNotSetDates() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        // Empty date list
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getDates());
    }
    
    @Test
    void testPopulateStartLocationDates_WithEstimatedDepartureDateCCYYMMDD_SetsDateWithCCYYMMDDFormat() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedDepartureDate");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20231215");
        startLocation.getDate().add(dateType);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        PIBRLegDateType resultDate = resultCarriage.getLocations().getStartLocation().getDates();
        assertNotNull(resultDate);
        assertEquals(PIBRLegDateTypeValues.ESTIMATED_DEPARTURE_DATE, resultDate.getType());
        assertEquals(PIDateFormatValues.CCYYMMDD, resultDate.getFormat());
        assertEquals("20231215", resultDate.getValue());
    }
    
    @Test
    void testPopulateStartLocationDates_WithEstimatedDepartureDateCCYYMMDDHHMM_SetsDateWithCCYYMMDDHHMMFormat() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedDepartureDate");
        dateType.setFormat("CCYYMMDDHHMM");
        dateType.setValue("202312151430");
        startLocation.getDate().add(dateType);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        PIBRLegDateType resultDate = resultCarriage.getLocations().getStartLocation().getDates();
        assertNotNull(resultDate);
        assertEquals(PIBRLegDateTypeValues.ESTIMATED_DEPARTURE_DATE, resultDate.getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMM, resultDate.getFormat());
        assertEquals("202312151430", resultDate.getValue());
    }
    
    @Test
    void testPopulateStartLocationDates_WithNullFormat_DoesNotSetDate() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedDepartureDate");
        dateType.setFormat(null);
        dateType.setValue("20231215");
        startLocation.getDate().add(dateType);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getDates());
    }
    
    @Test
    void testPopulateStartLocationDates_WithNullType_DoesNotSetDate() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        DateType dateType = new DateType();
        dateType.setType(null);
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20231215");
        startLocation.getDate().add(dateType);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getDates());
    }
    
    @Test
    void testPopulateStartLocationDates_WithNullValue_DoesNotSetDate() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedDepartureDate");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue(null);
        startLocation.getDate().add(dateType);
        
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getDates());
    }
    
    // ========== TESTS FOR END LOCATION HELPER METHODS ==========
    
    @Test
    void testPopulateEndLocation_WithNullLocationObject_DoesNotSetEndLocation() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        endLocation.setLocation(null);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getEndLocation());
    }
    
    @Test
    void testPopulateEndLocationLocationIdentifier_WithUNLOCType_SetsIdentifier() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("UNLOC");
        identifier.setValue("DEHAM");
        endLocationType.getLocationIdentifier().add(identifier);
        
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        PILocationIdentifierType resultIdentifier = resultCarriage.getLocations().getEndLocation().getLocationIdentifier();
        assertNotNull(resultIdentifier);
        assertEquals("DEHAM", resultIdentifier.getValue());
        assertEquals(PILocationIdentifierTypeValues.UNLOC, resultIdentifier.getType());
    }
    
    @Test
    void testPopulateEndLocationCity_WithCity_SetsCity() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setCity("Hamburg");
        
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertEquals("Hamburg", resultCarriage.getLocations().getEndLocation().getCity());
    }
    
    @Test
    void testPopulateEndLocationSubDivision_WithState_SetsSubDivision() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setState("HH");
        
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertEquals("HH", resultCarriage.getLocations().getEndLocation().getSubDivision());
    }
    
    @Test
    void testPopulateEndLocationCountry_WithISOCodeAndName_SetsCountryWithCodeAndName() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        
        CountryType countryType = new CountryType();
        countryType.setName("Germany");
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("ISO");
        code.setValue("DE");
        countryType.getCode().add(code);
        
        endLocationType.setCountry(countryType);
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNotNull(resultCarriage.getLocations().getEndLocation().getCountry());
        assertEquals("Germany", resultCarriage.getLocations().getEndLocation().getCountry().getName());
        PICountryCodeType resultCode = resultCarriage.getLocations().getEndLocation().getCountry().getCode();
        assertNotNull(resultCode);
        assertEquals("DE", resultCode.getValue());
        assertEquals(PICountryCodeTypeValues.ISO, resultCode.getType());
    }
    
    @Test
    void testPopulateEndLocationDates_WithEstimatedArrivalDateCCYYMMDD_SetsDateWithCCYYMMDDFormat() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedArrivalDate");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20231220");
        endLocation.getDate().add(dateType);
        
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        PIBRLegDateType resultDate = resultCarriage.getLocations().getEndLocation().getDates();
        assertNotNull(resultDate);
        assertEquals(PIBRLegDateTypeValues.ESTIMATED_ARRIVAL_DATE, resultDate.getType());
        assertEquals(PIDateFormatValues.CCYYMMDD, resultDate.getFormat());
        assertEquals("20231220", resultDate.getValue());
    }
    
    @Test
    void testPopulateEndLocationDates_WithNonArrivalDateType_DoesNotSetDate() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        
        DateType dateType = new DateType();
        dateType.setType("SomeOtherDateType");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20231220");
        endLocation.getDate().add(dateType);
        
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getEndLocation().getDates());
    }
    
    @Test
    void testPopulateEndLocationDates_WithUnknownFormat_DoesNotSetDate() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        
        DateType dateType = new DateType();
        dateType.setType("EstimatedArrivalDate");
        dateType.setFormat("UnknownFormat");
        dateType.setValue("20231220");
        endLocation.getDate().add(dateType);
        
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getEndLocation().getDates());
    }
    
    // Tests for populateLocationLocationSystemLiteral
    
    @Test
    void testPopulateLocationSystemLiteral_WithNullTransportLocationMap_DoesNotSetLiterals() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("New York");
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        bookingVO.setTransportLocationMap(null);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getLocationSystemLiteral());
    }
    
    @Test
    void testPopulateLocationSystemLiteral_WithStartLocationLiteral_SetsStartLocationLiteral() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("New York");
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        HashMap<Integer, CTransportLocationVO> transportLocationMap = new HashMap<>();
        CTransportLocationVO locationVO = new CTransportLocationVO();
        locationVO.setStartLocationLiteral("StartLiteral123");
        transportLocationMap.put(1, locationVO);
        bookingVO.setTransportLocationMap(transportLocationMap);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertEquals("StartLiteral123", resultCarriage.getLocations().getStartLocation().getLocationSystemLiteral());
    }
    
    @Test
    void testPopulateLocationSystemLiteral_WithCityNotProvidedStart_DoesNotSetStartLiteral() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        LegLocationsType locationsType = new LegLocationsType();
        locationsType.setStartLocation(null);
        
        LocationDetailsType endLocation = new LocationDetailsType();
        LocationType endLocationType = new LocationType();
        endLocationType.setCity("Hamburg");
        endLocation.setLocation(endLocationType);
        locationsType.setEndLocation(endLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        HashMap<Integer, CTransportLocationVO> transportLocationMap = new HashMap<>();
        CTransportLocationVO locationVO = new CTransportLocationVO();
        locationVO.setStartLocationLiteral("ShouldNotBeSet");
        locationVO.setEndLocationLiteral("EndLiteral");
        transportLocationMap.put(1, locationVO);
        bookingVO.setTransportLocationMap(transportLocationMap);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getLocationSystemLiteral());
        assertEquals("EndLiteral", resultCarriage.getLocations().getEndLocation().getLocationSystemLiteral());
    }
    
    @Test
    void testPopulateLocationSystemLiteral_WithInvalidSequenceNumber_DoesNotSetLiterals() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("InvalidNumber");
        
        LegLocationsType locationsType = new LegLocationsType();
        LocationDetailsType startLocation = new LocationDetailsType();
        LocationType startLocationType = new LocationType();
        startLocationType.setCity("New York");
        startLocation.setLocation(startLocationType);
        locationsType.setStartLocation(startLocation);
        
        carriageType.setLocations(locationsType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);
        
        HashMap<Integer, CTransportLocationVO> transportLocationMap = new HashMap<>();
        CTransportLocationVO locationVO = new CTransportLocationVO();
        locationVO.setStartLocationLiteral("StartLiteral");
        transportLocationMap.put(1, locationVO);
        bookingVO.setTransportLocationMap(transportLocationMap);
        
        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);
        
        PIBRCarriageType resultCarriage = keBRDetailsType.getTransport().getLeg().get(0);
        assertNull(resultCarriage.getLocations().getStartLocation().getLocationSystemLiteral());
    }
}
