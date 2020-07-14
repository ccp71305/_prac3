package com.inttra.mercury.email.service;

import com.inttra.mercury.email.model.EmailSendResult;
import org.junit.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class EmailSendResultAccumulatorTest {
	
	@Test
	public void process(){
		EmailExceptionAccumulator accumulator = new EmailSendResultAccumulator();
		assertThat(accumulator.getFailedEmailList()).isNotNull();
		assertThat(accumulator.getFailedEmailList().size()).isEqualTo(0);
		
		EmailSendResult emailException = EmailSendResult.builder()
																.exception(new RuntimeException("email server blew"))
																.emailAddress("callProdSupprt@email.com")
																.build();
		
		accumulator.process(emailException);
		assertThat(accumulator.getFailedEmailList().size()).isEqualTo(1);
	}
	
	@Test
	public void getFailedEmailList() {
		EmailExceptionAccumulator accumulator = new EmailSendResultAccumulator();
		assertThat(accumulator.getFailedEmailList()).isNotNull();
		assertThat(accumulator.getFailedEmailList().size()).isEqualTo(0);
		
		EmailSendResult one = EmailSendResult.builder()
				.exception(new RuntimeException("email server blown"))
				.emailAddress("callProdSupprt@e2open.com")
				.build();
		
		EmailSendResult two = EmailSendResult.builder()
				.exception(new RuntimeException("email server blew"))
				.emailAddress("secondLineProdSupport@e2open.com")
				.build();
		
		accumulator.process(one);
		accumulator.process(two);
		assertThat(accumulator.getFailedEmailList().size()).isEqualTo(2);
		assertThat(accumulator.getFailedEmailList()).contains("callProdSupprt@e2open.com",
				"secondLineProdSupport@e2open.com");
	}
}
