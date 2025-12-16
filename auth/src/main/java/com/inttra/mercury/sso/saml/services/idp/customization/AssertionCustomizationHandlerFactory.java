package com.inttra.mercury.sso.saml.services.idp.customization;

import com.inttra.mercury.auth.config.assertion.Customization;

/**
 * Factory for creating CustomizationHandler instances based on Customization type.
 */
public final class AssertionCustomizationHandlerFactory {
    private AssertionCustomizationHandlerFactory() {
        // Prevent instantiation
    }

    /**
     * Returns the appropriate CustomizationHandler for the given Customization.
     *
     * @param customization the customization config
     * @return CustomizationHandler instance
     * @throws IllegalArgumentException if customization type is invalid
     */
    public static CustomizationHandler getHandler(Customization customization) {
        switch (customization.getCustomizationType()) {
            case AppendIDPNameAsSuffix:
                return new AppendIdpNameCustomizationHandler(customization);
            case ExtendedAttributes:
                return new ExtendedAttributeCustomizationHandler(customization);
            case NameID:
                return new NameIDCustomizationHandler(customization);
            default:
                throw new IllegalArgumentException("Invalid Customization type: " + customization.getCustomizationType());
        }
    }
}
