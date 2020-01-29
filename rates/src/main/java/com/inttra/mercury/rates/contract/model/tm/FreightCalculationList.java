package com.inttra.mercury.rates.contract.model.tm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlCData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({
		"Reference_ID", "CreateDate", "UserOrganizationNum", "UserOrganizationName", "UserId", "QuoteNum",
		"QuoteState", "CustomerName", "Fax", "Phone", "E-mail", "ContactName", "ExpirationDate",
		"FreightCalculations"
	})
public class FreightCalculationList {
	@JsonProperty("Reference_ID")
	@JacksonXmlCData
	private String referenceId;

	@JsonProperty("CreateDate")
	private Integer createDate;

	@JsonProperty("UserOrganizationNum")
	private Integer userOrganizationNum;

	@JsonProperty("UserOrganizationName")
	@JacksonXmlCData
	private String userOrganizationName;

	@JsonProperty("UserId")
	@JacksonXmlCData
	private String userId;

	@JsonProperty("QuoteNum")
	private Integer quoteNum;

	@JsonProperty("QuoteState")
	@JacksonXmlCData
	private String quoteState;

	@JsonProperty("CustomerName")
	@JacksonXmlCData
	private String customerName;

	@JsonProperty("Fax")
	@JacksonXmlCData
	private String fax;

	@JsonProperty("Phone")
	@JacksonXmlCData
	private String phone;

	@JsonProperty("E-mail")
	@JacksonXmlCData
	private String email;

	@JsonProperty("ContactName")
	@JacksonXmlCData
	private String contactName;

	@JsonProperty("ExpirationDate")
	private Integer expirationDate;

	@JsonProperty("FreightCalculations")
	private FreightCalculations freightCalculations;

}
