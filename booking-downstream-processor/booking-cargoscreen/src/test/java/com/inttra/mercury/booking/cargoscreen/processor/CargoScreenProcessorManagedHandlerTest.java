package com.inttra.mercury.booking.cargoscreen.processor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class CargoScreenProcessorManagedHandlerTest {
    @Mock
    CargoScreenEventProcessor cargoScreenEventProcessor;

    @Test
    public void start() throws Exception {
        CargoScreenProcessorManagedHandler cargoScreenEventProcessorManagedHandler = new CargoScreenProcessorManagedHandler(cargoScreenEventProcessor);
        cargoScreenEventProcessorManagedHandler.start();
        try {
            Thread.sleep(100);
        } catch(Exception e) {
            //do nothing
        }
        verify(cargoScreenEventProcessor, times(1)).start();
        cargoScreenEventProcessorManagedHandler.stop();
    }

    @Test
    public void stop() throws Exception {
        CargoScreenProcessorManagedHandler cargoScreenEventProcessorManagedHandler = new CargoScreenProcessorManagedHandler(cargoScreenEventProcessor);
        cargoScreenEventProcessorManagedHandler.start();
        try {
            Thread.sleep(100);
        } catch(Exception e) {
            //do nothing
        }
        cargoScreenEventProcessorManagedHandler.stop();
        verify(cargoScreenEventProcessor, times(1)).start();
        verify(cargoScreenEventProcessor, times(1)).stop();
    }
}