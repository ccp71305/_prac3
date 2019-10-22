package com.inttra.mercury.oceanschedules.process.outbound.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonAppend;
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
// Added this annotation to include INTTRA Company Id for the carrier
@JsonAppend(
        attrs = {
                @JsonAppend.Attr(value = "inttraCompanyId")
        }
)
public class DeltaPortPairSchedule extends SparkPortPairSchedule {
    private String deltaFlag;
    private Boolean validLloydsCode;
}
