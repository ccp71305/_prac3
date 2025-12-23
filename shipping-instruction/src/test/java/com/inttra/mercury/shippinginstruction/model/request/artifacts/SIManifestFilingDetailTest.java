package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.inttra.mercury.shippinginstruction.model.Common.Types.CountryCodeType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIFilerType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SIManifestFilingDetailTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Test no-args constructor and setters")
    void testNoArgsConstructorAndSetters() {
        SIManifestFilingDetail detail = new SIManifestFilingDetail();
        detail.setFiler(SIFilerType.Carrier);
        detail.setFilerId("FILER123");
        detail.setFilingCountryCodeType(CountryCodeType.ISO);
        detail.setFilingCountryCode("ISO");

        assertEquals(SIFilerType.Carrier, detail.getFiler());
        assertEquals("FILER123", detail.getFilerId());
        assertEquals(CountryCodeType.ISO, detail.getFilingCountryCodeType());
        assertEquals("ISO", detail.getFilingCountryCode());
    }

    @Test
    @DisplayName("Test all-args constructor")
    void testAllArgsConstructor() {
        SIManifestFilingDetail detail = new SIManifestFilingDetail(
            SIFilerType.NotCarrier, "FILER456", CountryCodeType.ISO, "ISO");
        assertEquals(SIFilerType.NotCarrier, detail.getFiler());
        assertEquals("FILER456", detail.getFilerId());
        assertEquals(CountryCodeType.ISO, detail.getFilingCountryCodeType());
        assertEquals("ISO", detail.getFilingCountryCode());
    }

    @Test
    @DisplayName("Test builder pattern")
    void testBuilder() {
        SIManifestFilingDetail detail = SIManifestFilingDetail.builder()
            .filer(SIFilerType.Carrier)
            .filerId("FILER789")
            .filingCountryCodeType(CountryCodeType.ISO)
            .filingCountryCode("ISO")
            .build();
        assertEquals(SIFilerType.Carrier, detail.getFiler());
        assertEquals("FILER789", detail.getFilerId());
        assertEquals(CountryCodeType.ISO, detail.getFilingCountryCodeType());
        assertEquals("ISO", detail.getFilingCountryCode());
    }

    @ParameterizedTest
    @EnumSource(SIFilerType.class)
    @DisplayName("Test all SIFilerType enum values")
    void testAllSIFilerTypeValues(SIFilerType filerType) {
        SIManifestFilingDetail detail = SIManifestFilingDetail.builder()
            .filer(filerType)
            .filerId("FILER_ENUM")
            .filingCountryCodeType(CountryCodeType.ISO)
            .filingCountryCode("ISO")
            .build();
        assertEquals(filerType, detail.getFiler());
    }

    @ParameterizedTest
    @EnumSource(CountryCodeType.class)
    @DisplayName("Test all CountryCodeType enum values")
    void testAllCountryCodeTypeValues(CountryCodeType countryCodeType) {
        SIManifestFilingDetail detail = SIManifestFilingDetail.builder()
            .filer(SIFilerType.Carrier)
            .filerId("FILER_ENUM2")
            .filingCountryCodeType(countryCodeType)
            .filingCountryCode(countryCodeType.name())
            .build();
        assertEquals(countryCodeType, detail.getFilingCountryCodeType());
    }

    @Test
    @DisplayName("Test null and empty fields")
    void testNullAndEmptyFields() {
        SIManifestFilingDetail detail = new SIManifestFilingDetail(null, null, null, null);
        assertNull(detail.getFiler());
        assertNull(detail.getFilerId());
        assertNull(detail.getFilingCountryCodeType());
        assertNull(detail.getFilingCountryCode());
    }

    @Test
    @DisplayName("Test toString, equals, and hashCode")
    void testObjectMethods() {
        SIManifestFilingDetail detail1 = SIManifestFilingDetail.builder()
            .filer(SIFilerType.Carrier)
            .filerId("FILER1")
            .filingCountryCodeType(CountryCodeType.ISO)
            .filingCountryCode("ISO")
            .build();
        SIManifestFilingDetail detail2 = SIManifestFilingDetail.builder()
            .filer(SIFilerType.Carrier)
            .filerId("FILER1")
            .filingCountryCodeType(CountryCodeType.ISO)
            .filingCountryCode("ISO")
            .build();
        SIManifestFilingDetail detail3 = SIManifestFilingDetail.builder()
            .filer(SIFilerType.NotCarrier)
            .filerId("FILER2")
            .filingCountryCodeType(CountryCodeType.ISO)
            .filingCountryCode("ISO")
            .build();
        assertEquals(detail1, detail2);
        assertEquals(detail1.hashCode(), detail2.hashCode());
        assertNotEquals(detail1, detail3);
        assertNotEquals(detail1.hashCode(), detail3.hashCode());
        assertTrue(detail1.toString().contains("FILER1"));
    }

    @Test
    @DisplayName("Test builder with minimal fields")
    void testBuilderMinimalFields() {
        SIManifestFilingDetail detail = SIManifestFilingDetail.builder().build();
        assertNull(detail.getFiler());
        assertNull(detail.getFilerId());
        assertNull(detail.getFilingCountryCodeType());
        assertNull(detail.getFilingCountryCode());
    }
}
