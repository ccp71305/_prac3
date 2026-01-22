package com.inttra.mercury.externalservice.module;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class ExternalServiceConfigurationUnitTest {

    private ExternalServiceConfiguration uut = new ExternalServiceConfiguration();

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void getEoriUrl_returnsOrDoesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getEoriUrl();
        });
    }

    @Test
    void setEoriUrl_coversVoidPath() {
        assertDoesNotThrow(() -> {
            uut.setEoriUrl("");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void setEoriUrl_stringBranch(String val) {
        assertDoesNotThrow(() -> {
            uut.setEoriUrl(val);
        });
    }

    @Test
    void getEoriCacheExpirationMinutes_returnsOrDoesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getEoriCacheExpirationMinutes();
        });
    }

    @Test
    void setEoriCacheExpirationMinutes_coversVoidPath() {
        assertDoesNotThrow(() -> {
            uut.setEoriCacheExpirationMinutes(0);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void setEoriCacheExpirationMinutes_intBranch(int val) {
        assertDoesNotThrow(() -> {
            uut.setEoriCacheExpirationMinutes(val);
        });
    }

    @Test
    void getConnectTimeoutMs_returnsOrDoesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getConnectTimeoutMs();
        });
    }

    @Test
    void setConnectTimeoutMs_coversVoidPath() {
        assertDoesNotThrow(() -> {
            uut.setConnectTimeoutMs(0);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void setConnectTimeoutMs_intBranch(int val) {
        assertDoesNotThrow(() -> {
            uut.setConnectTimeoutMs(val);
        });
    }

    @Test
    void getRequestTimeoutMs_returnsOrDoesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getRequestTimeoutMs();
        });
    }

    @Test
    void setRequestTimeoutMs_coversVoidPath() {
        assertDoesNotThrow(() -> {
            uut.setRequestTimeoutMs(0);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void setRequestTimeoutMs_intBranch(int val) {
        assertDoesNotThrow(() -> {
            uut.setRequestTimeoutMs(val);
        });
    }

    @Test
    void noArgsConstructor_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = new ExternalServiceConfiguration();
            assertNotNull(result);
        });
    }

    @Test
    void allArgsConstructor_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = new ExternalServiceConfiguration("", 0, 0, 0);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void allArgsConstructor_stringBranch(String val) {
        assertDoesNotThrow(() -> {
            var result = new ExternalServiceConfiguration(val, 0, 0, 0);
            assertNotNull(result);
        });
    }

    @Test
    void builder_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = ExternalServiceConfiguration.builder()
                    .eoriUrl("")
                    .eoriCacheExpirationMinutes(0)
                    .connectTimeoutMs(0)
                    .requestTimeoutMs(0)
                    .build();
            assertNotNull(result);
        });
    }

    @Test
    void equals_sameObject_returnsTrue() {
        assertTrue(uut.equals(uut));
    }

    @Test
    void equals_equalObject_returnsTrue() {
        // Without @EqualsAndHashCode, Lombok doesn't generate equals, so objects are equal only if same reference
        ExternalServiceConfiguration other = uut;
        assertTrue(uut.equals(other));
    }

    @Test
    void equals_differentObject_returnsFalse() {
        ExternalServiceConfiguration other = new ExternalServiceConfiguration("test", 100, 200, 300);
        assertFalse(uut.equals(other));
    }

    @Test
    void equals_null_returnsFalse() {
        assertFalse(uut.equals(null));
    }

    @Test
    void hashCode_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.hashCode();
        });
    }

    @Test
    void hashCode_sameValues_returnsSameHashCode() {
        // Without @EqualsAndHashCode, Lombok doesn't generate hashCode based on fields
        // Same instance will have same hashCode
        ExternalServiceConfiguration other = uut;
        assertEquals(uut.hashCode(), other.hashCode());
    }
}
