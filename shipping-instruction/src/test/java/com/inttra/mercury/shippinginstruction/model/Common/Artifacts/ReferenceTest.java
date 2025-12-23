package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReferenceTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Test no-args and all-args constructors")
    void testConstructors() {
        Reference ref1 = new Reference();
        assertNotNull(ref1);
        Reference ref2 = Reference.builder()
                .carrierBookingNumber("CBN123")
                .billOfLadingNumbers(Arrays.asList("BL1", "BL2"))
                .shipperReferenceNumber(Collections.singletonList("SRN1"))
                .forwarderReferenceNumber(Collections.singletonList("FRN1"))
                .transactionNumber("TXN1")
                .exporterReferenceNumber("EXR1")
                .purchaseOrderNumber(Collections.singletonList("PO1"))
                .contractReferenceNumber(Collections.singletonList("CRN1"))
                .consigneeOrderNumber(Collections.singletonList("CON1"))
                .invoiceNumber(Collections.singletonList("INV1"))
                .letterOfCreditNumber(Collections.singletonList("LCN1"))
                .exportLicenseNumber(Collections.singletonList("ELN1"))
                .customsHouseBrokerReference(Collections.singletonList("CHBR1"))
                .governmentReferenceNumber(Collections.singletonList("GRN1"))
                .contractNumber(Collections.singletonList("CN1"))
                .build();
        assertEquals("CBN123", ref2.getCarrierBookingNumber());
        assertEquals(2, ref2.getBillOfLadingNumbers().size());
        assertEquals("SRN1", ref2.getShipperReferenceNumber().get(0));
        assertEquals("FRN1", ref2.getForwarderReferenceNumber().get(0));
        assertEquals("TXN1", ref2.getTransactionNumber());
        assertEquals("EXR1", ref2.getExporterReferenceNumber());
        assertEquals("PO1", ref2.getPurchaseOrderNumber().get(0));
        assertEquals("CRN1", ref2.getContractReferenceNumber().get(0));
        assertEquals("CON1", ref2.getConsigneeOrderNumber().get(0));
        assertEquals("INV1", ref2.getInvoiceNumber().get(0));
        assertEquals("LCN1", ref2.getLetterOfCreditNumber().get(0));
        assertEquals("ELN1", ref2.getExportLicenseNumber().get(0));
        assertEquals("CHBR1", ref2.getCustomsHouseBrokerReference().get(0));
        assertEquals("GRN1", ref2.getGovernmentReferenceNumber().get(0));
        assertEquals("CN1", ref2.getContractNumber().get(0));
    }

    @Test
    @DisplayName("Test default list initialization and setters")
    void testDefaultListsAndSetters() {
        Reference ref = new Reference();
        assertNotNull(ref.getBillOfLadingNumbers());
        assertNotNull(ref.getShipperReferenceNumber());
        assertNotNull(ref.getForwarderReferenceNumber());
        assertNotNull(ref.getPurchaseOrderNumber());
        assertNotNull(ref.getContractReferenceNumber());
        assertNotNull(ref.getConsigneeOrderNumber());
        assertNotNull(ref.getInvoiceNumber());
        assertNotNull(ref.getLetterOfCreditNumber());
        assertNotNull(ref.getExportLicenseNumber());
        assertNotNull(ref.getCustomsHouseBrokerReference());
        assertNotNull(ref.getGovernmentReferenceNumber());
        assertNotNull(ref.getContractNumber());
        ref.setBillOfLadingNumbers(Arrays.asList("A", "B"));
        assertEquals(2, ref.getBillOfLadingNumbers().size());
    }

    @Test
    @DisplayName("Test equals, hashCode, toString")
    void testObjectMethods() {
        Reference r1 = Reference.builder().carrierBookingNumber("CBN").build();
        Reference r2 = Reference.builder().carrierBookingNumber("CBN").build();
        assertEquals(r1, r2);
        assertEquals(r1.hashCode(), r2.hashCode());
        assertTrue(r1.toString().contains("CBN"));
    }

    @Test
    @DisplayName("Test validation constraints (none expected)")
    void testValidationConstraints() {
        Reference ref = new Reference();
        Set violations = validator.validate(ref);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test edge cases: nulls and empty lists")
    void testEdgeCases() {
        Reference ref = new Reference();
        ref.setBillOfLadingNumbers(null);
        ref.setShipperReferenceNumber(null);
        ref.setForwarderReferenceNumber(null);
        ref.setPurchaseOrderNumber(null);
        ref.setContractReferenceNumber(null);
        ref.setConsigneeOrderNumber(null);
        ref.setInvoiceNumber(null);
        ref.setLetterOfCreditNumber(null);
        ref.setExportLicenseNumber(null);
        ref.setCustomsHouseBrokerReference(null);
        ref.setGovernmentReferenceNumber(null);
        ref.setContractNumber(null);
        assertNull(ref.getBillOfLadingNumbers());
        assertNull(ref.getShipperReferenceNumber());
        assertNull(ref.getForwarderReferenceNumber());
        assertNull(ref.getPurchaseOrderNumber());
        assertNull(ref.getContractReferenceNumber());
        assertNull(ref.getConsigneeOrderNumber());
        assertNull(ref.getInvoiceNumber());
        assertNull(ref.getLetterOfCreditNumber());
        assertNull(ref.getExportLicenseNumber());
        assertNull(ref.getCustomsHouseBrokerReference());
        assertNull(ref.getGovernmentReferenceNumber());
        assertNull(ref.getContractNumber());
    }
}
