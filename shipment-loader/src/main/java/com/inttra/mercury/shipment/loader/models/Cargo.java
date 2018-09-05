package com.inttra.mercury.shipment.loader.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class Cargo implements Serializable {
    private String packageCount;
    private String packageType;
    private String description;
}
