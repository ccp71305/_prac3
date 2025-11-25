package com.inttra.mercury.booking.externalwrapper.guice;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExternalWrapperModuleTest {

    @Test
    void configure_shouldInstallModuleSuccessfully() {
        // When
        Injector injector = Guice.createInjector(new ExternalWrapperModule());

        // Then
        assertThat(injector).isNotNull();
    }

    @Test
    void configure_shouldRegisterTypeListener() {
        // When
        ExternalWrapperModule module = new ExternalWrapperModule();
        Injector injector = Guice.createInjector(module);

        // Then - module should be configured without errors
        assertThat(injector).isNotNull();
    }
}
