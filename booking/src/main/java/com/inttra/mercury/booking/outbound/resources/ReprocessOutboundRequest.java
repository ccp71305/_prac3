package com.inttra.mercury.booking.outbound.resources;

import jakarta.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReprocessOutboundRequest {
	
	@NotNull
	@NotEmpty
	private String sequenceNumber;

	private String subscriptionHashKey;

	private Integer inttraCompanyId;

	@NotNull
	@NotEmpty
	private String workflowId;

	private String parentWorkflowId;
	
	private String rootWorkflowId;
}
