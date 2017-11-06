package com.inttra.mercury.booking.exceptions;

import java.text.MessageFormat;
import java.util.Optional;

import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.PartyRole;

public class BookingStateTransitionException extends IllegalArgumentException {

	private static final long serialVersionUID = 1L;
	
	private String messageTemplate;
	
	private BookingAction action;
	
	private Optional<BookingState> from;
	
	private PartyRole pr;
	
	public BookingStateTransitionException(String messageTemplate, Optional<BookingState> from, PartyRole pr, BookingAction action) {
		super();
		this.messageTemplate = messageTemplate;
		this.from = from;
		this.pr = pr;
		this.action = action;
	}
	
	@Override
	public String getMessage() {
		return MessageFormat.format(messageTemplate, action, from, pr);
	}

	public String getMessageTemplate() {
		return messageTemplate;
	}

	public BookingAction getAction() {
		return action;
	}

	public Optional<BookingState> getFrom() {
		return from;
	}

	public PartyRole getRole() {
		return pr;
	}

}
