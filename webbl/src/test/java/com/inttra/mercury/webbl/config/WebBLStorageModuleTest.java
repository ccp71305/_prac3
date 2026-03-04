package com.inttra.mercury.webbl.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for {@link WebBLStorageModule}.
 */
@DisplayName("WebBLStorageModule Unit Tests")
class WebBLStorageModuleTest {

    @Test
    @DisplayName("should create module with valid config")
    void shouldCreateModuleWithValidConfig() {
        final WebBLStorageModule module = new WebBLStorageModule(mock(WebBLConfig.class));
        assertThat(module).isNotNull();
    }

    @Test
    @DisplayName("should throw when config is null")
    void shouldThrowWhenConfigIsNull() {
        assertThatThrownBy(() -> new WebBLStorageModule(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("config must not be null");
    }
}
