package com.inttra.mercury.shipment.loader.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
public class Container implements Serializable {
    private String containerNumber;
    private String containerProfileCode;
    private Cargo cargos;
}
