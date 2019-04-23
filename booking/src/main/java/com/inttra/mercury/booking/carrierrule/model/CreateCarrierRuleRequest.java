package com.inttra.mercury.booking.carrierrule.model;

import com.inttra.mercury.booking.model.Condition;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import lombok.Data;

@Data
public class CreateCarrierRuleRequest {

	@NotNull
	@NotEmpty
	private String ruleName;
	
	@Valid
	private List<Condition> conditions = new ArrayList<Condition>();
	
	@Valid
	private CarrierRuleParameters parameters;

}
