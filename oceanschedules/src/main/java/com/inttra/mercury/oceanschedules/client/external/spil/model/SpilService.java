package com.inttra.mercury.oceanschedules.client.external.spil.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * List of Port pairs (schedules)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class SpilService {
    List<SpilSchedule> services;
}
