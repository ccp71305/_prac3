package com.inttra.mercury.rates.application.parsing.maersk;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
class UnresolvedRateKey {
    private String receipt;
    private String portOfLoad;
    private String portOfDischarge;
    private String delivery;
    private String effectiveDate;
    private String expiryDate;
    private String serviceMode;
    private String commodityName;
    private List<String> inclusiveSurcharges;
    private String quoteNumber;
    private String customerName;
    private String lastAcceptance;
    private String contractNumber;
    private String carrier;
}
