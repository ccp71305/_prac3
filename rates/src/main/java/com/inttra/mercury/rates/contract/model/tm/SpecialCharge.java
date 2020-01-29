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
        "OrganizationNum", "OrganizationName", "TariffID", "SpecialChargeTitle", "SpecialChargeNum",
        "ConditionNum", "CycleNum", "EffectiveDate", "TariffCurrencyCode", "ChargeAmountInTariffCurrency",
        "AdjustedChargeAmountInTariffCurrency", "AlternateCurrencyCode", "ChargeAmountInAlternateCurrency",
        "AdjustedChargeAmountInAlternateCurrency", "AddedToTotal", "ChargePaymentTerm", "UserDefinedCharge",
        "ModifiedCharge"
})
public class SpecialCharge {
    @JsonProperty("OrganizationNum")
    @JacksonXmlCData
    private String organizationNum;

    @JsonProperty("OrganizationName")
    @JacksonXmlCData
    private String organizationName;

    @JsonProperty("TariffID")
    @JacksonXmlCData
    private String tariffID;

    @JsonProperty("SpecialChargeTitle")
    @JacksonXmlCData
    private String specialChargeTitle;

    @JsonProperty("SpecialChargeNum")
    @JacksonXmlCData
    private String specialChargeNum;

    @JsonProperty("ConditionNum")
    private Integer conditionNum;

    @JsonProperty("CycleNum")
    @JacksonXmlCData
    private String cycleNum;

    @JsonProperty("EffectiveDate")
    private Integer effectiveDate;

    @JsonProperty("TariffCurrencyCode")
    @JacksonXmlCData
    private String tariffCurrencyCode;

    @JsonProperty("ChargeAmountInTariffCurrency")
    private Float chargeAmountInTariffCurrency;

    @JsonProperty("AdjustedChargeAmountInTariffCurrency")
    private Float adjustedChargeAmountInTariffCurrency;

    @JsonProperty("AlternateCurrencyCode")
    @JacksonXmlCData
    private String alternateCurrencyCode;

    @JsonProperty("ChargeAmountInAlternateCurrency")
    private Float chargeAmountInAlternateCurrency;

    @JsonProperty("AdjustedChargeAmountInAlternateCurrency")
    private Float adjustedChargeAmountInAlternateCurrency;

    @JsonProperty("AddedToTotal")
    @JacksonXmlCData
    private String addedToTotal;

    @JsonProperty("ChargePaymentTerm")
    @JacksonXmlCData
    private String chargePaymentTerm;

    @JsonProperty("UserDefinedCharge")
    @JacksonXmlCData
    private String userDefinedCharge;

    @JsonProperty("ModifiedCharge")
    @JacksonXmlCData
    private String modifiedCharge;
}
