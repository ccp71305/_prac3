package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;

public class CBKCustomerHelperTest {

    private CBKCustomerHelper helper;

    @BeforeEach
    public void setUp() {
        helper = new CBKCustomerHelper();
    }

    @Test
    public void testGetObject_WithNullObject_ReturnsNewInstance() {
        // Act
        PICommunicationDetailsType result = helper.getObject(PICommunicationDetailsType.class, null);

        // Assert
        assertNotNull(result);
        assertTrue(result instanceof PICommunicationDetailsType);
    }

    @Test
    public void testGetObject_WithExistingObject_ReturnsSameObject() {
        // Arrange
        PICommunicationDetailsType existing = new PICommunicationDetailsType();

        // Act
        PICommunicationDetailsType result = helper.getObject(PICommunicationDetailsType.class, existing);

        // Assert
        assertNotNull(result);
        assertSame(existing, result);
    }

    @Test
    public void testPopulateContactName_WithValidName_SetsContactName() {
        // Arrange
        PIContactType keContactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        bkHarmContactType.getName().add("John Doe");

        // Act
        helper.populateContactName(keContactType, bkHarmContactType);

        // Assert
        assertEquals("John Doe", keContactType.getName());
    }

    @Test
    public void testPopulateContactName_WithEmptyNameList_DoesNotSetName() {
        // Arrange
        PIContactType keContactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();

        // Act
        helper.populateContactName(keContactType, bkHarmContactType);

        // Assert
        assertNull(keContactType.getName());
    }

    @Test
    public void testPopulateContactName_WithNullName_DoesNotSetName() {
        // Arrange
        PIContactType keContactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        bkHarmContactType.getName().add(null);

        // Act
        helper.populateContactName(keContactType, bkHarmContactType);

        // Assert
        assertNull(keContactType.getName());
    }

    @Test
    public void testPopulateContactCommunicationDetails_WithEmail_SetsEmail() {
        // Arrange
        PIContactType keContactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("test@example.com");
        commDetails.getEmail().add("test2@example.com");
        bkHarmContactType.setCommunicationDetails(commDetails);

        // Act
        helper.populateContactCommunicationDetails(keContactType, bkHarmContactType);

        // Assert
        assertNotNull(keContactType.getCommunicationDetails());
        assertEquals(2, keContactType.getCommunicationDetails().getEmail().size());
        assertEquals("test@example.com", keContactType.getCommunicationDetails().getEmail().get(0));
        assertEquals("test2@example.com", keContactType.getCommunicationDetails().getEmail().get(1));
    }

    @Test
    public void testPopulateContactCommunicationDetails_WithPhone_SetsPhone() {
        // Arrange
        PIContactType keContactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("123-456-7890");
        bkHarmContactType.setCommunicationDetails(commDetails);

        // Act
        helper.populateContactCommunicationDetails(keContactType, bkHarmContactType);

        // Assert
        assertNotNull(keContactType.getCommunicationDetails());
        assertEquals(1, keContactType.getCommunicationDetails().getPhone().size());
        assertEquals("123-456-7890", keContactType.getCommunicationDetails().getPhone().get(0));
    }

    @Test
    public void testPopulateContactCommunicationDetails_WithFax_SetsFax() {
        // Arrange
        PIContactType keContactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getFax().add("987-654-3210");
        bkHarmContactType.setCommunicationDetails(commDetails);

        // Act
        helper.populateContactCommunicationDetails(keContactType, bkHarmContactType);

        // Assert
        assertNotNull(keContactType.getCommunicationDetails());
        assertEquals(1, keContactType.getCommunicationDetails().getFax().size());
        assertEquals("987-654-3210", keContactType.getCommunicationDetails().getFax().get(0));
    }

    @Test
    public void testPopulateContactCommunicationDetails_WithAllDetails_SetsAllFields() {
        // Arrange
        PIContactType keContactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("email@test.com");
        commDetails.getPhone().add("111-222-3333");
        commDetails.getFax().add("444-555-6666");
        bkHarmContactType.setCommunicationDetails(commDetails);

        // Act
        helper.populateContactCommunicationDetails(keContactType, bkHarmContactType);

        // Assert
        assertNotNull(keContactType.getCommunicationDetails());
        assertEquals(1, keContactType.getCommunicationDetails().getEmail().size());
        assertEquals(1, keContactType.getCommunicationDetails().getPhone().size());
        assertEquals(1, keContactType.getCommunicationDetails().getFax().size());
    }

    @Test
    public void testPopulateContactCommunicationDetails_WithNullCommunicationDetails_DoesNothing() {
        // Arrange
        PIContactType keContactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        bkHarmContactType.setCommunicationDetails(null);

        // Act
        helper.populateContactCommunicationDetails(keContactType, bkHarmContactType);

        // Assert
        assertNull(keContactType.getCommunicationDetails());
    }

