package com.inttra.mercury.oceanschedules.process.common.model;

import com.inttra.mercury.oceanschedules.process.common.model.external.maersk.MaerskScheduleRoot;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalAPIResponse<T> {

    private String carrier;
    private T carrierAPIResponse;


    public ExternalAPIResponse (String carrier){

        this.carrier=carrier;

    }
}
