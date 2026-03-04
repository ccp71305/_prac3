package com.inttra.mercury.webbl.config;

import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for {@link WebBLDynamoModule}.
 */
@DisplayName("WebBLDynamoModule Unit Tests")
class WebBLDynamoModuleTest {

    private final WebBLConfig config = mock(WebBLConfig.class);
    private final Environment environment = mock(Environment.class);

    @Test
    @DisplayName("should create module with valid config and environment")
    void shouldCreateModuleWithValidArgs() {
        final WebBLDynamoModule module = new WebBLDynamoModule(config, environment);
        assertThat(module).isNotNull();
    }

    @Test
    @DisplayName("should throw when config is null")
    void shouldThrowWhenConfigIsNull() {
        assertThatThrownBy(() -> new WebBLDynamoModule(null, environment))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("config must not be null");
    }

    @Test
    @DisplayName("should throw when environment is null")
    void shouldThrowWhenEnvironmentIsNull() {
        assertThatThrownBy(() -> new WebBLDynamoModule(config, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("environment must not be null");
    }
}
