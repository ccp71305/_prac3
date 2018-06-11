package com.inttra.mercury.rates.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Charge {

    private String name;

    private String code;

    private double cost;

    private boolean isIncluded;

    private boolean isApplicable;

    private CurrencyCodeType currencyCode;
}
