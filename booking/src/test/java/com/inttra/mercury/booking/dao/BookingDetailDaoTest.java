package com.inttra.mercury.booking.dao;

import java.time.OffsetDateTime;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingEventType;
import com.inttra.mercury.dynamodb.Audit;

public class BookingDetailDaoTest extends AbstractDaoTest {

	@Test(groups = { "integration" })
	public void testSaveFind() throws Exception {

		BookingDetailDao bdd = new BookingDetailDao(getMapper());

		String bookingId = TestSupport.genRandomString("BOOKING_");
		OffsetDateTime now = OffsetDateTime.now(); 
		
		BookingDetail bd = new BookingDetail();
		bd.setBookingId(bookingId);
		bd.setSequenceNumber(1);
		bd.setEventType(BookingEventType.REQUEST);
		
		Audit a = new Audit();
		a.setCreatedBy("stooge@test.com");
		a.setLastModifiedBy(a.getCreatedBy());
		a.setCreatedDateUtc(now.toLocalDate());
		a.setLastModifiedDateUtc(now.toLocalDate());
		
		bd.setAudit(a);
		
		bdd.save(bd);

		List<BookingDetail> bds = bdd.findByBookingId(bookingId);
		
		Assert.assertNotNull(bds);
		Assert.assertEquals(bds.size(), 1);
		Assert.assertEquals(bds.get(0), bd);
		
	}

}
