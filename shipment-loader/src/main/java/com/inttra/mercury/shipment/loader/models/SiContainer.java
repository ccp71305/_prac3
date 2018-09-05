package com.inttra.mercury.shipment.loader.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

@Data
@NoArgsConstructor
public class SiContainer implements Serializable {
    private String containerNumber;
    private String containerProfileCode;
    private Set<Cargo> cargos;
}
