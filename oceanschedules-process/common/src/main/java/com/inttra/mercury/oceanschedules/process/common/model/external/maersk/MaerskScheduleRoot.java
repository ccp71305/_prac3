package com.inttra.mercury.oceanschedules.process.common.model.external.maersk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MaerskScheduleRoot  {
    private List<OceanProduct> oceanProducts;
}
