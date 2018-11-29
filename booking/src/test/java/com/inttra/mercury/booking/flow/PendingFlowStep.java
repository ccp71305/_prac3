package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;

import java.util.List;

import org.testng.Assert;

public class PendingFlowStep extends FlowStep<ConfirmPendingMessage> {

	public PendingFlowStep(FlowTest test, FlowStepConfig config) {
		super(test, config);
	}
	
	@Override
	public Class<ConfirmPendingMessage> getMessageClass() {
		return ConfirmPendingMessage.class;
	}

	@Override
	public void applyDefaults(ConfirmPendingMessage message) {
		message.setCarrierReferenceNumber(config.getCarrierReferenceNumber() != null ? config.getCarrierReferenceNumber() : test.getCarrierReferenceNumber());
		message.setInttraReference(test.getInttraReferenceNumber());
		List<BCReference> references = message.getReferences();
		references.removeIf(x -> BCReferenceType.ShipperReferenceNumber == x.getReferenceType());
		references.removeIf(x -> BCReferenceType.INTTRAReferenceNumber == x.getReferenceType());
		if (test.getInttraReferenceNumber() != null) {
			references.add(new BCReference(BCReferenceType.INTTRAReferenceNumber, test.getInttraReferenceNumber()));
		}
		references.add(new BCReference(BCReferenceType.ShipperReferenceNumber, config.getShipperReferenceNumber() != null ? config.getShipperReferenceNumber() : test.getShipperReferenceNumber()));
	}

	@Override
	public BookingResult sendMessage(InttraPrincipal actor, ConfirmPendingMessage message) throws Exception {
		return injector.getInstance(BookingService.class).pending(actor, message, config.getChannel(), config.getMetaData());
	}
	
	@Override
	public void verifyMessageApplied(InttraPrincipal actor, ConfirmPendingMessage message, BookingResult result) throws Exception {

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
		Assert.assertNotNull(booking.calcCreatedBy());
		Assert.assertEquals(booking.calcCreatedBy(), actor.getName());
		Assert.assertNotNull(booking.calcCreatedByFullName());
		Assert.assertEquals(booking.calcCreatedByFullName(), actor.calcFullName());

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
		Assert.assertEquals(detail.getChannel(), config.getChannel());
		
	}


}
