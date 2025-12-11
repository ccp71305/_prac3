package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIOutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;

/**
 * Unit tests for CBookingCarrierHelper class
 * Tests all public static methods to achieve full Sonar coverage
 */
class CBookingCarrierHelperTest {

    // Tests for populateCommunicationDetails method

    @Test
    void testPopulateCommunicationDetails_WithNullEmailList_DoesNotAddEmails() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        // Email list is null by default - no action needed

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertTrue(keType.getEmail().isEmpty());
    }

    @Test
    void testPopulateCommunicationDetails_WithEmptyEmailList_DoesNotAddEmails() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertTrue(keType.getEmail().isEmpty());
    }

    @Test
    void testPopulateCommunicationDetails_WithValidEmails_AddsEmails() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        bkHarmType.getEmail().add("test1@example.com");
        bkHarmType.getEmail().add("test2@example.com");

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertEquals(2, keType.getEmail().size());
        assertEquals("test1@example.com", keType.getEmail().get(0));
        assertEquals("test2@example.com", keType.getEmail().get(1));
    }

    @Test
    void testPopulateCommunicationDetails_WithEmptyEmailString_DoesNotAddEmail() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        bkHarmType.getEmail().add("");

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertTrue(keType.getEmail().isEmpty());
    }

    @Test
    void testPopulateCommunicationDetails_WithNullFaxList_DoesNotAddFaxes() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        // Fax list is null by default - no action needed

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertTrue(keType.getFax().isEmpty());
    }

    @Test
    void testPopulateCommunicationDetails_WithEmptyFaxList_DoesNotAddFaxes() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertTrue(keType.getFax().isEmpty());
    }

    @Test
    void testPopulateCommunicationDetails_WithValidFaxes_AddsFaxes() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        bkHarmType.getFax().add("+1234567890");
        bkHarmType.getFax().add("+0987654321");

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertEquals(2, keType.getFax().size());
        assertEquals("+1234567890", keType.getFax().get(0));
        assertEquals("+0987654321", keType.getFax().get(1));
    }

    @Test
    void testPopulateCommunicationDetails_WithEmptyFaxString_DoesNotAddFax() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        bkHarmType.getFax().add("");

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertTrue(keType.getFax().isEmpty());
    }

    @Test
    void testPopulateCommunicationDetails_WithNullPhoneList_DoesNotAddPhones() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        // Phone list is null by default - no action needed

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertTrue(keType.getPhone().isEmpty());
    }

    @Test
    void testPopulateCommunicationDetails_WithEmptyPhoneList_DoesNotAddPhones() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertTrue(keType.getPhone().isEmpty());
    }

    @Test
    void testPopulateCommunicationDetails_WithValidPhones_AddsPhones() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        bkHarmType.getPhone().add("+1234567890");
        bkHarmType.getPhone().add("+0987654321");

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertEquals(2, keType.getPhone().size());
        assertEquals("+1234567890", keType.getPhone().get(0));
        assertEquals("+0987654321", keType.getPhone().get(1));
    }

    @Test
    void testPopulateCommunicationDetails_WithEmptyPhoneString_DoesNotAddPhone() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        bkHarmType.getPhone().add("");

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertTrue(keType.getPhone().isEmpty());
    }

    @Test
    void testPopulateCommunicationDetails_WithAllCommunicationDetails_AddsAll() {
        PICommunicationDetailsType keType = new PICommunicationDetailsType();
        CommunicationDetailsType bkHarmType = new CommunicationDetailsType();
        bkHarmType.getEmail().add("test@example.com");
        bkHarmType.getFax().add("+1234567890");
        bkHarmType.getPhone().add("+0987654321");

        CBookingCarrierHelper.populateCommunicationDetails(keType, bkHarmType);

        assertEquals(1, keType.getEmail().size());
        assertEquals(1, keType.getFax().size());
        assertEquals(1, keType.getPhone().size());
    }

    // Tests for getOutOfGuageDetails method

    @Test
    void testGetOutOfGuageDetails_WithNullLength_DoesNotSetLength() {
        OutOfGaugeDetailsType bkHarmType = new OutOfGaugeDetailsType();
        bkHarmType.setLength(null);

        PIOutOfGaugeDetailsType result = CBookingCarrierHelper.getOutOfGuageDetails(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetOutOfGuageDetails_WithValidLength_SetsLength() {
        OutOfGaugeDetailsType bkHarmType = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setUOM("Meter");
        length.setValue("10.5");
        bkHarmType.setLength(length);

        PIOutOfGaugeDetailsType result = CBookingCarrierHelper.getOutOfGuageDetails(bkHarmType);

        assertNotNull(result);
        assertNotNull(result.getLength());
        assertEquals(PIDimensionUOMTypeValues.METER, result.getLength().getUOM());
        assertEquals(new BigDecimal("10.5"), result.getLength().getValue());
    }

    @Test
    void testGetOutOfGuageDetails_WithNullHeight_DoesNotSetHeight() {
        OutOfGaugeDetailsType bkHarmType = new OutOfGaugeDetailsType();
        bkHarmType.setHeight(null);

        PIOutOfGaugeDetailsType result = CBookingCarrierHelper.getOutOfGuageDetails(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetOutOfGuageDetails_WithValidHeight_SetsHeight() {
        OutOfGaugeDetailsType bkHarmType = new OutOfGaugeDetailsType();
        MeasurementType height = new MeasurementType();
        height.setUOM("Meter");
        height.setValue("5.5");
        bkHarmType.setHeight(height);

        PIOutOfGaugeDetailsType result = CBookingCarrierHelper.getOutOfGuageDetails(bkHarmType);

        assertNotNull(result);
        assertNotNull(result.getHeight());
        assertEquals(PIDimensionUOMTypeValues.METER, result.getHeight().getUOM());
        assertEquals(new BigDecimal("5.5"), result.getHeight().getValue());
    }

    @Test
    void testGetOutOfGuageDetails_WithNullWidth_DoesNotSetWidth() {
        OutOfGaugeDetailsType bkHarmType = new OutOfGaugeDetailsType();
        bkHarmType.setWidth(null);

        PIOutOfGaugeDetailsType result = CBookingCarrierHelper.getOutOfGuageDetails(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetOutOfGuageDetails_WithValidWidth_SetsWidth() {
        OutOfGaugeDetailsType bkHarmType = new OutOfGaugeDetailsType();
        MeasurementType width = new MeasurementType();
        width.setUOM("Meter");
        width.setValue("3.5");
        bkHarmType.setWidth(width);

        PIOutOfGaugeDetailsType result = CBookingCarrierHelper.getOutOfGuageDetails(bkHarmType);

        assertNotNull(result);
        assertNotNull(result.getWidth());
        assertEquals(PIDimensionUOMTypeValues.METER, result.getWidth().getUOM());
        assertEquals(new BigDecimal("3.5"), result.getWidth().getValue());
    }

    @Test
    void testGetOutOfGuageDetails_WithAllDimensions_SetsAllDimensions() {
        OutOfGaugeDetailsType bkHarmType = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setUOM("Meter");
        length.setValue("10.5");
        MeasurementType height = new MeasurementType();
        height.setUOM("Feet");
        height.setValue("5.5");
        MeasurementType width = new MeasurementType();
        width.setUOM("Meter");
        width.setValue("3.5");
        bkHarmType.setLength(length);
        bkHarmType.setHeight(height);
        bkHarmType.setWidth(width);

        PIOutOfGaugeDetailsType result = CBookingCarrierHelper.getOutOfGuageDetails(bkHarmType);

        assertNotNull(result);
        assertNotNull(result.getLength());
        assertNotNull(result.getHeight());
        assertNotNull(result.getWidth());
    }

    // Tests for getOutOfGaugeDetailsLength method

    @Test
    void testGetOutOfGaugeDetailsLength_WithEmptyUOM_ReturnsNull() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("");
        measurement.setValue("10.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsLength(measurement);

        assertNull(result);
    }

    @Test
    void testGetOutOfGaugeDetailsLength_WithEmptyValue_ReturnsNull() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTR");
        measurement.setValue("");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsLength(measurement);

        assertNull(result);
    }

    @Test
    void testGetOutOfGaugeDetailsLength_WithMeterUOM_SetsMeterUOM() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("Meter");
        measurement.setValue("10.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsLength(measurement);

        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.METER, result.getUOM());
        assertEquals(new BigDecimal("10.5"), result.getValue());
    }

    @Test
    void testGetOutOfGaugeDetailsLength_WithFeetUOM_SetsFeetUOM() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("Feet");
        measurement.setValue("20.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsLength(measurement);

        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.FEET, result.getUOM());
        assertEquals(new BigDecimal("20.5"), result.getValue());
    }

    @Test
    void testGetOutOfGaugeDetailsLength_WithInvalidValue_HandlesException() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("Meter");
        measurement.setValue("invalid");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsLength(measurement);

        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.METER, result.getUOM());
        assertNull(result.getValue());
    }

    @Test
    void testGetOutOfGaugeDetailsLength_WithUnknownUOM_ReturnsNull() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("UNKNOWN");
        measurement.setValue("10.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsLength(measurement);

        assertNull(result);
    }

    // Tests for getOutOfGaugeDetailsHeight method

    @Test
    void testGetOutOfGaugeDetailsHeight_WithEmptyUOM_ReturnsNull() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("");
        measurement.setValue("10.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsHeight(measurement);

        assertNull(result);
    }

    @Test
    void testGetOutOfGaugeDetailsHeight_WithEmptyValue_ReturnsNull() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTR");
        measurement.setValue("");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsHeight(measurement);

        assertNull(result);
    }

    @Test
    void testGetOutOfGaugeDetailsHeight_WithMeterUOM_SetsMeterUOM() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("Meter");
        measurement.setValue("5.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsHeight(measurement);

        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.METER, result.getUOM());
        assertEquals(new BigDecimal("5.5"), result.getValue());
    }

    @Test
    void testGetOutOfGaugeDetailsHeight_WithFeetUOM_SetsFeetUOM() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("Feet");
        measurement.setValue("15.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsHeight(measurement);

        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.FEET, result.getUOM());
        assertEquals(new BigDecimal("15.5"), result.getValue());
    }

    @Test
    void testGetOutOfGaugeDetailsHeight_WithInvalidValue_HandlesException() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("Meter");
        measurement.setValue("invalid");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsHeight(measurement);

        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.METER, result.getUOM());
        assertNull(result.getValue());
    }

    @Test
    void testGetOutOfGaugeDetailsHeight_WithUnknownUOM_ReturnsNull() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("UNKNOWN");
        measurement.setValue("5.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsHeight(measurement);

        assertNull(result);
    }

    // Tests for getOutOfGaugeDetailsWidth method

    @Test
    void testGetOutOfGaugeDetailsWidth_WithEmptyUOM_ReturnsNull() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("");
        measurement.setValue("10.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsWidth(measurement);

        assertNull(result);
    }

    @Test
    void testGetOutOfGaugeDetailsWidth_WithEmptyValue_ReturnsNull() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTR");
        measurement.setValue("");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsWidth(measurement);

        assertNull(result);
    }

    @Test
    void testGetOutOfGaugeDetailsWidth_WithMeterUOM_SetsMeterUOM() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("Meter");
        measurement.setValue("3.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsWidth(measurement);

        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.METER, result.getUOM());
        assertEquals(new BigDecimal("3.5"), result.getValue());
    }

    @Test
    void testGetOutOfGaugeDetailsWidth_WithFeetUOM_SetsFeetUOM() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("Feet");
        measurement.setValue("8.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsWidth(measurement);

        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.FEET, result.getUOM());
        assertEquals(new BigDecimal("8.5"), result.getValue());
    }

    @Test
    void testGetOutOfGaugeDetailsWidth_WithInvalidValue_HandlesException() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("Meter");
        measurement.setValue("invalid");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsWidth(measurement);

        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.METER, result.getUOM());
        assertNull(result.getValue());
    }

    @Test
    void testGetOutOfGaugeDetailsWidth_WithUnknownUOM_ReturnsNull() {
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("UNKNOWN");
        measurement.setValue("3.5");

        PIDimensionType result = CBookingCarrierHelper.getOutOfGaugeDetailsWidth(measurement);

        assertNull(result);
    }

    // Tests for getUnstructuredAddress method

    @Test
    void testGetUnstructuredAddress_WithNullAddressLine_ReturnsNull() {
        UnstructuredAddressType bkHarmType = new UnstructuredAddressType();
        // AddressLine list is null by default - no action needed

        PISIUnstructuredAddressType result = CBookingCarrierHelper.getUnstructuredAddress(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetUnstructuredAddress_WithEmptyAddressLine_ReturnsNull() {
        UnstructuredAddressType bkHarmType = new UnstructuredAddressType();

        PISIUnstructuredAddressType result = CBookingCarrierHelper.getUnstructuredAddress(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetUnstructuredAddress_WithOneAddressLine_AddsOneLine() {
        UnstructuredAddressType bkHarmType = new UnstructuredAddressType();
        bkHarmType.getAddressLine().add("Address Line 1");

        PISIUnstructuredAddressType result = CBookingCarrierHelper.getUnstructuredAddress(bkHarmType);

        assertNotNull(result);
        assertEquals(1, result.getAddressLine().size());
        assertEquals("Address Line 1", result.getAddressLine().get(0));
    }

    @Test
    void testGetUnstructuredAddress_WithFourAddressLines_AddsAllLines() {
        UnstructuredAddressType bkHarmType = new UnstructuredAddressType();
        bkHarmType.getAddressLine().add("Address Line 1");
        bkHarmType.getAddressLine().add("Address Line 2");
        bkHarmType.getAddressLine().add("Address Line 3");
        bkHarmType.getAddressLine().add("Address Line 4");

        PISIUnstructuredAddressType result = CBookingCarrierHelper.getUnstructuredAddress(bkHarmType);

        assertNotNull(result);
        assertEquals(4, result.getAddressLine().size());
    }

    @Test
    void testGetUnstructuredAddress_WithMoreThanFourAddressLines_AddsOnlyFourLines() {
        UnstructuredAddressType bkHarmType = new UnstructuredAddressType();
        bkHarmType.getAddressLine().add("Address Line 1");
        bkHarmType.getAddressLine().add("Address Line 2");
        bkHarmType.getAddressLine().add("Address Line 3");
        bkHarmType.getAddressLine().add("Address Line 4");
        bkHarmType.getAddressLine().add("Address Line 5");
        bkHarmType.getAddressLine().add("Address Line 6");

        PISIUnstructuredAddressType result = CBookingCarrierHelper.getUnstructuredAddress(bkHarmType);

        assertNotNull(result);
        assertEquals(4, result.getAddressLine().size());
    }

    // Tests for getStructuredAddress (single parameter) method

    @Test
    void testGetStructuredAddress_WithNullStreet_DoesNotSetStreet() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        // Street list is null by default - no action needed

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetStructuredAddress_WithEmptyStreet_DoesNotSetStreet() {
        StructuredAddressType bkHarmType = new StructuredAddressType();

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetStructuredAddress_WithValidStreets_AddsStreets() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.getStreet().add("Street 1");
        bkHarmType.getStreet().add("Street 2");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertEquals(2, result.getStreet().size());
        assertEquals("Street 1", result.getStreet().get(0));
        assertEquals("Street 2", result.getStreet().get(1));
    }

    @Test
    void testGetStructuredAddress_WithEmptyStreetString_DoesNotAddStreet() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.getStreet().add("");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertTrue(result.getStreet().isEmpty());
    }

    @Test
    void testGetStructuredAddress_WithValidCity_SetsCity() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertEquals("New York", result.getCity());
    }

    @Test
    void testGetStructuredAddress_WithEmptyCity_DoesNotCreateObject() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetStructuredAddress_WithValidState_SetsState() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setState("NY");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertEquals("NY", result.getState());
    }

    @Test
    void testGetStructuredAddress_WithEmptyState_DoesNotCreateObject() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setState("");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetStructuredAddress_WithValidPostalCode_SetsPostalCode() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setPostalCode("10001");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertEquals("10001", result.getPostalCode());
    }

    @Test
    void testGetStructuredAddress_WithEmptyPostalCode_DoesNotCreateObject() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setPostalCode("");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNull(result);
    }

    @Test
    void testGetStructuredAddress_WithNullCountry_DoesNotSetCountry() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        bkHarmType.setCountry(null);

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertNull(result.getCountry());
    }

    @Test
    void testGetStructuredAddress_WithValidCountryCode_SetsCountry() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        CountryType country = new CountryType();
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("ISO");
        code.setValue("US");
        country.getCode().add(code);
        bkHarmType.setCountry(country);

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertNotNull(result.getCountry());
        assertEquals(PICountryCodeTypeValues.ISO, result.getCountry().getType());
        assertEquals("US", result.getCountry().getValue());
    }

    @Test
    void testGetStructuredAddress_WithCountryCodeAndName_SetsCountryWithName() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        CountryType country = new CountryType();
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("ISO");
        code.setValue("US");
        country.getCode().add(code);
        country.setName("United States");
        bkHarmType.setCountry(country);

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertNotNull(result.getCountry());
        assertEquals("United States", result.getCountry().getValue());
    }

    @Test
    void testGetStructuredAddress_WithNullCountryCodeList_DoesNotSetCountry() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        CountryType country = new CountryType();
        // Code list is null by default - no action needed
        bkHarmType.setCountry(country);

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertNull(result.getCountry());
    }

    @Test
    void testGetStructuredAddress_WithEmptyCountryCodeList_DoesNotSetCountry() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        CountryType country = new CountryType();
        bkHarmType.setCountry(country);

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertNull(result.getCountry());
    }

    @Test
    void testGetStructuredAddress_WithNullCountryCodeType_DoesNotSetCountry() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        CountryType country = new CountryType();
        country.getCode().add(null);
        bkHarmType.setCountry(country);

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertNull(result.getCountry());
    }

    @Test
    void testGetStructuredAddress_WithWrongCountryCodeType_DoesNotSetCountry() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        CountryType country = new CountryType();
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("WRONG_TYPE");
        code.setValue("US");
        country.getCode().add(code);
        bkHarmType.setCountry(country);

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertNull(result.getCountry());
    }

    @Test
    void testGetStructuredAddress_WithEmptyCountryCodeValue_DoesNotSetCountry() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        CountryType country = new CountryType();
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("ISO");
        code.setValue("");
        country.getCode().add(code);
        bkHarmType.setCountry(country);

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertNull(result.getCountry());
    }

    @Test
    void testGetStructuredAddress_WithAllFields_SetsAllFields() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.getStreet().add("Street 1");
        bkHarmType.setCity("New York");
        bkHarmType.setState("NY");
        bkHarmType.setPostalCode("10001");
        CountryType country = new CountryType();
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("ISO");
        code.setValue("US");
        country.getCode().add(code);
        bkHarmType.setCountry(country);

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType);

        assertNotNull(result);
        assertEquals(1, result.getStreet().size());
        assertEquals("New York", result.getCity());
        assertEquals("NY", result.getState());
        assertEquals("10001", result.getPostalCode());
        assertNotNull(result.getCountry());
    }

    // Tests for getStructuredAddress (two parameters) method

    @Test
    void testGetStructuredAddressTwoParams_WithNullUnstructuredAddress_WorksLikeSingleParam() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType, null);

        assertNotNull(result);
        assertEquals("New York", result.getCity());
    }

    @Test
    void testGetStructuredAddressTwoParams_WithUnstructuredLessThanFiveLines_DoesNotAddToStreet() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        UnstructuredAddressType unstructuredType = new UnstructuredAddressType();
        unstructuredType.getAddressLine().add("Line 1");
        unstructuredType.getAddressLine().add("Line 2");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType, unstructuredType);

        assertNotNull(result);
        assertTrue(result.getStreet().isEmpty());
    }

    @Test
    void testGetStructuredAddressTwoParams_WithUnstructuredExactlyFourLines_DoesNotAddToStreet() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        UnstructuredAddressType unstructuredType = new UnstructuredAddressType();
        unstructuredType.getAddressLine().add("Line 1");
        unstructuredType.getAddressLine().add("Line 2");
        unstructuredType.getAddressLine().add("Line 3");
        unstructuredType.getAddressLine().add("Line 4");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType, unstructuredType);

        assertNotNull(result);
        assertTrue(result.getStreet().isEmpty());
    }

    @Test
    void testGetStructuredAddressTwoParams_WithUnstructuredFiveLines_AddsOneLine() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        UnstructuredAddressType unstructuredType = new UnstructuredAddressType();
        unstructuredType.getAddressLine().add("Line 1");
        unstructuredType.getAddressLine().add("Line 2");
        unstructuredType.getAddressLine().add("Line 3");
        unstructuredType.getAddressLine().add("Line 4");
        unstructuredType.getAddressLine().add("Line 5");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType, unstructuredType);

        assertNotNull(result);
        assertEquals(1, result.getStreet().size());
        assertEquals("Line 5", result.getStreet().get(0));
    }

    @Test
    void testGetStructuredAddressTwoParams_WithUnstructuredSixLines_AddsTwoLines() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        UnstructuredAddressType unstructuredType = new UnstructuredAddressType();
        unstructuredType.getAddressLine().add("Line 1");
        unstructuredType.getAddressLine().add("Line 2");
        unstructuredType.getAddressLine().add("Line 3");
        unstructuredType.getAddressLine().add("Line 4");
        unstructuredType.getAddressLine().add("Line 5");
        unstructuredType.getAddressLine().add("Line 6");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType, unstructuredType);

        assertNotNull(result);
        assertEquals(2, result.getStreet().size());
        assertEquals("Line 5", result.getStreet().get(0));
        assertEquals("Line 6", result.getStreet().get(1));
    }

    @Test
    void testGetStructuredAddressTwoParams_WithUnstructuredSevenLines_AddsTwoLinesOnly() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        UnstructuredAddressType unstructuredType = new UnstructuredAddressType();
        unstructuredType.getAddressLine().add("Line 1");
        unstructuredType.getAddressLine().add("Line 2");
        unstructuredType.getAddressLine().add("Line 3");
        unstructuredType.getAddressLine().add("Line 4");
        unstructuredType.getAddressLine().add("Line 5");
        unstructuredType.getAddressLine().add("Line 6");
        unstructuredType.getAddressLine().add("Line 7");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType, unstructuredType);

        assertNotNull(result);
        assertEquals(2, result.getStreet().size());
        assertEquals("Line 5", result.getStreet().get(0));
        assertEquals("Line 6", result.getStreet().get(1));
    }

    @Test
    void testGetStructuredAddressTwoParams_WithEmptyUnstructuredLine_DoesNotAdd() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        UnstructuredAddressType unstructuredType = new UnstructuredAddressType();
        unstructuredType.getAddressLine().add("Line 1");
        unstructuredType.getAddressLine().add("Line 2");
        unstructuredType.getAddressLine().add("Line 3");
        unstructuredType.getAddressLine().add("Line 4");
        unstructuredType.getAddressLine().add("");
        unstructuredType.getAddressLine().add("Line 6");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType, unstructuredType);

        assertNotNull(result);
        assertEquals(1, result.getStreet().size());
        assertEquals("Line 6", result.getStreet().get(0));
    }

    @Test
    void testGetStructuredAddressTwoParams_WithExistingStreets_AppendsUnstructuredLines() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.getStreet().add("Existing Street");
        bkHarmType.setCity("New York");
        UnstructuredAddressType unstructuredType = new UnstructuredAddressType();
        unstructuredType.getAddressLine().add("Line 1");
        unstructuredType.getAddressLine().add("Line 2");
        unstructuredType.getAddressLine().add("Line 3");
        unstructuredType.getAddressLine().add("Line 4");
        unstructuredType.getAddressLine().add("Line 5");

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType, unstructuredType);

        assertNotNull(result);
        assertEquals(2, result.getStreet().size());
        assertEquals("Existing Street", result.getStreet().get(0));
        assertEquals("Line 5", result.getStreet().get(1));
    }

    @Test
    void testGetStructuredAddressTwoParams_WithNullUnstructuredAddressLine_DoesNotAddLines() {
        StructuredAddressType bkHarmType = new StructuredAddressType();
        bkHarmType.setCity("New York");
        UnstructuredAddressType unstructuredType = new UnstructuredAddressType();
        // AddressLine list is null by default - no action needed

        PISIStructuredAddressType result = CBookingCarrierHelper.getStructuredAddress(bkHarmType, unstructuredType);

        assertNotNull(result);
        assertTrue(result.getStreet().isEmpty());
    }

    // Tests for populatePartyIdentifier method

    @Test
    void testPopulatePartyIdentifier_WithEmptyList_ReturnsNull() {
        List<StringAttributeTypeType> identifierList = new ArrayList<>();

        PIPartyIdentifierType result = CBookingCarrierHelper.populatePartyIdentifier(identifierList);

        assertNull(result);
    }

    @Test
    void testPopulatePartyIdentifier_WithEmptyType_ReturnsNull() {
        List<StringAttributeTypeType> identifierList = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("");
        identifier.setValue("12345");
        identifierList.add(identifier);

        PIPartyIdentifierType result = CBookingCarrierHelper.populatePartyIdentifier(identifierList);

        assertNull(result);
    }

    @Test
    void testPopulatePartyIdentifier_WithEmptyValue_ReturnsNull() {
        List<StringAttributeTypeType> identifierList = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("InttraCompanyID");
        identifier.setValue("");
        identifierList.add(identifier);

        PIPartyIdentifierType result = CBookingCarrierHelper.populatePartyIdentifier(identifierList);

        assertNull(result);
    }

    @Test
    void testPopulatePartyIdentifier_WithInttraCompanyID_ReturnsIdentifier() {
        List<StringAttributeTypeType> identifierList = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("INTTRACompanyID");
        identifier.setValue("12345");
        identifierList.add(identifier);

        PIPartyIdentifierType result = CBookingCarrierHelper.populatePartyIdentifier(identifierList);

        assertNotNull(result);
        assertEquals(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID, result.getType());
        assertEquals("12345", result.getValue());
    }

    @Test
    void testPopulatePartyIdentifier_WithWrongType_ReturnsNull() {
        List<StringAttributeTypeType> identifierList = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("WrongType");
        identifier.setValue("12345");
        identifierList.add(identifier);

        PIPartyIdentifierType result = CBookingCarrierHelper.populatePartyIdentifier(identifierList);

        assertNull(result);
    }

    @Test
    void testPopulatePartyIdentifier_WithMultipleIdentifiers_ReturnsFirstMatch() {
        List<StringAttributeTypeType> identifierList = new ArrayList<>();
        StringAttributeTypeType identifier1 = new StringAttributeTypeType();
        identifier1.setType("WrongType");
        identifier1.setValue("99999");
        identifierList.add(identifier1);
        StringAttributeTypeType identifier2 = new StringAttributeTypeType();
        identifier2.setType("INTTRACompanyID");
        identifier2.setValue("12345");
        identifierList.add(identifier2);

        PIPartyIdentifierType result = CBookingCarrierHelper.populatePartyIdentifier(identifierList);

        assertNotNull(result);
        assertEquals("12345", result.getValue());
    }

    // Tests for getObject method

    @Test
    void testGetObject_WithNullObject_CreatesNewInstance() {
        PICommunicationDetailsType result = CBookingCarrierHelper.getObject(PICommunicationDetailsType.class, null);

        assertNotNull(result);
    }

    @Test
    void testGetObject_WithExistingObject_ReturnsExistingObject() {
        PICommunicationDetailsType existing = new PICommunicationDetailsType();
        existing.getEmail().add("test@example.com");

        PICommunicationDetailsType result = CBookingCarrierHelper.getObject(PICommunicationDetailsType.class, existing);

        assertSame(existing, result);
        assertEquals(1, result.getEmail().size());
    }
}
