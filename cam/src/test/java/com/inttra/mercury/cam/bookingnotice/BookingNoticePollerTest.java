package com.inttra.mercury.cam.bookingnotice;

import com.amazonaws.services.dynamodbv2.LockItem;
import com.inttra.mercury.cam.audit.mapper.AuditRepository;
import com.inttra.mercury.cam.bookingnotice.service.BookingLoaderService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.config.BookingNoticePollerConfig;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static com.google.common.primitives.Ints.asList;
import static com.inttra.mercury.cam.bookingnotice.BookingNoticePoller.LOCK_NAME;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Java6Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;


@RunWith(MockitoJUnitRunner.class)
public class BookingNoticePollerTest {

    private static final Integer DEFAULT_LAST_AUDIT_PROCESS_ID = 12345;
    private static final Integer LOCK_STORED_LAST_AUDIT_PROCESS_ID = 23456;

    @Mock
    private LockClient lockClientMock;
    @Mock
    private AuditRepository auditRepositoryMock;
    @Mock
    private BookingLoaderService bookingLoaderServiceMock;
    @Mock
    private BookingNoticeSubmitterService bookingSubmitServiceMock;
    @Mock
    private LockItem lockItemMock;
    @Mock
    private BookingNoticePollerConfig configMock;
    @Mock
    private TenantContextFactory tenantContextFactory;

    private BookingNoticePoller poller;

    @Before
    public void setUp() {
        initConfigMock();
        given(lockClientMock.tryAcquireLock(LOCK_NAME)).willReturn(Optional.of(lockItemMock));
        poller = new BookingNoticePoller(lockClientMock, auditRepositoryMock, bookingLoaderServiceMock, bookingSubmitServiceMock, configMock, tenantContextFactory);
    }

    @Test
    public void shouldReleaseLockOnException() {
        //given
        given(bookingLoaderServiceMock.loadBookings(anyList())).willThrow(new RuntimeException());

        //when
        catchThrowable(() -> poller.loadNewBookingNotices());

        //then
        verify(lockClientMock).release(lockItemMock);
    }

    @Test
    public void shouldNotProceedIfLockIsNotAvailable() {
        //given
        given(lockClientMock.tryAcquireLock(LOCK_NAME)).willReturn(Optional.empty());

        //when
        poller.loadNewBookingNotices();

        //then
        verifyZeroInteractions(auditRepositoryMock, bookingLoaderServiceMock, bookingSubmitServiceMock);
    }

    @Test
    public void shouldReleaseLockAfterRecordsProcessing() {
        //given
        given(lockItemMock.isExpired()).willReturn(true);

        //when
        poller.loadNewBookingNotices();

        //then
        verify(lockClientMock).release(lockItemMock);
    }

    @Test
    public void shouldUpdateLockWithLatestProcessId() {
        //given
        given(auditRepositoryMock.queryProcessIdList(anyInt(), anyString(), anyString(), anyString(), anyString()))
                .willReturn(asList(1, 15, 3, 2, 7));

        //when
        poller.loadNewBookingNotices();

        //then
        verify(lockClientMock).release(lockItemMock, "15");
    }

    @Test
    public void shouldNotUpdateLockDataIfNewProcessIdIsNotPresent() {
        //given
        given(lockItemMock.isExpired()).willReturn(true);
        given(auditRepositoryMock.queryProcessIdList(anyInt(), anyString(), anyString(), anyString(), anyString()))
                .willReturn(emptyList());

        //when
        poller.loadNewBookingNotices();

        //then
        verify(lockClientMock).release(lockItemMock);
    }

    @Test
    public void shouldQueryProcessesStartingFromDefaultLastProcessId() {
        //given
        given(lockClientMock.getLockData(lockItemMock)).willReturn(Optional.empty());

        //when
        poller.loadNewBookingNotices();

        //then
        verify(auditRepositoryMock)
                .queryProcessIdList(eq(DEFAULT_LAST_AUDIT_PROCESS_ID), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void shouldQueryProcessesStartingFromProcessIdStoredInLockData() {
        //given
        given(lockClientMock.getLockData(lockItemMock)).willReturn(Optional.of(LOCK_STORED_LAST_AUDIT_PROCESS_ID.toString()));

        //when
        poller.loadNewBookingNotices();

        //then
        verify(auditRepositoryMock)
                .queryProcessIdList(eq(LOCK_STORED_LAST_AUDIT_PROCESS_ID), anyString(), anyString(), anyString(), anyString());
    }

    private void initConfigMock() {
        given(configMock.getDefaultLastAuditProcessId()).willReturn(DEFAULT_LAST_AUDIT_PROCESS_ID);
        given(configMock.getAuditProcessQueryLimit()).willReturn(10);
    }
}