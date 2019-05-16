package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class CsvContainer {
    private String containerType;
    private String costAmount;
    private boolean isNonOperatingReefer;
}
