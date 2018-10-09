package com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer;

import lombok.Data;

@Data
class CurrencyLayerError {
    private Integer code;
    private String info;
}
