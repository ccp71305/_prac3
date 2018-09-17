package com.inttra.mercury.booking.lambda;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.elasticsearch.Indexer;

public class IndexerHandlerTest {

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetBookingNotFound() {
		
		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
		Indexer indexer = Mockito.mock(Indexer.class);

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

}
