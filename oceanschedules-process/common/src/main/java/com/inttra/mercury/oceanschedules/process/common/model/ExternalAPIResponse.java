package com.inttra.mercury.oceanschedules.process.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalAPIResponse {

    private String scac;
    private String carrierAPIResponse;
    private int portPairId;
    private String dateIndicator;
    private String originUnLoc;
    private String destinationUnLoc;


}
