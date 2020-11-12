package com.inttra.mercury.oceanschedules.client.external.hamburgsud.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HsProduct {
    private List<String> equipmentSize;
    private List<String> equipmentType;
    private List<String> tariffCommodities;
    private List<String> scac;
}
