package com.inttra.mercury.booking.dao;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.service.BookingService;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingDaoTest extends AbstractIntegrationTest {

    private Audit newAudit(OffsetDateTime now) {
        Audit a = new Audit();
        a.setCreatedBy("stooge@test.com");
        a.setLastModifiedBy(a.getCreatedBy());
        a.setCreatedDateUtc(now.toLocalDate());
        a.setLastModifiedDateUtc(now.toLocalDate());
        return a;
    }

    @Test(groups = {"integration"})
    public void testFindOne() throws Exception {

        BookingDao bd = getInstance(BookingDao.class);

        OffsetDateTime now = OffsetDateTime.now();

        Booking b = new Booking();

        b.setCarrierId(TestSupport.genRandomString("CARRIER_"));
        b.setForwarderId(TestSupport.genRandomString("FORWARDER_"));

        b.setBookingId(TestSupport.genRandomString("BOOKING_"));
        b.setBookerId(b.getForwarderId());

        b.setAudit(newAudit(now));
        b.setExpiresOn(BookingService.calcExpiresOn(now));

        bd.save(b);

        Assert.assertNotNull(b.getVersion());

        Optional<Booking> b1 = bd.findOne(b.getBookingId());

        Assert.assertTrue(b1.isPresent());
        Assert.assertEquals(b1.get(), b);
    }

    @Test(groups = {"integration"})
    public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {

        BookingDao bookingDao = getInstance(BookingDao.class);

        OffsetDateTime now = OffsetDateTime.now();

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        Booking b = new Booking();
        b.setCarrierId(carrierId);
        b.setCarrierReferenceNumber(carrierReferenceNumber);
        b.setAudit(newAudit(now));
        b.setExpiresOn(BookingService.calcExpiresOn(now));

        bookingDao.save(b);

        Assert.assertNotNull(b.getVersion());

        List<Booking> bs =
            bookingDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);

        Assert.assertNotNull(bs);
        Assert.assertEquals(bs.size(), 1);
        Assert.assertTrue(bs.contains(b));
    }

    @Test(groups = {"integration"})
    public void testFindBySubmitterIdAndShipmentId() throws Exception {

        BookingDao bookingDao = getInstance(BookingDao.class);

        OffsetDateTime now = OffsetDateTime.now();

        String submitterId = TestSupport.genRandomString("SHIPPER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        Booking b = new Booking();

        b.setBookingId(TestSupport.genRandomString("BOOKING_"));
        b.setBookerId(submitterId);

        b.setShipmentId(shipmentId);
        b.setAudit(newAudit(now));
        b.setExpiresOn(BookingService.calcExpiresOn(now));

        bookingDao.save(b);

        Assert.assertNotNull(b.getVersion());

        List<Booking> bs = bookingDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId);

        Assert.assertNotNull(bs);
        Assert.assertEquals(bs.size(), 1);
        Assert.assertTrue(bs.contains(b));
    }

    @Test(groups = {"integration"})
    public void testFindBySubmitterId() throws Exception {

        BookingDao bookingDao = getInstance(BookingDao.class);

        OffsetDateTime now = OffsetDateTime.now();

        String submitterId = TestSupport.genRandomString("SHIPPER_");
        String carrierId = TestSupport.genRandomString("CARRIER_");

        Booking b0 = new Booking();
        b0.setCarrierId(carrierId);
        b0.setBookerId(submitterId);
        b0.setShipmentId(TestSupport.genRandomString("SHIPMENT_"));
        b0.setAudit(newAudit(now));
        b0.setExpiresOn(BookingService.calcExpiresOn(now));
        bookingDao.save(b0);

        Booking b1 = new Booking();
        b1.setCarrierId(carrierId);
        b1.setBookerId(submitterId);
        b1.setAudit(newAudit(now));
        b1.setExpiresOn(BookingService.calcExpiresOn(now));
        bookingDao.save(b1);

        List<Booking> bs = bookingDao.findBySubmitterId(submitterId);

        Assert.assertNotNull(bs);
        Assert.assertEquals(bs.size(), 2);
        Assert.assertTrue(bs.contains(b0));
        Assert.assertTrue(bs.contains(b1));
    }

    @Test(groups = {"integration"})
    public void testFindByCarrierId() throws Exception {

        BookingDao bookingDao = getInstance(BookingDao.class);

        OffsetDateTime now = OffsetDateTime.now();

        String submitterId = TestSupport.genRandomString("SHIPPER_");
        String carrierId = TestSupport.genRandomString("CARRIER_");

        Booking b0 = new Booking();
        b0.setCarrierId(carrierId);
        b0.setBookerId(submitterId);
        b0.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));
        b0.setAudit(newAudit(now));
        b0.setExpiresOn(BookingService.calcExpiresOn(now));
        bookingDao.save(b0);

        Booking b1 = new Booking();
        b1.setCarrierId(carrierId);
        b1.setBookerId(submitterId);
        b1.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));
        b1.setAudit(newAudit(now));
        b1.setExpiresOn(BookingService.calcExpiresOn(now));
        bookingDao.save(b1);

        // b2 has no carrierReferenceNumber
        Booking b2 = new Booking();
        b2.setCarrierId(carrierId);
        b2.setBookerId(submitterId);
        b2.setAudit(newAudit(now));
        b2.setExpiresOn(BookingService.calcExpiresOn(now));
        bookingDao.save(b2);

        List<Booking> bs = bookingDao.findByCarrierId(carrierId);

        Assert.assertNotNull(bs);
        Assert.assertEquals(bs.size(), 3);
        Assert.assertTrue(bs.contains(b0));
        Assert.assertTrue(bs.contains(b1));
        Assert.assertTrue(bs.contains(b2));
    }
}
