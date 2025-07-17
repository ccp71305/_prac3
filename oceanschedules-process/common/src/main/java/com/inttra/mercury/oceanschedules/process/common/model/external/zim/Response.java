package com.inttra.mercury.oceanschedules.process.common.model.external.zim;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Response {
    private List<Route> routes;
}
