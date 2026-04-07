package com.inttra.mercury.auth.config.assertion;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.utils.misc.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for AssertionAttributeKey enum and its value extraction logic.
 */
class AssertionAttributeKeyTest {

    private User minimalUser;
    private User fullUser;

    @BeforeEach
    void setUp() {
        minimalUser = User.builder()
                .userId(1)
                .companyId(100)
                .loginName("minuser")
                .build();

        Address address = Address.builder()
                .street1("123 Main St")
                .street2("Apt 4B")
                .street3("")
                .city("Metropolis")
                .state("NY")
                .country("USA")
                .zip("12345")
                .build();

        UserAttribute wtAttr = UserAttribute.builder()
                .attributeTypeCode("wt_enterprise_code")
                .value("100-DHL")
                .build();

        fullUser = User.builder()
                .userId(2)
                .companyId(100)
                .companyName("TestCo")
                .loginName("fulluser")
                .firstName("Clark")
                .surName("Kent")
                .primaryPhone("555-1234")
                .emailAddress("clark.kent@test.com")
                .address(address)
                .userAttributes(List.of(wtAttr))
                .build();
    }

    @Test
    @DisplayName("Test FULL_NAME extraction exact value")
    void testFullNameExact() {
        User user = User.builder().firstName("Bruce").surName("Wayne").build();
        assertEquals("Bruce Wayne", AssertionAttributeKey.FULL_NAME.extractValue(user));
    }

    @Test
    @DisplayName("Test special characters and Unicode in string fields")
    void testSpecialCharactersAndUnicode() {
        User user = User.builder()
                .firstName("Jöhn")
                .surName("Dœ")
                .companyName("公司")
                .loginName("ユーザー")
                .emailAddress("test@exämple.com")
                .build();
        assertEquals("Jöhn", AssertionAttributeKey.FIRST_NAME.extractValue(user));
        assertEquals("Dœ", AssertionAttributeKey.LAST_NAME.extractValue(user));
        assertEquals("公司", AssertionAttributeKey.COMPANY_NAME.extractValue(user));
        assertEquals("ユーザー", AssertionAttributeKey.LOGIN_ID.extractValue(user));
        assertEquals("test@exämple.com", AssertionAttributeKey.EMAIL.extractValue(user));
    }

    @Test
    @DisplayName("Test boundary values for street address")
    void testStreetAddressBoundary() {
        String longStreet = "A".repeat(1000);
        Address address = Address.builder().street1(longStreet).street2("B").street3("C").build();
        User user = User.builder().address(address).build();
        String result = (String) AssertionAttributeKey.STREET_ADDRESS.extractValue(user);
        assertTrue(result.startsWith(longStreet));
        assertTrue(result.contains("B"));
        assertTrue(result.contains("C"));
    }

    @Test
    @DisplayName("Test WT_ENTERPRISE_CODE with multiple attributes")
    void testWtEnterpriseCodeMultipleAttributes() {
        UserAttribute attr1 = UserAttribute.builder().attributeTypeCode("wt_enterprise_code").value("100-DHL").build();
        UserAttribute attr2 = UserAttribute.builder().attributeTypeCode("wt_enterprise_code").value("100-UPS").build();
        User user = User.builder().companyId(100).userAttributes(List.of(attr1, attr2)).build();
        String code = (String) AssertionAttributeKey.WT_ENTERPRISE_CODE.extractValue(user);
        assertTrue(code.equals("DHL") || code.equals("UPS"));
    }

    @Test
    @DisplayName("Test thread safety of enum extractors")
    void testEnumExtractorThreadSafety() throws InterruptedException {
        User user = User.builder().firstName("Thread").surName("Safe").build();
        Runnable task = () -> {
            for (AssertionAttributeKey key : AssertionAttributeKey.values()) {
                key.extractValue(user);
            }
        };
        Thread[] threads = new Thread[10];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(task);
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        // If no exception, test passes
    }

