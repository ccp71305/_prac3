package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.redshift.mapper.BookingRepository;
import com.inttra.mercury.cam.redshift.model.BookingRecord;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BookingLoaderServiceTest {

    private static final Integer PARENT_PARTICIPANT_INTTRA_ID = 834286;
    private static final int PARENT_PARTICIPANT_ID = 190;
    private Integer KNOWN_INTTRA_COMPANY_ID_1 = 11;
    private Integer KNOWN_INTTRA_COMPANY_ID_2 = 22;

    @Mock
    private BookingRepository bookingRepositoryMock;
    @Mock
    private BookingNoticeMapper bookingNoticeMapperMock;
    @Mock
    private NetworkParticipantServiceClient networkParticipantClientMock;
    @Mock
    private NetworkParticipant bookerParticipant1Mock;
    @Mock
    private NetworkParticipant bookerParticipant2Mock;

    private BookingLoaderService bookingLoaderService;

    @Before
    public void setUp() {
        initParticipantClientMock();
        bookingLoaderService = new BookingLoaderService(bookingRepositoryMock, bookingNoticeMapperMock, networkParticipantClientMock, createConfig());
    }

    @Test
    public void shouldLoadBookingRecordsAndReturnBookingNoticeList() {
        //given
        List<Integer> processIdList = asList(1, 2, 3, 4, 5);
        List<BookingRecord> records = asList(new BookingRecord(), new BookingRecord());
        given(bookingRepositoryMock.select(eq(processIdList), any(), any(), any(), any())).willReturn(records);
        given(bookingNoticeMapperMock.map(any(), any())).willReturn(new BookingNotice());

        //when
        List<BookingNotice> notices = bookingLoaderService.loadBookings(processIdList);

        //then
        assertThat(notices).hasSize(2);
    }

    @Test
    public void shouldLoadCompanyIdsOnlyOnce() {
        //when
        bookingLoaderService.loadBookings(asList(1, 2, 3));
        bookingLoaderService.loadBookings(asList(1, 2, 3));

        //then
        verify(networkParticipantClientMock, times(1)).findNetworkParticipantsByGlobalParentId(anyInt());
    }

    @Test
    public void shouldUseCorrectParamsForBookingsRetrieval() {
        //given
        List<Integer> processIdList = asList(1, 2, 3);
        Set<Integer> knownBookerIds = new HashSet<>(asList(PARENT_PARTICIPANT_INTTRA_ID, KNOWN_INTTRA_COMPANY_ID_1, KNOWN_INTTRA_COMPANY_ID_2));
        List<Integer> knownReferenceTypes = asList(11, 6, 3, 12, 10);
        List<Integer> knownPartyTypes = asList(5, 3);
        List<Integer> knownBookingStatuses = asList(1, 3, 4, 5, 6);

        //when
        bookingLoaderService.loadBookings(processIdList);

        //then
        verify(bookingRepositoryMock).select(eq(processIdList), eq(knownBookerIds), eq(knownBookingStatuses),
                eq(knownReferenceTypes), eq(knownPartyTypes));
    }

    @Test
    public void shouldReturnNoNoticesIfEmptyProcessIdListPassed() {
        //given
        List<Integer> processIdList = new ArrayList<>();

        //when
        List<BookingNotice> notices = bookingLoaderService.loadBookings(processIdList);

        //then
        assertThat(notices).isEmpty();
    }

    private void initParticipantClientMock() {
        NetworkParticipant parentNetworkParticipant = new NetworkParticipant();
        parentNetworkParticipant.setId(PARENT_PARTICIPANT_ID);
        parentNetworkParticipant.setInttraCompanyId(PARENT_PARTICIPANT_INTTRA_ID);

        given(bookerParticipant1Mock.getInttraCompanyId()).willReturn(KNOWN_INTTRA_COMPANY_ID_1);
        given(bookerParticipant2Mock.getInttraCompanyId()).willReturn(KNOWN_INTTRA_COMPANY_ID_2);
        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(PARENT_PARTICIPANT_INTTRA_ID)).willReturn(Optional.of(parentNetworkParticipant));
        given(networkParticipantClientMock.findNetworkParticipantsByGlobalParentId(PARENT_PARTICIPANT_ID))
                .willReturn(asList(bookerParticipant1Mock, bookerParticipant2Mock));

    }

    private ContainerAllocationConfig createConfig() {
        ContainerAllocationConfig containerAllocationConfig = new ContainerAllocationConfig();
        containerAllocationConfig.setParentCompanyInttraIds(Collections.singletonList(PARENT_PARTICIPANT_INTTRA_ID));
        return containerAllocationConfig;
    }
}