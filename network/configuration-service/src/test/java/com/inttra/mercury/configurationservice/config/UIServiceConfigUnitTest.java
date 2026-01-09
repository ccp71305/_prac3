package com.inttra.mercury.configurationservice.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class UIServiceConfigUnitTest {

    private UIServiceConfig uut = new UIServiceConfig();

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void getRumSecretKey_returnsOrDoesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getRumSecretKey();
        });
    }

    @Test
    void setRumSecretKey_coversVoidPath() {
        assertDoesNotThrow(() -> {
            uut.setRumSecretKey("testSecretKey");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "secretKey123"})
    void setRumSecretKey_stringBranch(String val) {
        assertDoesNotThrow(() -> {
            uut.setRumSecretKey(val);
        });
    }

    @Test
    void constructor_noArgs_doesNotThrow() {
        assertDoesNotThrow(() -> {
            UIServiceConfig config = new UIServiceConfig();
            assertNotNull(config);
        });
    }

    @Test
    void constructor_withArgs_doesNotThrow() {
        assertDoesNotThrow(() -> {
            UIServiceConfig config = new UIServiceConfig("testSecret");
            assertNotNull(config);
            assertEquals("testSecret", config.getRumSecretKey());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "key456"})
    void constructor_withArgs_stringBranch(String val) {
        assertDoesNotThrow(() -> {
            UIServiceConfig config = new UIServiceConfig(val);
            assertNotNull(config);
        });
    }

    @Test
    void equals_withSameObject_returnsTrue() {
        UIServiceConfig config = new UIServiceConfig("secret");
        assertTrue(config.equals(config));
    }

    @Test
    void equals_withEqualObject_returnsTrue() {
        UIServiceConfig config1 = new UIServiceConfig("secret");
        UIServiceConfig config2 = new UIServiceConfig("secret");
        assertTrue(config1.equals(config2));
    }

    @Test
    void equals_withDifferentObject_returnsFalse() {
        UIServiceConfig config1 = new UIServiceConfig("secret1");
        UIServiceConfig config2 = new UIServiceConfig("secret2");
        assertFalse(config1.equals(config2));
    }

    @Test
    void equals_withNull_returnsFalse() {
        UIServiceConfig config = new UIServiceConfig("secret");
        assertFalse(config.equals(null));
    }

    @Test
    void hashCode_doesNotThrow() {
        UIServiceConfig config = new UIServiceConfig("secret");
        assertDoesNotThrow(() -> {
            int hash = config.hashCode();
        });
    }

    @Test
    void hashCode_withSameValues_returnsSameHash() {
        UIServiceConfig config1 = new UIServiceConfig("secret");
        UIServiceConfig config2 = new UIServiceConfig("secret");
        assertEquals(config1.hashCode(), config2.hashCode());
    }
}
