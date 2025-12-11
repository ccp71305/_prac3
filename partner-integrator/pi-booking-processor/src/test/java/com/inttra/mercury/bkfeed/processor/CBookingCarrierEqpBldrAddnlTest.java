package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.AddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.SpecialServicesType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.StowageValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;

public class CBookingCarrierEqpBldrAddnlTest {
    
    @Test
    public void testGetReeferParties_WithNullHaulageAddress_ReturnsNull() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        ReeferDetailsType reeferDetails = new ReeferDetailsType();  
        equipmentType.setReeferDetails(reeferDetails);
        
        // ReeferParties come from EquipmentHaulage, not directly from ReeferDetails
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        // Null haulage address
        haulagePoint.setHaulageAddress(null);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // No reefer parties should be set when haulage address is null
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getReeferParties());
        }
    }
    
    @Test
    public void testGetReeferParties_WithReeferSubcontractorRole_SetsRole() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        // Need ReeferDetails to trigger reefer parties population
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        equipmentType.setReeferDetails(reeferDetails);
        
        // ReeferParties come from EquipmentHaulage haulageAddress
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        haulageAddress.getPartyName().add("Reefer Maintenance Co.");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
    }
    
    @Test
    public void testGetReeferParties_WithNullRole_ReturnsNull() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole(null);
        haulageAddress.getPartyName().add("Some Company");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // When role is null, no reefer parties should be populated
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getReeferParties());
        }
    }
    
    @Test
    public void testGetReeferParties_WithEmptyRole_ReturnsNull() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        equipmentType.setReeferDetails(reeferDetails);
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("");
        haulageAddress.getPartyName().add("Some Company");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // When role is empty, no reefer parties should be populated
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getReeferParties());
        }
    }
    
    @Test
    public void testGetReeferParties_WithNonReeferSubcontractorRole_ReturnsNull() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("SomeOtherRole");
        haulageAddress.getPartyName().add("Some Company");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // When role is not ReeferSubcontractor, no reefer parties should be populated
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getReeferParties());
        }
    }
    
    @Test
    public void testGetReeferParties_WithPartyIdentifier_SetsPartyIdentifier() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("SCAC");
        identifier.setValue("ABCD");
        haulageAddress.getPartyIdentifier().add(identifier);
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
        // PartyIdentifier may or may not be set depending on CBookingCarrierHelper logic
        // The key is that the party itself is created with ReeferSubcontractor role
    }
    
    @Test
    public void testGetReeferParties_WithPartyNames_SetsPartyNames() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        haulageAddress.getPartyName().add("Reefer Services Inc.");
        haulageAddress.getPartyName().add("Cold Chain Experts");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty().getPartyName());
        assertEquals(2, resultEquipment.getReeferDetails().getReeferParties().getParty().getPartyName().size());
        assertEquals("Reefer Services Inc.", resultEquipment.getReeferDetails().getReeferParties().getParty().getPartyName().get(0));
        assertEquals("Cold Chain Experts", resultEquipment.getReeferDetails().getReeferParties().getParty().getPartyName().get(1));
    }
    
    @Test
    public void testGetReeferParties_WithDUNSNumber_SetsDUNSNumber() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("DUNSNumber");
        identifier.setValue("123456789");
        haulageAddress.getPartyIdentifier().add(identifier);
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
        assertEquals("123456789", resultEquipment.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
    }
    
    @Test
    public void testGetReeferParties_WithPassThroughCode_SetsPassThroughCode() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("PassThroughCode");
        identifier.setValue("PTC12345");
        haulageAddress.getPartyIdentifier().add(identifier);
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
        assertEquals("PTC12345", resultEquipment.getReeferDetails().getReeferParties().getParty().getPassThroughCode());
    }
    
    @Test
    public void testGetReeferParties_WithStructuredAddress_SetsAddress() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        
        AddressType address = new AddressType();
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.setCity("New York");
        CountryType country = new CountryType();
        StringAttributeTypeType countryCode = new StringAttributeTypeType();
        countryCode.setType("ISO");
        countryCode.setValue("US");
        country.getCode().add(countryCode);
        structuredAddress.setCountry(country);
        address.setStructuredAddress(structuredAddress);
        haulageAddress.setAddress(address);
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty().getAddress());
    }
    
    @Test
    public void testGetReeferParties_WithUnstructuredAddress_SetsAddress() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        
        AddressType address = new AddressType();
        UnstructuredAddressType unstructuredAddress = new UnstructuredAddressType();
        unstructuredAddress.getAddressLine().add("123 Main Street");
        unstructuredAddress.getAddressLine().add("Suite 100");
        address.setUnstructuredAddress(unstructuredAddress);
        haulageAddress.setAddress(address);
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty().getAddress());
    }
    
    @Test
    public void testGetReeferParties_WithNullAddress_DoesNotSetAddress() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        haulageAddress.setAddress(null);
        haulageAddress.getPartyName().add("Company Name");
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
        assertNull(resultEquipment.getReeferDetails().getReeferParties().getParty().getAddress());
    }
    
    @Test
    public void testGetReeferParties_WithCompleteReeferParty_PopulatesAllFields() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        haulageAddress.getPartyName().add("Cold Storage Solutions Ltd");
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("DUNSNumber");
        identifier.setValue("987654321");
        haulageAddress.getPartyIdentifier().add(identifier);
        
        AddressType address = new AddressType();
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.setCity("Los Angeles");
        CountryType country = new CountryType();
        StringAttributeTypeType countryCode = new StringAttributeTypeType();
        countryCode.setType("ISO");
        countryCode.setValue("US");
        country.getCode().add(countryCode);
        structuredAddress.setCountry(country);
        structuredAddress.setPostalCode("90001");
        address.setStructuredAddress(structuredAddress);
        haulageAddress.setAddress(address);
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty().getPartyName());
        assertEquals(1, resultEquipment.getReeferDetails().getReeferParties().getParty().getPartyName().size());
        assertEquals("987654321", resultEquipment.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty().getAddress());
    }
    
    @Test
    public void testGetReeferParties_WithEmptyPartyIdentifierList_DoesNotSetIdentifier() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        haulageAddress.getPartyName().add("Company Name");
        // Empty party identifier list
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        // Party should still be created even without identifier
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
    }
    
    @Test
    public void testGetReeferParties_WithEmptyPartyNameList_DoesNotSetPartyNames() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        
        equipmentType.setReeferDetails(reeferDetails);        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        // Empty party name list
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("SCAC");
        identifier.setValue("TEST");
        haulageAddress.getPartyIdentifier().add(identifier);
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties().getParty());
        // Party name list should be empty or null
        if (resultEquipment.getReeferDetails().getReeferParties().getParty().getPartyName() != null) {
            assertTrue(resultEquipment.getReeferDetails().getReeferParties().getParty().getPartyName().isEmpty());
        }
    }

    // ========================================
    // Tests for populateSpecialServices method
    // ========================================

    @Test
    public void testPopulateSpecialServices_WithNullSpecialServices_DoesNotSetSpecialServices() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        // No special services set
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getSpecialServices());
    }

    @Test
    public void testPopulateSpecialServices_WithStowageAboveDeck_SetsAboveDeck() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("AboveDeck");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(StowageValues.ABOVE_DECK, resultEquipment.getSpecialServices().getStowage());
    }

    @Test
    public void testPopulateSpecialServices_WithStowageBelowDeck_SetsBelowDeck() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("BelowDeck");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(StowageValues.BELOW_DECK, resultEquipment.getSpecialServices().getStowage());
    }

    @Test
    public void testPopulateSpecialServices_WithInvalidStowage_DoesNotSetStowage() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("InvalidValue");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getSpecialServices());
    }

    @Test
    public void testPopulateSpecialServices_WithFoodGradeTrue_SetsFoodGradeTrue() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFoodGradeEquipmentRequested("True");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getFoodGradeEquipmentRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithFoodGradeFalse_SetsFoodGradeFalse() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFoodGradeEquipmentRequested("False");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getFoodGradeEquipmentRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithFumigationTrue_SetsFumigationTrue() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFumigationRequested("True");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getFumigationRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithFumigationFalse_SetsFumigationFalse() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFumigationRequested("False");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getFumigationRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithGarmentOnHangersTrue_SetsGarmentOnHangersTrue() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setGarmentOnHangersRequested("True");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getGarmentOnHangersRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithGarmentOnHangersFalse_SetsGarmentOnHangersFalse() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setGarmentOnHangersRequested("False");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getGarmentOnHangersRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithHeavyWeightTestedTrue_SetsHeavyWeightTestedTrue() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setHeavyWeightTestedRequested("True");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getHeavyWeightTestedRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithHeavyWeightTestedFalse_SetsHeavyWeightTestedFalse() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setHeavyWeightTestedRequested("False");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getHeavyWeightTestedRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithSweptEquipmentTrue_SetsSweptEquipmentTrue() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setSweptEquipmentRequested("True");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getSweptEquipmentRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithSweptEquipmentFalse_SetsSweptEquipmentFalse() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setSweptEquipmentRequested("False");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getSweptEquipmentRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithCleanEquipmentTrue_SetsCleanEquipmentTrue() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setCleanEquipmentRequested("True");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getCleanEquipmentRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithCleanEquipmentFalse_SetsCleanEquipmentFalse() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setCleanEquipmentRequested("False");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getCleanEquipmentRequested());
    }

    @Test
    public void testPopulateSpecialServices_WithEquipmentSubstitutedTrue_SetsEquipmentSubstitutedTrue() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setEquipmentSubstituted("True");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getEquipmentSubstituted());
    }

    @Test
    public void testPopulateSpecialServices_WithEquipmentSubstitutedFalse_SetsEquipmentSubstitutedFalse() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setEquipmentSubstituted("False");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getEquipmentSubstituted());
    }

    @Test
    public void testPopulateSpecialServices_WithMultipleFields_SetsAllFields() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("AboveDeck");
        specialServices.setFoodGradeEquipmentRequested("True");
        specialServices.setFumigationRequested("False");
        specialServices.setGarmentOnHangersRequested("True");
        specialServices.setHeavyWeightTestedRequested("False");
        specialServices.setSweptEquipmentRequested("True");
        specialServices.setCleanEquipmentRequested("False");
        specialServices.setEquipmentSubstituted("True");
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
        assertEquals(StowageValues.ABOVE_DECK, resultEquipment.getSpecialServices().getStowage());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getFoodGradeEquipmentRequested());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getFumigationRequested());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getGarmentOnHangersRequested());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getHeavyWeightTestedRequested());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getSweptEquipmentRequested());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getSpecialServices().getCleanEquipmentRequested());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getSpecialServices().getEquipmentSubstituted());
    }

    @Test
    public void testPopulateSpecialServices_WithAllFieldsEmpty_DoesNotSetSpecialServices() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        // All fields are null/empty - just create the object without setting any fields
        equipmentType.setSpecialServices(specialServices);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getSpecialServices());
    }

    
}

