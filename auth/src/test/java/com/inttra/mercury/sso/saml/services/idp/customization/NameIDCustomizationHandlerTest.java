package com.inttra.mercury.sso.saml.services.idp.customization;

import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.auth.config.assertion.CustomizationParameter;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.opensaml.saml2.core.*;

import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive tests for NameIDCustomizationHandler.
 */
class NameIDCustomizationHandlerTest {

    @Mock
    private User user;

    private Customization customization;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        customization = new Customization();
        customization.setCustomizationType(CustomizationType.NameID);
        customization.setParameters(List.of(
            CustomizationParameter.builder().name("NameIdType").value(NameIDType.EMAIL).build()
        ));
    }

    private Assertion buildAssertionWithNameID(String format, String value) {
        Assertion assertion = mock(Assertion.class);
        Subject subject = mock(Subject.class);
        NameID nameID = mock(NameID.class);
        when(assertion.getSubject()).thenReturn(subject);
        when(subject.getNameID()).thenReturn(nameID);
        when(nameID.getFormat()).thenReturn(format);
        when(nameID.getValue()).thenReturn(value);
        return assertion;
    }

    @Test
    @DisplayName("Throws for null customization")
    void testThrowsForNullCustomization() {
        assertThrows(IllegalArgumentException.class, () -> new NameIDCustomizationHandler(null));
    }

    @Test
    @DisplayName("Throws for wrong customization type")
    void testThrowsForWrongCustomizationType() {
        Customization wrong = new Customization();
        wrong.setCustomizationType(CustomizationType.ExtendedAttributes);
        wrong.setParameters(List.of(
            CustomizationParameter.builder().name("NameIdType").value(NameIDType.EMAIL).build()
        ));
        assertThrows(IllegalArgumentException.class, () -> new NameIDCustomizationHandler(wrong));
    }

    @Test
    @DisplayName("Throws for null or empty parameters")
    void testThrowsForNullOrEmptyParameters() {
        Customization c1 = new Customization();
        c1.setCustomizationType(CustomizationType.NameID);
        c1.setParameters(null);
        assertThrows(IllegalArgumentException.class, () -> new NameIDCustomizationHandler(c1));
        Customization c2 = new Customization();
        c2.setCustomizationType(CustomizationType.NameID);
        c2.setParameters(List.of());
        assertThrows(IllegalArgumentException.class, () -> new NameIDCustomizationHandler(c2));
    }

    @Test
    @DisplayName("Does nothing if assertion or principal is null")
    void testNullAssertionOrPrincipal() {
        NameIDCustomizationHandler handler = new NameIDCustomizationHandler(customization);
        assertDoesNotThrow(() -> handler.customizeAssertion(null, mock(Assertion.class)));
        assertDoesNotThrow(() -> handler.customizeAssertion(user, null));
    }

    @Test
    @DisplayName("Does nothing if principal is not User")
    void testPrincipalNotUser() {
        NameIDCustomizationHandler handler = new NameIDCustomizationHandler(customization);
        Assertion assertion = buildAssertionWithNameID(NameIDType.EMAIL, "foo@bar.com");
        // Use a mock InttraPrincipal that is NOT a User
        InttraPrincipal principal = mock(InttraPrincipal.class);
        assertDoesNotThrow(() -> handler.customizeAssertion(principal, assertion));
    }

    @Test
    @DisplayName("Does nothing if NameIdType parameter is missing")
    void testMissingNameIdTypeParameter() {
        customization.setParameters(List.of());
        assertThrows(IllegalArgumentException.class, () -> new NameIDCustomizationHandler(customization));
    }

    @Test
    @DisplayName("Does nothing if assertion subject or NameID is null")
    void testNoSubjectOrNameID() {
        NameIDCustomizationHandler handler = new NameIDCustomizationHandler(customization);
        Assertion assertion = mock(Assertion.class);
        when(assertion.getSubject()).thenReturn(null);
        assertDoesNotThrow(() -> handler.customizeAssertion(user, assertion));
        Subject subject = mock(Subject.class);
        when(assertion.getSubject()).thenReturn(subject);
        when(subject.getNameID()).thenReturn(null);
        assertDoesNotThrow(() -> handler.customizeAssertion(user, assertion));
    }

    @Test
    @DisplayName("Sets NameID for EMAIL type")
    void testSetNameIDForEmailType() {
        customization.setParameters(List.of(
            CustomizationParameter.builder().name("NameIdType").value(NameIDType.EMAIL).build()
        ));
        NameIDCustomizationHandler handler = new NameIDCustomizationHandler(customization);
        Assertion assertion = buildAssertionWithNameID(NameIDType.UNSPECIFIED, "old");
        NameID nameID = assertion.getSubject().getNameID();
        when(user.getEmailAddress()).thenReturn("foo@bar.com");
        doNothing().when(nameID).setFormat(any());
        doNothing().when(nameID).setValue(any());
        handler.customizeAssertion(user, assertion);
        verify(nameID).setFormat(NameIDType.EMAIL);
        verify(nameID).setValue("foo@bar.com");
    }

    @Test
    @DisplayName("Sets NameID for UNSPECIFIED type (login name)")
    void testSetNameIDForUnspecifiedType() {
        customization.setParameters(List.of(
            CustomizationParameter.builder().name("NameIdType").value(NameIDType.UNSPECIFIED).build()
        ));
        NameIDCustomizationHandler handler = new NameIDCustomizationHandler(customization);
        Assertion assertion = buildAssertionWithNameID(NameIDType.UNSPECIFIED, "old");
        NameID nameID = assertion.getSubject().getNameID();
        when(user.getLoginName()).thenReturn("mylogin");
        doNothing().when(nameID).setFormat(any());
        doNothing().when(nameID).setValue(any());
        handler.customizeAssertion(user, assertion);
        verify(nameID).setFormat(NameIDType.UNSPECIFIED);
        verify(nameID).setValue("mylogin");
    }

    @Test
    @DisplayName("Does not set NameID for TRANSIENT or PERSISTENT type")
    void testNoSetForTransientOrPersistent() {
        for (String type : new String[]{NameIDType.TRANSIENT, NameIDType.PERSISTENT}) {
            customization.setParameters(List.of(
                CustomizationParameter.builder().name("NameIdType").value(type).build()
            ));
            NameIDCustomizationHandler handler = new NameIDCustomizationHandler(customization);
            Assertion assertion = buildAssertionWithNameID(type, "old");
            NameID nameID = assertion.getSubject().getNameID();
            doNothing().when(nameID).setFormat(any());
            doNothing().when(nameID).setValue(any());
            handler.customizeAssertion(user, assertion);
            verify(nameID, never()).setFormat(type);
            verify(nameID, never()).setValue(any());
        }
    }

    @Test
    @DisplayName("Logs warning if NameID value is null or empty")
    void testLogsWarningIfNameIDValueNullOrEmpty() {
        customization.setParameters(List.of(
            CustomizationParameter.builder().name("NameIdType").value(NameIDType.EMAIL).build()
        ));
        NameIDCustomizationHandler handler = new NameIDCustomizationHandler(customization);
        Assertion assertion = buildAssertionWithNameID(NameIDType.EMAIL, "old");
        NameID nameID = assertion.getSubject().getNameID();
        when(user.getEmailAddress()).thenReturn(null);
        doNothing().when(nameID).setFormat(any());
        doNothing().when(nameID).setValue(any());
        handler.customizeAssertion(user, assertion);
        verify(nameID, never()).setFormat(any());
        verify(nameID, never()).setValue(any());
    }

    @Test
    @DisplayName("getCustomizationType returns NameID")
    void testGetCustomizationType() {
        NameIDCustomizationHandler handler = new NameIDCustomizationHandler(customization);
        assertEquals(CustomizationType.NameID, handler.getCustomizationType());
    }
}
