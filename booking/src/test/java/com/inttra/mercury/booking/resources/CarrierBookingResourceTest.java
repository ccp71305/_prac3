package com.inttra.mercury.booking.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineRequest;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.booking.validation.ValidationContext;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CarrierBookingResourceTest {

    private BookingService bookingService;
    private ValidationService validationService;
    private CarrierBookingResource carrierBookingResource;
    private SecurityContext securityContext;
    private InttraPrincipal principal;

    @BeforeEach
    void setUp() {
        bookingService = mock(BookingService.class);
        validationService = mock(ValidationService.class);
        carrierBookingResource = new CarrierBookingResource(bookingService, validationService);
        securityContext = mock(SecurityContext.class);
        principal = mock(InttraPrincipal.class);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
    }

    @Test
    void confirm_success() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        when(bookingService.confirm(principal, contract, null)).thenReturn(new BookingResult());

        Response response = carrierBookingResource.confirm(securityContext, "12345", contract);

        assertNotNull(response);
        verify(bookingService).confirm(principal, contract, null);
    }

    @Test
    void validateConfirm_success() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        when(validationService.validate(principal, contract,null)).thenReturn(mock(ValidationContext.class));

        ValidationContext context = carrierBookingResource.validateConfirm(securityContext, "12345", contract);

        assertNotNull(context);
        verify(validationService).validate(principal, contract,null);
    }


    @Test
    void validateDecline_success() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        when(validationService.validate(principal, contract,null)).thenReturn(mock(ValidationContext.class));

        ValidationContext context = carrierBookingResource.validateDecline(securityContext, "12345", contract);

        assertNotNull(context);
        verify(validationService).validate(principal, contract,null);
    }

    @Test
    void replace_success() {
        DeclineReplaceMessage contract = new DeclineReplaceMessage();
        when(bookingService.replace(principal, contract, null)).thenReturn(new BookingResult());

        Response response = carrierBookingResource.replace(securityContext, "12345", contract);

        assertNotNull(response);
        verify(bookingService).replace(principal, contract, null);
    }

    @Test
    void validateReplace_success() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        when(validationService.validate(principal, contract,null)).thenReturn(mock(ValidationContext.class));

        ValidationContext context = carrierBookingResource.validateReplace(securityContext, "12345", contract);

        assertNotNull(context);
        verify(validationService).validate(principal, contract,null);
    }

    @Test
    void acknowledge_success() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        when(bookingService.pending(principal, contract, null)).thenReturn(new BookingResult());

        Response response = carrierBookingResource.acknowledge(securityContext, "12345", contract);

        assertNotNull(response);
        verify(bookingService).pending(principal, contract, null);
    }

    @Test
    void validateAcknowledge_success() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        when(validationService.validate(principal, contract,null)).thenReturn(mock(ValidationContext.class));

        ValidationContext context = carrierBookingResource.validateAcknowledge(securityContext, "12345", contract);

        assertNotNull(context);
        verify(validationService).validate(principal, contract,null);
    }

    @Test
    void s3Archive_success() {
        when(bookingService.s3Archive(principal, "12345")).thenReturn(Collections.singletonList("Archived"));

        List<String> result = carrierBookingResource.s3Archive(securityContext, "12345");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Archived", result.get(0));
        verify(bookingService).s3Archive(principal, "12345");
    }
}