package com.inttra.mercury.booking.outbound.resources;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
public class WatermillReprocessOutboundRequest {
	
	@NotNull
	@NotEmpty
	private String sequenceNumber;

	private String subscriptionHashKey;

	private Integer inttraCompanyId;

	private String workflowId;

	private String parentWorkflowId;
	
	private String rootWorkflowId;

	@NotNull
	@NotEmpty
	private String inttraReferenceNumber;
}
