package com.inttra.mercury.rates.contract.model.inttra;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Rule {
    private String organizationNum;
    private String organizationName;
    private String tariffID;
    private String ruleNum;
    private String subRule;
    private String ruleTitle;
    private String specialChargeID;
    private Integer conditionNum;
    private String cycleNum;

    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate effectiveDate;

    private String tariffCurrencyCode;
    private Float chargeAmountInTariffCurrency;
    private Float adjustedChargeAmountInTariffCurrency;
    private String alternateCurrencyCode;
    private Float chargeAmountInAlternateCurrency;
    private Float adjustedChargeAmountInAlternateCurrency;
    private String addedToTotal;
    private String chargePaymentTerm;
    private String userDefinedCharge;
    private String modifiedCharge;
}
