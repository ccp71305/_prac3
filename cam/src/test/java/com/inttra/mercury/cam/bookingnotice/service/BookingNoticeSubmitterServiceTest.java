package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.service.AuditService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeSubmitterServiceTest {

    @Mock
    private InttraPrincipal inttraPrincipal;

    @Mock
    private BookingNoticeValidator bookingNoticeValidator;

    @Mock
    private BookingNoticeMatcher bookingNoticeMatcher;

    @Mock
    private BookingNoticeDao bookingNoticeDao;
    @Mock
    private AuditService auditServiceMock;

    private BookingNoticeSubmitterService bookingNoticeService;

    @Before
    public void setUp() {
        bookingNoticeService = new BookingNoticeSubmitterService(bookingNoticeValidator, auditServiceMock, bookingNoticeMatcher, bookingNoticeDao, Runnable::run);
    }

    @Test
    public void shouldInvokePersistenceWriterAndReturnValidTrackingId() {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        String response = bookingNoticeService.submitBookingNoticesAsync(inttraPrincipal, bookingNotices);

        //then
        assertThat(response).hasSize(36);
        verify(bookingNoticeDao).saveAll(any());
    }

    @Test
    public void shouldInvokeMatcher() {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        String response = bookingNoticeService.submitBookingNoticesAsync(inttraPrincipal, bookingNotices);

        //then
        verify(bookingNoticeMatcher).matchAllocations(any(), any());
    }


    @Test
    public void shouldThrowValidationException() {
        //given
        BookingNoticeError error = new BookingNoticeError();
        given(bookingNoticeValidator.validate(any())).willReturn(ImmutableList.of(error));
        List<BookingNotice> bookingNotices = ImmutableList.of(BookingNotice.builder().build());

        //when
        assertThatThrownBy(() -> bookingNoticeService.submitBookingNoticesAsync(
                any(),
                bookingNotices))
                .isExactlyInstanceOf(ValidationException.class);

        //then
        verifyZeroInteractions(bookingNoticeDao);
    }

    @Test
    public void shouldInvokeBookingNoticeDaoWithFreightForwardReference() {
        // when
        bookingNoticeService.getBookingNoticesByFreightForwarderRef("test");

        // then
        verify(bookingNoticeDao).getBookingNoticesByFreightForwarderRef(any(String.class));
    }

    @Test
    public void shouldRetryOnException() {
        //given
        willThrow(new RuntimeException()).given(bookingNoticeMatcher).matchAllocations(any(), any());

        //when
        bookingNoticeService.submitBookingNoticesAsync(null, Collections.emptyList());

        //then
        verify(bookingNoticeMatcher, times(3)).matchAllocations(any(), any());
    }

    @Test
    public void shouldAttachAuditToBookingNoticeRecord() {
        //given
        BookingNotice bookingNotice = new BookingNotice();
        InttraPrincipal user = User.builder().companyId(1).networkParticipantId(1).build();
        Audit audit = new Audit();

        given(auditServiceMock.generateAudit(bookingNotice, user.getName())).willReturn(audit);

        //when
        bookingNoticeService.submitBookingNoticesAsync(user, singletonList(bookingNotice));

        //then
        assertThat(bookingNotice.getAudit()).isSameAs(audit);
    }

}
