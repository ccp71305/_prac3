package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.config.ElasticsearchConfig;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.validation.ValidationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingEventRelayTest {

    private Indexer mockIndexer;
    private ElasticsearchConfig mockElasticsearchConfig;
    private BookingEventRelay bookingEventRelay;

    @BeforeEach
    void setUp() {
        mockIndexer = mock(Indexer.class);
        mockElasticsearchConfig = mock(ElasticsearchConfig.class);
        bookingEventRelay = new BookingEventRelay(mockIndexer, mockElasticsearchConfig);
    }

    @Test
    void bookingWasUpdated_indexesBookingWhenIndexingEnabled() {
        Booking mockBooking = mock(Booking.class);
        ValidationContext mockContext = mock(ValidationContext.class);

        when(mockElasticsearchConfig.isIndexingEnabled()).thenReturn(true);

        bookingEventRelay.bookingWasUpdated(mockBooking, mockContext);

        verify(mockElasticsearchConfig).isIndexingEnabled();
        verify(mockIndexer).index(mockBooking);
    }

    @Test
    void bookingWasUpdated_doesNotIndexBookingWhenIndexingDisabled() {
        Booking mockBooking = mock(Booking.class);
        ValidationContext mockContext = mock(ValidationContext.class);

        when(mockElasticsearchConfig.isIndexingEnabled()).thenReturn(false);

        bookingEventRelay.bookingWasUpdated(mockBooking, mockContext);

        verify(mockElasticsearchConfig).isIndexingEnabled();
        verify(mockIndexer, never()).index(any(Booking.class));
    }

    @Test
    void bookingWasCreated_indexesBookingWhenIndexingEnabled() {
        Booking mockBooking = mock(Booking.class);
        ValidationContext mockContext = mock(ValidationContext.class);

        when(mockElasticsearchConfig.isIndexingEnabled()).thenReturn(true);

        bookingEventRelay.bookingWasCreated(mockBooking, mockContext);

        verify(mockElasticsearchConfig).isIndexingEnabled();
        verify(mockIndexer).index(mockBooking);
    }

    @Test
    void bookingWasCreated_doesNotIndexBookingWhenIndexingDisabled() {
        Booking mockBooking = mock(Booking.class);
        ValidationContext mockContext = mock(ValidationContext.class);

        when(mockElasticsearchConfig.isIndexingEnabled()).thenReturn(false);

        bookingEventRelay.bookingWasCreated(mockBooking, mockContext);

        verify(mockElasticsearchConfig).isIndexingEnabled();
        verify(mockIndexer, never()).index(any(Booking.class));
    }
}