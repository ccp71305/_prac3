package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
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

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class TerminatingStateBookingAllocationRuleTest {

    BookingNotice INTTRAConfirmNotice = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now())
            .source("INTTRA")
            .state("Confirm")
            .containers(Arrays.asList(new Container("22G0", 2)))
            .build();
    BookingNotice ExternalDeclineBookingNotice = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now())
            .source("External")
            .state("Decline")
            .build();
    BookingNotice InttraCancelBookingNotice = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now())
            .source("INTTRA")
            .state("Cancel")
            .build();
    @Mock
    private ContainerTypeService containerTypeService;
    @InjectMocks
    private TerminatingStateBookingAllocationRule terminatingStateBookingAllocationRule;

    @Test
    public void shouldReturnTerminatingStateForINTTRA() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(INTTRAConfirmNotice, InttraCancelBookingNotice);

        //when
        Optional<BookingAllocation> bookingAllocation = terminatingStateBookingAllocationRule.getBookingAllocation(bookingNotices);

        //then
        assertThat(bookingAllocation.get().getTeu()).isEqualTo(-1);
    }

    @Test
    public void shouldReturnTerminatingStateForExternal() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(INTTRAConfirmNotice, ExternalDeclineBookingNotice);

        //when
        Optional<BookingAllocation> bookingAllocation = terminatingStateBookingAllocationRule.getBookingAllocation(bookingNotices);

        //then
        assertThat(bookingAllocation.get().getTeu()).isEqualTo(-1);
    }


    @Test
    public void shouldIgnoreNonTerminatingBookingNotices() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(INTTRAConfirmNotice);

        //when
        Optional<BookingAllocation> bookingAllocation = terminatingStateBookingAllocationRule.getBookingAllocation(bookingNotices);

        //then
        assertThat(bookingAllocation.isPresent() == false);
    }
}

