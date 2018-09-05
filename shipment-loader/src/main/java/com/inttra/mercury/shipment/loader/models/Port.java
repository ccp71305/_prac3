package com.inttra.mercury.shipment.loader.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class Port implements Serializable {
    private String unlocCode;
    private String cityName;
    private String countryName;
    private String estimatedTime;
}
