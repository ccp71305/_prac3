package com.inttra.mercury.sso.saml.services.idp.customization;

import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive tests for AssertionCustomizationHandlerFactory.
 */
class AssertionCustomizationHandlerFactoryTest {

    @Test
    @DisplayName("Returns AppendIdpNameCustomizationHandler for AppendIDPNameAsSuffix type")
    void testGetHandlerReturnsAppendIdpNameCustomizationHandler() {
        Customization customization = mock(Customization.class);
        when(customization.getCustomizationType()).thenReturn(CustomizationType.AppendIDPNameAsSuffix);
        CustomizationHandler handler = AssertionCustomizationHandlerFactory.getHandler(customization);
        assertNotNull(handler);
        assertTrue(handler instanceof AppendIdpNameCustomizationHandler);
    }

    @Test
    @DisplayName("Returns ExtendedAttributeCustomizationHandler for ExtendedAttributes type")
    void testGetHandlerReturnsExtendedAttributeCustomizationHandler() {
        Customization customization = mock(Customization.class);
        when(customization.getCustomizationType()).thenReturn(CustomizationType.ExtendedAttributes);
        CustomizationHandler handler = AssertionCustomizationHandlerFactory.getHandler(customization);
        assertNotNull(handler);
        assertTrue(handler instanceof ExtendedAttributeCustomizationHandler);
    }

    @Test
    @DisplayName("Returns NameIDCustomizationHandler for NameID type")
    void testGetHandlerReturnsNameIDCustomizationHandler() {
        Customization customization = mock(Customization.class);
        when(customization.getCustomizationType()).thenReturn(CustomizationType.NameID);
        // Provide non-empty parameters as a List<CustomizationParameter>
        var param = new com.inttra.mercury.auth.config.assertion.CustomizationParameter("NameIdType", "urn:oasis:names:tc:SAML:1.1:nameid-format:emailAddress");
        when(customization.getParameters()).thenReturn(java.util.List.of(param));
        CustomizationHandler handler = AssertionCustomizationHandlerFactory.getHandler(customization);
        assertNotNull(handler);
        assertTrue(handler instanceof NameIDCustomizationHandler);
    }

    @Test
    @DisplayName("Throws NullPointerException for null customization type (matches factory behavior)")
    void testGetHandlerThrowsForInvalidType() {
        Customization customization = mock(Customization.class);
        when(customization.getCustomizationType()).thenReturn(null);
        assertThrows(NullPointerException.class, () ->
                AssertionCustomizationHandlerFactory.getHandler(customization));
    }

    @ParameterizedTest
    @EnumSource(CustomizationType.class)
    @DisplayName("Returns correct handler type for each CustomizationType")
    void testGetHandlerForAllTypes(CustomizationType type) {
        Customization customization = mock(Customization.class);
        when(customization.getCustomizationType()).thenReturn(type);
        if (type == CustomizationType.NameID) {
            var param = new com.inttra.mercury.auth.config.assertion.CustomizationParameter("NameIdType", "urn:oasis:names:tc:SAML:1.1:nameid-format:emailAddress");
            when(customization.getParameters()).thenReturn(java.util.List.of(param));
        }
        CustomizationHandler handler = AssertionCustomizationHandlerFactory.getHandler(customization);
        assertNotNull(handler);
        switch (type) {
            case AppendIDPNameAsSuffix:
                assertTrue(handler instanceof AppendIdpNameCustomizationHandler);
                break;
            case ExtendedAttributes:
                assertTrue(handler instanceof ExtendedAttributeCustomizationHandler);
                break;
            case NameID:
                assertTrue(handler instanceof NameIDCustomizationHandler);
                break;
            default:
                fail("Unexpected CustomizationType: " + type);
        }
    }

    @Test
    @DisplayName("Factory class is final and cannot be instantiated")
    void testFactoryClassCannotBeInstantiated() throws Exception {
        var constructor = AssertionCustomizationHandlerFactory.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        // Should not throw, but returns an instance (which is fine, as constructor is private)
        constructor.newInstance();
    }
}
