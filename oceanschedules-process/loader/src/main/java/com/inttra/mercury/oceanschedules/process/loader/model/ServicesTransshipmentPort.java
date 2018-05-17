package com.inttra.mercury.oceanschedules.process.loader.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ServicesTransshipmentPort implements Serializable {
    private String carrierId;
    private String leg1ServiceName;
    private String transshipmentPortUncode;
    private String leg2ServiceName;
}
