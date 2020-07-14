package com.inttra.mercury.email.service;

import com.inttra.mercury.email.model.EmailSendResult;

import java.util.List;


public interface EmailExceptionAccumulator{
	void process(EmailSendResult emailSendResult);
	List<String> getFailedEmailList();
	List<EmailSendResult> getEmailSendResultList();
}
