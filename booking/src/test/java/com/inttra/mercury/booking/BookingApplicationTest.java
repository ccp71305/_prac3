package com.inttra.mercury.booking;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.resources.BookingExceptionMapper;
import jakarta.ws.rs.core.Response;
import org.eclipse.jetty.http.HttpStatus;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class BookingApplicationTest {

    @Test
    void getExceptionMappers_returnsNonEmptyList() {
        List<?> exceptionMappers = BookingApplication.getExceptionMappers();
        assertNotNull(exceptionMappers);
        assertFalse(exceptionMappers.isEmpty());
    }

   

    @Test
    void newServer_createsServerSuccessfully() {
        InttraServer<BookingConfig> server = BookingApplication.newServer();
        assertNotNull(server);
    }

    
}