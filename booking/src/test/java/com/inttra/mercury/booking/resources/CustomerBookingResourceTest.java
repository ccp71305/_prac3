package com.inttra.mercury.booking.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelRequest;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomerBookingResourceTest {

    private BookingService bookingService;
    private ValidationService validationService;
    private PartyLocator partyLocator;
    private CustomerBookingResource customerBookingResource;
    private SecurityContext securityContext;
    private InttraPrincipal principal;
    NetworkParticipantService participantService;

    @BeforeEach
    void setUp() {
        bookingService = mock(BookingService.class);
        validationService = mock(ValidationService.class);
        partyLocator = mock(PartyLocator.class);
        participantService = mock(NetworkParticipantService.class); // Mock participantService
        customerBookingResource = new CustomerBookingResource(bookingService, validationService, participantService, partyLocator);
        securityContext = mock(SecurityContext.class);
        principal = mock(InttraPrincipal.class);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
    }

    @Test
    void getBooking_returnsBookingDetails() {
        Booking booking = new Booking();
        BookingDetail detail = new BookingDetail();
        booking.setDetails(Collections.singletonList(detail));
        when(bookingService.getBooking(principal, "12345")).thenReturn(booking);

        List<BookingDetail> result = customerBookingResource.getBooking(securityContext, "12345");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(detail, result.get(0));
        verify(bookingService).getBooking(principal, "12345");
    }

    @Test
    void getBooking_throwsNotFoundException() {
        when(bookingService.getBooking(principal, "12345")).thenReturn(null);

        assertThrows(NotFoundException.class, () -> customerBookingResource.getBooking(securityContext, "12345"));
    }

    @Test
    void request_createsBooking() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        when(contract.getChannel()).thenReturn(null);
        when(bookingService.request(principal, contract, null)).thenReturn(new BookingResult());
        when(participantService.getByNetworkParticipantId(anyInt())).
                thenReturn(Optional.of(NetworkParticipant.builder()
                                .address(Collections.singletonList(Address.builder().city("Test City")
                                                .postalCode("12345")
                                                .country("US")
                                                .street1("123 Test St")
                                                .street2("Suite 100")
                                                .street3("Building A")
                                                .subdivision("Test State")
                                        .build()))
                        .id(123)
                        .inttraCompanyId("12345")
                        .build()));
        Response response = customerBookingResource.request(securityContext, contract);

        assertNotNull(response);
        verify(bookingService).request(principal, contract, null);
    }

    @Test
    void amend_updatesBooking() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        when(contract.getBookingState()).thenReturn(BookingState.AMEND);
        when(bookingService.amend(principal, contract, null)).thenReturn(new BookingResult());

        Response response = customerBookingResource.amend(securityContext, "12345", contract);

        assertNotNull(response);
        verify(bookingService).amend(principal, contract, null);
    }


    @Test
    void delete_removesBooking() throws DBRecordNotFoundException {
        when(bookingService.delete("12345")).thenReturn(new BookingResult());

        Response response = customerBookingResource.delete(securityContext, "12345");

        assertNotNull(response);
        verify(bookingService).delete("12345");
    }

    @Test
    void delete_throwsNotFoundExceptionWhenBookingNotFound() throws DBRecordNotFoundException {
        doThrow(new DBRecordNotFoundException("Not found")).when(bookingService).delete("12345");

        assertThrows(NotFoundException.class, () -> customerBookingResource.delete(securityContext, "12345"));
    }
}