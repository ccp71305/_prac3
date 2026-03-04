package com.inttra.mercury.webbl.email;

import com.inttra.mercury.webbl.config.EmailSenderConfig;
import com.inttra.mercury.webbl.config.WebBLConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link WebBLEmailModule}.
 */
@DisplayName("WebBLEmailModule Unit Tests")
class WebBLEmailModuleTest {

    private WebBLConfig config;
    private EmailSenderConfig emailSenderConfig;

    @BeforeEach
    void setUp() {
        config = mock(WebBLConfig.class);
        emailSenderConfig = mock(EmailSenderConfig.class);
        when(config.getEmailSenderConfig()).thenReturn(emailSenderConfig);
        when(emailSenderConfig.getSourceEmail()).thenReturn("no-reply@test.inttra.com");
    }

    @Test
    @DisplayName("should create module with valid config")
    void shouldCreateModuleWithValidConfig() {
        final WebBLEmailModule module = new WebBLEmailModule(config);
        assertThat(module).isNotNull();
    }

    @Test
    @DisplayName("should provide correct source email")
    void shouldProvideCorrectSourceEmail() {
        final WebBLEmailModule module = new WebBLEmailModule(config);
        final String sourceEmail = module.provideSourceEmail();
        assertThat(sourceEmail).isEqualTo("no-reply@test.inttra.com");
    }

    @Test
    @DisplayName("should delegate to config for source email")
    void shouldDelegateToConfigForSourceEmail() {
        when(emailSenderConfig.getSourceEmail()).thenReturn("custom@domain.com");
        final WebBLEmailModule module = new WebBLEmailModule(config);
        assertThat(module.provideSourceEmail()).isEqualTo("custom@domain.com");
    }
}
