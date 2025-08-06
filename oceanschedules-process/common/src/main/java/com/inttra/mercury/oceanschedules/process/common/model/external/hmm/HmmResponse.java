package com.inttra.mercury.oceanschedules.process.common.model.external.hmm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HmmResponse {
    private List<ResultData> resultData;
    private String resultCode;
    private String resultMessage;

}
