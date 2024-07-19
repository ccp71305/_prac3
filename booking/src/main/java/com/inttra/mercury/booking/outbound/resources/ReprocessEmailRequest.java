package com.inttra.mercury.booking.outbound.resources;

import jakarta.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReprocessEmailRequest {
	
	@NotNull
	@NotEmpty
	private String sequenceNumber;

	@NotNull
	@NotEmpty
	private String email;
	
	@NotNull
	private Integer inttraCompanyId;
}
