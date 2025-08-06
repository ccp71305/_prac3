package com.inttra.mercury.booking.networkservices.integrationprofile;

import com.inttra.mercury.booking.networkservices.Status;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegrationProfileRequestParamsTest {

    @Test
    void testBuilderAndGetters() {
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .mtfId("MTF123")
                .ediId("EDI456")
                .status(Status.Active)
                .build();

        assertEquals("MTF123", params.getMtfId());
        assertEquals("EDI456", params.getEdiId());
        assertEquals(Status.Active, params.getStatus());
    }

    @Test
    void testIsActiveWhenStatusIsActive() {
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .status(Status.Active)
                .build();

        assertTrue(params.isActive());
    }

    @Test
    void testIsActiveWhenStatusIsNull() {
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .status(null)
                .build();

        assertTrue(params.isActive());
    }

    @Test
    void testIsActiveWhenStatusIsNotActive() {
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
                .status(Status.Inactive)
                .build();

        assertFalse(params.isActive());
    }
}