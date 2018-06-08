package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.service.rules.INTTRAConfirmBookingProcessingRule;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class INTTRAConfirmBookingProcessingRuleTest {
//
//    BookingNotice INTTRARequestBookingNotice = BookingNotice.builder()
//            .createdDateTimeUTC(LocalDateTime.now().minus(2, ChronoUnit.MINUTES))
//            .source("INTTRA")
//            .state("Request")
//            .containers(Arrays.asList(new Container("22G0", 2)))
//            .build();
//    BookingNotice INTTRAConfirmBookingNotice_1 = BookingNotice.builder()
//            .createdDateTimeUTC(LocalDateTime.now().minus(1, ChronoUnit.MINUTES))
//            .source("INTTRA")
//            .state("Confirm")
//            .containers(Arrays.asList(new Container("22G0", 2)))
//            .build();
//    BookingNotice INTTRAConfirmBookingNotice_2 = BookingNotice.builder()
//            .createdDateTimeUTC(LocalDateTime.now())
//            .source("INTTRA")
//            .state("Confirm")
//            .containers(Arrays.asList(new Container("22G0", 4)))
//            .build();
//    BookingNotice EXTERNALConfirmBookingNotice = BookingNotice.builder()
//            .createdDateTimeUTC(LocalDateTime.now())
//            .source("External")
//            .state("Confirm")
//            .build();
//    @Mock
//    private ContainerTypeServiceClient containerTypeService;
//
//    @InjectMocks
//    private INTTRAConfirmBookingProcessingRule inttraConfirmBookingAllocationRule;
//
//    private void execute(List<BookingNotice> bookingNotices) {
//        //given
//        given(containerTypeService.getContainerType(any())).willReturn(Optional.of(ContainerType.builder().typeCode("22G0").height(8.5d).length(20d).shortDescription("20 Standard Dry").teu(1).build()));
//
//        //when
//        Optional<BookingProjection> bookingAllocation = inttraConfirmBookingAllocationRule.applyToRequest(request, bookingNotices);
//
//        //then
//        assertThat(bookingAllocation.get().getTeu()).isEqualTo(4);
//        assertThat(bookingAllocation.get().getState()).isEqualTo(Confirmed);
//    }
//
//    @Test
//    public void shouldReturnConfirmedStateWithTeus() {
//        execute(Arrays.asList(INTTRARequestBookingNotice, INTTRAConfirmBookingNotice_1, INTTRAConfirmBookingNotice_2));
//    }
//
//    @Test
//    public void shouldReturnLastConfirmationTeus() {
//        execute(Arrays.asList(INTTRAConfirmBookingNotice_2, INTTRARequestBookingNotice, INTTRAConfirmBookingNotice_1));
//    }
//
//    @Test
//    public void shouldReturnNoAllocation() {
//        //given
//        List<BookingNotice> bookingNotices = Arrays.asList(INTTRARequestBookingNotice);
//
//        //when
//        Optional<BookingProjection> bookingAllocation = inttraConfirmBookingAllocationRule.applyToRequest(request, bookingNotices);
//
//        //then
//        assertThat(bookingAllocation).isNotPresent();
//    }
//
//    @Test
//    public void shouldIgnoreExternalBookingAllocation() {
//        //given
//        List<BookingNotice> bookingNotices = Arrays.asList(INTTRARequestBookingNotice, EXTERNALConfirmBookingNotice);
//
//        //when
//        Optional<BookingProjection> bookingAllocation = inttraConfirmBookingAllocationRule.applyToRequest(request, bookingNotices);
//
//        //then
//        assertThat(bookingAllocation).isNotPresent();
//    }

}

