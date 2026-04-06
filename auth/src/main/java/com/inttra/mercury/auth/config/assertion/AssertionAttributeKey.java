package com.inttra.mercury.auth.config.assertion;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.utils.misc.Constants;


import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Enum representing supported SAML attribute keys for type-safe mapping.
 */
public enum AssertionAttributeKey {
    COMPANY_ID(user -> user.getCompanyId()),
    COMPANY_NAME(user -> user.getCompanyName()),
    USER_ID	(user -> user.getUserId()),
    LOGIN_ID(user -> user.getLoginName()),
    FIRST_NAME(user -> user.getFirstName()),
    LAST_NAME(user -> user.getSurName()),
    FULL_NAME(user -> user.calcFullName()),            
    PHONE(user -> user.getPrimaryPhone()),
    EMAIL(user -> user.getEmailAddress()),
    STREET_ADDRESS(user -> evaluateStreetAddress(user)),
    STATE(user -> user.getAddress() != null ? user.getAddress().getState() : null),
    CITY(user -> user.getAddress() != null ? user.getAddress().getCity() : null),
    COUNTRY(user -> user.getAddress() != null ? user.getAddress().getCountry() : null),
    POSTAL_CODE(user -> user.getAddress() != null ? user.getAddress().getZip() : null),
    WT_ENTERPRISE_CODE(user -> getWtEnterpriseCode(user)),
    SSO_ROLES(user -> getSSORoles(user)),
    GLOBAL_PARENT_COMPANY_ID(user -> getGlobalParentCompanyId(user));

    private final Function<User, Object> valueExtractor;

    AssertionAttributeKey(Function<User, Object> valueExtractor) {
        this.valueExtractor = valueExtractor;
    }

    /**
     * Extracts the value for this attribute from the given User object.
     * @param user the User object
     * @return the extracted value
     */
    public Object extractValue(User user) {
        return valueExtractor.apply(user);
    }

    /**
     * Evaluates and concatenates street1, street2, street3 from the User's Address.
     * @param user the User object
     * @return concatenated street address or null
     */
    private static String evaluateStreetAddress(User user) {
        if (user == null || user.getAddress() == null) {
            return null;
        }
        String street1 = user.getAddress().getStreet1();
        String street2 = user.getAddress().getStreet2();
        String street3 = user.getAddress().getStreet3();
        String result = Stream.of(street1, street2, street3)
            .filter(s -> s != null && !Strings.isNullOrEmpty(s))
            .collect(Collectors.joining(", "));
        return result.isEmpty() ? null : result;
    }


    /**
     * Extracts the WiseTech (WT) Enterprise Code for SAML assertions.
     * <p>
     * This method searches the user's attributes for an entry with attributeTypeCode "WT_ENTERPRISE_CODE".
     * The value is expected to be prefixed with the user's companyId and a dash (e.g., "12345-DHL").
     * If found, the prefix is stripped and only the enterprise code (e.g., "DHL") is returned.
     * <p>
     * Returns null if the user or attributes are missing, or if no valid WT_ENTERPRISE_CODE is found.
     * <p>
     * Used for SAML attribute mapping to ensure the correct enterprise code is asserted for CargoSphere SSO integration.
     *
     * @param user the User object containing attributes
     * @return the extracted WT Enterprise Code (without companyId prefix), or null if not found
     */
    private static String getWtEnterpriseCode(User user) {
        if (user == null || user.getUserAttributes() == null || user.getUserAttributes().isEmpty()) {
            return null;
        }
        String prefix = user.getCompanyId() + "-";
        return user.getUserAttributes().stream()
                .filter(attr -> Constants.WT_ENTERPRISE_CODE_KEY.equalsIgnoreCase(attr.getAttributeTypeCode()))
                .filter(attr -> !Strings.isNullOrEmpty(attr.getValue()) && attr.getValue().startsWith(prefix))
                .map(attr -> attr.getValue().substring(prefix.length()))
                .findFirst()
                .orElse(null);
    }

    private static List<String> getSSORoles(User user) {
        if (user == null || user.getUserAttributes() == null) {
            return null;
        }

        List<String> roles = user.getUserAttributes().stream()
                .filter(Objects::nonNull)
                .filter(attr -> Constants.SSO_ROLES_KEY.equalsIgnoreCase(attr.getAttributeTypeCode()))
                .map(attr -> attr.getValue() == null ? "" : attr.getValue())
                .flatMap(value -> Stream.of(value.split(",")))
                .map(String::trim)
                .filter(value -> !Strings.isNullOrEmpty(value))
                .distinct()
                .collect(Collectors.toList());

        return roles.isEmpty() ? Collections.emptyList() : roles;
    }

    private static String getGlobalParentCompanyId(User user) {
        if (user == null || user.getUserAttributes() == null || user.getUserAttributes().isEmpty()) {
            return null;
        }

        return user.getUserAttributes().stream()
                .filter(Objects::nonNull)
                .filter(attr -> Constants.GLOBAL_PARENT_COMPANY_ID_KEY.equalsIgnoreCase(attr.getAttributeTypeCode()))
                .map(attr -> attr.getValue())
                .filter(value -> !Strings.isNullOrEmpty(value))
                .findFirst()
                .orElse(null);
    }


}
