package com.inttra.mercury.cam.core.model;

import lombok.Data;

@Data
public class ContainerType {
    private String code;
    private int length;
    private double height;
    private String description;
    private int reefer;
    private String equivalentToCode;
    private String teu;
}