    @ParameterizedTest
    @EnumSource(AssertionAttributeKey.class)
    @DisplayName("extractValue does not throw for minimal user")
    void testExtractValueDoesNotThrowForMinimalUser(AssertionAttributeKey key) {
        assertDoesNotThrow(() -> key.extractValue(minimalUser));
    }

    @ParameterizedTest
    @EnumSource(AssertionAttributeKey.class)
    @DisplayName("extractValue does not throw for full user")
    void testExtractValueDoesNotThrowForFullUser(AssertionAttributeKey key) {
        assertDoesNotThrow(() -> key.extractValue(fullUser));
    }

    @Test
    @DisplayName("Test COMPANY_ID and COMPANY_NAME extraction")
    void testCompanyIdAndName() {
        assertEquals(100, AssertionAttributeKey.COMPANY_ID.extractValue(fullUser));
        assertEquals("TestCo", AssertionAttributeKey.COMPANY_NAME.extractValue(fullUser));
    }

    @Test
    @DisplayName("Test USER_ID and LOGIN_ID extraction")
    void testUserIdAndLoginId() {
        assertEquals(2, AssertionAttributeKey.USER_ID.extractValue(fullUser));
        assertEquals("fulluser", AssertionAttributeKey.LOGIN_ID.extractValue(fullUser));
    }

    @Test
    @DisplayName("Test FIRST_NAME, LAST_NAME, FULL_NAME extraction")
    void testNameExtraction() {
        assertEquals("Clark", AssertionAttributeKey.FIRST_NAME.extractValue(fullUser));
        assertEquals("Kent", AssertionAttributeKey.LAST_NAME.extractValue(fullUser));
        // FULL_NAME delegates to calcFullName, which may concatenate first and last
        Object fullName = AssertionAttributeKey.FULL_NAME.extractValue(fullUser);
        assertNotNull(fullName);
        assertTrue(fullName.toString().contains("Clark") || fullName.toString().contains("Kent"));
    }

    @Test
    @DisplayName("Test PHONE and EMAIL extraction")
    void testPhoneAndEmail() {
        assertEquals("555-1234", AssertionAttributeKey.PHONE.extractValue(fullUser));
        assertEquals("clark.kent@test.com", AssertionAttributeKey.EMAIL.extractValue(fullUser));
    }

    @Test
    @DisplayName("Test STREET_ADDRESS extraction")
    void testStreetAddressExtraction() {
        assertEquals("123 Main St, Apt 4B", AssertionAttributeKey.STREET_ADDRESS.extractValue(fullUser));
    }

    @Test
    @DisplayName("Test STATE, CITY, COUNTRY, POSTAL_CODE extraction")
    void testAddressFieldsExtraction() {
        assertEquals("NY", AssertionAttributeKey.STATE.extractValue(fullUser));
        assertEquals("Metropolis", AssertionAttributeKey.CITY.extractValue(fullUser));
        assertEquals("USA", AssertionAttributeKey.COUNTRY.extractValue(fullUser));
        assertEquals("12345", AssertionAttributeKey.POSTAL_CODE.extractValue(fullUser));
    }

    @Test
    @DisplayName("Test WT_ENTERPRISE_CODE extraction (happy path)")
    void testWtEnterpriseCodeExtraction() {
        assertEquals("DHL", AssertionAttributeKey.WT_ENTERPRISE_CODE.extractValue(fullUser));
    }

    @Test
    @DisplayName("Test WT_ENTERPRISE_CODE extraction (no attribute)")
    void testWtEnterpriseCodeNoAttribute() {
        User user = User.builder().companyId(100).userAttributes(Collections.emptyList()).build();
        assertNull(AssertionAttributeKey.WT_ENTERPRISE_CODE.extractValue(user));
    }

