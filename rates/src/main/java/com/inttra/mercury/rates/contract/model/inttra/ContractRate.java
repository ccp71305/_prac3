package com.inttra.mercury.rates.contract.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContractRate {
	private String referenceId;
	private Integer createDate;
	private Integer quoteNum;
	private String quoteState;
	private String customerName;
	private String fax;
	private String phone;
	private String email;
	private String contactName;
	private Integer expirationDate;
	private List<FreightCalculation> freightCalculations;
}
