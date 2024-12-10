package com.inttra.mercury.visibility.common.booking;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BookingDaoTest {

    @Spy
    BookingDaoWrapper bookingDao;

    @Test
    public void testFindByInttraReferenceNumber() {

        List<BookingDetailVisibility> details = new ArrayList<>();
        List<BookingDetailVisibility> details1 = new ArrayList<>();
        List<BookingDetailVisibility> details2 = new ArrayList<>();
        BookingDetailVisibility request = new BookingDetailVisibility();
        request.setSequenceNumber("REQUEST_1");
        request.setBookingId("bookingId");
        BookingDetailVisibility confirm = new BookingDetailVisibility();
        confirm.setSequenceNumber("CONFIRM_2");
        confirm.setBookingId("bookingId");
        details.add(confirm);
        details.add(request);
        details1.add(confirm);
        details2.add(request);

        doReturn(Collections.EMPTY_LIST).when(bookingDao).query(eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX), eq("123"), eq(null), eq("inttraReferenceNumber = :hashKeyValue"));
        assertThat(bookingDao.findBookingByInttraReference(null)).isEmpty();
        assertThat(bookingDao.findBookingByInttraReference("")).isEmpty();
        verify(bookingDao, never()).query(eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX), eq("123"), eq(null), eq("inttraReferenceNumber = :hashKeyValue"));

        assertThat(bookingDao.findBookingByInttraReference("123")).isEmpty();
        verify(bookingDao, times(1)).query(eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX), eq("123"), eq(null), eq("inttraReferenceNumber = :hashKeyValue"));

        doReturn(details).when(bookingDao).query(eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX), eq("456"), eq(null), eq("inttraReferenceNumber = :hashKeyValue"));
        doReturn(details1).when(bookingDao).query(eq("bookingId"), eq("CONFIRM_2"), eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
        doReturn(details2).when(bookingDao).query(eq("bookingId"), eq("REQUEST_1"), eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
        assertThat(bookingDao.findBookingByInttraReference("456")).isNotEmpty();
        verify(bookingDao, times(1)).query(eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX), eq("456"), eq(null), eq("inttraReferenceNumber = :hashKeyValue"));
        verify(bookingDao, times(1)).query(eq("bookingId"), eq("CONFIRM_2"), eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

        confirm.setBookingId("bookingId_1");
        doReturn(null).when(bookingDao).query(eq("bookingId_1"), eq("CONFIRM_2"), eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
        assertThat(bookingDao.findBookingByInttraReference("456")).isNotEmpty();
        verify(bookingDao, times(1)).query(eq("bookingId_1"), eq("CONFIRM_2"), eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

        request.setBookingId("bookingId_2");
        confirm.setBookingId("bookingId");
        doReturn(null).when(bookingDao).query(eq("bookingId_2"), eq("REQUEST_1"), eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
        assertThat(bookingDao.findBookingByInttraReference("456")).isNotEmpty();
        verify(bookingDao, times(1)).query(eq("bookingId_1"), eq("CONFIRM_2"), eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

    }

    private static class BookingDaoWrapper extends BookingDao {

        @Mock
        static DynamoDBMapper dynamoDBMapper;

        public BookingDaoWrapper() {
            super(dynamoDBMapper,DynamoDBMapperConfig.builder().build());
        }

        public BookingDaoWrapper(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
            super(dynamoDBMapper, dynamoDBMapperConfig);
        }

        @Override
        protected List<BookingDetailVisibility> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression) {
            return  Collections.emptyList();
        }

        @Override
        protected List<BookingDetailVisibility> query(String hashKey, String sortKey, String queryExpression) {
            return Collections.emptyList();
        }
    }
}