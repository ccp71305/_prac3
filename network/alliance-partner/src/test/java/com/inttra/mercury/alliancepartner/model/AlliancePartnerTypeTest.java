package com.inttra.mercury.alliancepartner.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlliancePartnerTypeTest {

    @Test
    void getValue_returnsDisplayValue() {
        assertEquals("Reseller", AlliancePartnerType.RESELLER.getValue());
        assertEquals("Intermediary", AlliancePartnerType.INTERMEDIARY.getValue());
    }

    @Test
    void isValid_returnsTrueForKnownValuesIgnoringCaseAndWhitespace() {
        assertTrue(AlliancePartnerType.isValid("Reseller"));
        assertTrue(AlliancePartnerType.isValid("reseller"));
        assertTrue(AlliancePartnerType.isValid(" INTERMEDIARY "));
    }

    @Test
    void isValid_returnsFalseForNullEmptyOrUnknown() {
        assertFalse(AlliancePartnerType.isValid(null));
        assertFalse(AlliancePartnerType.isValid(""));
        assertFalse(AlliancePartnerType.isValid("   "));
        assertFalse(AlliancePartnerType.isValid("Unknown"));
    }

    @Test
    void normalize_returnsCanonicalValue() {
        assertEquals("Reseller", AlliancePartnerType.normalize(" reseller "));
        assertEquals("Intermediary", AlliancePartnerType.normalize("INTERMEDIARY"));
    }

    @Test
    void normalize_throwsForInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> AlliancePartnerType.normalize("Foo"));
        assertThrows(IllegalArgumentException.class, () -> AlliancePartnerType.normalize(null));
    }

    @Test
    void fromValue_returnsEnumIgnoringCase() {
        assertEquals(AlliancePartnerType.RESELLER, AlliancePartnerType.fromValue("reseller"));
        assertEquals(AlliancePartnerType.INTERMEDIARY, AlliancePartnerType.fromValue(" Intermediary "));
    }

    @Test
    void fromValue_throwsForInvalidInput() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> AlliancePartnerType.fromValue("Bogus"));
        assertTrue(ex.getMessage().contains("Bogus"));
    }
}
