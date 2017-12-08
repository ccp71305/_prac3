package com.inttra.mercury.cam.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContainerType {
    private String code;
    private int length;
    private float height;
    private String description;
    private int reefer;
    private String equivalentToCode;
    private double teu;
}
