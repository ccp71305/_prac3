package com.inttra.mercury.oceanschedules.process.outbound.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeltaPortPairSchedule extends SparkPortPairSchedule {
    private String deltaFlag;
    private Boolean validLloydsCode;
}
