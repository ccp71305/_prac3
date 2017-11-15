package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ExternalConfirmBookingAllocationRuleTest {

    BookingNotice ExternalRequestBookingNotice = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now())
            .source("External")
            .state("Request")
            .containers(Arrays.asList(new Container("22G0", 2)))
            .build();
    BookingNotice ExternalConfirmBookingNotice = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now())
            .source("External")
            .state("Confirm")
            .build();
    BookingNotice INTTRAConfirmBookingNotice = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now())
            .source("INTTRA")
            .state("Confirm")
            .build();
    @Mock
    private ContainerTypeService containerTypeService;
    @InjectMocks
    private ExternalConfirmBookingAllocationRule externalConfirmBookingAllocationRule;

    @Test
    public void shouldReturnConfirmedStateWithTeus() {
        //given
        given(containerTypeService.getContainerType(any())).willReturn(Optional.of(new ContainerType("22G0", 20,
                8.5f, "20 Standard Dry", 1, "22G0", 2)));
        List<BookingNotice> bookingNotices = Arrays.asList(ExternalRequestBookingNotice, ExternalConfirmBookingNotice);

        //when
        Optional<BookingAllocation> bookingAllocation = externalConfirmBookingAllocationRule.getBookingAllocation(bookingNotices);

        //then
        assertThat(bookingAllocation.get().getTeu()).isEqualTo(4.0);
        assertThat(bookingAllocation.get().getState()).isEqualTo(Confirmed);
    }

    @Test
    public void shouldReturnNoAllocation() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(ExternalRequestBookingNotice);

        //when
        Optional<BookingAllocation> bookingAllocation = externalConfirmBookingAllocationRule.getBookingAllocation(bookingNotices);

        //then
        assertThat(bookingAllocation.isPresent() == false);
    }

    @Test
    public void shouldIgnoreINTTRABookingAllocation() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(ExternalRequestBookingNotice, INTTRAConfirmBookingNotice);

        //when
        Optional<BookingAllocation> bookingAllocation = externalConfirmBookingAllocationRule.getBookingAllocation(bookingNotices);

        //then
        assertThat(bookingAllocation.isPresent() == false);
    }


}

