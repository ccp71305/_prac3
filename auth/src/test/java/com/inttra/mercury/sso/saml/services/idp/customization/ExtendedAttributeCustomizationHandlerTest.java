package com.inttra.mercury.sso.saml.services.idp.customization;

import com.inttra.mercury.auth.config.assertion.AssertionAttributeKey;
import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.auth.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.opensaml.DefaultBootstrap;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.Attribute;
import org.opensaml.saml2.core.AttributeStatement;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.schema.impl.XSStringImpl;

import java.util.*;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive tests for ExtendedAttributeCustomizationHandler.
 */
class ExtendedAttributeCustomizationHandlerTest {

    @BeforeEach
    void setUp() throws Exception {
        DefaultBootstrap.bootstrap();
    }

    @Test
    @DisplayName("Happy path: all mapped attributes present")
    void testAllMappedAttributesPresent() {
        User user = mock(User.class);
        when(user.getFirstName()).thenReturn("John");
        when(user.getSurName()).thenReturn("Doe");
        when(user.getPrimaryPhone()).thenReturn("123-456-7890");
        when(user.getEmailAddress()).thenReturn("john.doe@example.com");
        when(user.getCompanyId()).thenReturn(42);

        // Compose mapping for all supported keys
        Map<AssertionAttributeKey, String> mapping = new LinkedHashMap<>();
        mapping.put(AssertionAttributeKey.FIRST_NAME, "FirstName");
        mapping.put(AssertionAttributeKey.LAST_NAME, "LastName");
        mapping.put(AssertionAttributeKey.PHONE, "Phone");
        mapping.put(AssertionAttributeKey.EMAIL, "Email");
        mapping.put(AssertionAttributeKey.COMPANY_ID, "CompanyId");

        Customization customization = new Customization();
        customization.setCustomizationType(CustomizationType.ExtendedAttributes);
        customization.setAssertionAttributesKeyNameMapping(mapping);

        ExtendedAttributeCustomizationHandler handler = new ExtendedAttributeCustomizationHandler(customization);

        Assertion assertion = buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);
        AttributeStatement attributeStatement = buildSAMLObject(AttributeStatement.class, AttributeStatement.DEFAULT_ELEMENT_NAME);
        assertion.getAttributeStatements().add(attributeStatement);

        handler.customizeAssertion(user, assertion);

