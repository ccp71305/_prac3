package com.inttra.mercury.booking.outbound.resources;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReprocessOutboundRequest {
	
	@NotNull
	@NotEmpty
	private String sequenceNumber;

	@NotNull
	@NotEmpty
	private String subscriptionHashKey;

	@NotNull
	@NotEmpty
	private String workflowId;
	
	private String parentWorkflowId;
	
	private String rootWorkflowId;
}
