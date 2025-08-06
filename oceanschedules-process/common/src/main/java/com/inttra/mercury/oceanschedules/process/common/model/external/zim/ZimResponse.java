package com.inttra.mercury.oceanschedules.process.common.model.external.zim;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ZimResponse {
    private Response response;
}
