package com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
class CurrencyLayerError {
    private Integer code;
    private String info;
}
