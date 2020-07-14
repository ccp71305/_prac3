package com.inttra.mercury.email.service;

import com.inttra.mercury.email.model.EmailSendResult;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class EmailSendResultAccumulator implements  EmailExceptionAccumulator{
	private final List<EmailSendResult> listOfEmailSendFailures;
	
	public EmailSendResultAccumulator() {
		listOfEmailSendFailures = new ArrayList<>();
	}
	
	@Override
	public List<String> getFailedEmailList() {
		return listOfEmailSendFailures.stream()
				.filter(e -> e.getException() != null)
				.map(EmailSendResult::getEmailAddress)
				.collect(Collectors.toList());
	}
	
	@Override
	public List<EmailSendResult> getEmailSendResultList() {
		return listOfEmailSendFailures.stream()
				.filter((e-> e.getException() != null))
				.collect(Collectors.toList());
	}
	
	@Override
	public void process(EmailSendResult emailSendResult) {
		listOfEmailSendFailures.add(emailSendResult);
	}
}
