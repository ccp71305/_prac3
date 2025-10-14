package com.inttra.mercury.eblproviders.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class CarrierEblProviderTest {

    @Test
    void builderAndGetters_work() {
        CarrierEblProvider c = CarrierEblProvider.builder()
                .carrierScac("ABCD")
                .eblProviders(Arrays.asList("WaveBL", "IQAX"))
                .eblProviderCodes(Arrays.asList("WL", "IQ"))
                .build();

        assertEquals("ABCD", c.getCarrierScac());
        assertNotNull(c.getEblProviders());
        assertEquals(2, c.getEblProviders().size());
        assertTrue(c.getEblProviders().contains("WaveBL"));
        assertEquals(2, c.getEblProviderCodes().size());
    }
}
