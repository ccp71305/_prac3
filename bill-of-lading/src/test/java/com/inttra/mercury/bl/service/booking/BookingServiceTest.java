package com.inttra.mercury.bl.service.booking;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.bl.service.booking.model.BookingDetail;
import com.inttra.mercury.bl.service.booking.model.BookingForBillOfLading;
import com.inttra.mercury.bl.service.booking.model.BookingState;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import jakarta.ws.rs.core.GenericType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class BookingServiceTest {

    @Mock
    private ServiceDefinition serviceDefinition;

    @Mock
    private ServiceClient client;

    @InjectMocks
    private BookingService bookingService;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(serviceDefinition.getUri()).thenReturn("http://mockservice.com");
    }

    @Test
    public void testGetBooking4BillOfLading_Success() throws IOException {
        List<BookingDetail> bookingDetailList = ResourceHelper.getJsonResource("booking/booking4bl.json", new TypeReference<List<BookingDetail>>() {});
        when(client.get(anyString(), any(), any(GenericType.class))).thenReturn(Optional.of(bookingDetailList));
        Optional<BookingForBillOfLading> result = bookingService.getBooking4BillOfLading("CARRIER", "BL123", BookingState.CONFIRM);
        assertTrue(result.isPresent());
        System.out.println(JsonSupport.toJsonString(result.get()));
        assertEquals("2010215001", result.get().getInttraReference().orElse(""));
        assertEquals(Arrays.asList("1900000203"), result.get().getShipperReferenceNumbers());
    }

    @Test
    public void testGetBooking4BillOfLading_EmptyList() {
        when(client.get(anyString(), any(), any(GenericType.class))).thenReturn(Optional.of(Collections.emptyList()));
        Optional<BookingForBillOfLading> result = bookingService.getBooking4BillOfLading("CARRIER", "BL123", BookingState.CONFIRM);
        assertTrue(result.isPresent());
        assertEquals(Optional.empty(), result.get().getInttraReference());
    }

    @Test
    public void testGetBooking4BillOfLading_Exception() {
        when(client.get(anyString(), any(), any(GenericType.class))).thenThrow(new RuntimeException("Service error"));
        Optional<BookingForBillOfLading> result = bookingService.getBooking4BillOfLading("CARRIER", "BL123", BookingState.CONFIRM);
        assertTrue(result.isEmpty());
    }
}