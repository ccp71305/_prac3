package com.inttra.mercury.oceanschedules.process.loader.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter
public class ServicesTransshipmentPort implements Serializable {
    private String carrierId;
    private String leg1ServiceName;
    private String transshipmentPortUncode;
    private String leg2ServiceName;
}
