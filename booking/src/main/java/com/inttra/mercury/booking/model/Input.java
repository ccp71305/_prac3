package com.inttra.mercury.booking.model;

import java.util.Optional;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.dao.OptionalStringTypeConverter;

@DynamoDBDocument
public class Input {
	
	private Optional<String> bookingId = Optional.empty();
	
	private BookingAction action;
	
	public Input() {
		super();
	}
	
	public Input(Optional<String> bookingId, BookingAction action) {
		this.bookingId = bookingId;
		this.action = action;
	}

	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getBookingId() {
		return bookingId;
	}
	
	public void setBookingId(Optional<String> bookingId) {
		this.bookingId = bookingId;
	}
	
	@DynamoDBTypeConvertedEnum
	public BookingAction getAction() {
		return action;
	}
	
	public void setAction(BookingAction action) {
		this.action = action;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((action == null) ? 0 : action.hashCode());
		result = prime * result + ((bookingId == null) ? 0 : bookingId.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Input other = (Input) obj;
		if (action != other.action)
			return false;
		if (bookingId == null) {
			if (other.bookingId != null)
				return false;
		} else if (!bookingId.equals(other.bookingId))
			return false;
		return true;
	}
	
	
	
}