    @Test
    public void testPopulateContactCommunicationDetails_WithEmptyStrings_SkipsEmptyValues() {
        // Arrange
        PIContactType keContactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("");
        commDetails.getEmail().add("valid@email.com");
        commDetails.getPhone().add(null);
        commDetails.getFax().add("  ");
        bkHarmContactType.setCommunicationDetails(commDetails);

        // Act
        helper.populateContactCommunicationDetails(keContactType, bkHarmContactType);

        // Assert
        assertNotNull(keContactType.getCommunicationDetails());
        assertEquals(1, keContactType.getCommunicationDetails().getEmail().size());
        assertEquals("valid@email.com", keContactType.getCommunicationDetails().getEmail().get(0));
    }

    @Test
    public void testGetStructuredAddress_WithAllFields_ReturnsCompleteAddress() {
        // Arrange
        StructuredAddressType bkHarmAddress = new StructuredAddressType();
        bkHarmAddress.getStreet().add("123 Main St");
        bkHarmAddress.getStreet().add("Suite 100");
        bkHarmAddress.setCity("New York");
        bkHarmAddress.setState("NY");
        bkHarmAddress.setPostalCode("10001");
        
        CountryType countryType = new CountryType();
        StringAttributeTypeType countryCode = new StringAttributeTypeType();
        countryCode.setType("ISO");
        countryCode.setValue("US");
        countryType.getCode().add(countryCode);
        countryType.setName("United States");
        bkHarmAddress.setCountry(countryType);

        // Act
        PISIStructuredAddressType result = helper.getStructuredAddress(bkHarmAddress);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getStreet().size());
        assertEquals("123 Main St", result.getStreet().get(0));
        assertEquals("Suite 100", result.getStreet().get(1));
        assertEquals("New York", result.getCity());
        assertEquals("NY", result.getState());
        assertEquals("10001", result.getPostalCode());
        assertNotNull(result.getCountry());
        assertEquals(PICountryCodeTypeValues.ISO, result.getCountry().getType());
        assertEquals("United States", result.getCountry().getValue());
    }

    @Test
    public void testGetStructuredAddress_WithUnstructuredAddress_AddsExtraStreets() {
        // Arrange
        StructuredAddressType bkHarmStructured = new StructuredAddressType();
        bkHarmStructured.getStreet().add("Street 1");
        bkHarmStructured.setCity("City");
        
        UnstructuredAddressType bkHarmUnstructured = new UnstructuredAddressType();
        bkHarmUnstructured.getAddressLine().add("Line 1");
        bkHarmUnstructured.getAddressLine().add("Line 2");
        bkHarmUnstructured.getAddressLine().add("Line 3");
        bkHarmUnstructured.getAddressLine().add("Line 4");
        bkHarmUnstructured.getAddressLine().add("Line 5");
        bkHarmUnstructured.getAddressLine().add("Line 6");

        // Act
        PISIStructuredAddressType result = helper.getStructuredAddress(bkHarmStructured, bkHarmUnstructured);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getStreet().size()); // Max 2 streets total from unstructured
        assertEquals("Street 1", result.getStreet().get(0));
        assertEquals("Line 5", result.getStreet().get(1));
    }

    @Test
    public void testGetStructuredAddress_WithNullFields_ReturnsNull() {
        // Arrange
        StructuredAddressType bkHarmAddress = new StructuredAddressType();

        // Act
        PISIStructuredAddressType result = helper.getStructuredAddress(bkHarmAddress);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetStructuredAddress_WithEmptyStreet_SkipsEmptyStrings() {
        // Arrange
        StructuredAddressType bkHarmAddress = new StructuredAddressType();
        bkHarmAddress.getStreet().add("");
        bkHarmAddress.getStreet().add("Valid Street");
        bkHarmAddress.setCity("City");

        // Act
        PISIStructuredAddressType result = helper.getStructuredAddress(bkHarmAddress);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getStreet().size());
        assertEquals("Valid Street", result.getStreet().get(0));
    }

    @Test
    public void testGetStructuredAddress_WithNonISOCountryCode_DoesNotSetCountry() {
        // Arrange
        StructuredAddressType bkHarmAddress = new StructuredAddressType();
        bkHarmAddress.setCity("City");
        
        CountryType countryType = new CountryType();
        StringAttributeTypeType countryCode = new StringAttributeTypeType();
        countryCode.setType("OTHER");
        countryCode.setValue("US");
        countryType.getCode().add(countryCode);
        bkHarmAddress.setCountry(countryType);

        // Act
        PISIStructuredAddressType result = helper.getStructuredAddress(bkHarmAddress);

        // Assert
        assertNotNull(result);
        assertNull(result.getCountry());
    }

    @Test
    public void testGetUnstructuredAddress_WithAddressLines_ReturnsFirst4Lines() {
        // Arrange
        UnstructuredAddressType bkHarmUnstructured = new UnstructuredAddressType();
        bkHarmUnstructured.getAddressLine().add("Line 1");
        bkHarmUnstructured.getAddressLine().add("Line 2");
        bkHarmUnstructured.getAddressLine().add("Line 3");
        bkHarmUnstructured.getAddressLine().add("Line 4");
        bkHarmUnstructured.getAddressLine().add("Line 5");
        bkHarmUnstructured.getAddressLine().add("Line 6");

        // Act
        PISIUnstructuredAddressType result = helper.getUnstructuredAddress(bkHarmUnstructured);

        // Assert
        assertNotNull(result);
        assertEquals(4, result.getAddressLine().size());
        assertEquals("Line 1", result.getAddressLine().get(0));
        assertEquals("Line 2", result.getAddressLine().get(1));
        assertEquals("Line 3", result.getAddressLine().get(2));
        assertEquals("Line 4", result.getAddressLine().get(3));
    }

    @Test
    public void testGetUnstructuredAddress_WithLessThan4Lines_ReturnsAllLines() {
        // Arrange
        UnstructuredAddressType bkHarmUnstructured = new UnstructuredAddressType();
        bkHarmUnstructured.getAddressLine().add("Line 1");
        bkHarmUnstructured.getAddressLine().add("Line 2");

        // Act
        PISIUnstructuredAddressType result = helper.getUnstructuredAddress(bkHarmUnstructured);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getAddressLine().size());
    }

    @Test
    public void testGetUnstructuredAddress_WithNullAddressLines_ReturnsNull() {
        // Arrange
        UnstructuredAddressType bkHarmUnstructured = new UnstructuredAddressType();

        // Act
        PISIUnstructuredAddressType result = helper.getUnstructuredAddress(bkHarmUnstructured);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetPIDimensionType_WithMeterUOM_ReturnsMeterDimension() {
        // Arrange
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("Meter");
        measurementType.setValue("10.5");

        // Act
        PIDimensionType result = helper.getPIDimensionType(measurementType);

        // Assert
        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.METER, result.getUOM());
        assertEquals(new BigDecimal("10.5"), result.getValue());
    }

    @Test
    public void testGetPIDimensionType_WithFeetUOM_ReturnsFeetDimension() {
        // Arrange
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("Feet");
        measurementType.setValue("20.75");

        // Act
        PIDimensionType result = helper.getPIDimensionType(measurementType);

        // Assert
        assertNotNull(result);
        assertEquals(PIDimensionUOMTypeValues.FEET, result.getUOM());
        assertEquals(new BigDecimal("20.75"), result.getValue());
    }

    @Test
    public void testGetPIDimensionType_WithInvalidUOM_ReturnsNull() {
        // Arrange
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("INVALID");
        measurementType.setValue("10");

        // Act
        PIDimensionType result = helper.getPIDimensionType(measurementType);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetPIDimensionType_WithNullMeasurement_ReturnsNull() {
        // Act
        PIDimensionType result = helper.getPIDimensionType(null);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetPIDimensionType_WithNullUOM_ReturnsNull() {
        // Arrange
        MeasurementType measurementType = new MeasurementType();
        measurementType.setValue("10");

        // Act
        PIDimensionType result = helper.getPIDimensionType(measurementType);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetPIDimensionType_WithNullValue_ReturnsNull() {
        // Arrange
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("MTR");

        // Act
        PIDimensionType result = helper.getPIDimensionType(measurementType);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetPIDimensionType_WithInvalidNumericValue_ReturnsNullValue() {
        // Arrange
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("MTR");
        measurementType.setValue("invalid");

        // Act
        PIDimensionType result = helper.getPIDimensionType(measurementType);

        // Assert - Exception is caught and logged, but entire method returns null
        assertNull(result);
    }

    @Test
    public void testGetStructuredAddress_WithUnstructuredOnly3Lines_DoesNotAddStreets() {
        // Arrange
        StructuredAddressType bkHarmStructured = new StructuredAddressType();
        bkHarmStructured.setCity("City");
        
        UnstructuredAddressType bkHarmUnstructured = new UnstructuredAddressType();
        bkHarmUnstructured.getAddressLine().add("Line 1");
        bkHarmUnstructured.getAddressLine().add("Line 2");
        bkHarmUnstructured.getAddressLine().add("Line 3");

        // Act
        PISIStructuredAddressType result = helper.getStructuredAddress(bkHarmStructured, bkHarmUnstructured);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getStreet().size());
    }

    @Test
    public void testGetStructuredAddress_WithNullUnstructuredAddress_WorksNormally() {
        // Arrange
        StructuredAddressType bkHarmStructured = new StructuredAddressType();
        bkHarmStructured.setCity("City");

        // Act
        PISIStructuredAddressType result = helper.getStructuredAddress(bkHarmStructured, null);

        // Assert
        assertNotNull(result);
        assertEquals("City", result.getCity());
    }

    @Test
    public void testGetStructuredAddress_WithCountryNameOnly_SetsCountryValue() {
        // Arrange
        StructuredAddressType bkHarmAddress = new StructuredAddressType();
        bkHarmAddress.setCity("City");
        
        CountryType countryType = new CountryType();
        StringAttributeTypeType countryCode = new StringAttributeTypeType();
        countryCode.setType("ISO");
        countryCode.setValue("US");
        countryType.getCode().add(countryCode);
        countryType.setName("United States");
        bkHarmAddress.setCountry(countryType);

        // Act
        PISIStructuredAddressType result = helper.getStructuredAddress(bkHarmAddress);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCountry());
        assertEquals("United States", result.getCountry().getValue());
    }
}
