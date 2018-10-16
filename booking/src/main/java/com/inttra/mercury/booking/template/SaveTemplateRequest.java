package com.inttra.mercury.booking.template;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class SaveTemplateRequest {

	@ApiModelProperty(value = "The carrier company ID associated with this template", required = false)
	private Integer carrierId;
	
	@ApiModelProperty(value = "The port of discharge associated with this template", required = false)
	private String portOfDischargeLocationCode;
	
	@NotNull
	@NotEmpty
	@ApiModelProperty(value = "The template data itself")
	private String data;
	
	@NotNull
	@NotEmpty
	@ApiModelProperty(value = "The version of the template's format")
	private String formatVersion;
}
