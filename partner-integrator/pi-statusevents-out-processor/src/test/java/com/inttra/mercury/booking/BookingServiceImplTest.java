package com.inttra.mercury.booking;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.TestUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class BookingServiceImplTest {

    @Mock
    private  ServiceDefinition bookingServiceDefinition;

    @Mock
    private  NetworkServiceClient client;

    private BookingService service;

    @Before
    public void setUp() {
        service = new BookingServiceImpl(bookingServiceDefinition, client);
    }

    @Test
    public void testCustomDeserialization() throws Exception {
        when(bookingServiceDefinition.getUri()).thenReturn("https://api-beta.inttra.com/booking");
        when(client.get(anyString(), ArgumentMatchers.any(), eq(String.class))).thenReturn(Optional.of(TestUtil.loadResource(
                "booking_details.json")));
        Optional<Booking> booking = service.getBookingByInttraReference("123");
        assertThat(booking).isNotEmpty();
        assertThat(booking.get().getDetails()).isInstanceOfAny(List.class);
        assertThat(booking.get().getLatestCarrierContract()).isNotNull();
        assertThat(booking.get().getLatestCustomerBookingDetail()).isNotNull();
    }
}