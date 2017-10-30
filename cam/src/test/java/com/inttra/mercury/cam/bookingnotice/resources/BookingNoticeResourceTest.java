package com.inttra.mercury.cam.bookingnotice.resources;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeService;
import com.inttra.mercury.cam.bookingnotice.service.ValidationException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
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
    private BookingNoticeService bookingNoticeService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private HttpServletRequest request;

    @Mock
    private ResponseHandler responseHandler;

    @InjectMocks
    private BookingNoticeResource bookingNoticeResource;

    @Test
    public void shouldInvokeBookingNoticeService() throws Exception {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());
        given(request.getContentLength()).willReturn(1000);

        //when
        bookingNoticeResource.submitBookings(request, securityContext, bookingNotices);

        //then
        verify(bookingNoticeService).submitBookings(any(), any());

    }

    @Test
    public void shouldCreateSuccessResponse() throws Exception {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());
        given(request.getContentLength()).willReturn(1000);

        //when
        Response response = bookingNoticeResource.submitBookings(request, securityContext, bookingNotices);

        // then
        assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());
    }

    @Test
    public void shouldCreateResponseWithRequestEntityLargeCode() throws Exception {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());
        given(request.getContentLength()).willReturn(500000);

        //when
        Response resp = bookingNoticeResource.submitBookings(request, securityContext, bookingNotices);

        // then
        assertThat(resp.getStatus()).isEqualTo(Response.Status.REQUEST_ENTITY_TOO_LARGE.getStatusCode());

    }

    @Test
    public void shouldCreateResponseWithBadRequestCode() throws Exception {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());
        willThrow(ValidationException.class).given(bookingNoticeService).submitBookings(any(), any());

        //when
        Response resp = bookingNoticeResource.submitBookings(request, securityContext, bookingNotices);

        // then
        assertThat(resp.getStatus()).isEqualTo(Response.Status.BAD_REQUEST.getStatusCode());

    }

}
