package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test for SIHouseBillDetail.
 * Covers constructor, builder, field validation, and edge cases.
 */
class SIHouseBillDetailTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Test no-args constructor and setters")
    void testNoArgsConstructorAndSetters() {
        SIHouseBillDetail detail = new SIHouseBillDetail();
        detail.setHouseBillNumber("HB123");
        detail.setCarrierBookingNumber("CB456");
        detail.setManifestFilingDetails(Collections.emptyList());
        detail.setParties(Collections.emptyList());
        assertEquals("HB123", detail.getHouseBillNumber());
        assertEquals("CB456", detail.getCarrierBookingNumber());
        assertNotNull(detail.getManifestFilingDetails());
        assertNotNull(detail.getParties());
    }

    @Test
    @DisplayName("Test all-args constructor")
    void testAllArgsConstructor() {
        List<SIManifestFilingDetail> manifestList = new ArrayList<>();
        List<TransactionParty> partyList = new ArrayList<>();
        SIHouseBillDetail detail = new SIHouseBillDetail("HB789", "CB012", manifestList, partyList);
        assertEquals("HB789", detail.getHouseBillNumber());
        assertEquals("CB012", detail.getCarrierBookingNumber());
        assertSame(manifestList, detail.getManifestFilingDetails());
        assertSame(partyList, detail.getParties());
    }

    @Test
    @DisplayName("Test builder pattern")
    void testBuilderPattern() {
        SIHouseBillDetail detail = SIHouseBillDetail.builder()
                .houseBillNumber("HB999")
                .carrierBookingNumber("CB888")
                .manifestFilingDetails(Collections.emptyList())
                .parties(Collections.emptyList())
                .build();
        assertEquals("HB999", detail.getHouseBillNumber());
        assertEquals("CB888", detail.getCarrierBookingNumber());
        assertNotNull(detail.getManifestFilingDetails());
        assertNotNull(detail.getParties());
    }

    @Test
    @DisplayName("Test validation: null and empty lists allowed")
    void testValidationNullAndEmptyLists() {
        SIHouseBillDetail detail = SIHouseBillDetail.builder()
                .houseBillNumber("HB1")
                .carrierBookingNumber("CB1")
                .manifestFilingDetails(null)
                .parties(null)
                .build();
        Set<ConstraintViolation<SIHouseBillDetail>> violations = validator.validate(detail);
        assertTrue(violations.isEmpty());

        detail.setManifestFilingDetails(Collections.emptyList());
        detail.setParties(Collections.emptyList());
        violations = validator.validate(detail);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test equals, hashCode, toString")
    void testObjectMethods() {
        SIHouseBillDetail d1 = SIHouseBillDetail.builder()
                .houseBillNumber("HB1").carrierBookingNumber("CB1")
                .manifestFilingDetails(Collections.emptyList())
                .parties(Collections.emptyList())
                .build();
        SIHouseBillDetail d2 = SIHouseBillDetail.builder()
                .houseBillNumber("HB1").carrierBookingNumber("CB1")
                .manifestFilingDetails(Collections.emptyList())
                .parties(Collections.emptyList())
                .build();
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertTrue(d1.toString().contains("HB1"));
    }

    @Test
    @DisplayName("Test edge cases: null fields")
    void testEdgeCasesNullFields() {
        SIHouseBillDetail detail = new SIHouseBillDetail(null, null, null, null);
        assertNull(detail.getHouseBillNumber());
        assertNull(detail.getCarrierBookingNumber());
        assertNull(detail.getManifestFilingDetails());
        assertNull(detail.getParties());
    }

    @Test
        @DisplayName("Test with sample nested objects")
        void testWithSampleNestedObjects() {
        SIManifestFilingDetail manifest = SIManifestFilingDetail.builder()
            .filer(com.inttra.mercury.shippinginstruction.model.request.types.SIFilerType.Carrier)
            .filingCountryCodeType(com.inttra.mercury.shippinginstruction.model.Common.Types.CountryCodeType.ISO)
            .filerId("FILER1")
            .filingCountryCode("US")
            .build();
        TransactionParty party = TransactionParty.builder()
            .partyRole("Booker")
            .partyINTTRACompanyId("P1")
            .build();
        List<SIManifestFilingDetail> manifestList = List.of(manifest);
        List<TransactionParty> partyList = List.of(party);
        SIHouseBillDetail detail = SIHouseBillDetail.builder()
            .houseBillNumber("HBX")
            .carrierBookingNumber("CBY")
            .manifestFilingDetails(manifestList)
            .parties(partyList)
            .build();
        assertEquals(1, detail.getManifestFilingDetails().size());
        assertEquals(1, detail.getParties().size());
        assertEquals("P1", detail.getParties().get(0).getPartyId());
        }
}
