package com.inttra.mercury.oceanschedules.portpair.generator.config;

import lombok.Data;

import java.util.List;

@Data
public class CarrierConfig {

    private String name;
    private List<String> scacs;

}
