package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;

import java.util.List;

import org.testng.Assert;

public class RequestFlowStep extends FlowStep<BookingRequestContract> {

	public RequestFlowStep(FlowTest test, FlowStepConfig config) {
		super(test, config);
	}

	@Override
	public Class<BookingRequestContract> getMessageClass() {
		return BookingRequestContract.class;
	}
	
	@Override
	public BookingResult sendMessageDirect(InttraPrincipal actor, BookingRequestContract message) {
		message.setChannel(config.getChannel());
		return injector.getInstance(BookingService.class).request(actor, message, config.getMetaData());
	}
	
	@Override
	public void verifyMessageApplied(BookingRequestContract message, BookingResult result) throws Exception {

		Assert.assertNotNull(test.getInttraReferenceNumber());
		Assert.assertEquals(test.getInttraReferenceNumber(), result.getBooking().getInttraReferenceNumber());

		BookingLocator bookingLocator = injector.getInstance(BookingLocator.class);
		Booking booking = bookingLocator.findByBookingId(result.getBooking().getBookingId());

		Assert.assertNotNull(booking);
		Assert.assertNotNull(booking.getBookingId());
		Assert.assertNotNull(booking.getBookerId());
		Assert.assertEquals(booking.getBookerId(), message.getBookerId());
		Assert.assertNotNull(booking.getBookerName());
		Assert.assertNotNull(booking.getCarrierId());
		if (message.getCarrierId() != null) {
			Assert.assertEquals(booking.getCarrierId(), message.getCarrierId());
		}
		Assert.assertNotNull(booking.getCarrierName());
		Assert.assertNotNull(booking.getBookerId());
		Assert.assertEquals(booking.calcState(), message.getBookingStateValue());
		Assert.assertNotNull(booking.getExpiresOn());
		Assert.assertNotNull(booking.getChannel());
		Assert.assertNotNull(booking.calcCreatedBy());
		Assert.assertNotNull(booking.calcCreatedByFullName());

		BookingDetailDao bookingDetailDao = injector.getInstance(BookingDetailDao.class);
		List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

		Assert.assertNotNull(details);
		Assert.assertTrue(details.size() == 1);

		BookingDetail detail = details.get(0);
		Assert.assertNotNull(detail.getBookingId());
		Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
		Assert.assertNotNull(detail.getExpiresOn());
		Assert.assertEquals(detail.getExpiresOn(), booking.getExpiresOn());
		Assert.assertNotNull(detail.getAudit());
		Assert.assertNotNull(detail.getChannel());
		
	}

}
