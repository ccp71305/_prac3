package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class UnresolvedRateKey {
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
    private String containerType;
    private boolean isNonOperatingReefer;
    private String tradeCode;
}
