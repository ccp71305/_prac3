package com.inttra.mercury.oceanschedules.client.external.spil.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * SPIL response payload
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class SpilResponse {
    List<SpilService> data;
    String isSuccess;
    String msg;
}
