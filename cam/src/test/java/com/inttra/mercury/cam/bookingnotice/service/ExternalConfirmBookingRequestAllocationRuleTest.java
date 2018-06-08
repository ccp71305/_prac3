package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.allocation.model.AllocationRef;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.service.rules.ExternalConfirmRequestBookingProcessingRule;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;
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

import static com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType.Confirmed;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ExternalConfirmBookingRequestAllocationRuleTest {
//
//    private BookingNotice ExternalRequestBookingNotice = BookingNotice.builder()
//            .createdDateTimeUTC(LocalDateTime.now())
//            .source("External")
//            .state("Request")
//            .allocationRefs(ImmutableList.of(AllocationRef.builder().allocationId("A").build()))
//            .containers(Collections.singletonList(new Container("22G0", 2)))
//            .build();
//    private BookingNotice ExternalConfirmBookingNotice = BookingNotice.builder()
//            .createdDateTimeUTC(LocalDateTime.now())
//            .source("External")
//            .state("Confirm")
//            .build();
//    private BookingNotice INTTRAConfirmBookingNotice = BookingNotice.builder()
//            .createdDateTimeUTC(LocalDateTime.now())
//            .source("INTTRA")
//            .state("Confirm")
//            .build();
//
//    @Mock
//    private ContainerTypeServiceClient containerTypeService;
//    @InjectMocks
//    private ExternalConfirmRequestBookingProcessingRule externalConfirmBookingAllocationRule;
//
//    @Test
//    public void shouldReturnConfirmedStateWithTeus() {
//        //given
//        given(containerTypeService.getContainerType(any())).willReturn(Optional.of(
//                ContainerType.builder()
//                        .typeCode("22G0").height(8.5d)
//                        .length(20d).shortDescription("20 Standard Dry").teu(1)
//                        .build()));
//
//        List<BookingNotice> bookingNotices = Arrays.asList(ExternalRequestBookingNotice, ExternalConfirmBookingNotice);
//
//        //when
//        Optional<BookingProjection> bookingAllocation = externalConfirmBookingAllocationRule.applyToRequest(request, bookingNotices);
//
//        //then
//        assertThat(bookingAllocation.get().getTeu()).isEqualTo(2);
//        assertThat(bookingAllocation.get().getState()).isEqualTo(Confirmed);
//    }
//
//    @Test
//    public void shouldReturnNoAllocation_NoConfirm() {
//        //given
//        List<BookingNotice> bookingNotices = Collections.singletonList(ExternalRequestBookingNotice);
//
//        //when
//        Optional<BookingProjection> bookingAllocation = externalConfirmBookingAllocationRule.applyToRequest(request, bookingNotices);
//
//        //then
//        assertThat(bookingAllocation.isPresent()).isFalse();
//    }
//
//    @Test
//    public void shouldReturnNoAllocation_INTTRAConfirm() {
//        //given
//        List<BookingNotice> bookingNotices = Arrays.asList(ExternalRequestBookingNotice, INTTRAConfirmBookingNotice);
//
//        //when
//        Optional<BookingProjection> bookingAllocation = externalConfirmBookingAllocationRule.applyToRequest(request, bookingNotices);
//
//        //then
//        assertThat(bookingAllocation.isPresent()).isFalse();
//    }

}

