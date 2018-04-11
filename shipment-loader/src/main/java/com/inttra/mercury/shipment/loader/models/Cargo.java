package com.inttra.mercury.shipment.loader.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
public class Cargo implements Serializable {
    private String packageCount;
    private String packageType;
    private String description;
}
