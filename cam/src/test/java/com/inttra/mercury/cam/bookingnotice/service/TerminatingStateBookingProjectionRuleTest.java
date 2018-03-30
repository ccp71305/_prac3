package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.service.rules.TerminatingStateBookingProjectionRule;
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
public class TerminatingStateBookingProjectionRuleTest {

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
    private TerminatingStateBookingProjectionRule terminatingStateBookingAllocationRule;

    @Test
    public void shouldReturnTerminatingStateForINTTRA() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(INTTRAConfirmNotice, InttraCancelBookingNotice);

        //when
        Optional<BookingProjection> bookingAllocation = terminatingStateBookingAllocationRule.getBookingProjection(bookingNotices);

        //then
        assertThat(bookingAllocation.get().getTeu()).isEqualTo(-1);
    }

    @Test
    public void shouldReturnTerminatingStateForExternal() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(INTTRAConfirmNotice, ExternalDeclineBookingNotice);

        //when
        Optional<BookingProjection> bookingAllocation = terminatingStateBookingAllocationRule.getBookingProjection(bookingNotices);

        //then
        assertThat(bookingAllocation.get().getTeu()).isEqualTo(-1);
    }


    @Test
    public void shouldIgnoreNonTerminatingBookingNotices() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(INTTRAConfirmNotice);

        //when
        Optional<BookingProjection> bookingAllocation = terminatingStateBookingAllocationRule.getBookingProjection(bookingNotices);

        //then
        assertThat(bookingAllocation).isNotPresent();
    }
}

