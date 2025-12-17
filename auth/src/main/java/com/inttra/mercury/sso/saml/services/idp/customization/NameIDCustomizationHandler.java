package com.inttra.mercury.sso.saml.services.idp.customization;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.function.Function;

import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.NameID;
import org.opensaml.saml2.core.NameIDType;

/**
 * CustomizationHandler to set the SAML NameID with a configurable format (e.g., Email).
 * The format and value source are provided via Customization parameters.
 */
@Slf4j
public class NameIDCustomizationHandler implements CustomizationHandler {

    private final Customization customization;

        /**
         * Mapping for supported NameID types.
         * - EMAIL: Uses user's email address.
         * - TRANSIENT/PERSISTENT: Not implemented (returns null).
         * - UNSPECIFIED: Uses user's login name as default.
         */
        private final Map<String, Function<User, Object>> nameIdFormatMapping = Map.of(
            NameIDType.EMAIL, user -> user.getEmailAddress(),
            NameIDType.TRANSIENT, user -> null, // Not implemented yet
            NameIDType.PERSISTENT, user -> null, // Not implemented yet
            NameIDType.UNSPECIFIED, user -> user.getLoginName() // Default: login name
        );

    public NameIDCustomizationHandler(Customization customization) {
        if (customization == null) {
            throw new IllegalArgumentException("Customization cannot be null");
        }
        this.customization = customization;
        if (!getCustomizationType().equals(customization.getCustomizationType())) {
            throw new IllegalArgumentException("Invalid customization type: " + customization.getCustomizationType());
        }

        if(this.customization.getParameters() == null || this.customization.getParameters().isEmpty()) {
            throw new IllegalArgumentException("Customization parameters cannot be null or empty for NameID customization");
        }
    }

    @Override
    public void customizeAssertion(InttraPrincipal inttraPrincipal, Assertion assertion) {
        if (assertion == null || inttraPrincipal == null) {
            return;
        }

        log.info("Customizing NameID for InttraPrincipal: {}", inttraPrincipal.getId());

        if (!(inttraPrincipal instanceof User)) {
            log.warn("InttraPrincipal is not of type User. Skipping NameID customization.");
            return;
        }
        User user = (User) inttraPrincipal;
        // Consistent parameter naming: NameIdType
        String nameIdFormat = customization.getCustomizationNamedParameterValue("NameIdType");

        if (Strings.isNullOrEmpty(nameIdFormat)) {
            log.warn("NameIdType parameter is missing. Skipping NameID customization.");
            return;
        }

        Object nameIdValueObj = nameIdFormatMapping.getOrDefault(nameIdFormat, u -> null).apply(user);
        String nameIdValue = nameIdValueObj != null ? nameIdValueObj.toString() : null;

        // NameID is expected to be set before customization. Only update if present.
        if (assertion.getSubject() != null && assertion.getSubject().getNameID() != null) {
            NameID existingNameID = assertion.getSubject().getNameID();
            log.info("Existing NameID found in assertion: Format = {}, Value = {}", existingNameID.getFormat(), existingNameID.getValue());
            if (!Strings.isNullOrEmpty(nameIdValue)) {
                existingNameID.setFormat(nameIdFormat);
                existingNameID.setValue(nameIdValue);
            } else {
                log.warn("NameID value is null or empty for user {} and type {}", user.getUserId(), nameIdFormat);
            }
        } else {
            log.warn("No NameID present in assertion subject. NameID customization skipped.");
        }
    }

    /**
     * Returns the CustomizationType for this handler.
     * Only Email NameIDType is currently supported.
     */
    @Override
    public CustomizationType getCustomizationType() {
        return CustomizationType.NameID;
    }


}