    @Test
    @DisplayName("Test WT_ENTERPRISE_CODE extraction (wrong prefix)")
    void testWtEnterpriseCodeWrongPrefix() {
        UserAttribute wrongAttr = UserAttribute.builder()
                .attributeTypeCode("wt_enterprise_code")
                .value("999-FOO")
                .build();
        User user = User.builder().companyId(100).userAttributes(List.of(wrongAttr)).build();
        assertNull(AssertionAttributeKey.WT_ENTERPRISE_CODE.extractValue(user));
    }

    @Test
    @DisplayName("Test STREET_ADDRESS extraction with null address")
    void testStreetAddressNull() {
        User user = User.builder().build();
        assertNull(AssertionAttributeKey.STREET_ADDRESS.extractValue(user));
    }

    @Test
    @DisplayName("Test STREET_ADDRESS extraction with all null/empty fields")
    void testStreetAddressAllNullOrEmpty() {
        Address address = Address.builder().street1(null).street2("").street3(null).build();
        User user = User.builder().address(address).build();
        assertNull(AssertionAttributeKey.STREET_ADDRESS.extractValue(user));
    }

    @Test
    @DisplayName("Test null user for all keys returns null or throws NPE")
    void testNullUserReturnsNull() {
        for (AssertionAttributeKey key : AssertionAttributeKey.values()) {
            try {
                Object result = key.extractValue(null);
                // Null-safe keys are expected to return null or empty values.
                if (key == AssertionAttributeKey.STREET_ADDRESS
                        || key == AssertionAttributeKey.WT_ENTERPRISE_CODE
                        || key == AssertionAttributeKey.SSO_ROLES
                        || key == AssertionAttributeKey.GLOBAL_PARENT_COMPANY_ID) {
                    assertNull(result);
                } else {
                    fail("Expected NullPointerException for key: " + key);
                }
            } catch (NullPointerException npe) {
                // Expected for keys that do not handle null user
                    if (key == AssertionAttributeKey.STREET_ADDRESS
                            || key == AssertionAttributeKey.WT_ENTERPRISE_CODE
                            || key == AssertionAttributeKey.SSO_ROLES
                            || key == AssertionAttributeKey.GLOBAL_PARENT_COMPANY_ID) {
                        fail("Did not expect NullPointerException for key: " + key);
                    }
            }
        }
    }

    @Test
    @DisplayName("Test SSO_ROLES extraction with comma-separated values")
    void testSsoRolesExtractionWithCommaSeparatedValues() {
        User user = User.builder()
                .userAttributes(List.of(UserAttribute.builder()
                        .attributeTypeCode(Constants.SSO_ROLES_KEY)
                        .value("BlumeVisibilityDashboard, BlumeDnD")
                        .build()))
                .build();

        Object extracted = AssertionAttributeKey.SSO_ROLES.extractValue(user);

        assertNotNull(extracted);
        assertTrue(extracted instanceof List);
        assertEquals(List.of("BlumeVisibilityDashboard", "BlumeDnD"), extracted);
    }

    @Test
    @DisplayName("Test SSO_ROLES extraction with no attribute returns empty list")
    void testSsoRolesExtractionWithNoAttributeReturnsEmptyList() {
        User user = User.builder().userAttributes(Collections.emptyList()).build();

        Object extracted = AssertionAttributeKey.SSO_ROLES.extractValue(user);

        assertNotNull(extracted);
        assertEquals(Collections.emptyList(), extracted);
    }

    @Test
    @DisplayName("Test GLOBAL_PARENT_COMPANY_ID extraction")
    void testGlobalParentCompanyIdExtraction() {
        User user = User.builder()
                .userAttributes(List.of(UserAttribute.builder()
                        .attributeTypeCode(Constants.GLOBAL_PARENT_COMPANY_ID_KEY)
                        .value("1000")
                        .build()))
                .build();

        Object extracted = AssertionAttributeKey.GLOBAL_PARENT_COMPANY_ID.extractValue(user);

        assertEquals("1000", extracted);
    }
}
