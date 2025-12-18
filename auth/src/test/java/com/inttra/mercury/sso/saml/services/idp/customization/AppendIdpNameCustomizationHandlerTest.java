package com.inttra.mercury.sso.saml.services.idp.customization;

import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationParameter;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.NameID;
import org.opensaml.saml2.core.Subject;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for AppendIdpNameCustomizationHandler.
 */
class AppendIdpNameCustomizationHandlerTest {

    private Customization validCustomization;
    private static final String SUFFIX = "INTTRA";

    @BeforeEach
    void setUp() {
        validCustomization = Customization.builder()
                .customizationType(CustomizationType.AppendIDPNameAsSuffix)
                .parameters(List.of(
                        CustomizationParameter.builder().name("suffix").value(SUFFIX).build()
                ))
                .build();
    }

    @Test
    @DisplayName("Test constructor throws for null customization")
    void testConstructorNullCustomization() {
        assertThrows(IllegalArgumentException.class, () -> new AppendIdpNameCustomizationHandler(null));
    }

    @Test
    @DisplayName("Test constructor throws for wrong customization type")
    void testConstructorWrongType() {
        Customization wrongType = Customization.builder()
                .customizationType(CustomizationType.NameID)
                .parameters(Collections.emptyList())
                .build();
        assertThrows(IllegalArgumentException.class, () -> new AppendIdpNameCustomizationHandler(wrongType));
    }

    @Test
    @DisplayName("Test getCustomizationType returns correct value")
    void testGetCustomizationType() {
        AppendIdpNameCustomizationHandler handler = new AppendIdpNameCustomizationHandler(validCustomization);
        assertEquals(CustomizationType.AppendIDPNameAsSuffix, handler.getCustomizationType());
    }

    @Test
    @DisplayName("Test customizeAssertion appends suffix to NameID value")
    void testCustomizeAssertionAppendsSuffix() {
        AppendIdpNameCustomizationHandler handler = new AppendIdpNameCustomizationHandler(validCustomization);
        Assertion assertion = Mockito.mock(Assertion.class);
        Subject subject = Mockito.mock(Subject.class);
        NameID nameID = Mockito.mock(NameID.class);
        Mockito.when(assertion.getSubject()).thenReturn(subject);
        Mockito.when(subject.getNameID()).thenReturn(nameID);
        Mockito.when(nameID.getValue()).thenReturn("user@example.com");
        User user = new User();
        handler.customizeAssertion(user, assertion);
        Mockito.verify(nameID).setValue("user@example.com-" + SUFFIX);
    }

    @Test
    @DisplayName("Test customizeAssertion does nothing if assertion is null")
    void testCustomizeAssertionNullAssertion() {
        AppendIdpNameCustomizationHandler handler = new AppendIdpNameCustomizationHandler(validCustomization);
        User user = new User();
        assertDoesNotThrow(() -> handler.customizeAssertion(user, null));
    }

    @Test
    @DisplayName("Test customizeAssertion does nothing if subject is null")
    void testCustomizeAssertionNullSubject() {
        AppendIdpNameCustomizationHandler handler = new AppendIdpNameCustomizationHandler(validCustomization);
        Assertion assertion = Mockito.mock(Assertion.class);
        Mockito.when(assertion.getSubject()).thenReturn(null);
        User user = new User();
        assertDoesNotThrow(() -> handler.customizeAssertion(user, assertion));
    }

    @Test
    @DisplayName("Test customizeAssertion does nothing if NameID is null")
    void testCustomizeAssertionNullNameID() {
        AppendIdpNameCustomizationHandler handler = new AppendIdpNameCustomizationHandler(validCustomization);
        Assertion assertion = Mockito.mock(Assertion.class);
        Subject subject = Mockito.mock(Subject.class);
        Mockito.when(assertion.getSubject()).thenReturn(subject);
        Mockito.when(subject.getNameID()).thenReturn(null);
        User user = new User();
        assertDoesNotThrow(() -> handler.customizeAssertion(user, assertion));
    }

