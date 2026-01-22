package com.inttra.mercury.messageregister.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class ConfigurationUnitTest {

    private com.inttra.mercury.messageRegister.config.Configuration uut = new com.inttra.mercury.messageRegister.config.Configuration();

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void getDynamoDbConfig_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getDynamoDbConfig();
        });
    }

    @Test
    void setDynamoDbConfig_doesNotThrow() {
        assertDoesNotThrow(() -> {
            uut.setDynamoDbConfig(null);
        });
    }

    @Test
    void getEndpointUrl_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getEndpointUrl();
        });
    }

    @Test
    void setEndpointUrl_doesNotThrow() {
        assertDoesNotThrow(() -> {
            uut.setEndpointUrl("");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void setEndpointUrl_stringBranch(String val) {
        assertDoesNotThrow(() -> {
            uut.setEndpointUrl(val);
        });
    }

    @Test
    void getRegion_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getRegion();
        });
    }

    @Test
    void setRegion_doesNotThrow() {
        assertDoesNotThrow(() -> {
            uut.setRegion("");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void setRegion_stringBranch(String val) {
        assertDoesNotThrow(() -> {
            uut.setRegion(val);
        });
    }

    @Test
    void getService_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getService();
        });
    }

    @Test
    void setService_doesNotThrow() {
        assertDoesNotThrow(() -> {
            uut.setService("");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void setService_stringBranch(String val) {
        assertDoesNotThrow(() -> {
            uut.setService(val);
        });
    }

    @Test
    void getUsername_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getUsername();
        });
    }

    @Test
    void setUsername_doesNotThrow() {
        assertDoesNotThrow(() -> {
            uut.setUsername("");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void setUsername_stringBranch(String val) {
        assertDoesNotThrow(() -> {
            uut.setUsername(val);
        });
    }

    @Test
    void getPassword_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getPassword();
        });
    }

    @Test
    void setPassword_doesNotThrow() {
        assertDoesNotThrow(() -> {
            uut.setPassword("");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void setPassword_stringBranch(String val) {
        assertDoesNotThrow(() -> {
            uut.setPassword(val);
        });
    }

    @Test
    void getReadTimeoutMillis_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getReadTimeoutMillis();
        });
    }

    @Test
    void setReadTimeoutMillis_doesNotThrow() {
        assertDoesNotThrow(() -> {
            uut.setReadTimeoutMillis(0);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void setReadTimeoutMillis_intBranch(int val) {
        assertDoesNotThrow(() -> {
            uut.setReadTimeoutMillis(val);
        });
    }

    @Test
    void getConnTimeoutMillis_doesNotThrow() {
        assertDoesNotThrow(() -> {
            var result = uut.getConnTimeoutMillis();
        });
    }

    @Test
    void setConnTimeoutMillis_doesNotThrow() {
        assertDoesNotThrow(() -> {
            uut.setConnTimeoutMillis(0);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void setConnTimeoutMillis_intBranch(int val) {
        assertDoesNotThrow(() -> {
            uut.setConnTimeoutMillis(val);
        });
    }
}
