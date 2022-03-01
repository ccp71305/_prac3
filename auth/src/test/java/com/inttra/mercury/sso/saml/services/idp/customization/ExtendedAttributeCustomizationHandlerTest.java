package com.inttra.mercury.sso.saml.services.idp.customization;

import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.opensaml.DefaultBootstrap;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.Attribute;
import org.opensaml.saml2.core.AttributeStatement;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.schema.impl.XSStringImpl;

import java.util.List;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ExtendedAttributeCustomizationHandlerTest {
    private ExtendedAttributeCustomizationHandler extendedAttributeCustomizationHandler;

    private final String FIRST_NAME_VAL = "Test First";
    private final String SUR_NAME_VAL = "Test Sur";
    private final String PHONE_VAL = "111-222-3333";
    private final String EMAIL_VAL = "test@ttt.com";
    private final String STREET_1_VAL = "street 1";
    private final String STREET_2_VAL = "street 2";
    private final String STATE_VAL = "NJ";
    private final String CITY_VAL = "Parsippany";
    private final String COUNTRY_VAL = "United States";
    private final String POSTAL_CODE_VAL = "07777";
    private final String COMPANY_ID_VAL = "800000";

    @Before
    public void setUp() throws Exception {
        DefaultBootstrap.bootstrap();
    }

    @Test
    public void shouldMatchAttributes() {
        User user = mock(User.class);
        when(user.getFirstName()).thenReturn(FIRST_NAME_VAL);
        when(user.getSurName()).thenReturn(SUR_NAME_VAL);
        when(user.getPrimaryPhone()).thenReturn(PHONE_VAL);
        when(user.getEmailAddress()).thenReturn(EMAIL_VAL);
        when(user.getCompanyId()).thenReturn(Integer.valueOf(COMPANY_ID_VAL));
        Address address = new Address();
        address.setStreet1(STREET_1_VAL);
        address.setStreet2(STREET_2_VAL);
        address.setCity(CITY_VAL);
        address.setState(STATE_VAL);
        address.setCountry(COUNTRY_VAL);
        address.setZip(POSTAL_CODE_VAL);
        when(user.getAddress()).thenReturn(address);

        InttraPrincipal inttraPrincipal = user;
        Assertion assertion = buildSAMLObject(Assertion.class, Assertion.DEFAULT_ELEMENT_NAME);
        AttributeStatement attributeStatement = buildSAMLObject(AttributeStatement.class, AttributeStatement.DEFAULT_ELEMENT_NAME);
        assertion.getAttributeStatements().add(attributeStatement);
        Customization customization = new Customization();
        customization.setCustomizationType(CustomizationType.ExtendedAttributes);
        extendedAttributeCustomizationHandler = new ExtendedAttributeCustomizationHandler(customization);
        extendedAttributeCustomizationHandler.customizeAssertion(inttraPrincipal, assertion);
        evalResult(assertion);
    }

    private void evalResult(Assertion assertion) {
        List<Attribute> attributes = assertion.getAttributeStatements().get(0).getAttributes();
        String firstName = null;
        String surName = null;
        String phone = null;
        String email = null;
        String street = null;
        String state = null;
        String city = null;
        String country = null;
        String postalCode = null;
        String companyId = null;

        for (Attribute attribute : attributes) {
            if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_FIRST_NAME_STR.equals(attribute.getName())) {
                firstName = getAttributeValue(attribute);
            } else if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_SUR_NAME_STR.equals(attribute.getName())) {
                surName = getAttributeValue(attribute);
            } else if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_PHONE_STR.equals(attribute.getName())) {
                phone = getAttributeValue(attribute);
            } else if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_EMAIL_ADDRESS_STR.equals(attribute.getName())) {
                email = getAttributeValue(attribute);
            } else if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_STREET_ADDRESS_STR.equals(attribute.getName())) {
                street = getAttributeValue(attribute);
            } else if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_STATE_STR.equals(attribute.getName())) {
                state = getAttributeValue(attribute);
            } else if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_CITY_STR.equals(attribute.getName())) {
                city = getAttributeValue(attribute);
            } else if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_COUNTRY_STR.equals(attribute.getName())) {
                country = getAttributeValue(attribute);
            } else if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_POSTAL_CODE_STR.equals(attribute.getName())) {
                postalCode = getAttributeValue(attribute);
            } else if (ExtendedAttributeCustomizationHandler.ATTRIBUTE_COMPANY_ID_STR.equals(attribute.getName())) {
                companyId = getAttributeValue(attribute);
            }
        }

        Assert.assertEquals(FIRST_NAME_VAL, firstName);
        Assert.assertEquals(SUR_NAME_VAL, surName);
        Assert.assertEquals(PHONE_VAL, phone);
        Assert.assertEquals(EMAIL_VAL, email);
        Assert.assertEquals(STREET_1_VAL + ", " + STREET_2_VAL, street);
        Assert.assertEquals(STATE_VAL, state);
        Assert.assertEquals(CITY_VAL, city);
        Assert.assertEquals(COUNTRY_VAL, country);
        Assert.assertEquals(POSTAL_CODE_VAL, postalCode);
        Assert.assertEquals(COMPANY_ID_VAL, companyId);
    }

    private String getAttributeValue(Attribute attribute) {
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
