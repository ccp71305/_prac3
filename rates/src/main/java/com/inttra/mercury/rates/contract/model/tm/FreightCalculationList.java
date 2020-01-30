package com.inttra.mercury.rates.contract.model.tm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlCData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// NOTE: Date fields defined as an Integer have a format of YYYYMMDD.
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FreightCalculationList implements IntegerToLocalDate {
	@JsonProperty("Reference_ID")
	@JacksonXmlCData
	private String referenceId;

	@JsonProperty("CreateDate")
	private Integer createDate;
	public LocalDate getCreateDateAsLocalDate() {
		return integerToLocalDate(createDate);
	}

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
	public LocalDate getExpirationDateAsLocalDate() {
		return integerToLocalDate(expirationDate);
	}

	@JsonProperty("FreightCalculations")
	private FreightCalculations freightCalculations;

}
