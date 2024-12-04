package com.inttra.mercury.visibility.common.networkservices.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NetworkServicesExceptionTest {

    @Test
    void testNetworkServicesException() {
        NetworkServicesException networkServicesException = new NetworkServicesException("Exception 1");
        assertEquals("Exception 1", networkServicesException.getMessage());
        networkServicesException = new NetworkServicesException("Exception 2", new Throwable());
        assertEquals("Exception 2", networkServicesException.getMessage());
        networkServicesException = new NetworkServicesException( new Throwable("Exception 3"));
        assertEquals("java.lang.Throwable: Exception 3", networkServicesException.getMessage());
    }

}