package com.inttra.mercury.shipment.loader.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
public class Port implements Serializable {
    private String unlocCode;
    private String cityName;
    private String countryName;
    private String estimatedTime;
}
