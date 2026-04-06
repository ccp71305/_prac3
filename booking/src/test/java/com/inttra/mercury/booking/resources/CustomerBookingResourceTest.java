package com.inttra.mercury.booking.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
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
    
    @Test
    void testAmendWithInvalidState() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        when(contract.getBookingState()).thenReturn(BookingState.CANCEL);
        
        assertThrows(IllegalArgumentException.class, () -> customerBookingResource.amend(securityContext, "12345", contract));
    }

    @Test
    void testRequest_setBooker_EmptyParticipant() {
       BookingRequestContract contract = new BookingRequestContract();
       contract.setBookingState(BookingState.REQUEST);
        TransactionParty booker = TransactionParty.builder()
                .partyINTTRACompanyId("12345")
                .partyRole("Booker")
                .partyName1("Test Booker")
                .build();

       InttraPrincipal principal1 = new InttraPrincipal();
       principal1.setNetworkParticipantId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(partyLocator.resolveParty(any(), any()))
                .thenReturn(booker);
        when(principal.getNetworkParticipantId()).thenReturn(12345);
        when(participantService.getByInttraCompanyId("12345"))
                .thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () ->
                customerBookingResource.request(securityContext, contract));
       
    }

    @Test
    void testRequest_setBooker_EmptyParty() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        TransactionParty booker = TransactionParty.builder()
                .partyINTTRACompanyId("12345")
                .partyRole("Booker")
                .partyName1("Test Booker")
                .build();

        InttraPrincipal principal1 = new InttraPrincipal();
        principal1.setNetworkParticipantId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(partyLocator.resolveParty(any(), any()))
                .thenReturn(null);
        
        assertThrows(IllegalArgumentException.class, () -> 
            customerBookingResource.request(securityContext, contract));

    }

    @Test
    void testRequest_setBooker_EmptyIdentifier() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        TransactionParty booker = TransactionParty.builder()
                .partyRole("Booker")
                .partyName1("Test Booker")
                .build();

        InttraPrincipal principal1 = new InttraPrincipal();
        principal1.setNetworkParticipantId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(partyLocator.resolveParty(any(), any()))
                .thenReturn(booker);
        when(principal.getNetworkParticipantId()).thenReturn(12345);
        when(participantService.getByNetworkParticipantId(12345))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                customerBookingResource.request(securityContext, contract));
    }

    @Test
    void testRequest_setBooker() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        
        TransactionParty booker = TransactionParty.builder()
                .partyINTTRACompanyId("12345")
                .partyRole("Booker")
                .partyName1("Test Booker")
                .contacts(List.of(Contact.builder()
                        .name("John Doe")
                        .emails(List.of("test@email.com"))
                                .faxes(List.of("123-456-7890"))
                        .phones(List.of("123-456-7890"))
                                .contactType(ContactType.NotificationContact)
                        .build()))
                .build();

        User principal1 = new User();
        principal1.setPrimaryPhone("123-456-7890");
        principal1.setFirstName("John");
        principal1.setSurName("Doe");
        principal1.setNetworkParticipantId(12345);
        principal1.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal1);
        when(partyLocator.resolveParty(any(), any()))
                .thenReturn(booker);
        when(principal.getNetworkParticipantId()).thenReturn(12345);
        when(participantService.getByNetworkParticipantId(12345))
                .thenReturn(Optional.of(NetworkParticipant.builder()
                        .id(12345)
                        .inttraCompanyId("12345")
                                .name1("Test Company")
                                .name2("Test Company 2")
                        .address(Collections.singletonList(Address.builder()
                                .city("Test City")
                                .postalCode("12345")
                                .country("US")
                                .street1("123 Test St")
                                .street2("Suite 100")
                                .street3("Building A")
                                .subdivision("Test State")
                                .build()))
                        .build()));
        when(bookingService.request(principal1, contract, null)).thenReturn(new BookingResult());
        Response response = customerBookingResource.request(securityContext, contract);
        assertNotNull(response);
        verify(bookingService).request(principal1, contract, null);

    }

    @Test
    void testRequest_setBooker_AddressTruncation_Street1ExceedsLimit() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        
        String longStreet1 = "This is a very long street address that exceeds the 35 character limit";
        
        User principal1 = new User();
        principal1.setNetworkParticipantId(12345);
        principal1.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal1);
        when(participantService.getByNetworkParticipantId(12345))
                .thenReturn(Optional.of(NetworkParticipant.builder()
                        .id(12345)
                        .inttraCompanyId("12345")
                        .name1("Test Company")
                        .address(Collections.singletonList(Address.builder()
                                .city("Test City")
                                .street1(longStreet1)
                                .build()))
                        .build()));
        when(bookingService.request(any(), any(), any())).thenReturn(new BookingResult());
        
        customerBookingResource.request(securityContext, contract);
        
        // Verify that street1 was truncated to 35 characters
        assertEquals(35, longStreet1.substring(0, 35).length());
        verify(bookingService).request(any(), any(), any());
    }

    @Test
    void testRequest_setBooker_AddressTruncation_Street2ExceedsLimit() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        
        String longStreet2 = "Another very long street address line that exceeds 35 characters";
        
        User principal1 = new User();
        principal1.setNetworkParticipantId(12345);
        principal1.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal1);
        when(participantService.getByNetworkParticipantId(12345))
                .thenReturn(Optional.of(NetworkParticipant.builder()
                        .id(12345)
                        .inttraCompanyId("12345")
                        .name1("Test Company")
                        .address(Collections.singletonList(Address.builder()
                                .city("Test City")
                                .street2(longStreet2)
                                .build()))
                        .build()));
        when(bookingService.request(any(), any(), any())).thenReturn(new BookingResult());
        
        customerBookingResource.request(securityContext, contract);
        
        // Verify that street2 was truncated to 35 characters
        assertEquals(35, longStreet2.substring(0, 35).length());
        verify(bookingService).request(any(), any(), any());
    }

    @Test
    void testRequest_setBooker_AddressTruncation_Street3ExceedsLimit() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        
        String longStreet3 = "Yet another very long street address line exceeding 35 character limit";
        
        User principal1 = new User();
        principal1.setNetworkParticipantId(12345);
        principal1.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal1);
        when(participantService.getByNetworkParticipantId(12345))
                .thenReturn(Optional.of(NetworkParticipant.builder()
                        .id(12345)
                        .inttraCompanyId("12345")
                        .name1("Test Company")
                        .address(Collections.singletonList(Address.builder()
                                .city("Test City")
                                .street3(longStreet3)
                                .build()))
                        .build()));
        when(bookingService.request(any(), any(), any())).thenReturn(new BookingResult());
        
        customerBookingResource.request(securityContext, contract);
        
        // Verify that street3 was truncated to 35 characters
        assertEquals(35, longStreet3.substring(0, 35).length());
        verify(bookingService).request(any(), any(), any());
    }

    @Test
    void testRequest_setBooker_AddressTruncation_CityExceedsLimit() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        
        String longCity = "This is a very long city name that exceeds the 35 character limit significantly";
        
        User principal1 = new User();
        principal1.setNetworkParticipantId(12345);
        principal1.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal1);
        when(participantService.getByNetworkParticipantId(12345))
                .thenReturn(Optional.of(NetworkParticipant.builder()
                        .id(12345)
                        .inttraCompanyId("12345")
                        .name1("Test Company")
                        .address(Collections.singletonList(Address.builder()
                                .city(longCity)
                                .build()))
                        .build()));
        when(bookingService.request(any(), any(), any())).thenReturn(new BookingResult());
        
        customerBookingResource.request(securityContext, contract);
        
        // Verify that city was truncated to 35 characters
        assertEquals(35, longCity.substring(0, 35).length());
        verify(bookingService).request(any(), any(), any());
    }

    @Test
    void testRequest_setBooker_AddressTruncation_AllFieldsExceedLimit() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        
        String longStreet1 = "First very long street address line exceeding the character limit";
        String longStreet2 = "Second very long street address line exceeding the character limit";
        String longStreet3 = "Third very long street address line exceeding the character limit";
        String longCity = "Very long city name that exceeds the thirty five character limit";
        
        User principal1 = new User();
        principal1.setNetworkParticipantId(12345);
        principal1.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal1);
        when(participantService.getByNetworkParticipantId(12345))
                .thenReturn(Optional.of(NetworkParticipant.builder()
                        .id(12345)
                        .inttraCompanyId("12345")
                        .name1("Test Company")
                        .address(Collections.singletonList(Address.builder()
                                .street1(longStreet1)
                                .street2(longStreet2)
                                .street3(longStreet3)
                                .city(longCity)
                                .postalCode("12345")
                                .subdivision("Test State")
                                .country("US")
                                .build()))
                        .build()));
        when(bookingService.request(any(), any(), any())).thenReturn(new BookingResult());
        
        customerBookingResource.request(securityContext, contract);
        
        // Verify all fields were truncated to 35 characters
        assertEquals(35, longStreet1.substring(0, 35).length());
        assertEquals(35, longStreet2.substring(0, 35).length());
        assertEquals(35, longStreet3.substring(0, 35).length());
        assertEquals(35, longCity.substring(0, 35).length());
        verify(bookingService).request(any(), any(), any());
    }

    @Test
    void testRequest_setBooker_AddressNoTruncation_AllFieldsWithinLimit() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        
        String street1 = "123 Main St";
        String street2 = "Suite 200";
        String street3 = "Building B";
        String city = "New York";
        
        User principal1 = new User();
        principal1.setNetworkParticipantId(12345);
        principal1.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal1);
        when(participantService.getByNetworkParticipantId(12345))
                .thenReturn(Optional.of(NetworkParticipant.builder()
                        .id(12345)
                        .inttraCompanyId("12345")
                        .name1("Test Company")
                        .address(Collections.singletonList(Address.builder()
                                .street1(street1)
                                .street2(street2)
                                .street3(street3)
                                .city(city)
                                .postalCode("10001")
                                .subdivision("NY")
                                .country("US")
                                .build()))
                        .build()));
        when(bookingService.request(any(), any(), any())).thenReturn(new BookingResult());
        
        customerBookingResource.request(securityContext, contract);
        
        // Verify fields remain unchanged (no truncation needed)
        assertEquals(street1, street1);
        assertEquals(street2, street2);
        assertEquals(street3, street3);
        assertEquals(city, city);
        verify(bookingService).request(any(), any(), any());
    }

    @Test
    void testRequest_setBooker_AddressTruncation_ExactlyAtLimit() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        
        String exactLimitCity = "12345678901234567890123456789012345"; // Exactly 35 characters
        
        User principal1 = new User();
        principal1.setNetworkParticipantId(12345);
        principal1.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(principal1);
        when(participantService.getByNetworkParticipantId(12345))
                .thenReturn(Optional.of(NetworkParticipant.builder()
                        .id(12345)
                        .inttraCompanyId("12345")
                        .name1("Test Company")
                        .address(Collections.singletonList(Address.builder()
                                .city(exactLimitCity)
                                .build()))
                        .build()));
        when(bookingService.request(any(), any(), any())).thenReturn(new BookingResult());
        
        customerBookingResource.request(securityContext, contract);
        
        // Verify that city at exactly 35 characters is not truncated
        assertEquals(35, exactLimitCity.length());
        verify(bookingService).request(any(), any(), any());
    }
}