package com.inttra.mercury.rates.contract.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class SpecialCharge {
    private String organizationNum;
    private String organizationName;
    private String tariffID;
    private String specialChargeTitle;
    private String specialChargeNum;
    private Integer conditionNum;
    private String cycleNum;
    private Integer effectiveDate;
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
