package com.inttra.mercury.booking.cargoscreen;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.inttra.mercury.booking.cargoscreen.config.BookingCargoScreenApplicationConfig;
import com.inttra.mercury.booking.cargoscreen.processor.CargoScreenProcessorManagedHandler;
import com.inttra.mercury.booking.cargoscreen.processor.Processor;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingCargoScreenApplicationTest {

    @Mock
    private BookingCargoScreenApplicationConfig mockConfig;

    @Mock
    private Environment mockEnvironment;

    @Mock
    private Injector mockInjector;

    @Mock
    private Processor mockProcessor;

    interface LifecycleManager {
        void manage(CargoScreenProcessorManagedHandler handler);
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void testMain() {
        String[] args = {};
        assertDoesNotThrow(() -> BookingCargoScreenApplication.main(args));
    }

    
}