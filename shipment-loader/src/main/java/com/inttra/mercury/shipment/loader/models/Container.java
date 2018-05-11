package com.inttra.mercury.shipment.loader.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class Container implements Serializable {
    private String containerNumber;
    private String containerProfileCode;
}
