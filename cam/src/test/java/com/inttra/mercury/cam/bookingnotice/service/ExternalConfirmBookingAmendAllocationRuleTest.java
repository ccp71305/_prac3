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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ExternalConfirmBookingAmendAllocationRuleTest {

    private BookingNotice ExternalRequestBookingNotice = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now().minusSeconds(10000))
            .source("External")
            .state("Request")
            .containers(Collections.singletonList(new Container("22G0", 2)))
            .build();
    private BookingNotice ExternalConfirmBookingNotice = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now().minusSeconds(5000))
            .source("External")
            .state("Confirm")
            .build();
    private BookingNotice ExternalAmendBookingNotice = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now())
            .source("External")
            .state("Amend")
            .containers(Collections.singletonList(new Container("22G0", 4)))
            .build();
    private BookingNotice ExternalAmendBookingNotice_2 = BookingNotice.builder()
            .createdDateTimeUTC(LocalDateTime.now().minusSeconds(2500))
            .source("External")
            .state("Amend")
            .containers(Collections.singletonList(new Container("22G0", 5)))
            .build();

    @Mock
    private ContainerTypeService containerTypeService;
    @InjectMocks
    private ExternalConfirmAmendBookingAllocationRule externalConfirmBookingAmendAllocationRule;

    @Test
    public void shouldReturnTeusFromAmendment() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(ExternalRequestBookingNotice, ExternalConfirmBookingNotice, ExternalAmendBookingNotice);
        given(containerTypeService.getContainerType(any())).willReturn(Optional.of(new ContainerType("22G0", 20,
                8.5f, "20 Standard Dry", 1, "22G0", 2)));
        //when
        Optional<BookingAllocation> bookingAllocation = externalConfirmBookingAmendAllocationRule.getBookingAllocation(bookingNotices);

        //then
        assertThat(bookingAllocation.get().getTeu()).isEqualTo(4.0);
    }

    @Test
    public void shouldReturnLastTeusFromAmendment() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(ExternalRequestBookingNotice, ExternalConfirmBookingNotice, ExternalAmendBookingNotice, ExternalAmendBookingNotice_2);
        given(containerTypeService.getContainerType(any())).willReturn(Optional.of(new ContainerType("22G0", 20,
                8.5f, "20 Standard Dry", 1, "22G0", 2)));
        //when
        Optional<BookingAllocation> bookingAllocation = externalConfirmBookingAmendAllocationRule.getBookingAllocation(bookingNotices);

        //then
        assertThat(bookingAllocation.get().getTeu()).isEqualTo(4.0);
    }

    @Test
    public void shouldIgnoreExternalAmendRule() {
        //given
        List<BookingNotice> bookingNotices = Arrays.asList(ExternalRequestBookingNotice, ExternalConfirmBookingNotice);

        //when
        Optional<BookingAllocation> bookingAllocation = externalConfirmBookingAmendAllocationRule.getBookingAllocation(bookingNotices);

        //then
        assertThat(bookingAllocation.isPresent()).isFalse();
    }

}

