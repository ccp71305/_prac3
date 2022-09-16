package com.inttra.mercury.oceanschedules.collector.client.external.maersk.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MaerskScheduleRoot {
    private List<OceanProduct> oceanProducts;
}
