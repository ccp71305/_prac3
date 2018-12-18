package com.inttra.mercury.booking.flow;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ExpectedEmailOutput {
	private String to;
	private String textResource;
	private String htmlResource;
	private String subject;
}
