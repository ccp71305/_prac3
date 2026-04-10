package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Types.AirFlowType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class AirFlow {
    private AirFlowType type;

    private Double value;
}
