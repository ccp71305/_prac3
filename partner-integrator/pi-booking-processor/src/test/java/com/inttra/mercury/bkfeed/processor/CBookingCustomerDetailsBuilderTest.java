package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;

import java.util.List;

/**
 * Unit tests for CBookingCustomerDetailsBuilder class
 * Tests reference type mapping via the protected getDetailsReferenceTypes method
 */
class CBookingCustomerDetailsBuilderTest {

    // Helper class to test the abstract class
    private static class TestableBookingCustomerDetailsBuilder extends CBookingCustomerDetailsBuilder {
        @Override
        public List<PIBRHdrReferenceType> getDetailsReferenceTypes(ReferencesType bkHarmReferencesType) {
            return super.getDetailsReferenceTypes(bkHarmReferencesType);
        }
    }

    // Tests for Export License Number with dates
    
    @Test
    void testGetDetailsReferenceTypes_ExportLicenseNumber_WithBothDates() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("EXP123456");
        reference.setExpiryDate("20251231");
        reference.setIssueDate("20250101");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.EXPORT_LICENSE_NUMBER, result.get(0).getType());
        assertEquals("EXP123456", result.get(0).getValue());
        assertEquals("20251231", result.get(0).getExpiryDate());
        assertEquals("20250101", result.get(0).getIssueDate());
        assertEquals(PIDateFormatValues.CCYYMMDD, result.get(0).getDateFormat());
    }

    @Test
    void testGetDetailsReferenceTypes_ExportLicenseNumber_WithExpiryDateOnly() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("EXP789");
        reference.setExpiryDate("20260630");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.EXPORT_LICENSE_NUMBER, result.get(0).getType());
        assertEquals("20260630", result.get(0).getExpiryDate());
        assertNull(result.get(0).getIssueDate());
        assertEquals(PIDateFormatValues.CCYYMMDD, result.get(0).getDateFormat());
    }

    @Test
    void testGetDetailsReferenceTypes_ExportLicenseNumber_WithIssueDateOnly() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("EXP456");
        reference.setIssueDate("20250315");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.EXPORT_LICENSE_NUMBER, result.get(0).getType());
        assertNull(result.get(0).getExpiryDate());
        assertEquals("20250315", result.get(0).getIssueDate());
        assertEquals(PIDateFormatValues.CCYYMMDD, result.get(0).getDateFormat());
    }

    @Test
    void testGetDetailsReferenceTypes_ExportLicenseNumber_WithEmptyDates() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("EXP999");
        reference.setExpiryDate("");
        reference.setIssueDate("");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.EXPORT_LICENSE_NUMBER, result.get(0).getType());
        assertEquals("EXP999", result.get(0).getValue());
        assertNull(result.get(0).getDateFormat());
    }

    // Tests for all reference types
    
    @Test
    void testGetDetailsReferenceTypes_BillOfLadingNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("BillOfLadingNumber");
        reference.setValue("BOL123");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.BILL_OF_LADING_NUMBER, result.get(0).getType());
        assertEquals("BOL123", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_BookingNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("BookingNumber");
        reference.setValue("BK456789");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.BOOKING_NUMBER, result.get(0).getType());
        assertEquals("BK456789", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_CanadianCargoControlNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("CargoControlNumber");
        reference.setValue("CCC789");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, result.get(0).getType());
        assertEquals("CCC789", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_ConsigneeReferenceNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ConsigneeReferenceNumber");
        reference.setValue("CNR123");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.CONSIGNEE_REFERENCE_NUMBER, result.get(0).getType());
        assertEquals("CNR123", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_ContractLineItemNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ContractLineItemNumber");
        reference.setValue("CLI999");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.CONTRACT_LINE_ITEM_NUMBER, result.get(0).getType());
        assertEquals("CLI999", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_ContractNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ContractNumber");
        reference.setValue("CN2025001");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.CONTRACT_NUMBER, result.get(0).getType());
        assertEquals("CN2025001", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_ContractPartyReferenceNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ContractPartyReferenceNumber");
        reference.setValue("CPR567");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.CONTRACT_PARTY_REFERENCE_NUMBER, result.get(0).getType());
        assertEquals("CPR567", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_FreightForwarderRefNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("FreightForwarderRefNumber");
        reference.setValue("FFR888");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER, result.get(0).getType());
        assertEquals("FFR888", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_FreightTariffNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("FreightTariffNumber");
        reference.setValue("FTN2025");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.FREIGHT_TARIFF_NUMBER, result.get(0).getType());
        assertEquals("FTN2025", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_BookingAgentRefNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("OutboundBookingAgentRefNumber");
        reference.setValue("BA12345");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.OUTBOUND_BOOKING_AGENT_REF_NUMBER, result.get(0).getType());
        assertEquals("BA12345", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_PurchaseOrderNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("PurchaseOrderNumber");
        reference.setValue("PO9876");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.PURCHASE_ORDER_NUMBER, result.get(0).getType());
        assertEquals("PO9876", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_ShipperReferenceNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ShipperReferenceNumber");
        reference.setValue("SRN4567");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.SHIPPER_REFERENCE_NUMBER, result.get(0).getType());
        assertEquals("SRN4567", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_UniqueConsignmentNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("UniqueConsignmentNumber");
        reference.setValue("UCN111");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, result.get(0).getType());
        assertEquals("UCN111", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_VehicleIdentificationNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("VehicleIdentificationNumber");
        reference.setValue("VIN1234567890");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, result.get(0).getType());
        assertEquals("VIN1234567890", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_ConsigneeOrderNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ConsigneeOrderNumber");
        reference.setValue("CON789");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.CONSIGNEE_ORDER_NUMBER, result.get(0).getType());
        assertEquals("CON789", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_ExportersReferenceNumber() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportersReferenceNumber");
        reference.setValue("ERN555");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.EXPORTERS_REFERENCE_NUMBER, result.get(0).getType());
        assertEquals("ERN555", result.get(0).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_ShipmentID() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ShipmentID");
        reference.setValue("SHIP202512");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.SHIPMENT_ID, result.get(0).getType());
        assertEquals("SHIP202512", result.get(0).getValue());
    }

    // Tests for edge cases

    @Test
    void testGetDetailsReferenceTypes_UnknownReferenceType_Skipped() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("UnknownType");
        reference.setValue("Unknown123");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetDetailsReferenceTypes_NullReferenceType_Skipped() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(null);
        reference.setValue("Value123");
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetDetailsReferenceTypes_NullValue_Skipped() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("BookingNumber");
        reference.setValue(null);
        referencesType.getReference().add(reference);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetDetailsReferenceTypes_MultipleReferences_AllMapped() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("BookingNumber");
        ref1.setValue("BK001");
        referencesType.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("BillOfLadingNumber");
        ref2.setValue("BOL002");
        referencesType.getReference().add(ref2);
        
        ReferenceType ref3 = new ReferenceType();
        ref3.setType("ContractNumber");
        ref3.setValue("CN003");
        referencesType.getReference().add(ref3);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.BOOKING_NUMBER, result.get(0).getType());
        assertEquals("BK001", result.get(0).getValue());
        assertEquals(PIBRHdrReferenceTypeValues.BILL_OF_LADING_NUMBER, result.get(1).getType());
        assertEquals("BOL002", result.get(1).getValue());
        assertEquals(PIBRHdrReferenceTypeValues.CONTRACT_NUMBER, result.get(2).getType());
        assertEquals("CN003", result.get(2).getValue());
    }

    @Test
    void testGetDetailsReferenceTypes_MixedValidAndInvalidReferences_OnlyValidMapped() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("BookingNumber");
        ref1.setValue("BK001");
        referencesType.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("UnknownType");
        ref2.setValue("Unknown");
        referencesType.getReference().add(ref2);
        
        ReferenceType ref3 = new ReferenceType();
        ref3.setType("ContractNumber");
        ref3.setValue("CN003");
        referencesType.getReference().add(ref3);

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(PIBRHdrReferenceTypeValues.BOOKING_NUMBER, result.get(0).getType());
        assertEquals(PIBRHdrReferenceTypeValues.CONTRACT_NUMBER, result.get(1).getType());
    }

    @Test
    void testGetDetailsReferenceTypes_EmptyReferenceList_ReturnsNull() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetDetailsReferenceTypes_NullReferenceList_ReturnsNull() {
        // Arrange
        TestableBookingCustomerDetailsBuilder builder = new TestableBookingCustomerDetailsBuilder();
        ReferencesType referencesType = new ReferencesType();
        referencesType.getReference().clear();

        // Act
        List<PIBRHdrReferenceType> result = builder.getDetailsReferenceTypes(referencesType);

        // Assert
        assertNull(result);
    }
}
