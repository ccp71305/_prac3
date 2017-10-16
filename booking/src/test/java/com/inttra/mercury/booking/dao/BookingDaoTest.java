package com.inttra.mercury.booking.dao;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.dynamodb.Audit;

public class BookingDaoTest extends AbstractDaoTest {

	@Test(groups = { "integration" })
	public void testFindSave() throws Exception {
		
		BookingDao bd = new BookingDao(getMapper());
		
		OffsetDateTime now = OffsetDateTime.now(); 

		Booking b = new Booking();
		
		Audit a = new Audit();
		a.setCreatedBy("stooge@test.com");
		a.setLastModifiedBy(a.getCreatedBy());
		a.setCreatedDateUtc(now.toLocalDate());
		a.setLastModifiedDateUtc(now.toLocalDate());
		
		bd.save(b);
		
		Assert.assertNotNull(b.getBookingId());
		
		Optional<Booking> b1 = bd.findOne(b.getBookingId());
		
		Assert.assertTrue(b1.isPresent());
		Assert.assertEquals(b1.get(), b);
	}
}