    @Test
    @DisplayName("Test customizeAssertion does nothing if suffix is null or empty")
    void testCustomizeAssertionNullOrEmptySuffix() {
        // Test with empty parameters list (no suffix parameter provided)
        Customization nullSuffixCustomization = Customization.builder()
            .customizationType(CustomizationType.AppendIDPNameAsSuffix)
            .parameters(List.of())
            .build();
        AppendIdpNameCustomizationHandler handler = new AppendIdpNameCustomizationHandler(nullSuffixCustomization);
        Assertion assertion = Mockito.mock(Assertion.class);
        Subject subject = Mockito.mock(Subject.class);
        NameID nameID = Mockito.mock(NameID.class);
        Mockito.when(assertion.getSubject()).thenReturn(subject);
        Mockito.when(subject.getNameID()).thenReturn(nameID);
        Mockito.when(nameID.getValue()).thenReturn("user@example.com");
        User user = new User();
        assertDoesNotThrow(() -> handler.customizeAssertion(user, assertion));
        // Should not call setValue
        Mockito.verify(nameID, Mockito.never()).setValue(Mockito.anyString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "1", "@", "#", "INTTRA", "TestSuffix", ""})
    @DisplayName("Test customizeAssertion with various suffix values")
    void testCustomizeAssertionVariousSuffixes(String suffix) {
        Customization customization = Customization.builder()
            .customizationType(CustomizationType.AppendIDPNameAsSuffix)
            .parameters(List.of(
                CustomizationParameter.builder().name("suffix").value(suffix).build()
            ))
            .build();
        AppendIdpNameCustomizationHandler handler = new AppendIdpNameCustomizationHandler(customization);
        Assertion assertion = Mockito.mock(Assertion.class);
        Subject subject = Mockito.mock(Subject.class);
        NameID nameID = Mockito.mock(NameID.class);
        Mockito.when(assertion.getSubject()).thenReturn(subject);
        Mockito.when(subject.getNameID()).thenReturn(nameID);
        Mockito.when(nameID.getValue()).thenReturn("user@example.com");
        User user = new User();
        if (suffix != null && !suffix.isEmpty()) {
            handler.customizeAssertion(user, assertion);
            Mockito.verify(nameID).setValue("user@example.com-" + suffix);
        } else {
            handler.customizeAssertion(user, assertion);
            Mockito.verify(nameID, Mockito.never()).setValue(Mockito.anyString());
        }
    }

    @Test
    @DisplayName("Test object methods: equals, hashCode, toString")
    void testObjectMethods() {
        AppendIdpNameCustomizationHandler handler1 = new AppendIdpNameCustomizationHandler(validCustomization);
        AppendIdpNameCustomizationHandler handler2 = new AppendIdpNameCustomizationHandler(validCustomization);
        assertNotNull(handler1.toString());
        assertNotEquals(handler1, handler2); // No equals override, should be false
        assertNotEquals(handler1.hashCode(), handler2.hashCode());
    }

    @Test
    @DisplayName("Test customizeAssertion does nothing if inttraPrincipal is not a User")
    void testCustomizeAssertionInttraPrincipalNotUser() {
        AppendIdpNameCustomizationHandler handler = new AppendIdpNameCustomizationHandler(validCustomization);
        // Create a mock InttraPrincipal that is NOT a User
        InttraPrincipal principal = new InttraPrincipal();
        Assertion assertion = Mockito.mock(Assertion.class);
        Subject subject = Mockito.mock(Subject.class);
        NameID nameID = Mockito.mock(NameID.class);
        Mockito.when(assertion.getSubject()).thenReturn(subject);
        Mockito.when(subject.getNameID()).thenReturn(nameID);
        Mockito.when(nameID.getValue()).thenReturn("user@example.com");

        // Should not throw, should not call setValue
        assertDoesNotThrow(() -> handler.customizeAssertion(principal, assertion));
        Mockito.verify(nameID, Mockito.never()).setValue(Mockito.anyString());
        // Optionally: verify log output if log capturing is set up
    }
}
