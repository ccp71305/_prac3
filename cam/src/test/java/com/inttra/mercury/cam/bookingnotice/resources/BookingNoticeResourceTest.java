package com.inttra.mercury.cam.bookingnotice.resources;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.bookingnotice.service.ValidationException;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeResourceTest {

    @Mock
    private BookingNoticeSubmitterService bookingNoticeService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private ResponseHandler responseHandler;

    @Mock
    private TenantContextFactory tenantContextFactory;

    @InjectMocks
    private BookingNoticeResource bookingNoticeResource;

    @Test
    public void shouldInvokeBookingNoticeService() throws Exception {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        bookingNoticeResource.submitBookingNotices(securityContext, bookingNotices, false);

        //then
        verify(bookingNoticeService).submitBookingNoticesAsync(any(), any());

    }

    @Test
    public void shouldCreateSuccessResponse() throws Exception {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        Response response = bookingNoticeResource.submitBookingNotices(securityContext, bookingNotices, false);

        // then
        assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());
    }

    @Test
    public void shouldCreateResponseWithRequestEntityLargeCode() throws Exception {
        //TODO
    }

    @Test
    public void shouldCreateResponseWithBadRequestCode() throws Exception {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());
        given(bookingNoticeService.submitBookingNoticesAsync(any(), any()))
                .willThrow(new ValidationException("tracking", Collections.emptyList()));

        //when
        Response resp = bookingNoticeResource.submitBookingNotices(securityContext, bookingNotices, false);

        // then
        assertThat(resp.getStatus()).isEqualTo(Response.Status.BAD_REQUEST.getStatusCode());

    }

}
