package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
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
	public void applyDefaults(BookingRequestContract message) {
		FlowDefaults defaults = test.getDefaults();
		if (defaults != null) {
			List<TransactionParty> defaultTransactionParties = defaults.getTransactionParties();
			if (defaultTransactionParties != null) {
				List<TransactionParty> transactionParties = message.getTransactionParties();
				for (TransactionParty transactionParty : defaultTransactionParties) {
					transactionParties.removeIf(x -> x.getPartyRole().equals(transactionParty.getPartyRole()));
					transactionParties.add(transactionParty);
				}
			}
		}
		List<BRReference> references = message.getReferences();
		references.removeIf(x -> x.getReferenceType() == BRReferenceType.ShipperReferenceNumber);
        references.removeIf(x -> x.getReferenceType() == BRReferenceType.BookingNumber);
		references.add(new BRReference(BRReferenceType.ShipperReferenceNumber, test.getShipperReferenceNumber()));
		message.setShipmentId(test.getShipmentId());
	}

	@Override
	public BookingResult sendMessage(InttraPrincipal actor, BookingRequestContract message) {
		return injector.getInstance(BookingService.class).request(actor, message, config.getChannel(), config.getMetaData());
	}
	
	@Override
	public void verifyMessageApplied(InttraPrincipal actor, BookingRequestContract message, BookingResult result) throws Exception {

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
		Assert.assertEquals(booking.getChannel(), actor instanceof User ? Channel.WEB : Channel.EDI);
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
		Assert.assertEquals(detail.getChannel(), actor instanceof User ? Channel.WEB : Channel.EDI);
		
	}

}
