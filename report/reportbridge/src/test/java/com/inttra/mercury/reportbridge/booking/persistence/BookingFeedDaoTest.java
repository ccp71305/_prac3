package com.inttra.mercury.reportbridge.booking.persistence;

import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.reportbridge.booking.persistence.mapper.BookingFeedInttraMapper;
import com.inttra.mercury.reportbridge.booking.persistence.mapper.BookingFeedNonInttraMapper;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingAdditionalDetails;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingLocation;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingParty;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingVersion;
import com.inttra.mercury.reportbridge.booking.services.BookingFeedDetail;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class BookingFeedDaoTest {

  private BookingFeedInttraMapper inttraMapper = mock(BookingFeedInttraMapper.class);
  private BookingFeedNonInttraMapper nonInttraMapper = mock(BookingFeedNonInttraMapper.class);
  private BookingFeedDao bookingFeedDao;



  @Before
  public void setUp() throws Exception {
    this.bookingFeedDao = new BookingFeedDao(inttraMapper, nonInttraMapper);
  }

  @Test
  public void persistBookingFeedDetail_inttra() {
    BookingFeedDetail bookingFeedDetail =
        BookingFeedDetail.builder()
                .bookingDetail(BookingDetail.builder().state(BookingState.REQUEST).build())
            .versionId(1001L)
            .nonInttra(false)
            .bookingVersion(BookingVersion.builder().bookingId("BookingId").build())
            .bookingPartyList(Collections.singletonList(BookingParty.builder().build()))
            .bookingLocationList(Collections.singletonList(BookingLocation.builder().build()))
                .bookingAdditionalDetails(BookingAdditionalDetails.builder().build())
            .build();

    bookingFeedDao.persistBookingFeedDetail(bookingFeedDetail);
    verify(inttraMapper, times(1)).insertBooking(any(BookingVersion.class));
    verify(inttraMapper, times(1)).getBookingCurrentCount("BookingId");
    verify(inttraMapper, times(1)).insertBookingCurrent(any(BookingVersion.class));
    verify(inttraMapper, times(1)).insertBookingParties(any());
    verify(inttraMapper, times(1)).insertBookingLocations(any());
    verify(inttraMapper, times(1)).insertBookingAdditionalDetails(any(BookingAdditionalDetails.class));
    verifyNoMoreInteractions(inttraMapper, nonInttraMapper);
  }

  @Test
  public void persistBookingFeedDetail_Noninttra() {
    BookingFeedDetail bookingFeedDetail =
            BookingFeedDetail.builder()
                    .versionId(1001L)
                    .nonInttra(true)
                    .bookingVersion(BookingVersion.builder().bookingId("BookingId").build())
                    .bookingPartyList(Collections.singletonList(BookingParty.builder().build()))
                    .bookingLocationList(Collections.singletonList(BookingLocation.builder().build()))
                    .bookingAdditionalDetails(BookingAdditionalDetails.builder().build())
                    .build();

    bookingFeedDao.persistBookingFeedDetail(bookingFeedDetail);
    verify(nonInttraMapper, times(1)).insertBooking(any(BookingVersion.class));
    verify(nonInttraMapper, times(1)).getBookingCurrentCount("BookingId");
    verify(nonInttraMapper, times(1)).insertBookingCurrent(any(BookingVersion.class));
    verify(nonInttraMapper, times(1)).insertBookingParties(any());
    verify(nonInttraMapper, times(1)).insertBookingLocations(any());
    verify(nonInttraMapper, times(1)).insertBookingAdditionalDetails(any(BookingAdditionalDetails.class));
    verifyNoMoreInteractions(inttraMapper, nonInttraMapper);
  }

  @Test
  public void versionIdExist() {
    bookingFeedDao.versionIdExist(100L, false);
    verify(inttraMapper, times(1)).getVersionCount(100L);
    verifyNoMoreInteractions(inttraMapper, nonInttraMapper);

    bookingFeedDao.versionIdExist(100L, true);
    verify(nonInttraMapper, times(1)).getVersionCount(100L);
    verifyNoMoreInteractions(inttraMapper, nonInttraMapper);
  }
}
