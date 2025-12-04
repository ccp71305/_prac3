package com.inttra.mercury.auth.config.assertion;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.User;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Enum representing supported SAML attribute keys for type-safe mapping.
 */
public enum AssertionAttributeKey {
    COMPANY_ID(user -> user.getCompanyId()),
    SUFFIX(user -> user.getLoginName()), // Example: replace with actual suffix logic
    FIRST_NAME(user -> user.getFirstName()),
    LAST_NAME(user -> user.getSurName()),
    PHONE(user -> user.getPrimaryPhone()),
    EMAIL(user -> user.getEmailAddress()),
    STREET_ADDRESS(user -> evaluateStreetAddress(user)),
    STATE(user -> user.getAddress() != null ? user.getAddress().getState() : null),
    CITY(user -> user.getAddress() != null ? user.getAddress().getCity() : null),
    COUNTRY(user -> user.getAddress() != null ? user.getAddress().getCountry() : null),
    POSTAL_CODE(user -> user.getAddress() != null ? user.getAddress().getZip() : null);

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
        return List.of(
                user.getAddress().getStreet1(),
                user.getAddress().getStreet2(),
                user.getAddress().getStreet3())
            .stream()
            .filter(s -> !Strings.isNullOrEmpty(s))
            .collect(Collectors.joining(", "));
        }
}
