package com.inttra.mercury.cam.bookingnotice.resources;

import com.inttra.mercury.cam.bookingnotice.service.BookingLoaderService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Java6Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeLoadResourceTest {

    @Mock
    private BookingNoticeSubmitterService bookingNoticeServiceMock;
    @Mock
    private BookingLoaderService bookingLoaderServiceMock;
    @Mock
    private SecurityContext securityContextMock;
    @Mock
    private TenantContextFactory tenantContextFactory;

    @InjectMocks
    private BookingNoticeLoadResource resource;

    @Test
    public void shouldNotAllowPassingNullProcessIdList() {
        //given
        List<Integer> processId = null;

        //when
        Throwable throwable = catchThrowable(() -> resource.loadBookingsTrigger(securityContextMock, processId));

        //then
        assertThat(throwable).isNotNull().isInstanceOf(BadRequestException.class);
    }

    @Test
    public void shouldNotAllowPassingEmptyProcessIdList() {
        //given
        List<Integer> processId = emptyList();

        //when
        Throwable throwable = catchThrowable(() -> resource.loadBookingsTrigger(securityContextMock, processId));

        //then
        assertThat(throwable).isNotNull().isInstanceOf(BadRequestException.class);
    }

    @Test
    public void shouldNotAllowPassingListWithNullProcessId() {
        //given
        List<Integer> processId = asList(1, null, 2);

        //when
        Throwable throwable = catchThrowable(() -> resource.loadBookingsTrigger(securityContextMock, processId));

        //then
        assertThat(throwable).isNotNull().isInstanceOf(BadRequestException.class);
    }

    @Test
    public void shouldAllowNormalRequests() {
        //given
        List<Integer> processId = asList(1, 2, 3);

        //when
        Throwable throwable = catchThrowable(() -> resource.loadBookingsTrigger(securityContextMock, processId));

        //then
        assertThat(throwable).isNull();
        verify(bookingLoaderServiceMock).loadBookings(eq(processId));
    }

}