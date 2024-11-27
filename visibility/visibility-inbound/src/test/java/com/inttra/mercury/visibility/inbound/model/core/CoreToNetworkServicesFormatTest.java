package com.inttra.mercury.visibility.inbound.model.core;


import org.junit.jupiter.api.Test;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CoreToNetworkServicesFormatTest {

    @Test
    public void invalidValueTest() {
        assertThrows(IllegalArgumentException.class, () -> CoreToNetworkServicesFormat.getNetworkServicesFormatIdByCoreFormatCode("bad"));
    }

    @Test
    public void nullValueTest() {
        assertThrows(IllegalArgumentException.class, ()-> CoreToNetworkServicesFormat.getNetworkServicesFormatIdByCoreFormatCode(null));
    }

    @Test
    public void nvalidValueTest() {
        Integer formatId = CoreToNetworkServicesFormat.getNetworkServicesFormatIdByCoreFormatCode("_STATUS_XML_OUT_DESC");
        assertEquals(53, (int) formatId);
    }
}
