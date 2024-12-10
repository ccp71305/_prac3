package com.inttra.mercury.oceanschedules.client.external.hmm.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HmmResponse {
    private List<ResultData> resultData;
    private String resultCode;
    private String resultMessage;
}
