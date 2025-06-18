package com.inttra.mercury.booking.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingResourceUtilTest {

    @Test
    void testCalcDefaultChannel_User() {
        User user = mock(User.class);
        assertEquals(Channel.WEB, BookingResourceUtil.calcDefaultChannel(user));
    }

    @Test
    void testCalcDefaultChannel_NonUser() {
        InttraPrincipal principal = mock(InttraPrincipal.class);
        assertEquals(Channel.API, BookingResourceUtil.calcDefaultChannel(principal));
    }

    @Test
    void testCalcResponse_Applied() {
        BookingResult result = mock(BookingResult.class);
        when(result.getDisposition()).thenReturn(BookingDisposition.APPLIED);
        Response response = BookingResourceUtil.calcResponse(result);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(result, response.getEntity());
    }

    @Test
    void testCalcResponse_AppliedWithWarnings() {
        BookingResult result = mock(BookingResult.class);
        when(result.getDisposition()).thenReturn(BookingDisposition.APPLIED_WITH_WARNINGS);
        Response response = BookingResourceUtil.calcResponse(result);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(result, response.getEntity());
    }

    @Test
    void testCalcResponse_Ignored() {
        BookingResult result = mock(BookingResult.class);
        when(result.getDisposition()).thenReturn(BookingDisposition.IGNORED);
        Response response = BookingResourceUtil.calcResponse(result);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(result, response.getEntity());
    }

    @Test
    void testCalcResponse_Rejected() {
        BookingResult result = mock(BookingResult.class);
        when(result.getDisposition()).thenReturn(BookingDisposition.REJECTED);
        Response response = BookingResourceUtil.calcResponse(result);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertEquals(result, response.getEntity());
    }

    @Test
    void testCalcResponse_Deleted() {
        Booking booking = mock(Booking.class);
        when(booking.getInttraReferenceNumber()).thenReturn("REF123");
        BookingResult result = mock(BookingResult.class);
        when(result.getDisposition()).thenReturn(BookingDisposition.DELETED);
        when(result.getBooking()).thenReturn(booking);

        Response response = BookingResourceUtil.calcResponse(result);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Successfully deleted booking. InttraRef: REF123"));
    }

    @Test
    void testSetCreationDate_ValidDate() {
        Contract contract = mock(Contract.class);
        Date date = mock(Date.class);
        when(contract.getCreationDate()).thenReturn(date);
        when(date.getDateValue()).thenReturn("202401011200");
        // DateFormat.CCYYMMDDHHMM.toString() returns "yyyyMMddHHmm"
        doNothing().when(contract).setCreationDate(any(Date.class));

        BookingResourceUtil.setCreationDate(contract);

        verify(contract).setCreationDate(any(Date.class));
    }

    @Test
    void testSetCreationDate_InvalidDate() {
        Contract contract = mock(Contract.class);
        Date date = mock(Date.class);
        when(contract.getCreationDate()).thenReturn(date);
        when(date.getDateValue()).thenReturn("invalid-date");
        doNothing().when(contract).setCreationDate(any(Date.class));

        BookingResourceUtil.setCreationDate(contract);

        verify(contract).setCreationDate(any(Date.class));
    }
}