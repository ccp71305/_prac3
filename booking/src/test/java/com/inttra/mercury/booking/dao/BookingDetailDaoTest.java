package com.inttra.mercury.booking.dao;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.service.BookingService;
import java.time.OffsetDateTime;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingDetailDaoTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testFindOne() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookingId = TestSupport.genRandomString("BOOKING_");
        OffsetDateTime now = OffsetDateTime.now();

        BookingDetail detail = new BookingDetail();

        detail.setBookingId(bookingId);
        detail.setSequenceNumber(1);
        detail.setExpiresOn(BookingService.calcExpiresOn(now));

        Audit a = new Audit();
        a.setCreatedBy("stooge@test.com");
        a.setLastModifiedBy(a.getCreatedBy());
        a.setCreatedDateUtc(now.toLocalDate());
        a.setLastModifiedDateUtc(now.toLocalDate());
        detail.setAudit(a);

        BookingRequestContract requestContract = new BookingRequestContract();
        requestContract.setBookingId(bookingId);
        requestContract.setBookingState(BookingRequestStateType.BookingRequest);
        detail.setPayload(requestContract);

        bookingDetailDao.save(detail);

        List<BookingDetail> bds = bookingDetailDao.findByBookingId(bookingId);

        Assert.assertNotNull(bds);
        Assert.assertEquals(bds.size(), 1);
        Assert.assertEquals(bds.get(0), detail);
    }
}
