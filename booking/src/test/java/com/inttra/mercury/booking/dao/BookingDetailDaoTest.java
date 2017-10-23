package com.inttra.mercury.booking.dao;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Input;

public class BookingDetailDaoTest extends AbstractDaoTest {

	@Test(groups = { "integration" })
	public void testSaveFind() throws Exception {

		BookingDetailDao bdd = new BookingDetailDao(getMapper());

		String bookingId = TestSupport.genRandomString("BOOKING_");
		OffsetDateTime now = OffsetDateTime.now(); 
		
		BookingDetail bd = new BookingDetail();

		bd.setBookingId(bookingId);
		bd.setSequenceNumber(1);
		bd.setCarrierId(TestSupport.genRandomString("CARRIER_"));
		bd.setForwarderId(TestSupport.genRandomString("FORWARDER_"));
		
		Audit a = new Audit();
		a.setCreatedBy("stooge@test.com");
		a.setLastModifiedBy(a.getCreatedBy());
		a.setCreatedDateUtc(now.toLocalDate());
		a.setLastModifiedDateUtc(now.toLocalDate());
		bd.setAudit(a);
		
		Input i = new Input(Optional.of(bookingId), BookingAction.REQUEST);
		bd.setPayload(i);
		
		bdd.save(bd);

		List<BookingDetail> bds = bdd.findByBookingId(bookingId);
		
		Assert.assertNotNull(bds);
		Assert.assertEquals(bds.size(), 1);
		Assert.assertEquals(bds.get(0), bd);
		
	}

}
