package com.inttra.mercury.cargo.visibility.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.cargo.visibility.model.BookingDetailVisibility;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BookingDaoTest {

    @Spy
    BookingDaoWrapper bookingDao;

    // --- findByInttraReferenceNumber ---

    @Nested
    class FindByInttraReferenceNumberTests {

        @Test
        void shouldReturnEmptyListWhenInttraReferenceIsNull() {
            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber(null);

            assertThat(result).isEmpty();
            verify(bookingDao, never()).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("any"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
        }

        @Test
        void shouldReturnEmptyListWhenInttraReferenceIsEmpty() {
            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("");

            assertThat(result).isEmpty();
        }

        @Test
        void shouldReturnEmptyListWhenIndexReturnsEmpty() {
            doReturn(Collections.emptyList()).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-123"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-123");

            assertThat(result).isEmpty();
        }

        @Test
        void shouldReturnCarrierAndCustomerVersionsWhenBothExist() {
            BookingDetail confirm = createBookingDetail("booking1", "CONFIRM_2");
            BookingDetail request = createBookingDetail("booking1", "REQUEST_1");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(confirm);
            indexResults.add(request);

            BookingDetail fullConfirm = createBookingDetail("booking1", "CONFIRM_2");
            BookingDetail fullRequest = createBookingDetail("booking1", "REQUEST_1");

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-456"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(List.of(fullConfirm)).when(bookingDao).query(
                    eq("booking1"), eq("CONFIRM_2"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
            doReturn(List.of(fullRequest)).when(bookingDao).query(
                    eq("booking1"), eq("REQUEST_1"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-456");

            assertThat(result).hasSize(2);
        }

        @Test
        void shouldReturnOnlyCarrierVersionWhenNoCustomerVersion() {
            BookingDetail confirm = createBookingDetail("booking1", "CONFIRM_2");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(confirm);

            BookingDetail fullConfirm = createBookingDetail("booking1", "CONFIRM_2");

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-789"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(List.of(fullConfirm)).when(bookingDao).query(
                    eq("booking1"), eq("CONFIRM_2"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-789");

            assertThat(result).hasSize(1);
        }

        @Test
        void shouldReturnOnlyCustomerVersionWhenNoCarrierVersion() {
            BookingDetail request = createBookingDetail("booking1", "REQUEST_1");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(request);

            BookingDetail fullRequest = createBookingDetail("booking1", "REQUEST_1");

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-AAA"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(List.of(fullRequest)).when(bookingDao).query(
                    eq("booking1"), eq("REQUEST_1"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-AAA");

            assertThat(result).hasSize(1);
        }

        @Test
        void shouldHandleAmendAsCustomerVersion() {
            BookingDetail amend = createBookingDetail("booking1", "AMEND_3");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(amend);

            BookingDetail fullAmend = createBookingDetail("booking1", "AMEND_3");

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-BBB"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(List.of(fullAmend)).when(bookingDao).query(
                    eq("booking1"), eq("AMEND_3"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-BBB");

            assertThat(result).hasSize(1);
        }

        @Test
        void shouldSkipCarrierVersionWhenFindBookingDetailReturnsNull() {
            BookingDetail confirm = createBookingDetail("booking1", "CONFIRM_2");
            BookingDetail request = createBookingDetail("booking1", "REQUEST_1");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(confirm);
            indexResults.add(request);

            BookingDetail fullRequest = createBookingDetail("booking1", "REQUEST_1");

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-CCC"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(null).when(bookingDao).query(
                    eq("booking1"), eq("CONFIRM_2"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
            doReturn(List.of(fullRequest)).when(bookingDao).query(
                    eq("booking1"), eq("REQUEST_1"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-CCC");

            assertThat(result).hasSize(1);
        }

        @Test
        void shouldSkipCustomerVersionWhenFindBookingDetailReturnsNull() {
            BookingDetail confirm = createBookingDetail("booking1", "CONFIRM_2");
            BookingDetail request = createBookingDetail("booking1", "REQUEST_1");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(confirm);
            indexResults.add(request);

            BookingDetail fullConfirm = createBookingDetail("booking1", "CONFIRM_2");

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-DDD"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(List.of(fullConfirm)).when(bookingDao).query(
                    eq("booking1"), eq("CONFIRM_2"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
            doReturn(null).when(bookingDao).query(
                    eq("booking1"), eq("REQUEST_1"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-DDD");

            assertThat(result).hasSize(1);
        }

        @Test
        void shouldReturnEmptyWhenBothVersionLookupsFail() {
            BookingDetail confirm = createBookingDetail("booking1", "CONFIRM_2");
            BookingDetail request = createBookingDetail("booking1", "REQUEST_1");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(confirm);
            indexResults.add(request);

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-EEE"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(null).when(bookingDao).query(
                    eq("booking1"), eq("CONFIRM_2"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
            doReturn(null).when(bookingDao).query(
                    eq("booking1"), eq("REQUEST_1"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-EEE");

            assertThat(result).isEmpty();
        }

        @Test
        void shouldSkipWhenFindBookingDetailReturnsEmptyList() {
            BookingDetail confirm = createBookingDetail("booking1", "CONFIRM_2");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(confirm);

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-FFF"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(Collections.emptyList()).when(bookingDao).query(
                    eq("booking1"), eq("CONFIRM_2"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-FFF");

            assertThat(result).isEmpty();
        }

        @Test
        void shouldPickLastCarrierVersionFromMultipleConfirms() {
            BookingDetail confirm1 = createBookingDetail("booking1", "CONFIRM_1");
            BookingDetail confirm2 = createBookingDetail("booking1", "CONFIRM_3");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(confirm1);
            indexResults.add(confirm2);

            BookingDetail fullConfirm = createBookingDetail("booking1", "CONFIRM_3");

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-GGG"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(List.of(fullConfirm)).when(bookingDao).query(
                    eq("booking1"), eq("CONFIRM_3"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-GGG");

            assertThat(result).hasSize(1);
            verify(bookingDao).query(eq("booking1"), eq("CONFIRM_3"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
        }

        @Test
        void shouldSortResultsBySequenceNumber() {
            BookingDetail confirm = createBookingDetail("booking1", "CONFIRM_5");
            BookingDetail request = createBookingDetail("booking1", "REQUEST_2");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(confirm);
            indexResults.add(request);

            BookingDetail fullConfirm = createBookingDetail("booking1", "CONFIRM_5");
            BookingDetail fullRequest = createBookingDetail("booking1", "REQUEST_2");

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-HHH"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(List.of(fullConfirm)).when(bookingDao).query(
                    eq("booking1"), eq("CONFIRM_5"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));
            doReturn(List.of(fullRequest)).when(bookingDao).query(
                    eq("booking1"), eq("REQUEST_2"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            List<BookingDetail> result = bookingDao.findByInttraReferenceNumber("REF-HHH");

            assertThat(result).hasSize(2);
            // Result sorted: REQUEST_2 (seq 2) before CONFIRM_5 (seq 5)
            assertThat(result.get(0).getSequenceNumber()).isEqualTo("REQUEST_2");
            assertThat(result.get(1).getSequenceNumber()).isEqualTo("CONFIRM_5");
        }
    }

    // --- findBookingByInttraReference ---

    @Nested
    class FindBookingByInttraReferenceTests {

        @Test
        void shouldReturnEmptyWhenInttraReferenceIsNull() {
            Optional<Booking> result = bookingDao.findBookingByInttraReference(null);

            assertThat(result).isEmpty();
        }

        @Test
        void shouldReturnEmptyWhenInttraReferenceIsEmpty() {
            Optional<Booking> result = bookingDao.findBookingByInttraReference("");

            assertThat(result).isEmpty();
        }

        @Test
        void shouldReturnEmptyWhenNoBookingDetailsFound() {
            doReturn(Collections.emptyList()).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-NONE"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));

            Optional<Booking> result = bookingDao.findBookingByInttraReference("REF-NONE");

            assertThat(result).isEmpty();
        }

        @Test
        void shouldReturnBookingWhenDetailsFound() {
            BookingDetail confirm = createBookingDetail("booking1", "CONFIRM_2");
            List<BookingDetail> indexResults = new ArrayList<>();
            indexResults.add(confirm);

            BookingDetail fullConfirm = createBookingDetail("booking1", "CONFIRM_2");

            doReturn(indexResults).when(bookingDao).query(
                    eq(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX),
                    eq("REF-FOUND"), eq((String) null),
                    eq("inttraReferenceNumber = :hashKeyValue"));
            doReturn(List.of(fullConfirm)).when(bookingDao).query(
                    eq("booking1"), eq("CONFIRM_2"),
                    eq("bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue"));

            Optional<Booking> result = bookingDao.findBookingByInttraReference("REF-FOUND");

            assertThat(result).isPresent();
        }
    }

    // --- Helper methods ---

    private BookingDetailVisibility createBookingDetail(String bookingId, String sequenceNumber) {
        BookingDetailVisibility detail = new BookingDetailVisibility();
        detail.setBookingId(bookingId);
        detail.setSequenceNumber(sequenceNumber);
        return detail;
    }

    // Wrapper subclass to override protected query methods from DynamoDBCrudRepository
    static class BookingDaoWrapper extends BookingDao {

        @Mock
        static DynamoDBMapper dynamoDBMapper;

        public BookingDaoWrapper() {
            super(dynamoDBMapper, DynamoDBMapperConfig.builder().build());
        }

        @Override
        public List<BookingDetailVisibility> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression) {
            return Collections.emptyList();
        }

        @Override
        public List<BookingDetailVisibility> query(String hashKey, String sortKey, String queryExpression) {
            return Collections.emptyList();
        }
    }
}