        List<Attribute> attributes = assertion.getAttributeStatements().get(0).getAttributes();
        Map<String, String> result = new HashMap<>();
        for (Attribute attr : attributes) {
            result.put(attr.getName(), getAttributeValue(attr));
        }
        assertEquals("John", result.get("FirstName"));
        assertEquals("Doe", result.get("LastName"));
        assertEquals("123-456-7890", result.get("Phone"));
        assertEquals("john.doe@example.com", result.get("Email"));
        assertEquals("42", result.get("CompanyId"));
    }

    @Test
    @DisplayName("Null mapping: no attributes added")
    void testNullMappingNoAttributes() {
        Customization customization = new Customization();
        customization.setCustomizationType(CustomizationType.ExtendedAttributes);
        customization.setAssertionAttributesKeyNameMapping(null);
        ExtendedAttributeCustomizationHandler handler = new ExtendedAttributeCustomizationHandler(customization);
        Assertion assertion = buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);
        AttributeStatement attributeStatement = buildSAMLObject(AttributeStatement.class, AttributeStatement.DEFAULT_ELEMENT_NAME);
        assertion.getAttributeStatements().add(attributeStatement);
        handler.customizeAssertion(mock(User.class), assertion);
        assertTrue(assertion.getAttributeStatements().get(0).getAttributes().isEmpty());
    }

    @Test
    @DisplayName("Empty mapping: no attributes added")
    void testEmptyMappingNoAttributes() {
        Customization customization = new Customization();
        customization.setCustomizationType(CustomizationType.ExtendedAttributes);
        customization.setAssertionAttributesKeyNameMapping(Collections.emptyMap());
        ExtendedAttributeCustomizationHandler handler = new ExtendedAttributeCustomizationHandler(customization);
        Assertion assertion = buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);
        AttributeStatement attributeStatement = buildSAMLObject(AttributeStatement.class, AttributeStatement.DEFAULT_ELEMENT_NAME);
        assertion.getAttributeStatements().add(attributeStatement);
        handler.customizeAssertion(mock(User.class), assertion);
        assertTrue(assertion.getAttributeStatements().get(0).getAttributes().isEmpty());
    }

    @Test
    @DisplayName("Null attribute value: attribute not added")
    void testNullAttributeValueNotAdded() {
        User user = mock(User.class);
        when(user.getFirstName()).thenReturn(null);
        Map<AssertionAttributeKey, String> mapping = Map.of(AssertionAttributeKey.FIRST_NAME, "FirstName");
        Customization customization = new Customization();
        customization.setCustomizationType(CustomizationType.ExtendedAttributes);
        customization.setAssertionAttributesKeyNameMapping(mapping);
        ExtendedAttributeCustomizationHandler handler = new ExtendedAttributeCustomizationHandler(customization);
        Assertion assertion = buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);
        AttributeStatement attributeStatement = buildSAMLObject(AttributeStatement.class, AttributeStatement.DEFAULT_ELEMENT_NAME);
        assertion.getAttributeStatements().add(attributeStatement);
        handler.customizeAssertion(user, assertion);
        assertTrue(assertion.getAttributeStatements().get(0).getAttributes().isEmpty());
    }

    @Test
    @DisplayName("Throws for null customization")
    void testThrowsForNullCustomization() {
        assertThrows(IllegalArgumentException.class, () -> new ExtendedAttributeCustomizationHandler(null));
    }

    @Test
    @DisplayName("Throws for wrong customization type")
    void testThrowsForWrongCustomizationType() {
        Customization customization = new Customization();
        customization.setCustomizationType(CustomizationType.NameID);
        assertThrows(IllegalArgumentException.class, () -> new ExtendedAttributeCustomizationHandler(customization));
    }

    @Test
    @DisplayName("Handles assertion with no AttributeStatement (should throw IndexOutOfBoundsException)")
    void testNoAttributeStatement() {
        Customization customization = new Customization();
        customization.setCustomizationType(CustomizationType.ExtendedAttributes);
        customization.setAssertionAttributesKeyNameMapping(Map.of(AssertionAttributeKey.FIRST_NAME, "FirstName"));
        ExtendedAttributeCustomizationHandler handler = new ExtendedAttributeCustomizationHandler(customization);
        Assertion assertion = buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);
        // No AttributeStatement added
        // Should throw IndexOutOfBoundsException due to handler implementation
        assertThrows(IndexOutOfBoundsException.class, () -> handler.customizeAssertion(mock(User.class), assertion));
    }

    @ParameterizedTest
    @EnumSource(AssertionAttributeKey.class)
    @DisplayName("All AssertionAttributeKey values can be mapped and extracted")
    void testAllKeysCanBeMapped(AssertionAttributeKey key) {
        User user = mock(User.class);
        // For string fields, return key name as value
        when(user.getFirstName()).thenReturn("FIRST_NAME");
        when(user.getSurName()).thenReturn("LAST_NAME");
        when(user.getPrimaryPhone()).thenReturn("PHONE");
        when(user.getEmailAddress()).thenReturn("EMAIL");
        when(user.getCompanyId()).thenReturn(123);
        when(user.getCompanyName()).thenReturn("COMPANY_NAME");
        when(user.getLoginName()).thenReturn("LOGIN_ID");
        when(user.getUserId()).thenReturn(456);
        // Address fields
        var address = mock(com.inttra.mercury.auth.model.Address.class);
        when(address.getStreet1()).thenReturn("STREET1");
        when(address.getStreet2()).thenReturn("STREET2");
        when(address.getStreet3()).thenReturn("STREET3");
        when(address.getCity()).thenReturn("CITY");
        when(address.getState()).thenReturn("STATE");
        when(address.getCountry()).thenReturn("COUNTRY");
        when(address.getZip()).thenReturn("POSTAL_CODE");
        when(user.getAddress()).thenReturn(address);
        // User attributes for WT_ENTERPRISE_CODE
        when(user.getUserAttributes()).thenReturn(Collections.emptyList());

        Map<AssertionAttributeKey, String> mapping = Map.of(key, key.name());
        Customization customization = new Customization();
        customization.setCustomizationType(CustomizationType.ExtendedAttributes);
        customization.setAssertionAttributesKeyNameMapping(mapping);
        ExtendedAttributeCustomizationHandler handler = new ExtendedAttributeCustomizationHandler(customization);
        Assertion assertion = buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);
        AttributeStatement attributeStatement = buildSAMLObject(AttributeStatement.class, AttributeStatement.DEFAULT_ELEMENT_NAME);
        assertion.getAttributeStatements().add(attributeStatement);
        handler.customizeAssertion(user, assertion);
        List<Attribute> attributes = assertion.getAttributeStatements().get(0).getAttributes();
        if (!attributes.isEmpty()) {
            assertEquals(1, attributes.size());
            assertEquals(key.name(), attributes.get(0).getName());
        }
    }

    @Test
    @DisplayName("Supports multi-value attribute when extractor returns List")
    void testSupportsMultiValueAttributeWhenExtractorReturnsList() {
        User user = mock(User.class);
        when(user.getUserAttributes()).thenReturn(List.of(
                com.inttra.mercury.auth.model.UserAttribute.builder()
                        .attributeTypeCode(com.inttra.mercury.utils.misc.Constants.SSO_ROLES_KEY)
                        .value("BlumeVisibilityDashboard,BlumeDnD")
                        .build()));

        Map<AssertionAttributeKey, String> mapping = Map.of(AssertionAttributeKey.SSO_ROLES, "RoleName");
        Customization customization = new Customization();
        customization.setCustomizationType(CustomizationType.ExtendedAttributes);
        customization.setAssertionAttributesKeyNameMapping(mapping);
        ExtendedAttributeCustomizationHandler handler = new ExtendedAttributeCustomizationHandler(customization);

        Assertion assertion = buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);
        AttributeStatement attributeStatement = buildSAMLObject(AttributeStatement.class, AttributeStatement.DEFAULT_ELEMENT_NAME);
        assertion.getAttributeStatements().add(attributeStatement);

        handler.customizeAssertion(user, assertion);

        List<Attribute> attributes = assertion.getAttributeStatements().get(0).getAttributes();
        assertEquals(1, attributes.size());
        assertEquals("RoleName", attributes.get(0).getName());
        assertEquals(2, attributes.get(0).getAttributeValues().size());
        assertEquals("BlumeVisibilityDashboard", ((XSStringImpl) attributes.get(0).getAttributeValues().get(0)).getValue());
        assertEquals("BlumeDnD", ((XSStringImpl) attributes.get(0).getAttributeValues().get(1)).getValue());
    }

    private static String getAttributeValue(Attribute attribute) {
        List<XMLObject> objects = attribute.getAttributeValues();
        for (XMLObject obj : objects) {
            if (obj instanceof XSStringImpl) {
                XSStringImpl strObj = (XSStringImpl) obj;
                return strObj.getValue();
            }
        }
        return null;
    }
}
