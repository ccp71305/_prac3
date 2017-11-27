package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.util.MessageSupport;

@Singleton
public class CarrierValidations {
	
	private static final MessageSupport messages = new MessageSupport("CarrierValidations");

	private BookingDao bookingDao;
	
	@Inject
	public CarrierValidations(BookingDao bookingDao) {
		this.bookingDao = bookingDao;
	}
	
	public List<ValidationError> bookingMustExist(Input input, ValidationContext validationContext) {
		List<ValidationError> errors = new ArrayList<ValidationError>();
		if (validationContext.getBooking() == null) {
			if (input.getCarrierReferenceNumber() != null) {
				errors.add(new ValidationError("", messages.resolveMessage("", MessageSupport.newELContext("", "input", input, "context", validationContext))));
			}
			else if (input.getBookingId() != null) {
				errors.add(new ValidationError("", messages.resolveMessage("", MessageSupport.newELContext("", "input", input, "context", validationContext))));

			}
		}
		return errors;
	}
	
}
