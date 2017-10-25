package com.inttra.mercury.booking.dao;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;

public class BookingDaoTest extends AbstractDaoTest {
	
	private Audit newAudit(OffsetDateTime now) {
		Audit a = new Audit();
		a.setCreatedBy("stooge@test.com");
		a.setLastModifiedBy(a.getCreatedBy());
		a.setCreatedDateUtc(now.toLocalDate());
		a.setLastModifiedDateUtc(now.toLocalDate());
		return a;
	}

	@Test(groups = { "integration" })
	public void testFindOne() throws Exception {
		
		BookingDao bd = new BookingDao(getMapper());
		
		OffsetDateTime now = OffsetDateTime.now(); 

		Booking b = new Booking();
		
		b.setCarrierId(TestSupport.genRandomString("CARRIER_"));
		b.setForwarderId(TestSupport.genRandomString("FORWARDER_"));
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setSubmitterId(b.getForwarderId());
		b.setAudit(newAudit(now));
		
		bd.save(b);
		
		Assert.assertNotNull(b.getVersion());
		
		Optional<Booking> b1 = bd.findOne(b.getBookingId());
		
		Assert.assertTrue(b1.isPresent());
		Assert.assertEquals(b1.get(), b);
	}
	
	@Test(groups = { "integration" })
	public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {
		
		BookingDao bd = new BookingDao(getMapper());
		
		OffsetDateTime now = OffsetDateTime.now(); 
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setCarrierId(carrierId);
		b.setCarrierReferenceNumber(carrierReferenceNumber);
		b.setAudit(newAudit(now));
		
		bd.save(b);

		Assert.assertNotNull(b.getVersion());

		List<Booking> bs = bd.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		
		Assert.assertNotNull(bs);
		Assert.assertEquals(bs.size(), 1);
		Assert.assertTrue(bs.contains(b));
		
	}
	
	@Test(groups = { "integration" })
	public void testFindBySubmitterIdAndShipmentId() throws Exception {
		
		BookingDao bd = new BookingDao(getMapper());
		
		OffsetDateTime now = OffsetDateTime.now(); 
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");

		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setSubmitterId(submitterId);
		b.setShipmentId(shipmentId);
		b.setAudit(newAudit(now));
		
		bd.save(b);

		Assert.assertNotNull(b.getVersion());

		List<Booking> bs = bd.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertNotNull(bs);
		Assert.assertEquals(bs.size(), 1);
		Assert.assertTrue(bs.contains(b));

	}
}
