package com.inttra.mercury.oceanschedules.client.external.marfret.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MarfretResponse {
    private List<MarfretSchedule> direct;
    private List<MarfretSchedule> transshipment;
}
