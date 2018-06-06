package com.inttra.mercury.booking.lambda;

import java.io.IOException;
import java.io.InputStream;
import java.util.Scanner;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNSRecord;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.elasticsearch.Indexer;

public class IndexerHandlerTest {

	@Test
	public void testExtractEvent() throws Exception {

		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
		Indexer indexer = Mockito.mock(Indexer.class);

		IndexerHandler handler = new IndexerHandler(bookingDetailDao, indexer);
		
		SNS sns = Mockito.mock(SNS.class);
		Mockito.when(sns.getMessage()).thenReturn(getResourceAsString("dynamo_lambda.json"));
		
		SNSRecord snsRecord = Mockito.mock(SNSRecord.class);
		Mockito.when(snsRecord.getSNS()).thenReturn(sns);
		
		DynamodbEvent dynamoDbEvent = handler.extractEvent(snsRecord);
		
		Assert.assertNotNull(dynamoDbEvent);
		Assert.assertNotNull(dynamoDbEvent.getRecords());
		Assert.assertEquals(dynamoDbEvent.getRecords().size(), 1);
		
		DynamodbStreamRecord dynamoDbRecord = dynamoDbEvent.getRecords().get(0);
		
		Assert.assertNotNull(dynamoDbRecord);
		Assert.assertNotNull(dynamoDbRecord.getDynamodb());
		Assert.assertNotNull(dynamoDbRecord.getEventName());
		Assert.assertNotNull(dynamoDbRecord.getDynamodb().getApproximateCreationDateTime());
		Assert.assertNotNull(dynamoDbRecord.getDynamodb().getKeys());
		
	}
	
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
		IndexerHandler.newBookingDetailDao();
	}

	@SuppressWarnings("resource")
	private String getResourceAsString(String resource) throws IOException {
		try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resource); 
				Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
			return scanner.hasNext() ? scanner.next() : "";
		}
	}

}
