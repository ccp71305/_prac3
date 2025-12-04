package com.inttra.mercury.sso.saml.services.idp.customization;

import com.inttra.mercury.auth.config.assertion.AssertionAttributeKey;
import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.Attribute;
import org.opensaml.saml2.core.AttributeStatement;

import java.util.Collections;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.Pattern;

public class ExtendedAttributeCustomizationHandler implements CustomizationHandler {
    public static final String ATTRIBUTE_SUFFIX_STR = "Suffix";
    public static final String ATTRIBUTE_FIRST_NAME_STR = "FirstName";
    public static final String ATTRIBUTE_SUR_NAME_STR = "LastName";
    public static final String ATTRIBUTE_PHONE_STR = "Phone";
    public static final String ATTRIBUTE_EMAIL_ADDRESS_STR = "Email";
    public static final String ATTRIBUTE_STREET_ADDRESS_STR = "StreetAddress";
    public static final String ATTRIBUTE_STATE_STR = "State";
    public static final String ATTRIBUTE_CITY_STR = "City";
    public static final String ATTRIBUTE_COUNTRY_STR = "Country";
    public static final String ATTRIBUTE_POSTAL_CODE_STR = "PostalCode";
    private static final String SUFFIX_PARAMETER_NAME = "suffix";
    public static final String ATTRIBUTE_COMPANY_ID_STR = "CompanyId";

    private Customization customization;

    public ExtendedAttributeCustomizationHandler(Customization customization) {
        if (customization == null) {
            throw new IllegalArgumentException("Customization cannot be null ");
        }

        this.customization = customization;
        if (!CustomizationType.ExtendedAttributes.equals(customization.getCustomizationType())) {
            throw new IllegalArgumentException("Invalid customization type: " + customization.getCustomizationType());
        }
    }

    @Override
    public void customizeAssertion(InttraPrincipal inttraPrincipal, Assertion assertion) {
        AttributeStatement attributeStatement = assertion.getAttributeStatements().get(0);

        if (assertion != null) {
            User user = (User) inttraPrincipal;

            Attribute companyIdAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_COMPANY_ID_STR, Attribute.BASIC,
                    Collections.singletonList(user.getCompanyId().toString()));
            attributeStatement.getAttributes().add(companyIdAtt);
            
            Map<AssertionAttributeKey, String> attributeKeyNameMapping = this.customization.getAssertionAttributesKeyNameMapping();
            if (attributeKeyNameMapping != null && !attributeKeyNameMapping.isEmpty()) {
                  for (Map.Entry<AssertionAttributeKey, String> entry : attributeKeyNameMapping.entrySet()) {
                      AssertionAttributeKey attributeKey = entry.getKey();
                      String attributeName = entry.getValue();
                      Object attributeValue = attributeKey.extractValue(user);
                      if (attributeValue != null) {
                          Attribute attribute = SAMLMessageBuilder.buildAttribute(attributeName, Attribute.BASIC,
                                  Collections.singletonList(attributeValue.toString()));
                          attributeStatement.getAttributes().add(attribute);
                      }
                  }  
            }

            String suffix = this.customization.getCustomizationNamedParameterValue(SUFFIX_PARAMETER_NAME);
            Attribute suffixAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_SUFFIX_STR, Attribute.BASIC,
                    Collections.singletonList(suffix));
            attributeStatement.getAttributes().add(suffixAtt);

            Attribute firstNameAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_FIRST_NAME_STR, Attribute.BASIC,
                    Collections.singletonList(user.getFirstName()));
            attributeStatement.getAttributes().add(firstNameAtt);

            Attribute surNameAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_SUR_NAME_STR, Attribute.BASIC,
                    Collections.singletonList(user.getSurName()));
            attributeStatement.getAttributes().add(surNameAtt);

            if (user.getPrimaryPhone() != null) {
                Attribute PrimaryPhoneAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_PHONE_STR, Attribute.BASIC,
                        Collections.singletonList(user.getPrimaryPhone()));
                attributeStatement.getAttributes().add(PrimaryPhoneAtt);
            }
            Attribute EmailAddressAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_EMAIL_ADDRESS_STR, Attribute.BASIC,
                    Collections.singletonList(user.getEmailAddress()));
            attributeStatement.getAttributes().add(EmailAddressAtt);

            if (user.getAddress() != null) {
                StringJoiner streetAddress = new StringJoiner(", ");
                if (user.getAddress().getStreet1() != null) {
                    streetAddress.add(user.getAddress().getStreet1());
                }

                if (user.getAddress().getStreet2() != null) {
                    streetAddress.add(user.getAddress().getStreet2());
                }

                if (user.getAddress().getStreet3() != null) {
                    streetAddress.add(user.getAddress().getStreet3());
                }

                if (streetAddress.toString().length() > 0) {
                    Attribute streetAddressAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_STREET_ADDRESS_STR, Attribute.BASIC,
                            Collections.singletonList(streetAddress.toString()));
                    attributeStatement.getAttributes().add(streetAddressAtt);
                }

                if (user.getAddress().getState() != null) {
                    Attribute stateAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_STATE_STR, Attribute.BASIC,
                            Collections.singletonList(user.getAddress().getState()));
                    attributeStatement.getAttributes().add(stateAtt);
                }

                if (user.getAddress().getCity() != null) {
                    Attribute cityAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_CITY_STR, Attribute.BASIC,
                            Collections.singletonList(user.getAddress().getCity()));
                    attributeStatement.getAttributes().add(cityAtt);
                }

                if (user.getAddress().getCountry() != null) {
                    Attribute countryAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_COUNTRY_STR, Attribute.BASIC,
                            Collections.singletonList(user.getAddress().getCountry()));
                    attributeStatement.getAttributes().add(countryAtt);
                }

                if (user.getAddress().getZip() != null) {
                    Attribute postalCodeAtt = SAMLMessageBuilder.buildAttribute(ATTRIBUTE_POSTAL_CODE_STR, Attribute.BASIC,
                            Collections.singletonList(user.getAddress().getZip()));
                    attributeStatement.getAttributes().add(postalCodeAtt);
                }
            }
        }
    }
}
