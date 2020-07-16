package com.inttra.mercury.email.service;

import com.inttra.mercury.email.model.EmailSendResult;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class EmailSendResultProcessor<T> implements EmailResultCollector<T> {
	private final List<T> sendResultList;
	
	public EmailSendResultProcessor() {
		sendResultList = new ArrayList<>();
	}
	
	@Override
	public List<String> getFailedEmailListAsString() {
		return sendResultList.stream()
				.filter(e -> ((EmailSendResult)e).getException() != null)
				.map(e-> ((EmailSendResult)e).getEmailAddress())
				.collect(Collectors.toList());
	}
	
	@Override
	public List<T> getFailedEmailList() {
		return sendResultList.stream()
				.filter((e-> ((EmailSendResult)e).getException() != null))
				.collect(Collectors.toList());
	}
	
	@Override
	public long getFailCount() {
		return getFailedEmailListAsString().size();
	}
	
	@Override
	public long size() {
		return sendResultList.size();
	}
	
	@Override
	public void process(T emailSendResult) {
		sendResultList.add(emailSendResult);
	}
}
