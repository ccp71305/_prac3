package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.testng.AssertJUnit.assertEquals;

public class IndexerHandlerTest {

	private static String RESOURCE_FILE_PATH_PATTERN = "lambda/searchindex/%s";

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetBookingNotFound() {
		
		BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
		Indexer indexer = mock(Indexer.class);

		IndexerHandler handler = new IndexerHandler(bookingDetailDao, indexer);

		handler.getBooking("bookingId");
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testNewJestClientNoEnvironmentProperty() {
		IndexerHandler.newJestClient();
	}

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testNewBookingDetailDaoNoEnvironmentProperty() {
		HandlerSupport.newBookingDetailDao();
	}


	@Test
	public void handleInsert() throws Exception {
		SQSEvent sqsEvent = TestSupport.getJsonResource(String.format(RESOURCE_FILE_PATH_PATTERN, "sqsmessage_insert_wo_irnumber.json"), SQSEvent.class);

		BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
		Indexer indexer = mock(Indexer.class);
		BookingDetail bookingDetail = mock(BookingDetail.class);
    	when(bookingDetailDao.findByBookingId(anyString())).thenReturn(Collections.singletonList(bookingDetail));

		IndexerHandler indexerHandler = new IndexerHandler(bookingDetailDao, indexer);
		indexerHandler.handle(sqsEvent);

		ArgumentCaptor<Booking> bookingArgumentCaptor = ArgumentCaptor.forClass(Booking.class);
		verify(indexer).index(bookingArgumentCaptor.capture());
		Booking expectedBooking = new Booking(Collections.singletonList(bookingDetail));
    	assertEquals(expectedBooking, bookingArgumentCaptor.getValue());
	}

	@Test
	public void handleDelete_SequenceNumber_wo_InttraReferenceNumber() throws Exception {
		SQSEvent sqsEvent = TestSupport.getJsonResource(String.format(RESOURCE_FILE_PATH_PATTERN, "sqsmessage_remove_wo_irnumber.json"), SQSEvent.class);

		BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
		Indexer indexer = mock(Indexer.class);
		IndexerHandler indexerHandler = new IndexerHandler(bookingDetailDao, indexer);
		indexerHandler.handle(sqsEvent);
		verify(indexer, never()).delete(anyString());
		verifyNoMoreInteractions(bookingDetailDao, indexer);
	}


	@Test
	public void handleDelete_SequenceNumber_with_InttraReferenceNumber() throws Exception {
		SQSEvent sqsEvent = TestSupport.getJsonResource(String.format(RESOURCE_FILE_PATH_PATTERN, "sqsmessage_remove_with_irnumber.json"), SQSEvent.class);

		BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
		Indexer indexer = mock(Indexer.class);
		IndexerHandler indexerHandler = new IndexerHandler(bookingDetailDao, indexer);
		indexerHandler.handle(sqsEvent);
		ArgumentCaptor<String> argumentCaptor = ArgumentCaptor.forClass(String.class);
		verify(indexer).delete(argumentCaptor.capture());
		assertEquals("INTTRAREFNUMBER_TEST", argumentCaptor.getValue());
		verifyNoMoreInteractions(bookingDetailDao, indexer);
	}

}
