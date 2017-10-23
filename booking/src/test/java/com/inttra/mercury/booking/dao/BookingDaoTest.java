package com.inttra.mercury.booking.dao;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;

public class BookingDaoTest extends AbstractDaoTest {

	@Test(groups = { "integration" })
	public void testSaveFindOne() throws Exception {
		
		BookingDao bd = new BookingDao(getMapper());
		
		OffsetDateTime now = OffsetDateTime.now(); 

		Booking b = new Booking();
		
		b.setCarrierId(TestSupport.genRandomString("CARRIER_"));
		b.setForwarderId(TestSupport.genRandomString("FORWARDER_"));
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setSubmitterId(b.getForwarderId());
		
		Audit a = new Audit();
		a.setCreatedBy("stooge@test.com");
		a.setLastModifiedBy(a.getCreatedBy());
		a.setCreatedDateUtc(now.toLocalDate());
		a.setLastModifiedDateUtc(now.toLocalDate());
		b.setAudit(a);
		
		bd.save(b);
		
		Assert.assertNotNull(b.getBookingId());
		
		Optional<Booking> b1 = bd.findOne(b.getBookingId());
		
		Assert.assertTrue(b1.isPresent());
		Assert.assertEquals(b1.get(), b);
	}
}
